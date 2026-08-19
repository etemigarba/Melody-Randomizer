@echo off
REM generate-assets.bat
REM Generate sine-wave WAV test samples for Melody Randomizer
REM Requires: sox (Sound eXchange) - https://sox.sourceforge.net/

setlocal enabledelayedexpansion

set OUTPUT_DIR=..\src\main\resources\audio
if not exist "%OUTPUT_DIR%" mkdir "%OUTPUT_DIR%"

REM Configuration
set SAMPLE_RATE=44100
set DURATION=1.0
set VOLUME=0.3
set FADE=0.05

REM Check for sox
where sox >nul 2>nul
if %errorlevel% neq 0 (
    echo ERROR: 'sox' not found in PATH.
    echo Please install SoX (Sound eXchange) from https://sox.sourceforge.net/
    echo   Windows: choco install sox  (via Chocolatey)
    echo   Or download from https://sourceforge.net/projects/sox/files/sox/
    pause
    exit /b 1
)

echo Generating test audio samples (C2 through G#8)...
echo Output directory: %OUTPUT_DIR%
echo.

REM Note frequencies (A4 = 440 Hz, equal temperament)
REM We'll compute using a helper PowerShell script for precision

powershell -NoProfile -ExecutionPolicy Bypass -Command ^
    "$notes = @{C=0; 'C#'=1; D=2; 'D#'=3; E=4; F=5; 'F#'=6; G=7; 'G#'=8; A=9; 'A#'=10; B=11}; ^
     $sampleRate = 44100; $duration = 1.0; $volume = 0.3; $fade = 0.05; ^
     $outputDir = '%OUTPUT_DIR%'; ^
     for ($octave = 2; $octave -le 8; $octave++) { ^
         foreach ($note in $notes.Keys) { ^
             $semitone = $notes[$note]; ^
             $midi = 12 + $octave * 12 + $semitone; ^
             $freq = 440 * [Math]::Pow(2, ($midi - 69) / 12); ^
             $filename = $note + $octave + '.wav'; ^
             $filename = $filename -replace '#', 's'; ^
             Write-Host \"Generating $filename ($([Math]::Round($freq,2)) Hz)...\"; ^
             sox -n \"$outputDir\$filename\" synth $duration sine $freq gain -n $volume fade $fade $duration $fade rate $sampleRate norm -1; ^
         } ^
     }"

echo.
echo ✅ Generation complete.
echo Files created in %OUTPUT_DIR%
dir "%OUTPUT_DIR%\*.wav" /b | find /c /v ""
echo.
echo To use: Run Melody Randomizer from project root or copy files to working directory.
pause