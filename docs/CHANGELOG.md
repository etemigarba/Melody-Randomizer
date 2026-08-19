# Changelog — Melody Randomizer

All notable changes to this project are documented here.

**Format**: Based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/)  
**Versioning**: [Semantic Versioning](https://semver.org/) (retroactively applied)

---

## [1.0.0] — 2007-06-28

### Added
- Initial release of Melody Randomizer desktop application
- Core melody generation engine (`MelodyRandomizer.java`)
- Swing GUI with 16-step sequencer (`MelodyRandomizerFrame.java`, `MelodyGeneratorPanel`)
- Splash screen entry point (`MelodyRandomizerDesktop.java`)
- 12-key major scale generation (A through G#)
- Configurable parameters:
  - Key selection (12 chromatic tonics)
  - Number of bars (1+)
  - Tonic octave (2–8) with dynamic range (1–3)
  - Density control (0–100%)
  - Tempo control (10–1000 ms/step) with labeled presets
  - Volume (−10 to +10 dB)
  - Humanize (1–5 dB random variation)
- Audio playback via Java Sound API (`javax.sound.sampled`)
- WAV sample loading by filename convention (`<note><octave>.wav`)
- Session persistence via Java Serialization (`.mel` files)
- Text export (`.doc` files) with full parameter listing
- Print support via `java.awt.print`
- Help system: Contents and FAQs (HTML in `JEditorPane`)
- Menu bar with keyboard accelerators
- Quaqua Look & Feel (macOS) with Liquid fallback (Win/Linux)
- Default session (`default melody.mel`) auto-loaded on startup

### Technical Details
- **Language**: Java 1.3–1.5 compatible
- **Build**: Manual `javac` + batch files (`.bat`)
- **Dependencies**: `quaqua.jar`, `quaqua-filechooser.jar`, `libquaqua.jnilib`
- **Platform**: Windows XP, macOS (tested), Linux (via Liquid LAF)

---

## [1.0.1] — 2019-07-08

### Changed
- Archived project files to `E:\Ethereal Multimedia Technology\06. R&D\Software Development\MelodyRandomizer`
- Backup copies of iterative versions preserved in `Backup/`

---

## [1.0.2] — 2025-01-15

### Added
- **Maven build system** (`pom.xml`) with:
  - Java 8 target compatibility
  - Shade plugin for executable uber-JAR
  - Dependency management for Quaqua/Liquid LAFs
  - Assembly plugin for distribution ZIP
  - Javadoc generation
- **Standard project structure**:
  - `src/main/java/com/audiophilia/melodyrandomizer/`
  - `src/main/resources/` (audio, help, default session)
  - `lib/` (third-party JARs)
  - `docs/` (User Guide, Developer Guide, API Reference, Changelog)
  - `wiki/` (GitHub Wiki content)
  - `scripts/` (audio asset generation)
- **Documentation**:
  - `README.md` — Project overview, quick start, controls reference
  - `LICENSE` — Proprietary license with explicit permission requirement
  - `CONTRIBUTING.md` — Permission-gated contribution policy
  - `USER_GUIDE.md` — Complete user documentation
  - `DEVELOPER_GUIDE.md` — Architecture, algorithms, extension points
  - `API_REFERENCE.md` — Full class/method/field documentation
  - `CHANGELOG.md` — This file
- **GitHub Wiki content**:
  - `Home.md`, `Installation.md`, `Controls.md`, `Scale-Theory.md`, `Contributing.md`
- **Build scripts**:
  - `scripts/generate-assets.sh` — Bash script for sine-wave test samples
  - `scripts/generate-assets.bat` — Windows batch equivalent
- **`.gitignore`** — Excludes compiled classes, IDE files, audio assets, OS artifacts

### Changed
- Source files copied to Maven standard layout
- Library JARs moved to `lib/`
- Resources moved to `src/main/resources/`

### Fixed
- N/A (archival release)

### Known Issues (Unchanged from 1.0.0)
- Busy-wait timing blocks EDT during playback
- Java Serialization fragile for long-term storage
- Major scale only (Minor/7th scales disabled in UI)
- Fixed 4/4 meter
- No unit tests
- WAV files not bundled (user must provide/generate)

---

## Version History Summary

| Version | Date | Type | Notes |
|---------|------|------|-------|
| 1.0.0 | 2007-06-28 | Major | Initial development complete |
| 1.0.1 | 2019-07-08 | Patch | Archival relocation |
| 1.0.2 | 2025-01-15 | Patch | Build system, documentation, GitHub prep |

---

## Development Timeline (Historical)

| Period | Activity |
|--------|----------|
| Dec 2004 | `WalkingBibleDesktop.java` created (earliest file) |
| Apr 2005 | `MelodyRandomizer.java` core logic |
| Apr–May 2005 | `MelodyRandomizerFrame.java` GUI |
| Jun 2007 | `MelodyRandomizerDesktop.java` enhanced entry |
| Jul 2019 | Files archived to current directory |
| Jan 2025 | Repository preparation for GitHub |

---

## Unreleased / Future Considerations

### Potential v1.1.0
- [ ] Replace busy-wait with `SwingWorker`/`Timer`
- [ ] Add Minor, Major 7th, Minor 7th scale implementations
- [ ] MIDI export (Standard MIDI File)
- [ ] JSON-based session format (replace serialization)
- [ ] Unit tests (JUnit 5)
- [ ] Bundle test audio samples
- [ ] FlatLaf modern Look & Feel
- [ ] Polyphonic playback (chords)

### Potential v2.0.0
- [ ] JavaFX or Web (TeaVM/GWT) port
- [ ] Real-time parameter automation
- [ ] Preset/bank management
- [ ] VST/AU plugin wrapper
- [ ] Cloud sync for sessions

---

*Changelog — Melody Randomizer*  
*Copyright © 2005–2007 Etemi Joshua Garba*