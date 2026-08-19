# User Guide — Melody Randomizer 1.0

## Table of Contents

1. [Getting Started](#getting-started)
2. [Interface Overview](#interface-overview)
3. [Generating Melodies](#generating-melodies)
4. [Playback Controls](#playback-controls)
5. [Saving & Loading](#saving--loading)
6. [Export & Print](#export--print)
7. [Settings & Preferences](#settings--preferences)
8. [Troubleshooting](#troubleshooting)
9. [Keyboard Shortcuts](#keyboard-shortcuts)

---

## Getting Started

### System Requirements

- **Operating System**: Windows, macOS, or Linux
- **Java Runtime**: Java 8 or higher (JRE or JDK)
- **Audio**: Working sound card with speakers or headphones
- **Disk Space**: ~50 MB for application + audio samples

### Installation

1. **Download** the latest release JAR from GitHub Releases
2. **Place** the JAR in a folder of your choice
3. **Prepare Audio Samples** (see [Audio Samples](#audio-samples) below)
4. **Run**: Double-click the JAR or use command line:
   ```bash
   java -jar melody-randomizer-1.0.jar
   ```

### Audio Samples

**Critical**: The application requires WAV files for each chromatic note to produce sound.

#### Quick Setup (Testing)

Run the provided script to generate sine-wave test samples:

```bash
# Windows
scripts\generate-assets.bat

# macOS/Linux
chmod +x scripts/generate-assets.sh
./scripts/generate-assets.sh
```

This creates 84 WAV files (C2–G#8) in `resources/audio/`.

#### Production Samples

For musical use, replace generated samples with quality instrument recordings:
- Piano, synth, or any chromatic instrument
- Consistent volume and timbre across all notes
- 44.1 kHz / 16-bit WAV format recommended
- Naming: `C4.wav`, `F#3.wav`, `A#5.wav`, etc.

---

## Interface Overview

```
┌─────────────────────────────────────────────────────────────┐
│ Melody Randomizer 1.0                          [−] [□] [×] │
├─────────────────────────────────────────────────────────────┤
│ File  Options  Help                                         │
├─────────────────────────────────────────────────────────────┤
│ Sequencer: [ ][ ][ ][ ][ ][ ][ ][ ][ ][ ][ ][ ][ ][ ][ ][ ] │
│                                                             │
│ ┌─────────────┐ ┌─────────────────────────────────────────┐ │
│ │ Scale:      │ │ Volume:    [=====|=====]  0 dB          │ │
│ │ (●) Major   │ │ Tempo:     [=====|=====]  250 ms        │ │
│ │ ( ) Minor   │ │ Density:   [=====|=====]  50%           │ │
│ │ ( ) Maj 7th │ │ Humanize:  [===|===]    1 dB           │ │
│ │ ( ) Min 7th │ │                                       │ │
│ ├─────────────┤ │ [Generate]  [Preview]  [Stop]           │ │
│ │ Key: [E ▼]  │ └─────────────────────────────────────────┘ │
│ │ Bars: [1 ▼] │                                             │
│ ├─────────────┤                                             │
│ │ Tonic Oct: [4] Oct Range: [3]                            │ │
│ │ Instrument: [Keyboard] Meter: [4/4]                       │ │
│ └─────────────┘                                             │
└─────────────────────────────────────────────────────────────┘
```

### Main Areas

| Area | Purpose |
|------|---------|
| **Menu Bar** | File operations, options, help |
| **Sequencer** | 16-step visual grid showing generated notes |
| **Scale/Key** | Select tonality (Major only in v1.0) |
| **Bars** | Number of 4/4 measures to generate |
| **Octave Controls** | Base octave and random range |
| **Sliders** | Real-time parameter adjustment |
| **Buttons** | Generate, Preview, Stop |

---

## Generating Melodies

### Step-by-Step

1. **Select Scale** — Currently only **Major** is functional
2. **Choose Key** — Pick tonic from 12 chromatic keys (A–G#)
3. **Set Bars** — Number of measures (each bar = 16 steps)
4. **Configure Octaves**:
   - **Tonic Octave**: Base octave (2–8)
   - **Octave Range**: Random deviation ±N octaves (1–3)
5. **Adjust Sliders** (optional):
   - **Density**: 0% = all rests, 100% = all notes
   - **Tempo**: Speed of playback (lower = faster)
   - **Volume**: Master output level
   - **Humanize**: Random velocity variation per note
6. **Click [Generate]** — Creates new random melody
7. **Sequencer updates** — Green = active step during playback

### Scale Theory

The application generates **major scales** using the interval pattern:
```
Tone – Tone – Semitone – Tone – Tone – Tone – Semitone
(W  –  W  –  H  –  W  –  W  –  W  –  H)
```

Example — **C Major**: C, D, E, F, G, A, B  
Example — **E Major**: E, F#, G#, A, B, C#, D#

All 12 keys are precomputed at startup.

---

## Playback Controls

| Button | Function | State |
|--------|----------|-------|
| **Generate** | Creates new melody with current settings | Always enabled |
| **Preview** | Plays melody; highlights sequencer steps | Enabled after Generate |
| **Stop** | Immediately halts playback | Enabled during Preview |

### During Playback

- Sequencer cells light **green** as each note plays
- Sliders can be adjusted in real-time (affects subsequent notes)
- **Stop** button terminates playback cleanly

---

## Saving & Loading

### Save Melody (`.mel`)

- **Menu**: File → Save Melody (Ctrl+S)
- **Format**: Java Serialization (binary)
- **Contains**: Complete session state (melody, settings, sequencer)
- **Use Case**: Resume work later with exact same parameters

### Load Melody (`.mel`)

- **Menu**: File → Load Melody (Ctrl+L)
- **Restores**: All settings, melody, sequencer display
- **Enables**: Preview button automatically

---

## Export & Print

### Save As Text (`.doc`)

- **Menu**: File → Save As Text (Ctrl+T)
- **Format**: Human-readable text file
- **Contents**:
  ```
  Melody Line: E4 F#4 G#4 A4 B4 C#5 D#5 E5 ...
  Number Of Bars: 2
  Scale Note: E
  Scale Type: major
  Tonic Octave Value: 4
  Octave Range Value: 2
  Instrument: Keyboard
  Meter: 4/4
  Volume: 0
  Humanize Value: 1
  Density: 50
  Tempo: 250
  ```

### Print

- **Menu**: File → Print (Ctrl+P) — enabled after Generate
- **Output**: Formatted page with all parameters
- **Dialog**: Standard system print dialog

---

## Settings & Preferences

### Reset Options (Options Menu)

| Command | Shortcut | Resets To |
|---------|----------|-----------|
| Reset Volume | Alt+V | 0 dB |
| Reset Tempo | Alt+T | 250 ms |
| Reset Density | Alt+D | 50% |
| Reset Humanize | Alt+H | 1 dB |

### Persistence

- Settings **not** auto-saved on exit
- Use **Save Melody** to preserve session
- Default melody (`default melody.mel`) loads on startup

---

## Troubleshooting

### No Sound

| Cause | Solution |
|-------|----------|
| Missing WAV files | Run `generate-assets.bat/sh` or provide samples |
| Wrong sample rate | Use 44.1 kHz, 16-bit WAV |
| Muted/low volume | Check Volume slider, system mixer |
| Wrong file naming | Must match `<note><octave>.wav` (e.g., `C4.wav`) |

### Application Won't Start

| Cause | Solution |
|-------|----------|
| Java not installed | Install Java 8+ |
| Wrong Java version | Use `java -version` to verify |
| Missing lib/ JARs | Ensure `lib/quaqua.jar` etc. present |

### Look & Feel Issues

| Platform | Expected LAF |
|----------|--------------|
| macOS | Quaqua (native) |
| Windows | Liquid |
| Linux | Liquid / System |

The app attempts Quaqua first, falls back to Liquid, then system default.

---

## Keyboard Shortcuts

| Shortcut | Action |
|----------|--------|
| **Ctrl+S** | Save Melody |
| **Ctrl+T** | Save As Text |
| **Ctrl+L** | Load Melody |
| **Ctrl+P** | Print |
| **Alt+F4** | Exit |
| **Alt+V** | Reset Volume |
| **Alt+T** | Reset Tempo |
| **Alt+D** | Reset Density |
| **Alt+H** | Reset Humanize |
| **F1** | Help Contents |
| **F2** | FAQs |

---

## FAQs (Summary)

**Q: Why only Major scales?**  
A: Minor and 7th scales are UI placeholders for future versions.

**Q: Can I change time signature?**  
A: Meter selector exists but only 4/4 is implemented.

**Q: How does Density work?**  
A: `rests = (100 - density) / 10`. At 50% density → 5 rests added to 7 scale notes = 12 choices.

**Q: What is Humanize?**  
A: Random ±N dB variation per note for natural feel.

**Q: Can I export MIDI?**  
A: Not in v1.0. Text export is available for manual transcription.

---

## Support

- **Website**: www.audiophilia.net
- **Author**: E. J. Garba
- **Version**: 1.0 (2005–2007)

---

*Melody Randomizer — Algorithmic Melody Generation for Creative Exploration*