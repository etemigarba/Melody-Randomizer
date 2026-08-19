# API Reference — Melody Randomizer 1.0

## Package: `com.audiophilia.melodyrandomizer`

---

## Class: `MelodyRandomizer`

**Core logic class** — algorithmic melody generation without UI dependencies.

### Fields

| Modifier | Type | Name | Description |
|----------|------|------|-------------|
| `public` | `String[]` | `chromaticMusicalNotes` | 12 chromatic note names: `{"A","A#","B","C","C#","D","D#","E","F","F#","G","G#"}` |
| `public` | `int[]` | `A_major_scale_indexes` | Major scale intervals from tonic: `{0,2,4,5,7,9,11}` |
| `public` | `String[]` | `A_major_scale` through `Gx_major_scale` | 12 precomputed major scales |
| `public` | `String[]` | `selectedScaleNoteAndType` | Active scale for generation |
| `public` | `String` | `melodies` | Last generated melody string |
| `public` | `int` | `numberOfBars` | Bars to generate (default: 1) |
| `public` | `int` | `density` | Note density 0–100% (default: 50) |
| `public` | `int` | `numberOfRests` | Calculated rests from density |
| `public` | `String` | `selectedScaleNote` | Tonic note (default: "E") |
| `public` | `String` | `selectedScaleType` | Scale type (default: "major") |
| `public` | `long` | `selectedTempo` | Ms per step (default: 250) |
| `public` | `boolean` | `loopContinuously` | Loop playback (default: false) |
| `public` | `boolean` | `stopPreview` | Stop flag (default: false) |
| `public` | `FloatControl` | `gainControl` | Audio gain control |
| `public` | `int` | `gainValue` | Master gain dB (default: 10) |
| `public` | `int` | `humanizeValue` | Randomization range dB (default: 5) |
| `public` | `Random` | `randomHumaniser` | RNG for humanize |

### Constructors

#### `MelodyRandomizer()`
Initializes scales, generates one melody, enters preview loop if `loopContinuously=true`.

```java
public MelodyRandomizer() {
    majorScalesCreator();
    String strMelody = melodiesGenerator();
    while (loopContinuously || !stopPreview) {
        previewMelody(strMelody);
    }
}
```

### Methods

#### `void majorScalesCreator()`
Computes all 12 major scales by transposing A-major pattern.

```java
public void majorScalesCreator()
```
**Side effects**: Populates `A_major_scale` through `Gx_major_scale`.

---

#### `int[] indexes(int tonicNoteIndex)`
Transposes base major scale pattern to given tonic.

```java
public int[] indexes(int tonicNoteIndex)
```
**Parameters**: `tonicNoteIndex` — index in `chromaticMusicalNotes` (0=A, 1=A#, ... 11=G#)  
**Returns**: `int[7]` — scale degree indices (0–11)  
**Algorithm**: Adds offset, wraps at 12 (octave).

---

#### `String melodiesGenerator()`
Generates random melody string using current parameters.

```java
public String melodiesGenerator()
```
**Returns**: Space-separated note tokens (e.g., `"E4 F#4 _ G#4 A4 ..."`)  
**Uses**: `selectedScaleNote`, `selectedScaleType`, `numberOfBars`, `density`, `tonicOctaveValue`, `octaveRangeValue`  
**Side effects**: Prints debug output to stdout.

---

#### `void previewMelody(String melodyToPreview)`
Plays melody via Java Sound API.

```java
public void previewMelody(String melodyToPreview)
```
**Parameters**: `melodyToPreview` — space-separated note tokens  
**Behavior**: Tokenizes, loads each `<note>.wav`, applies gain+humanize, plays with `tempo()` delay.

---

#### `void tempo(long theTempo)`
Busy-wait delay for note timing.

```java
public void tempo(long theTempo)
```
**Parameters**: `theTempo` — milliseconds to wait  
**Note**: Blocks current thread; not suitable for EDT.

---

#### `Clip loadAudioClips(String filename)`
Loads WAV file as `Clip` for playback.

```java
public Clip loadAudioClips(String filename)
```
**Parameters**: `filename` — e.g., `"C4.wav"`  
**Returns**: Open `Clip` ready to start, or `null` on error  
**Exceptions**: Prints stack trace on `IOException`, `LineUnavailableException`, `UnsupportedAudioFileException`

---

#### `static void main(String[] args)`
CLI entry point — creates instance, reads stdin to keep alive.

```java
public static void main(String args[])
```

---

## Class: `MelodyRandomizerDesktop`

**Entry point** — splash screen (`JWindow`) launching main frame.

### Constructors

#### `MelodyRandomizerDesktop()`
Shows full-screen splash, creates `MelodyRandomizerFrame`.

```java
public MelodyRandomizerDesktop()
```

---

### Inner Class: `MelodyRandomizerFrame`

**Main application window** — extends `JFrame`, implements `ActionListener`, `Printable`.

#### Fields (Key)

| Modifier | Type | Name | Description |
|----------|------|------|-------------|
| `public` | `JSlider` | `volumeSlider` | −10 to +10 dB |
| `public` | `JSlider` | `tempoSlider` | 10–1000 ms |
| `public` | `JSlider` | `densitySlider` | 0–100% |
| `public` | `JSlider` | `humanizeSlider` | 1–5 dB |
| `public` | `JComboBox` | `keyComboBox` | 12 chromatic keys |
| `public` | `JComboBox` | `barComboBox` | 1–max bars |
| `public` | `JComboBox` | `tonicOctaveComboBox` | 2–8 |
| `public` | `JComboBox` | `octaveRangeComboBox` | 1–3 (dynamic) |
| `public` | `JButton` | `generateButton` | "Generate" |
| `public` | `JButton` | `previewButton` | "Preview" |
| `public` | `JButton` | `stopButton` | "Stop" |
| `public` | `Vector` | `sequencerVector` | 16× JTextFields |

#### Constructors

#### `MelodyRandomizerFrame(String applicationName)`
Builds complete UI: menu bar, sequencer, controls, loads default session.

```java
public MelodyRandomizerFrame(String applicationName)
```

---

#### Methods

#### `void actionPerformed(ActionEvent ae)`
Handles all menu and button actions.

```java
public void actionPerformed(ActionEvent ae)
```
**Commands**: `"generate"`, `"preview"`, `"stop"`, `"savemelody"`, `"saveastext"`, `"loadmelody"`, `"print"`, `"exit"`, `"resetvolume"`, `"resettempo"`, `"resetdensity"`, `"resethumanize"`, `"contents"`, `"faqs"`, `"about"`, `"major"`, `"tonicoctave"`, `"octaverange"`

---

#### `void stateChanged(ChangeEvent ce)`
Updates parameters from slider movements.

```java
public void stateChanged(ChangeEvent ce)
```
**Reads**: `volumeSlider`, `tempoSlider`, `densitySlider`, `humanizeSlider`

---

#### `void getSliderValues()`
Synchronizes field values with slider positions.

```java
public void getSliderValues()
```

---

#### `void sequencerCreator()`
Builds 16-step sequencer grid with alternating colors.

```java
public void sequencerCreator()
```

---

#### `void clearSequencer()`
Resets sequencer vector and display.

```java
public void clearSequencer()
```

---

#### `String melodiesGenerator()`
GUI version — includes octave randomization and sequencer update.

```java
public String melodiesGenerator()
```
**Differs from core**: Adds octave per note, updates `sequencerVector` JTextFields.

---

#### `void previewMelody(String melodyToPreview)`
GUI version — highlights sequencer cell during playback.

```java
public void previewMelody(String melodyToPreview)
```
**Threading**: Uses `NoteBeingPlayed` thread for cell highlighting.

---

#### `void tempo(long theTempo)`
Same as core version.

---

#### `Clip loadAudioClips(String filename)`
Same as core version.

---

#### `JTextArea saveMelodyAsText()`
Creates formatted text export.

```java
public JTextArea saveMelodyAsText()
```
**Returns**: `JTextArea` with all parameters labeled.

---

#### `int[] indexes(int tonicNoteIndex)`
Same as core version.

---

#### `void majorScalesCreator()`
Same as core version.

---

#### `void octaveRangeChecker()`
Constrains octave range combo by tonic octave.

```java
public void octaveRangeChecker()
```
**Logic**: 
- Tonic=7 → max range 2
- Tonic=8 → max range 1
- Tonic<7 → max range 3

---

#### `Vector saveMelodyLine()`
Serializes complete session to `Vector`.

```java
public Vector saveMelodyLine()
```
**Returns**: `Vector` with 14 elements (see Developer Guide).

---

#### `void loadMelodyLine(Vector melodyVector)`
Restores session from `Vector`.

```java
public void loadMelodyLine(Vector melodyVector)
```
**Updates**: All fields, UI controls, sequencer display.

---

#### `void serializer(Object objectToSerialize, String fileNameStr)`
Writes object to file via Java Serialization.

```java
public void serializer(Object objectToSerialize, String fileNameStr)
```

---

#### `Object deserializer(String fileNameStr)`
Reads object from file via Java Serialization.

```java
public Object deserializer(String fileNameStr)
```

---

#### `void saveSettingsOnExit()`
Confirmation dialog on window close.

```java
public void saveSettingsOnExit()
```

---

#### `void startPrinting()`
Initiates print job via `PrinterJob`.

```java
public void startPrinting()
```

---

#### `int print(Graphics g, PageFormat pf, int pageIndex)`
`Printable` implementation — draws melody data to page.

```java
public int print(Graphics g, PageFormat pageFormat, int pageIndex)
```

---

#### `static void main(String[] args)`
Alternative entry (Windows LAF).

```java
public static void main(String args[])
```

---

### Inner Class: `MelodyGeneratorPanel`

**Main UI panel** — all controls, implements `ActionListener`, `ItemListener`, `ChangeListener`.

**See**: `MelodyRandomizerFrame` methods above (duplicated in panel).

---

### Inner Class: `displayHTML`

**Help/FAQ viewer** — `JFrame` with `JEditorPane`.

```java
public displayHTML(String str)
```
**Parameter**: `str` — HTML filename (e.g., `"contents.htm"`, `"faqs.htm"`)

---

### Inner Class: `MelodyFileFormats`

**File filter** for `JFileChooser`.

```java
public class MelodyFileFormats extends javax.swing.filechooser.FileFilter
```

**Constructor**: `MelodyFileFormats(String fileFormat2)` — e.g., `".mel"`, `".doc"`

**Methods**:
- `boolean accept(File file)` — matches extension
- `String getDescription()` — returns `"*<ext>"`

---

### Inner Class: `NoteBeingPlayed`

**Thread** for sequencer cell highlighting.

```java
class NoteBeingPlayed extends Thread {
    public NoteBeingPlayed(int playingNoteIndex, boolean playingNoteColor)
    public void run()
}
```
**Parameters**: `playingNoteIndex` — sequencer cell index; `playingNoteColor` — true=green, false=default

---

### Inner Class: `StopPreview`

**Thread** for stopping playback (legacy).

```java
class StopPreview extends Thread {
    public void run()
}
```

---

## Class: `WalkingBibleDesktop`

**Legacy/alternative entry point** — similar to `MelodyRandomizerDesktop`.

---

## Serialization Format

### `.mel` File Structure

Java-serialized `Vector` (14 elements):

| Index | Type | Description |
|-------|------|-------------|
| 0 | `Vector<JTextField>` | Sequencer cell contents |
| 1 | `String` | Melody string |
| 2 | `String` | Number of bars |
| 3 | `String` | Number of rests |
| 4 | `String` | Scale note (tonic) |
| 5 | `String` | Scale type |
| 6 | `String` | Tonic octave |
| 7 | `String` | Octave range |
| 8 | `String` | Instrument |
| 9 | `String` | Meter |
| 10 | `String` | Gain (dB) |
| 11 | `String` | Humanize (dB) |
| 12 | `String` | Density (%) |
| 13 | `String` | Tempo (ms) |

---

## Audio File Specification

### Required Files

| Pattern | Count | Example |
|---------|-------|---------|
| `<note><octave>.wav` | 84 | `C4.wav`, `F#3.wav`, `A#5.wav` |

**Notes**: A, A#, B, C, C#, D, D#, E, F, F#, G, G#  
**Octaves**: 2, 3, 4, 5, 6, 7, 8  
**Total**: 12 × 7 = 84 files

### Format Requirements

- **Container**: WAV (RIFF)
- **Encoding**: PCM (uncompressed)
- **Sample Rate**: Any (Java Sound resamples)
- **Bit Depth**: 16-bit recommended
- **Channels**: Mono or stereo

---

## Configuration Constants

### MelodyRandomizer (Core)

```java
int numberOfBars = 1;
int density = 50;
String selectedScaleNote = "E";
String selectedScaleType = "major";
long selectedTempo = 250;
int gainValue = 10;
int humanizeValue = 5;
```

### MelodyGeneratorPanel (GUI)

```java
int minimumVolume = -10, maximumVolume = 10, initVolume = 0;
int minimumTempo = 10, maximumTempo = 1000, initTempo = 250;
int minimumDensity = 0, maximumDensity = 100, initDensity = 50;
int minimumHumanize = 1, maximumHumanize = 5, initHumanize = 1;
int maximumNumberOfBars = 1;
```

---

## Error Handling

| Method | Exception Handling |
|--------|-------------------|
| `loadAudioClips` | Catches `Exception`, prints stack trace, returns `null` |
| `serializer` | Catches `Exception`, shows `JOptionPane.ERROR_MESSAGE` |
| `deserializer` | Catches `Exception`, shows `JOptionPane.ERROR_MESSAGE` |
| `main` (Desktop) | Catches LAF exceptions, prints to stdout |

---

## Thread Safety

- **Not thread-safe**: Uses `Vector` (synchronized) but UI state mutated from EDT and audio thread
- **Audio playback**: Runs on EDT (blocks via `tempo()`)
- **Sequencer highlighting**: Uses separate `Thread` (`NoteBeingPlayed`)
- **Recommendation**: Refactor to `SwingWorker` for audio

---

*API Reference — Melody Randomizer 1.0*  
*Generated from source — Copyright © 2005–2007 Etemi Joshua Garba*