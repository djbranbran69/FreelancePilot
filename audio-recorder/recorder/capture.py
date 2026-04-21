"""Cross-platform system-audio loopback capture.

On Windows this uses WASAPI loopback on the default render device.
On Linux this uses the PulseAudio monitor source of the default sink.
On macOS a virtual loopback device (BlackHole, Loopback.app) must be set
as the default output and selected here.
"""

from __future__ import annotations

import sys

import soundcard as sc


def get_loopback_microphone():
    """Return the loopback microphone that captures the default speaker output."""
    speaker = sc.default_speaker()
    if speaker is None:
        raise RuntimeError("Aucun haut-parleur par défaut détecté.")

    try:
        mic = sc.get_microphone(id=str(speaker.name), include_loopback=True)
    except (IndexError, RuntimeError) as err:
        if sys.platform == "darwin":
            raise RuntimeError(
                "macOS ne permet pas la capture loopback nativement. "
                "Installe BlackHole (https://existential.audio/blackhole/) "
                "ou Loopback.app, définis-le comme sortie par défaut, "
                "puis relance la commande."
            ) from err
        raise

    return mic, speaker
