"""FLAC writing and metadata tagging."""

from __future__ import annotations

import re
from pathlib import Path

import httpx
import numpy as np
import soundfile as sf
from mutagen.flac import FLAC, Picture

from .identify import TrackInfo


_SAFE_CHARS = re.compile(r"[^\w\-. ()\[\]&,']+", re.UNICODE)


def safe_filename(track: TrackInfo | None, fallback: str) -> str:
    if track is None:
        return fallback
    raw = f"{track.artist} - {track.title}"
    cleaned = _SAFE_CHARS.sub("_", raw).strip().strip(".")
    return cleaned[:180] or fallback


def write_flac(path: Path, samples: np.ndarray, samplerate: int) -> None:
    """Write a float32 numpy buffer (frames, channels) as 16-bit FLAC."""
    path.parent.mkdir(parents=True, exist_ok=True)
    sf.write(str(path), samples, samplerate, format="FLAC", subtype="PCM_16")


def tag_flac(path: Path, track: TrackInfo) -> None:
    audio = FLAC(str(path))
    audio.delete()

    audio["title"] = track.title
    audio["artist"] = track.artist
    if track.album:
        audio["album"] = track.album
    if track.date:
        audio["date"] = track.date
    if track.genre:
        audio["genre"] = track.genre
    if track.isrc:
        audio["isrc"] = track.isrc
    if track.spotify_url:
        audio["comment"] = track.spotify_url

    if track.coverart_url:
        try:
            response = httpx.get(track.coverart_url, timeout=10.0)
            response.raise_for_status()
            picture = Picture()
            picture.type = 3  # Cover (front)
            picture.mime = response.headers.get("content-type", "image/jpeg")
            picture.desc = "Cover"
            picture.data = response.content
            audio.clear_pictures()
            audio.add_picture(picture)
        except (httpx.HTTPError, OSError):
            pass

    audio.save()
