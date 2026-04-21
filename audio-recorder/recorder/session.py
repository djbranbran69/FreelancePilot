"""Recording session orchestration.

The session captures the system audio loopback continuously and, every
``identify_interval`` seconds, sends the most recent ``identify_window``
seconds to Shazam. When the identified track differs from the one currently
being buffered, the previous buffer is flushed as a tagged FLAC file.
"""

from __future__ import annotations

import asyncio
import datetime as dt
import sys
from dataclasses import dataclass
from pathlib import Path

import numpy as np

from .capture import get_loopback_microphone
from .identify import Identifier, TrackInfo
from .tagger import safe_filename, tag_flac, write_flac


@dataclass
class SessionConfig:
    output_dir: Path
    samplerate: int = 44100
    channels: int = 2
    blocksize: int = 4410  # 0.1s
    identify_window: float = 10.0
    identify_interval: float = 15.0
    min_track_seconds: float = 20.0
    silence_rms: float = 1e-4


class RecordingSession:
    def __init__(self, config: SessionConfig) -> None:
        self.config = config
        self.config.output_dir.mkdir(parents=True, exist_ok=True)
        self._identifier = Identifier()
        self._current_track: TrackInfo | None = None
        self._current_buffer: list[np.ndarray] = []
        self._track_started_at: dt.datetime | None = None
        self._pending: set[asyncio.Task] = set()

    async def run(self) -> None:
        mic, speaker = get_loopback_microphone()
        cfg = self.config
        sr = cfg.samplerate
        window_frames = int(cfg.identify_window * sr)
        interval_frames = int(cfg.identify_interval * sr)

        loop = asyncio.get_running_loop()

        print(f"🎙️  Capture loopback depuis : {speaker.name}")
        print(f"📁 Dossier de sortie       : {cfg.output_dir.resolve()}")
        print(f"🎚️  {sr} Hz / {cfg.channels} canaux — reconnaissance toutes les {cfg.identify_interval:.0f}s")
        print("Ctrl+C pour arrêter.\n")

        ring = np.zeros((window_frames, cfg.channels), dtype=np.float32)
        ring_pos = 0
        frames_since_identify = 0

        try:
            with mic.recorder(samplerate=sr, channels=cfg.channels, blocksize=cfg.blocksize) as rec:
                while True:
                    chunk = await loop.run_in_executor(None, rec.record, cfg.blocksize)
                    if chunk.ndim == 1:
                        chunk = chunk.reshape(-1, 1)
                    if chunk.shape[1] != cfg.channels:
                        chunk = np.repeat(chunk.mean(axis=1, keepdims=True), cfg.channels, axis=1)

                    self._current_buffer.append(chunk.astype(np.float32, copy=False))
                    ring, ring_pos = _push_ring(ring, ring_pos, chunk)
                    frames_since_identify += chunk.shape[0]

                    if frames_since_identify >= interval_frames:
                        frames_since_identify = 0
                        snapshot = _ring_chronological(ring, ring_pos)
                        if _rms(snapshot) < cfg.silence_rms:
                            continue
                        task = asyncio.create_task(self._identify_and_maybe_flush(snapshot))
                        self._pending.add(task)
                        task.add_done_callback(self._pending.discard)
        except (KeyboardInterrupt, asyncio.CancelledError):
            print("\n⏹️  Arrêt demandé, finalisation…")
        finally:
            if self._pending:
                await asyncio.gather(*self._pending, return_exceptions=True)
            await self._flush_current_track()

    async def _identify_and_maybe_flush(self, snapshot: np.ndarray) -> None:
        try:
            track = await self._identifier.identify(snapshot, self.config.samplerate)
        except Exception as err:  # shazamio can raise many different exceptions
            print(f"  ⚠️  Échec reconnaissance : {err}", file=sys.stderr)
            return

        if track is None:
            if self._current_track is None:
                print("  … piste non identifiée pour le moment.")
            return

        if self._current_track is None:
            self._start_track(track)
            return

        if track.key != self._current_track.key:
            await self._flush_current_track()
            self._start_track(track)

    def _start_track(self, track: TrackInfo) -> None:
        self._current_track = track
        self._track_started_at = dt.datetime.now()
        self._current_buffer = []
        extras = []
        if track.album:
            extras.append(track.album)
        if track.date:
            extras.append(str(track.date))
        suffix = f" — {' · '.join(extras)}" if extras else ""
        print(f"▶️  {track.artist} — {track.title}{suffix}")

    async def _flush_current_track(self) -> None:
        if not self._current_buffer:
            self._current_buffer = []
            return

        samples = np.concatenate(self._current_buffer, axis=0)
        self._current_buffer = []

        duration = samples.shape[0] / self.config.samplerate
        if duration < self.config.min_track_seconds and self._current_track is None:
            return

        timestamp = (self._track_started_at or dt.datetime.now()).strftime("%Y-%m-%d_%H-%M-%S")
        basename = safe_filename(self._current_track, fallback=f"{timestamp}_unknown")
        path = self.config.output_dir / f"{timestamp} — {basename}.flac"

        await asyncio.get_running_loop().run_in_executor(
            None, write_flac, path, samples, self.config.samplerate
        )

        if self._current_track is not None:
            try:
                await asyncio.get_running_loop().run_in_executor(
                    None, tag_flac, path, self._current_track
                )
            except Exception as err:
                print(f"  ⚠️  Tagging FLAC échoué : {err}", file=sys.stderr)

        print(f"  💾 {path.name}  ({duration:.1f}s)")
        self._current_track = None
        self._track_started_at = None


def _push_ring(ring: np.ndarray, pos: int, chunk: np.ndarray) -> tuple[np.ndarray, int]:
    window = ring.shape[0]
    n = chunk.shape[0]
    if n >= window:
        ring[:] = chunk[-window:]
        return ring, 0
    end = pos + n
    if end <= window:
        ring[pos:end] = chunk
        return ring, end % window
    split = window - pos
    ring[pos:] = chunk[:split]
    ring[: n - split] = chunk[split:]
    return ring, n - split


def _ring_chronological(ring: np.ndarray, pos: int) -> np.ndarray:
    if pos == 0:
        return ring.copy()
    return np.concatenate([ring[pos:], ring[:pos]], axis=0)


def _rms(samples: np.ndarray) -> float:
    if samples.size == 0:
        return 0.0
    return float(np.sqrt(np.mean(samples.astype(np.float32) ** 2)))
