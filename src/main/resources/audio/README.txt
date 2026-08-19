# Audio Samples Directory

This directory should contain WAV files for each chromatic note (C2–G#8).

## Required Files (84 total)

```
C2.wav  C#2.wav  D2.wav  D#2.wav  E2.wav  F2.wav  F#2.wav  G2.wav  G#2.wav  A2.wav  A#2.wav  B2.wav
C3.wav  C#3.wav  D3.wav  D#3.wav  E3.wav  F3.wav  F#3.wav  G3.wav  G#3.wav  A3.wav  A#3.wav  B3.wav
C4.wav  C#4.wav  D4.wav  D#4.wav  E4.wav  F4.wav  F#4.wav  G4.wav  G#4.wav  A4.wav  A#4.wav  B4.wav
C5.wav  C#5.wav  D5.wav  D#5.wav  E5.wav  F5.wav  F#5.wav  G5.wav  G#5.wav  A5.wav  A#5.wav  B5.wav
C6.wav  C#6.wav  D6.wav  D#6.wav  E6.wav  F6.wav  F#6.wav  G6.wav  G#6.wav  A6.wav  A#6.wav  B6.wav
C7.wav  C#7.wav  D7.wav  D#7.wav  E7.wav  F7.wav  F#7.wav  G7.wav  G#7.wav  A7.wav  A#7.wav  B7.wav
C8.wav  C#8.wav  D8.wav  D#8.wav  E8.wav  F8.wav  F#8.wav  G8.wav  G#8.wav
```

## Quick Generation

Run the provided script to create sine-wave test samples:

**Windows:**
```cmd
scripts\generate-assets.bat
```

**macOS/Linux:**
```bash
chmod +x scripts/generate-assets.sh
./scripts/generate-assets.sh
```

**Requirements:** `sox` (Sound eXchange) installed
- Windows: `choco install sox` or download from sox.sourceforge.net
- macOS: `brew install sox`
- Linux: `sudo apt install sox` / `sudo dnf install sox`

## Production Samples

For musical use, replace with quality instrument recordings:

- **Format**: WAV (RIFF), PCM
- **Sample Rate**: 44.1 kHz recommended
- **Bit Depth**: 16-bit
- **Channels**: Mono or Stereo
- **Naming**: Exact match (e.g., `C4.wav`, `F#3.wav` — case-sensitive on Linux)
- **Placement**: This directory (`resources/audio/`) or application working directory

## Note

The application loads samples by filename at runtime. Missing files will cause silent notes (error printed to console).