# Developer Guide — Melody Randomizer 1.0

## Table of Contents

1. [Architecture Overview](#architecture-overview)
2. [Core Classes](#core-classes)
3. [Audio System](#audio-system)
4. [Scale Generation](#scale-generation)
5. [Melody Generation Algorithm](#melody-generation-algorithm)
6. [Serialization & Persistence](#serialization--persistence)
7. [UI Framework](#ui-framework)
8. [Build System](#build-system)
9. [Extending the Application](#extending-the-application)
10. [Known Limitations](#known-limitations)

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                    MelodyRandomizerDesktop                   │
│  (JWindow - Splash screen / Entry point)                     │
└───────────────────────────┬─────────────────────────────────┘
                            │ creates
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                  MelodyRandomizerFrame                       │
│  (JFrame - Main application window)                          │
│  ┌─────────────────────────────────────────────────────┐    │
│  │            MelodyGeneratorPanel                      │    │
│  │  (JPanel - All UI components, event handling)       │    │
│  └─────────────────────────────────────────────────────┘    │
└───────────────────────────┬─────────────────────────────────┘
                            │ uses
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                      MelodyRandomizer                        │
│  (Core logic class - CLI version / shared algorithms)        │
└─────────────────────────────────────────────────────────────┘
```

### Design Patterns

| Pattern | Usage |
|---------|-------|
| **Template Method** | `MelodyRandomizer` core logic reused by GUI |
| **Composite** | Swing component hierarchy |
| **Observer** | `ChangeListener` on sliders, `ActionListener` on buttons |
| **Serialization** | Java native serialization for session persistence |
| **Strategy** | Pluggable Look & Feel (Quaqua/Liquid/System) |

---

## Core Classes

### 1. `MelodyRandomizerDesktop.java` (Entry Point)

**Package**: `com.audiophilia.melodyrandomizer`  
**Extends**: `JWindow` implements `Serializable`  
**Role**: Splash screen → launches `MelodyRandomizerFrame`

**Key Methods**:
```java
public MelodyRandomizerDesktop()  // Constructor: shows splash, creates frame
public static void main(String[]) // Entry point: sets LAF, creates instance
```

**Look & Feel Selection** (lines 1619–1638):
```java
// Attempts in order:
// 1. Quaqua (macOS native)
// 2. Liquid (cross-platform)
// 3. System default
```

### 2. `MelodyRandomizerFrame.java` (Main Window)

**Package**: `com.audiophilia.melodyrandomizer`  
**Extends**: `JFrame` implements `ActionListener`  
**Role**: Main window, menu bar, delegates to `MelodyGeneratorPanel`

**Inner Classes**:
- `MelodyGeneratorPanel` — All UI controls and logic
- `displayHTML` — Help/FAQ viewer (JEditorPane)
- `MelodyFileFormats` — File filter for `.mel` / `.doc`

### 3. `MelodyGeneratorPanel.java` (UI & Logic)

**Extends**: `JPanel` implements `ActionListener`, `ItemListener`, `ChangeListener`  
**Role**: Complete UI panel with all controls

**Key Fields**:
```java
// Scale/Key
String[] chromaticMusicalNotes = {"A","A#","B","C","C#","D","D#","E","F","F#","G","G#"};
int[] A_major_scale_indexes = {0,2,4,5,7,9,11};

// Generated scales (12 keys)
String[] A_major_scale, Ax_major_scale, B_major_scale, ... Gx_major_scale;

// Parameters
int numberOfBars = 1;
int density = 50;
String selectedScaleNote = "E";
String selectedScaleType = "major";
int tonicOctaveValue = 4;
int octaveRangeValue = 3;
long selectedTempo = 250;
int gainValue = 0;
int humanizeValue = 1;

// UI Components
JSlider volumeSlider, tempoSlider, densitySlider, humanizeSlider;
JComboBox keyComboBox, barComboBox, tonicOctaveComboBox, octaveRangeComboBox;
JButton generateButton, previewButton, stopButton;
Vector sequencerVector;  // 16 JTextFields per bar
```

**Key Methods**:
```java
// Scale computation
void majorScalesCreator()          // Builds all 12 major scales
int[] indexes(int tonicNoteIndex)  // Transposes A-major pattern

// Melody generation
String melodiesGenerator()         // Core algorithm

// Audio preview
void previewMelody(String melody)  // Plays with sequencer highlighting
Clip loadAudioClips(String filename) // Loads WAV via Java Sound API
void tempo(long ms)                // Busy-wait delay

// Persistence
Vector saveMelodyLine()            // Serializes all state
void loadMelodyLine(Vector)        // Deserializes and restores UI
void serializer(Object, String)    // Java serialization write
Object deserializer(String)        // Java serialization read

// UI Helpers
void sequencerCreator()            // Builds 16-step grid
void octaveRangeChecker()          // Constrains octave range by tonic
void getSliderValues()             // Reads slider positions
```

### 4. `MelodyRandomizer.java` (Core Logic / CLI)

**Role**: Standalone core logic (can run without GUI)  
**Similar to** `MelodyGeneratorPanel` but without UI components  
**Entry point**: `main()` runs generator in loop (lines 88–98)

---

## Audio System

### Java Sound API Usage

```java
// Load clip
File soundFile = new File(filename);
AudioInputStream audioFileInputStream = AudioSystem.getAudioInputStream(soundFile);
AudioFormat audioFileFormat = audioFileInputStream.getFormat();
DataLine.Info info = new DataLine.Info(Clip.class, audioFileFormat);
Clip audioClip = (Clip) AudioSystem.getLine(info);
audioClip.open(audioFileInputStream);

// Gain control
FloatControl gainControl = (FloatControl) audioClip.getControl(FloatControl.Type.MASTER_GAIN);
gainControl.setValue(gainValue);  // dB

// Play
audioClip.start();

// Timing
Thread.sleep(selectedTempo);  // Or busy-wait in tempo()
```

### Audio File Convention

- **Location**: Working directory or `resources/audio/`
- **Naming**: `<note><octave>.wav` (e.g., `C4.wav`, `F#3.wav`)
- **Range**: C2 through G#8 (7 octaves × 12 semitones = 84 files)
- **Format**: PCM WAV, any sample rate (Java Sound handles conversion)

### Gain & Humanize

```java
// Base gain from volume slider
gainControl.setValue(gainValue);

// Humanize: random variation per note
int humanizeValue2 = randomHumaniser.nextInt() % humanizeValue;
int resultantGain = humanizeValue2 + gainValue;
gainControl.setValue(resultantGain);
```

---

## Scale Generation

### Algorithm

1. **Base Pattern** (A Major): `{0, 2, 4, 5, 7, 9, 11}` — semitone offsets from tonic
2. **Transposition**: For each of 12 tonics, add tonic index modulo 12
3. **Enharmonic Mapping**: Uses `chromaticMusicalNotes[]` array

### Code: `indexes(int tonicNoteIndex)`

```java
int[] indexes(int tonicNoteIndex) {
    int[] major_scale_indexes = new int[7];
    for (int i = 0; i < 7; i++) {
        int index = A_major_scale_indexes[i] + tonicNoteIndex;
        if (index > 11) {
            major_scale_indexes[i] = (index - 11) - 1;  // Wrap at octave
        } else {
            major_scale_indexes[i] = index;
        }
    }
    return major_scale_indexes;
}
```

### Scale Storage

12 separate arrays created in `majorScalesCreator()`:
```java
A_major_scale, Ax_major_scale (A#), B_major_scale, C_major_scale,
Cx_major_scale (C#), D_major_scale, Dx_major_scale (D#),
E_major_scale, F_major_scale, Fx_major_scale (F#),
G_major_scale, Gx_major_scale (G#)
```

---

## Melody Generation Algorithm

### `melodiesGenerator()` — Step by Step

```java
String melodiesGenerator() {
    // 1. Select scale array based on key + type
    if (selectedScaleType.equals("major")) {
        switch (selectedScaleNote) {
            case "A": selectedScaleNoteAndType = A_major_scale; break;
            case "A#": selectedScaleNoteAndType = Ax_major_scale; break;
            // ... all 12 keys
        }
    }

    // 2. Calculate rests from density
    numberOfRests = (100 - density) / 10;  // 0-10 rests

    // 3. Build note+rest pool
    String[] melodyNotesAndRests = new String[7 + numberOfRests];
    // Fill with 7 scale notes + '_' for rests

    // 4. Generate sequence (bars × 16 steps)
    for (int i = 0; i < numberOfBars * 16; i++) {
        // Random octave within range
        int octaveRand = Math.abs(rand2.nextInt() % octaveRangeValue);
        int noteOctave = octaveRand + tonicOctaveValue;

        // Random note/rest from pool
        int melody_note = Math.abs(rand.nextInt() % melodyNotesAndRests.length);

        // Update sequencer display
        if (melodyNotesAndRests[melody_note].equals("_")) {
            sequencerField.setText("_");
            barNotes += "_ ";
        } else {
            sequencerField.setText(note + noteOctave);
            barNotes += note + noteOctave + " ";
        }
    }

    return barNotes;  // e.g., "E4 F#4 _ G#4 A4 ..."
}
```

### Density Formula

```
rests = (100 - density) / 10

density=100 → 0 rests  → 7 notes only
density=50  → 5 rests  → 12 choices (7 notes + 5 rests)
density=0   → 10 rests → 17 choices (7 notes + 10 rests)
```

### Octave Randomization

```java
octaveRand = random(0, octaveRangeValue - 1);
noteOctave = tonicOctaveValue + octaveRand;
```

Constrained by `octaveRangeChecker()` to prevent exceeding MIDI range.

---

## Serialization & Persistence

### Session Vector Structure

`saveMelodyLine()` returns `Vector` with 14 elements:

| Index | Content | Type |
|-------|---------|------|
| 0 | `sequencerVector` (16 JTextFields) | `Vector<JTextField>` |
| 1 | `strMelody` (generated melody string) | `String` |
| 2 | `numberOfBars` | `String` |
| 3 | `numberOfRests` | `String` |
| 4 | `selectedScaleNote` | `String` |
| 5 | `selectedScaleType` | `String` |
| 6 | `tonicOctaveValue` | `String` |
| 7 | `octaveRangeValue` | `String` |
| 8 | `selectedInstrument` | `String` |
| 9 | `selectedMeter` | `String` |
| 10 | `gainValue` | `String` |
| 11 | `humanizeValue` | `String` |
| 12 | `density` | `String` |
| 13 | `selectedTempo` | `String` |

### Serialization Methods

```java
// Write
void serializer(Object objectToSerialize, String fileNameStr) {
    ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileNameStr));
    out.writeObject(objectToSerialize);
    out.close();
}

// Read
Object deserializer(String fileNameStr) {
    ObjectInputStream in = new ObjectInputStream(new FileInputStream(fileNameStr));
    return in.readObject();
}
```

### Default Session

- File: `default melody.mel` (in resources)
- Loaded automatically on startup (line 690 in `MelodyGeneratorPanel`)

---

## UI Framework

### Look & Feel Strategy

```java
// MelodyRandomizerDesktop.main()
try {
    // 1. Quaqua (macOS)
    // UIManager.setLookAndFeel(QuaquaManager.getLookAndFeelClassName());

    // 2. Liquid (Windows/Linux fallback)
    UIManager.setLookAndFeel("com.birosoft.liquid.LiquidLookAndFeel");
    LiquidLookAndFeel.setLiquidDecorations(true);
} catch (Exception e) {
    // 3. System default
}
```

### Dependencies (in `lib/`)

| JAR | Purpose | Platform |
|-----|---------|----------|
| `quaqua.jar` | macOS native LAF | macOS |
| `quaqua-filechooser.jar` | Native file dialogs | macOS |
| `libquaqua.jnilib` | Native code for Quaqua | macOS |
| `liquid.jar` (optional) | Cross-platform LAF | Win/Linux |

### Custom Components

- **Sequencer**: 16 `JTextField` per bar in `Box` layout
- **Sliders**: Custom labels on tempo (Fastest→Slowest)
- **Color Coding**: Alternating gray/white sequencer cells per beat

---

## Build System

### Maven Configuration

**File**: `pom.xml`

**Key Plugins**:
- `maven-compiler-plugin` — Java 8 target
- `maven-shade-plugin` — Executable uber-JAR
- `maven-jar-plugin` — Standard JAR with Class-Path manifest
- `maven-dependency-plugin` — Copies runtime deps to `target/lib/`
- `maven-assembly-plugin` — Distribution ZIP
- `maven-javadoc-plugin` — API documentation

### Build Commands

```bash
# Compile
mvn compile

# Run tests
mvn test

# Package (JAR + shaded JAR)
mvn package

# Install to local repo
mvn install

# Generate distribution ZIP
mvn assembly:single

# Generate Javadoc
mvn javadoc:javadoc
```

### Output Artifacts

```
target/
├── melody-randomizer-1.0.jar           # Standard JAR
├── melody-randomizer-1.0-shaded.jar    # Executable uber-JAR
├── lib/                                # Copied dependencies
└── melody-randomizer-1.0-dist.zip      # Full distribution
```

---

## Extending the Application

### Adding New Scale Types

1. **Define intervals** in `A_major_scale_indexes` style
2. **Add scale arrays** (12 keys each)
3. **Update `majorScalesCreator()`** to compute new scales
4. **Extend `melodiesGenerator()`** switch statement
5. **Enable radio buttons** in UI (`minorScale`, `seventhMajorScale`, etc.)

### Adding MIDI Export

```java
// New method in MelodyGeneratorPanel
void exportMidi(String filename) {
    Sequence sequence = new Sequence(Sequence.PPQ, 480);
    Track track = sequence.createTrack();
    // Convert strMelody to MIDI events
    MidiSystem.write(sequence, 1, new File(filename));
}
```

### Adding Audio Formats

- Current: WAV only (via `AudioSystem`)
- Extend `loadAudioClips()` to support MP3, OGG via external libraries (JLayer, VorbisSPI)

### Modernizing UI

- Migrate to JavaFX or Swing with modern LAF (FlatLaf)
- Replace `Vector` with `ArrayList` (non-synchronized)
- Add proper thread handling (SwingWorker for audio preview)

---

## Known Limitations

| Limitation | Impact | Workaround |
|------------|--------|------------|
| **Busy-wait timing** (`tempo()`) | Blocks EDT, UI freezes during playback | Use `SwingWorker` or `Thread.sleep()` |
| **No MIDI support** | Can't drive external synths | Text export for manual entry |
| **Major scale only** | Limited harmonic palette | Extend scale generation (see above) |
| **Fixed 4/4 meter** | No odd meters | UI placeholder exists |
| **Java Serialization** | Fragile, not version-tolerant | Migrate to JSON/ProtoBuf |
| **No unit tests** | Regression risk | Add JUnit tests |
| **Hardcoded file paths** | WAVs must be in CWD | Use classpath resources |
| **Single-threaded audio** | No polyphony | Use `Clip` pool or `SourceDataLine` |

---

## Debugging Tips

### Enable Debug Output

Uncomment `System.out.println()` statements in:
- `majorScalesCreator()` — scale verification
- `melodiesGenerator()` — note/rest pool, generated sequence
- `previewMelody()` — filename, gain, humanize values

### Common Issues

| Symptom | Check |
|---------|-------|
| `NullPointerException` in `loadAudioClips` | WAV file missing or corrupt |
| `ClassCastException` on deserialize | `.mel` version mismatch |
| UI freeze during preview | Busy-wait in `tempo()` blocking EDT |
| Wrong notes playing | WAV naming mismatch |

---

## File Reference

| File | Lines | Purpose |
|------|-------|---------|
| `MelodyRandomizer.java` | 461 | Core logic (CLI) |
| `MelodyRandomizerFrame.java` | 1,531 | GUI frame + panel |
| `MelodyRandomizerDesktop.java` | 1,646 | Entry point + splash |
| `WalkingBibleDesktop.java` | ~? | Legacy entry |
| `default melody.mel` | — | Default session |
| `contents.htm` / `faqs.htm` | — | Help system |

---

## Version History

| Version | Date | Changes |
|---------|------|---------|
| 1.0 | 2005–2007 | Initial development |
| 1.0 | 2019 | Archived to current location |
| 1.0 | 2025 | Maven build, documentation, GitHub prep |

---

*Developer Guide — Melody Randomizer 1.0*  
*For authorized developers only — Copyright © 2005–2007 Etemi Joshua Garba*