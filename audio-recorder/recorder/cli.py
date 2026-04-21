"""Command-line entrypoint."""

from __future__ import annotations

import argparse
import asyncio
import sys
from pathlib import Path

from .session import RecordingSession, SessionConfig


def _build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        prog="audio-recorder",
        description=(
            "Capture la sortie audio de ton PC (loopback), identifie les morceaux "
            "via Shazam et sauvegarde chaque piste en FLAC taggé."
        ),
    )
    parser.add_argument(
        "-o",
        "--output",
        type=Path,
        default=Path("./recordings"),
        help="Dossier de sortie des fichiers FLAC (défaut : ./recordings).",
    )
    parser.add_argument(
        "--samplerate",
        type=int,
        default=44100,
        help="Fréquence d'échantillonnage en Hz (défaut : 44100).",
    )
    parser.add_argument(
        "--channels",
        type=int,
        default=2,
        choices=(1, 2),
        help="Nombre de canaux (1=mono, 2=stéréo, défaut : 2).",
    )
    parser.add_argument(
        "--identify-interval",
        type=float,
        default=15.0,
        help="Intervalle entre deux requêtes Shazam, en secondes (défaut : 15).",
    )
    parser.add_argument(
        "--identify-window",
        type=float,
        default=10.0,
        help="Durée de l'échantillon envoyé à Shazam, en secondes (défaut : 10).",
    )
    parser.add_argument(
        "--min-track-seconds",
        type=float,
        default=20.0,
        help="Durée minimale pour sauvegarder un segment non identifié (défaut : 20).",
    )
    return parser


def main(argv: list[str] | None = None) -> int:
    args = _build_parser().parse_args(argv)

    config = SessionConfig(
        output_dir=args.output,
        samplerate=args.samplerate,
        channels=args.channels,
        identify_interval=args.identify_interval,
        identify_window=args.identify_window,
        min_track_seconds=args.min_track_seconds,
    )

    session = RecordingSession(config)
    try:
        asyncio.run(session.run())
    except KeyboardInterrupt:
        pass
    except RuntimeError as err:
        print(f"❌ {err}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
