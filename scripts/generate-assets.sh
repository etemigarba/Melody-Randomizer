#!/bin/bash
# generate-assets.sh
# Generate sine-wave WAV test samples for Melody Randomizer
# Requires: sox (Sound eXchange) or ffmpeg

set -e

OUTPUT_DIR="../src/main/resources/audio"
mkdir -p "$OUTPUT_DIR"

# Configuration
SAMPLE_RATE=44100
DURATION=1.0      # seconds
VOLUME=0.3        # 0.0-1.0
FADE=0.05         # fade in/out seconds

# Chromatic notes with frequencies (A4 = 440 Hz)
# Using equal temperament: f = 440 * 2^((n-69)/12) where n = MIDI note number
# MIDI: C4=60, C#4=61, D4=62, D#4=63, E4=64, F4=65, F#4=66, G4=67, G#4=68, A4=69, A#4=70, B4=71

declare -A NOTES=(
    ["C"]=0   ["C#"]=1  ["D"]=2   ["D#"]=3  ["E"]=4   ["F"]=5
    ["F#"]=6  ["G"]=7   ["G#"]=8  ["A"]=9   ["A#"]=10 ["B"]=11
)

# Generate for octaves 2-8
for OCTAVE in {2..8}; do
    for NOTE in C C# D D# E F F# G G# A A# B; do
        SEMITONE=${NOTES[$NOTE]}
        # MIDI note number: C0=12, so C4=60
        # Formula: midi = 12 + (octave * 12) + semitone
        MIDI=$((12 + OCTAVE * 12 + SEMITONE))
        
        # Frequency calculation: f = 440 * 2^((midi-69)/12)
        FREQ=$(awk "BEGIN { printf \"%.2f\", 440 * 2^(($MIDI - 69) / 12) }")
        
        FILENAME="${NOTE}${OCTAVE}.wav"
        # Replace # with s for filename (C# -> Cs)
        FILENAME="${FILENAME//\#/s}"
        
        echo "Generating $FILENAME ($FREQ Hz)..."
        
        if command -v sox &> /dev/null; then
            # Using sox (preferred - better quality)
            sox -n "$OUTPUT_DIR/$FILENAME" \
                synth "$DURATION" sine "$FREQ" \
                gain -n "$VOLUME" \
                fade "$FADE" "$DURATION" "$FADE" \
                rate "$SAMPLE_RATE" \
                norm -1
        elif command -v ffmpeg &> /dev/null; then
            # Using ffmpeg (fallback)
            ffmpeg -y -f lavfi -i "sine=frequency=$FREQ:duration=$DURATION:sample_rate=$SAMPLE_RATE" \
                -af "volume=$VOLUME,afade=t=in:st=0:d=$FADE,afade=t=out:st=$(awk "BEGIN { print $DURATION - $FADE }"):d=$FADE" \
                -acodec pcm_s16le -ar "$SAMPLE_RATE" "$OUTPUT_DIR/$FILENAME" > /dev/null 2>&1
        else
            echo "ERROR: Neither 'sox' nor 'ffmpeg' found. Please install one."
            echo "  Ubuntu/Debian: sudo apt install sox"
            echo "  macOS: brew install sox"
            echo "  Windows: choco install sox"
            exit 1
        fi
    done
done

echo ""
echo "✅ Generated $(ls -1 "$OUTPUT_DIR"/*.wav 2>/dev/null | wc -l) WAV files in $OUTPUT_DIR"
echo "   Range: C2 through G#8 (84 files)"
echo ""
echo "To use: Run Melody Randomizer from project root or copy files to working directory."