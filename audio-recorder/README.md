# Audio Recorder — capture loopback + reconnaissance Shazam

Petit outil Python qui enregistre **ce que joue ta carte son** (Spotify,
YouTube, n'importe quelle source), identifie chaque morceau via **Shazam**,
et exporte automatiquement chaque piste en **FLAC** avec toutes les
métadonnées (titre, artiste, album, année, genre, ISRC, pochette).

> ⚠️ Usage personnel uniquement (copie privée). Idéal pour alimenter ta
> bibliothèque DJ depuis ton PC. Ne redistribue pas les fichiers.

---

## Comment ça marche

1. L'outil ouvre un périphérique **loopback** de ta sortie par défaut
   (WASAPI sur Windows, monitor PulseAudio sur Linux, BlackHole sur macOS).
2. Toutes les 15 secondes, il envoie un échantillon de 10 s à Shazam.
3. Quand Shazam reconnaît une **nouvelle** piste, le buffer accumulé est
   écrit en FLAC, taggé, et un nouveau segment commence.
4. Quand tu fais `Ctrl+C`, la piste en cours est également exportée.

Pas de DRM cassé, pas d'API privée Spotify. On enregistre ce que tu
entends, exactement comme un dictaphone — mais en numérique, sans perte.

---

## Prérequis par OS

### Windows
Aucun setup requis : WASAPI loopback fonctionne de base.

### Linux
PulseAudio ou PipeWire doit tourner (c'est le cas sur Ubuntu, Fedora, etc.).
L'outil prend automatiquement le `monitor` du sink par défaut.

### macOS
Apple ne permet pas la capture loopback nativement. Installe une sortie
virtuelle :

- [BlackHole 2ch](https://existential.audio/blackhole/) (gratuit), ou
- [Loopback](https://rogueamoeba.com/loopback/) (payant).

Configure un **Multi-Output Device** (Audio MIDI Setup) qui envoie le son
à la fois vers tes enceintes ET vers BlackHole, puis définis-le comme
sortie par défaut.

---

## Installation

```bash
cd audio-recorder
python -m venv .venv
source .venv/bin/activate     # Windows : .venv\Scripts\activate
pip install -r requirements.txt
```

---

## Lancement

Une seule commande :

```bash
python -m recorder
```

Les FLAC se créent dans `./recordings/` au fil de l'écoute. Exemple :

```
recordings/
├── 2026-04-21_22-14-03 — Daft Punk - Around the World.flac
├── 2026-04-21_22-21-17 — Justice - Genesis.flac
└── 2026-04-21_22-25-44 — Aphex Twin - Windowlicker.flac
```

Chaque FLAC contient les tags Vorbis standards :

| Tag       | Exemple                               |
|-----------|---------------------------------------|
| TITLE     | Around the World                      |
| ARTIST    | Daft Punk                             |
| ALBUM     | Homework                              |
| DATE      | 1997                                  |
| GENRE     | Electronic                            |
| ISRC      | FRZ039600061                          |
| COMMENT   | spotify:track:1pKYYY0dkg23sQQXi0Q5zN  |
| (cover)   | pochette HD intégrée                  |

Rekordbox, Serato, Traktor, Engine DJ et VirtualDJ les lisent tels quels.

### Options utiles

```bash
python -m recorder --output ~/Music/dj-pool
python -m recorder --samplerate 48000 --channels 2
python -m recorder --identify-interval 10   # plus réactif, plus de requêtes
python -m recorder --identify-window 12     # échantillon plus long
```

`python -m recorder --help` liste tout.

---

## Arborescence

```
audio-recorder/
├── README.md
├── requirements.txt
└── recorder/
    ├── __init__.py
    ├── __main__.py      # python -m recorder
    ├── cli.py           # argparse + point d'entrée
    ├── capture.py       # loopback cross-OS via soundcard
    ├── identify.py      # Shazam via shazamio
    ├── tagger.py        # écriture FLAC + tags Vorbis + cover
    └── session.py       # boucle d'enregistrement et découpe des pistes
```

---

## Limites connues

- **Reconnaissance** : Shazam rate les morceaux très obscurs, les edits
  non publiés et les sets mixés. Dans ce cas le segment est sauvegardé
  en `YYYY-MM-DD_HH-MM-SS_unknown.flac` sans tags.
- **Coupure entre pistes** : la transition est détectée au prochain
  polling (≤ 15 s par défaut). Un petit bout du début de la piste
  suivante peut se retrouver à la fin de la précédente. Baisse
  `--identify-interval` pour réduire.
- **FLAC 16 bits** : on écrit en 16 bits par défaut (standard DJ).
  Modifier `tagger.py` (`subtype="PCM_24"`) si besoin.
