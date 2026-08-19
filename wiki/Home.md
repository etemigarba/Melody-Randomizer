# Melody Randomizer Wiki

Welcome to the **Melody Randomizer** wiki — your comprehensive resource for installation, usage, and understanding the algorithmic melody generation engine.

---

## Quick Links

| Topic | Description |
|-------|-------------|
| [Installation](Installation.md) | System requirements, download, setup, audio samples |
| [Controls Reference](Controls.md) | Complete UI control documentation |
| [Scale Theory](Scale-Theory.md) | Musical theory behind the generator |
| [Contributing](Contributing.md) | Permission-gated contribution policy |

---

## Project Overview

**Melody Randomizer** is a Java Swing desktop application for **algorithmic melody generation**. It creates random melodic sequences within major scales across all 12 chromatic keys, featuring an interactive 16-step sequencer with real-time audio playback.

### Key Capabilities

- **12-Key Major Scales** — A through G# with correct enharmonic spelling
- **16-Step Sequencer** — Visual grid with playback highlighting
- **Parameter Control** — Density, tempo, volume, humanize, octave range
- **Session Persistence** — Save/load complete state (`.mel` files)
- **Text Export** — Human-readable melody data (`.doc` files)
- **Cross-Platform** — Windows, macOS, Linux (Java 8+)

### Version

**Current**: 1.0 (2005–2007 development, 2025 repository preparation)  
**Author**: Etemi Joshua Garba  
**Website**: [www.audiophilia.net](http://www.audiophilia.net)  
**License**: Proprietary — [Explicit permission required](Contributing.md)

---

## Getting Started

```bash
# 1. Clone (with permission)
git clone https://github.com/etemigarba/Melody-Randomizer.git

# 2. Build
cd Melody-Randomizer
mvn clean package

# 3. Generate test audio assets
./scripts/generate-assets.sh  # or .bat on Windows

# 4. Run
java -jar target/melody-randomizer-1.0.jar
```

---

## Support

- **Issues**: GitHub Issues (bug reports, documentation)
- **Contact**: www.audiophilia.net
- **License**: See [LICENSE](../LICENSE)

---

*Melody Randomizer — Algorithmic Melody Generation for Creative Exploration*