# Installation Guide

## System Requirements

| Requirement | Minimum | Recommended |
|-------------|---------|-------------|
| **OS** | Windows 7 / macOS 10.10 / Linux (glibc 2.17+) | Windows 10/11, macOS 12+, Ubuntu 20.04+ |
| **Java** | Java 8 (JRE or JDK) | Java 11 or 17 (LTS) |
| **RAM** | 256 MB | 512 MB+ |
| **Disk** | 50 MB (app) + 10 MB (audio samples) | 100 MB+ |
| **Audio** | Stereo output | ASIO/CoreAudio for low latency |

---

## Download Options

### Option 1: Pre-built Release (Recommended)

1. Go to [GitHub Releases](https://github.com/etemigarba/Melody-Randomizer/releases)
2. Download `melody-randomizer-1.0-dist.zip`
3. Extract to desired folder
4. Run `melody-randomizer-1.0.jar`

### Option 2: Build from Source

```bash
# Prerequisites: Git, Maven 3.6+, Java 8+
git clone https://github.com/etemigarba/Melody-Randomizer.git
cd Melody-Randomizer
mvn clean package
```

**Output**:
- `target/melody-randomizer-1.0.jar` — Standard JAR
- `target/melody-randomizer-1.0-shaded.jar` — Executable uber-JAR
- `target/melody-randomizer-1.0-dist.zip` — Full distribution

### Option 3: Run Directly (Maven)

```bash
mvn exec:java -Dexec.mainClass="com.audiophilia.melodyrandomizer.MelodyRandomizerDesktop"
```

---

## Audio Samples — **Required for Sound**

The application **will not produce sound** without WAV files.

### Quick Test Samples (Sine Waves)

Generate 84 test files (C2–G#8) instantly:

```bash
# Windows
scripts\generate-assets.bat

# macOS / Linux
chmod +x scripts/generate-assets.sh
./scripts/generate-assets.sh
```

**Creates**: `resources/audio/*.wav` (or working directory)

### Production Samples

For musical use, provide quality instrument samples:

| Specification | Detail |
|---------------|--------|
| **Format** | WAV (RIFF), PCM |
| **Sample Rate** | 44.1 kHz (recommended) |
| **Bit Depth** | 16-bit |
| **Channels** | Mono or Stereo |
| **Naming** | `<note><octave>.wav` — e.g., `C4.wav`, `F#3.wav`, `A#5.wav` |
| **Range** | C2 through G#8 (7 octaves × 12 semitones = 84 files) |
| **Placement** | `resources/audio/` or working directory |

#### Required File List

```
C2.wav  C#2.wav  D2.wav  D#2.wav  E2.wav  F2.wav  F#2.wav  G2.wav  G#2.wav  A2.wav  A#2.wav  B2.wav
C3.wav  C#3.wav  D3.wav  D#3.wav  E3.wav  F3.wav  F#3.wav  G3.wav  G#3.wav  A3.wav  A#3.wav  B3.wav
C4.wav  C#4.wav  D4.wav  D#4.wav  E4.wav  F4.wav  F#4.wav  G4.wav  G#4.wav  A4.wav  A#4.wav  B4.wav
C5.wav  C#5.wav  D5.wav  D#5.wav  E5.wav  F5.wav  F#5.wav  G5.wav  G#5.wav  A5.wav  A#5.wav  B5.wav
C6.wav  C#6.wav  D6.wav  D#6.wav  E6.wav  F6.wav  F#6.wav  G6.wav  G#6.wav  A6.wav  A#6.wav  B6.wav
C7.wav  C#7.wav  D7.wav  D#7.wav  E7.wav  F7.wav  F#7.wav  G7.wav  G#7.wav  A7.wav  A#7.wav  B7.wav
C8.wav  C#8.wav  D8.wav  D#8.wav  E8.wav  F8.wav  F#8.wav  G8.wav  G#8.wav
```

---

## Platform-Specific Notes

### Windows

- **Look & Feel**: Liquid LAF (included)
- **File Dialogs**: Standard Swing
- **Execution**: Double-click JAR or `java -jar`

### macOS

- **Look & Feel**: Quaqua (native, included via `quaqua.jar` + `libquaqua.jnilib`)
- **File Dialogs**: Native via `quaqua-filechooser.jar`
- **Execution**: `java -jar` or bundle with `appbundler`
- **Gatekeeper**: May need `xattr -d com.apple.quarantine` on downloaded JAR

### Linux

- **Look & Feel**: Liquid LAF (fallback) or System (GTK/Qt)
- **Audio**: PulseAudio / PipeWire / ALSA
- **Dependencies**: `libasound2` (ALSA) typically pre-installed

---

## Troubleshooting

### "No sound"

| Check | Action |
|-------|--------|
| WAV files exist | Run `generate-assets.sh/.bat` or verify `resources/audio/` |
| File naming | Must match exactly: `C4.wav`, `F#3.wav` (case-sensitive on Linux) |
| Volume slider | Set above −10 dB |
| System audio | Test with other apps |

### "UnsupportedClassVersionError"

| Cause | Fix |
|-------|-----|
| Java version too old | Install Java 8+ |
| JAR built for newer Java | Rebuild with `mvn clean package` |

### "Could not find or load main class"

| Cause | Fix |
|-------|-----|
| Wrong JAR | Use `-shaded.jar` or ensure `lib/` present |
| Classpath issue | Run from distribution ZIP root |

### UI looks wrong / crashes on macOS

| Cause | Fix |
|-------|-----|
| Quaqua native lib missing | Ensure `lib/libquaqua.jnilib` present |
| Java 9+ module issues | Add `--add-opens=java.desktop/com.sun.java.swing.plaf=ALL-UNNAMED` |

---

## Verification Checklist

After installation, verify:

- [ ] Application launches without errors
- [ ] Menu bar visible (File, Options, Help)
- [ ] Sequencer shows 16 empty cells
- [ ] Sliders respond (Volume, Tempo, Density, Humanize)
- [ ] Key combo shows 12 options (A–G#)
- [ ] **Generate** button creates melody in sequencer
- [ ] **Preview** plays sound (after generating assets)
- [ ] **Stop** halts playback
- [ ] **Save/Load** works (`.mel` files)
- [ ] **Help → Contents** opens HTML viewer
- [ ] **Help → About** shows author info

---

## Uninstallation

Simply delete the installation folder. No system registry entries or hidden files created.

---

*Installation Guide — Melody Randomizer 1.0*