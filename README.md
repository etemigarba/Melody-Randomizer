# Melody Randomizer 1.0

[![Java Version](https://img.shields.io/badge/Java-8%2B-orange.svg)](https://www.oracle.com/java/)
[![License](https://img.shields.io/badge/License-Proprietary-red.svg)](LICENSE)
[![Build](https://img.shields.io/badge/Build-Maven-blue.svg)](pom.xml)

> **Copyright Notice**: This software is the intellectual property of **Etemi Joshua Garba**.  
> Explicit written permission is required for any adoption, modification, distribution, or refactoring.

---

## Overview

**Melody Randomizer** is a Java Swing desktop application for algorithmic melody generation. It creates random melodic sequences within major scales across all 12 chromatic keys, providing an interactive 16-step sequencer interface with real-time audio playback.

Originally developed as part of the **Audiophilia Records** research & development initiative, this tool serves composers, producers, and music theorists exploring melodic possibilities through constrained randomization.

### Key Features

- **12-Key Major Scale Generation** — All major scales (A through G#) with proper enharmonic handling
- **16-Step Visual Sequencer** — Real-time note display with playback highlighting
- **Configurable Parameters**:
  - Key/Tonic selection (12 chromatic keys)
  - Number of bars (1+)
  - Tonic octave (2–8) with dynamic octave range (1–3)
  - Density control (0–100%) — determines note vs. rest ratio
  - Tempo control (10–1000ms per step) with labeled presets
  - Volume (−10 to +10 dB)
  - Humanize (1–5 dB) — adds subtle velocity variation
- **Audio Playback** — WAV sample-based synthesis via `javax.sound.sampled`
- **Persistence** — Save/load complete sessions as serialized `.mel` files
- **Export** — Save melody data as human-readable text (`.doc`)
- **Print Support** — Print melody parameters and sequence
- **Help System** — Built-in Contents and FAQs (HTML-based)
- **Cross-Platform LAF** — Quaqua (macOS) / Liquid (Windows/Linux) look-and-feel support

---

## Quick Start

### Prerequisites

- **Java 8 or higher** (tested on Java 8–17)
- **Maven 3.6+** (for building from source)
- Audio output device (speakers/headphones)

### Building from Source

```bash
# Clone the repository
git clone https://github.com/etemigarba/Melody-Randomizer.git
cd Melody-Randomizer

# Build executable JAR
mvn clean package

# Run the application
java -jar target/melody-randomizer-1.0.jar
```

### Running Pre-built JAR

```bash
java -jar melody-randomizer-1.0.jar
```

> **Note**: The application requires WAV audio files for each chromatic note (C2–G#8) placed in the working directory or `resources/audio/`. See [Audio Assets](#audio-assets) below.

---

## Audio Assets

The application loads note samples by filename convention: `<note><octave>.wav` (e.g., `C4.wav`, `F#3.wav`, `A#5.wav`).

**Required chromatic range**: C2 through G#8 (84 files total across 7 octaves)

Due to repository size constraints, WAV files are **not included** in this repository. You must provide your own chromatic instrument samples. A `generate-assets.sh` / `generate-assets.bat` script is provided in `scripts/` to create placeholder sine-wave samples for testing.

### Expected Audio Files

```
resources/audio/
├── C2.wav  C#2.wav  D2.wav  D#2.wav  E2.wav  F2.wav  F#2.wav  G2.wav  G#2.wav  A2.wav  A#2.wav  B2.wav
├── C3.wav  C#3.wav  D3.wav  D#3.wav  E3.wav  F3.wav  F#3.wav  G3.wav  G#3.wav  A3.wav  A#3.wav  B3.wav
├── C4.wav  C#4.wav  D4.wav  D#4.wav  E4.wav  F4.wav  F#4.wav  G4.wav  G#4.wav  A4.wav  A#4.wav  B4.wav
├── C5.wav  C#5.wav  D5.wav  D#5.wav  E5.wav  F5.wav  F#5.wav  G5.wav  G#5.wav  A5.wav  A#5.wav  B5.wav
├── C6.wav  C#6.wav  D6.wav  D#6.wav  E6.wav  F6.wav  F#6.wav  G6.wav  G#6.wav  A6.wav  A#6.wav  B6.wav
├── C7.wav  C#7.wav  D7.wav  D#7.wav  E7.wav  F7.wav  F#7.wav  G7.wav  G#7.wav  A7.wav  A#7.wav  B7.wav
└── C8.wav  C#8.wav  D8.wav  D#8.wav  E8.wav  F8.wav  F#8.wav  G8.wav  G#8.wav
```

---

## Controls Reference

| Control | Function | Range / Options |
|---------|----------|-----------------|
| **Scale** | Scale type (Major only in v1.0) | Major • Minor (disabled) • Major 7th (disabled) • Minor 7th (disabled) |
| **Key** | Tonic note for scale generation | A, A#, B, C, C#, D, D#, E, F, F#, G, G# |
| **Bars** | Number of 4/4 bars to generate | 1+ |
| **Tonic Octave** | Base octave for generated notes | 2–8 |
| **Octave Range** | Random octave deviation from tonic | 1–3 (constrained by tonic octave) |
| **Instrument** | Sound source (UI only in v1.0) | Keyboard |
| **Meter** | Time signature (UI only in v1.0) | 4/4 |
| **Volume** | Master gain in decibels | −10 to +10 dB |
| **Tempo** | Milliseconds per 16th-note step | 10 (fastest) – 1000 (slowest) |
| **Density** | Percentage of notes vs. rests | 0% (all rests) – 100% (all notes) |
| **Humanize** | Random gain variation per note | 1–5 dB |

### Toolbar Buttons

| Button | Action | Shortcut |
|--------|--------|----------|
| **Generate** | Create new random melody with current settings | — |
| **Preview** | Play generated melody with sequencer highlighting | — |
| **Stop** | Halt playback immediately | — |

### Menu Commands

| Menu | Command | Shortcut | Description |
|------|---------|----------|-------------|
| File | Save Melody | Ctrl+S | Serialize current session to `.mel` |
| File | Save As Text | Ctrl+T | Export melody data as text file |
| File | Load Melody | Ctrl+L | Deserialize `.mel` session |
| File | Print | Ctrl+P | Print melody parameters (enabled after Generate) |
| File | Exit | Alt+F4 | Quit with confirmation |
| Options | Reset Volume | Alt+V | Reset volume slider to 0 dB |
| Options | Reset Tempo | Alt+T | Reset tempo to 250ms |
| Options | Reset Density | Alt+D | Reset density to 50% |
| Options | Reset Humanize | Alt+H | Reset humanize to 1 dB |
| Help | Contents | F1 | Open help contents (HTML) |
| Help | FAQs | F2 | Open frequently asked questions |
| Help | About | — | Show author/website info |

---

## Project Structure

```
MelodyRandomizer/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/audiophilia/melodyrandomizer/
│   │   │       ├── MelodyRandomizer.java          # Core logic (CLI version)
│   │   │       ├── MelodyRandomizerFrame.java     # Swing GUI (JFrame)
│   │   │       ├── MelodyRandomizerDesktop.java   # Entry point + splash (JWindow)
│   │   │       └── WalkingBibleDesktop.java       # Legacy/alternative entry
│   │   └── resources/
│   │       ├── audio/                             # WAV samples (user-provided)
│   │       ├── default melody.mel                 # Default session
│   │       ├── contents.htm                       # Help contents
│   │       ├── faqs.htm                           # FAQs
│   │       └── scales_chords.bmp                  # Reference image
│   └── test/                                      # (Future: unit tests)
├── lib/                                           # Third-party JARs
│   ├── quaqua.jar
│   ├── quaqua-filechooser.jar
│   └── libquaqua.jnilib                          # macOS native lib
├── docs/
│   ├── USER_GUIDE.md
│   ├── DEVELOPER_GUIDE.md
│   ├── API_REFERENCE.md
│   └── CHANGELOG.md
├── wiki/
│   ├── Home.md
│   ├── Installation.md
│   ├── Controls.md
│   ├── Scale-Theory.md
│   └── Contributing.md
├── scripts/
│   ├── generate-assets.sh
│   └── generate-assets.bat
├── pom.xml
├── LICENSE
├── CONTRIBUTING.md
├── .gitignore
└── README.md
```

---

## Development History

| Year | Milestone |
|------|-----------|
| **2004** | Initial concept & `WalkingBibleDesktop.java` (Dec 2004) |
| **2005** | Core `MelodyRandomizer.java` (Apr 2005), `MelodyRandomizerFrame.java` (May 2005) |
| **2007** | `MelodyRandomizerDesktop.java` with enhanced GUI (Jun 2007) |
| **2019** | Files archived to current location (Jul 2019) |
| **2025** | Repository preparation & documentation (this release) |

**Primary Development Period**: **2004–2007**  
**Author**: Etemi Joshua Garba (E. J. Garba)  
**Website**: [www.audiophilia.net](http://www.audiophilia.net)

---

## License

See [LICENSE](LICENSE) for full terms.

```
Copyright (c) 2005–2007 Etemi Joshua Garba. All rights reserved.

This software is proprietary. Explicit written permission from the copyright
holder is required for adoption, modification, distribution, or refactoring.

Contact: www.audiophilia.net
```

---

## Contributing

This project is **not open for public contributions** without explicit permission from the copyright holder. See [CONTRIBUTING.md](CONTRIBUTING.md) for details.

---

## Acknowledgments

- **Quaqua Look & Feel** — by Randall Wood (macOS native Swing LAF)
- **Liquid Look & Feel** — by Birosoft (cross-platform Swing LAF)
- Java Sound API (`javax.sound.sampled`) for audio playback
- Original development environment: Windows XP / Java 1.3–1.5

---

**Made with ♪ by Etemi Joshua Garba**  
*Audiophilia Records — Software Development Division*