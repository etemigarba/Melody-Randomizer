# Controls Reference

Complete documentation of every user interface control in Melody Randomizer 1.0.

---

## Menu Bar

### File Menu

| Command | Shortcut | Description | Enabled When |
|---------|----------|-------------|--------------|
| **Save Melody** | Ctrl+S | Serialize complete session to `.mel` file | Always |
| **Save As Text** | Ctrl+T | Export melody data as human-readable `.doc` | Always |
| **Load Melody** | Ctrl+L | Deserialize `.mel` session, restore UI | Always |
| **Print** | Ctrl+P | Print formatted melody parameters | After Generate |
| **Exit** | Alt+F4 | Quit with confirmation dialog | Always |

### Options Menu

| Command | Shortcut | Description | Resets To |
|---------|----------|-------------|-----------|
| **Reset Volume** | Alt+V | Reset volume slider | 0 dB |
| **Reset Tempo** | Alt+T | Reset tempo slider | 250 ms |
| **Reset Density** | Alt+D | Reset density slider | 50% |
| **Reset Humanize** | Alt+H | Reset humanize slider | 1 dB |

### Help Menu

| Command | Shortcut | Description |
|---------|----------|-------------|
| **Contents** | F1 | Open help contents (HTML viewer) |
| **FAQs** | F2 | Open frequently asked questions |
| **About** | — | Show author/website dialog |

---

## Main Panel Controls

### Scale Section

| Control | Type | Options | Default | Notes |
|---------|------|---------|---------|-------|
| **Scale** | Radio Group | Major • Minor • Major 7th • Minor 7th | Major | Only **Major** functional in v1.0; others disabled |

### Key & Bars Section

| Control | Type | Range/Options | Default | Notes |
|---------|------|---------------|---------|-------|
| **Key** | ComboBox | A, A#, B, C, C#, D, D#, E, F, F#, G, G# | E | Tonic note for scale generation |
| **Bars** | ComboBox | 1 to max (default 1) | 1 | Number of 4/4 measures; each bar = 16 steps |

### Octave Section

| Control | Type | Range | Default | Constraints |
|---------|------|-------|---------|-------------|
| **Tonic Octave** | ComboBox | 2–8 | 4 | Base octave for generated notes |
| **Octave Range** | ComboBox | 1–3 | 3 | Random deviation ±N octaves; max constrained by tonic octave |

**Octave Range Constraints** (enforced by `octaveRangeChecker()`):
- Tonic Octave 7 → Max Range 2
- Tonic Octave 8 → Max Range 1
- Tonic Octave ≤6 → Max Range 3

### Instrument & Meter Section

| Control | Type | Options | Default | Notes |
|---------|------|---------|---------|-------|
| **Instrument** | ComboBox | Keyboard | Keyboard | Placeholder for future expansion |
| **Meter** | ComboBox | 4/4 | 4/4 | Placeholder; only 4/4 implemented |

---

## Parameter Sliders

All sliders update in real-time during playback (affects subsequent notes).

| Slider | Range | Default | Tick Marks | Labels | Unit |
|--------|-------|---------|------------|--------|------|
| **Volume** | −10 to +10 | 0 | Major: 2, Minor: 1 | Yes | dB |
| **Tempo** | 10 to 1000 | 250 | Major: 150 | Fastest, Very Fast, Fast, Mid, Slow, Very Slow, Slowest | ms/step |
| **Density** | 0 to 100 | 50 | Major: 10 | Yes | % |
| **Humanize** | 1 to 5 | 1 | Major: 1 | Yes | dB |

### Tempo Label Mapping

| Slider Value | Label | Musical Feel |
|--------------|-------|--------------|
| 10 | Fastest | ~16th @ 1500 BPM |
| 160 | Very Fast | ~16th @ 94 BPM |
| 310 | Fast | ~16th @ 48 BPM |
| 460 | Mid | ~16th @ 33 BPM |
| 610 | Slow | ~16th @ 25 BPM |
| 760 | Very Slow | ~16th @ 20 BPM |
| 910+ | Slowest | ~16th @ 16 BPM |

---

## Transport Buttons

| Button | Shortcut | Enabled When | Action |
|--------|----------|--------------|--------|
| **Generate** | — | Always | Creates new random melody with current settings; updates sequencer; enables Preview |
| **Preview** | — | After Generate | Plays melody; highlights sequencer cells green during playback; enables Stop |
| **Stop** | — | During Preview | Immediately halts playback; resets sequencer highlighting |

---

## Sequencer Display

- **16 cells per bar** (16th-note resolution)
- **Alternating background**: Light gray (beats 1,3) / White (beats 2,4)
- **During playback**: Active cell → **Green**
- **Content**: Note name + octave (e.g., `E4`) or `_` for rest
- **Font**: Tahoma Bold 11pt
- **Non-editable**: Read-only display

---

## Dialogs & Viewers

### File Chooser (Save/Load Melody)

- **Filter**: `.mel` files only
- **Mode**: Save / Open
- **Title**: "Save Melody..." / "Load Melody..."

### File Chooser (Save As Text)

- **Filter**: `.doc` files only
- **Mode**: Save
- **Title**: "Save As Text..."

### Help Viewer (`displayHTML`)

- **Window**: Full-screen `JFrame`
- **Content**: `JEditorPane` with `JScrollPane`
- **Sources**: `contents.htm`, `faqs.htm` (from resources)
- **Close**: Window close button

### About Dialog

- **Type**: `JOptionPane.PLAIN_MESSAGE`
- **Content**: 
  ```
  Programmer: E. J. Garba
  Website: www.audiophilia.net
  ```
- **Title**: "About Melody Randomizer 1.0"

### Exit Confirmation

- **Type**: `JOptionPane.YES_NO_OPTION`
- **Message**: "Do you really want to exit?"
- **Yes**: `System.exit(0)`
- **No**: Cancel close, keep running

---

## Keyboard Shortcuts Summary

| Shortcut | Action | Menu |
|----------|--------|------|
| Ctrl+S | Save Melody | File |
| Ctrl+T | Save As Text | File |
| Ctrl+L | Load Melody | File |
| Ctrl+P | Print | File |
| Alt+F4 | Exit | File |
| Alt+V | Reset Volume | Options |
| Alt+T | Reset Tempo | Options |
| Alt+D | Reset Density | Options |
| Alt+H | Reset Humanize | Options |
| F1 | Help Contents | Help |
| F2 | FAQs | Help |

---

## Parameter Interaction Notes

### Density → Rests Formula
```
rests = (100 - density) / 10

Density: 100% → 0 rests (always notes)
Density: 50%  → 5 rests (7 notes + 5 rests = 12 choices)
Density: 0%   → 10 rests (7 notes + 10 rests = 17 choices)
```

### Humanize Application
```
per-note gain = base_gain + random(−humanize, +humanize)
```
- Applied **per note** during preview
- Adds natural velocity variation

### Octave Per Note
```
note_octave = tonic_octave + random(0, octave_range - 1)
```
- Randomized **independently per step**
- Constrained by `octaveRangeChecker()`

---

## Visual Feedback

| State | Visual Indicator |
|-------|------------------|
| Idle | Sequencer cells show note names / `_` |
| Generating | Brief UI freeze; sequencer updates |
| Playing | Current cell → **Green**; others default |
| Stopped | All cells return to default colors |
| Loaded | All controls reflect saved session |

---

*Controls Reference — Melody Randomizer 1.0*