"""Shazam-based track recognition from a PCM audio buffer."""

from __future__ import annotations

import io
from dataclasses import dataclass

import numpy as np
import soundfile as sf
from shazamio import Shazam


@dataclass
class TrackInfo:
    title: str
    artist: str
    album: str | None = None
    date: str | None = None
    genre: str | None = None
    isrc: str | None = None
    shazam_id: str | None = None
    coverart_url: str | None = None
    spotify_url: str | None = None

    @property
    def key(self) -> str:
        """Stable identifier used to detect when the track changes."""
        return self.shazam_id or self.isrc or f"{self.artist} - {self.title}"


class Identifier:
    def __init__(self) -> None:
        self._shazam = Shazam()

    async def identify(self, samples: np.ndarray, samplerate: int) -> TrackInfo | None:
        """Encode the buffer to OGG and send it to the Shazam recognition API."""
        mono = samples.mean(axis=1) if samples.ndim == 2 else samples
        if mono.size == 0:
            return None

        buf = io.BytesIO()
        sf.write(buf, mono, samplerate, format="OGG", subtype="VORBIS")
        buf.seek(0)

        response = await self._shazam.recognize(buf.read())
        track = response.get("track") if response else None
        if not track:
            return None

        metadata = _extract_metadata(track)
        return TrackInfo(
            title=track.get("title") or "Unknown",
            artist=track.get("subtitle") or "Unknown",
            album=metadata.get("Album"),
            date=metadata.get("Released"),
            genre=(track.get("genres") or {}).get("primary"),
            isrc=track.get("isrc"),
            shazam_id=str(track.get("key")) if track.get("key") else None,
            coverart_url=_extract_coverart(track),
            spotify_url=_extract_spotify_url(track),
        )


def _extract_metadata(track: dict) -> dict:
    sections = track.get("sections") or []
    for section in sections:
        if section.get("type") == "SONG":
            return {item.get("title"): item.get("text") for item in section.get("metadata") or []}
    return {}


def _extract_coverart(track: dict) -> str | None:
    images = track.get("images") or {}
    return images.get("coverarthq") or images.get("coverart")


def _extract_spotify_url(track: dict) -> str | None:
    hub = track.get("hub") or {}
    for provider in hub.get("providers") or []:
        if provider.get("type") == "SPOTIFY":
            for action in provider.get("actions") or []:
                if action.get("uri", "").startswith("spotify:"):
                    return action["uri"]
    return None
