import 	java.awt.*;
import 	java.awt.List.*;
import 	java.awt.event.*;
import 	java.util.List.*;
import 	java.util.ArrayList;
import 	java.util.Arrays;
import 	java.util.Vector;
import 	java.util.Properties;
import 	java.util.Iterator;
import 	java.util.Set;
import 	java.util.Date;
import 	java.io.*;
import 	java.text.*;
import 	javax.swing.*;
import 	javax.swing.text.*;
import 	javax.swing.event.*;
import	java.io.File;
import	java.io.IOException;
import  javax.swing.tree.*;
import  javax.swing.JList.*;
import  java.util.StringTokenizer;
import  java.awt.Cursor;
import  java.awt.geom.*;
import  java.awt.image.*;
import  java.awt.print.*;
import  java.awt.JobAttributes;
import  java.awt.geom.Point2D;
import  java.awt.font.*;
import  java.awt.FileDialog.*;
import  java.text.AttributedString;
import  java.net.*;
import  javax.swing.text.rtf.*;
import  javax.swing.text.html.*;
import  javax.swing.JEditorPane;
import  javax.swing.BorderFactory;
import  javax.swing.border.*;
import  javax.swing.filechooser.FileFilter;
import  java.util.Locale;
import  java.io.BufferedReader.*;
import  java.io.InputStreamReader.*;
import 	java.util.*;
import  javax.sound.sampled.*; 
import  javax.sound.sampled.AudioInputStream;




public class MelodyRandomizer{


String chromaticMusicalNotes [] = {"A","A#","B","C","C#","D","D#","E","F","F#","G","G#"};
int A_major_scale_indexes [] = {0,2,4,5,7,9,11};

//x represents #
String A_major_scale [] = new String [A_major_scale_indexes.length];
String Ax_major_scale [] = new String [A_major_scale_indexes.length];
String B_major_scale [] = new String [A_major_scale_indexes.length];
String C_major_scale [] = new String [A_major_scale_indexes.length];
String Cx_major_scale [] = new String [A_major_scale_indexes.length];
String D_major_scale [] = new String [A_major_scale_indexes.length];
String Dx_major_scale [] = new String [A_major_scale_indexes.length];
String E_major_scale [] = new String [A_major_scale_indexes.length];
String F_major_scale [] = new String [A_major_scale_indexes.length];
String Fx_major_scale [] = new String [A_major_scale_indexes.length];
String G_major_scale [] = new String [A_major_scale_indexes.length];
String Gx_major_scale [] = new String [A_major_scale_indexes.length];

String selectedScaleNoteAndType [];


String melodies = "";
int numberOfBars = 1;
int density = 50; // 0..100%
int numberOfRests = 0;
String selectedScaleNote = "E"; 
String selectedScaleType = "major"; 
long selectedTempo = 250; //10ms=fastest  50ms=very fast, 150ms=fast, 250ms=mid, 350ms=slow, 500ms=very slow, 1000ms=slowest
boolean loopContinuously = false;
boolean stopPreview = false;
public FloatControl gainControl;
int gainValue = 10; //in decibels 
int humanizeValue = 5; //in decibels !=0
Random randomHumaniser;



//constructor...
public MelodyRandomizer(){

majorScalesCreator();

String strMelody  = melodiesGenerator();

while(loopContinuously ==true || stopPreview ==false){
previewMelody(strMelody);
}//end while...

}//constructor...

//method...this method creates the major scales notes
public void majorScalesCreator(){

//x represents #

//*1***
for(int i=0;i<A_major_scale_indexes.length;i++){
//System.out.println("\n A_major_scale_indexes: "+A_major_scale_indexes[i]+" ");
A_major_scale [i] = chromaticMusicalNotes[A_major_scale_indexes[i]];
//System.out.println("\n A major scale notes: "+A_major_scale[i]+" ");
}//end for i...

//*2***
int Ax_major_scale_indexes [] = new int [A_major_scale_indexes.length];
Ax_major_scale_indexes = indexes(1);

for(int i=0;i<A_major_scale_indexes.length;i++){
//System.out.println("\n Ax_major_scale_indexes: "+Ax_major_scale_indexes[i]+" ");
Ax_major_scale [i] = chromaticMusicalNotes[Ax_major_scale_indexes[i]];
//System.out.println("\n A# major scale notes: "+Ax_major_scale[i]+" ");
}//end for i...

//*3***
int B_major_scale_indexes [] = new int [A_major_scale_indexes.length];
B_major_scale_indexes = indexes(2);

for(int i=0;i<A_major_scale_indexes.length;i++){
//System.out.println("\n B_major_scale_indexes: "+B_major_scale_indexes[i]+" ");
B_major_scale [i] = chromaticMusicalNotes[B_major_scale_indexes[i]];
//System.out.println("\n B major scale notes: "+B_major_scale[i]+" ");
}//end for i...


//*4***
int C_major_scale_indexes [] = new int [A_major_scale_indexes.length];
C_major_scale_indexes = indexes(3);

for(int i=0;i<A_major_scale_indexes.length;i++){
//System.out.println("\n C_major_scale_indexes: "+C_major_scale_indexes[i]+" ");
C_major_scale [i] = chromaticMusicalNotes[C_major_scale_indexes[i]];
//System.out.println("\n C major scale notes: "+C_major_scale[i]+" ");
}//end for i...


//*5***
int Cx_major_scale_indexes [] = new int [A_major_scale_indexes.length];
Cx_major_scale_indexes = indexes(4);

for(int i=0;i<Ax_major_scale_indexes.length;i++){
//System.out.println("\n Cx_major_scale_indexes: "+Cx_major_scale_indexes[i]+" ");
Cx_major_scale [i] = chromaticMusicalNotes[Cx_major_scale_indexes[i]];
//System.out.println("\n Cx major scale notes: "+Cx_major_scale[i]+" ");
}//end for i...


//*6***
int D_major_scale_indexes [] = new int [A_major_scale_indexes.length];
D_major_scale_indexes = indexes(5);

for(int i=0;i<A_major_scale_indexes.length;i++){
//System.out.println("\n D_major_scale_indexes: "+D_major_scale_indexes[i]+" ");
D_major_scale [i] = chromaticMusicalNotes[D_major_scale_indexes[i]];
//System.out.println("\n D major scale notes: "+D_major_scale[i]+" ");
}//end for i...

//*7***
int Dx_major_scale_indexes [] = new int [A_major_scale_indexes.length];
Dx_major_scale_indexes = indexes(6);

for(int i=0;i<A_major_scale_indexes.length;i++){
//System.out.println("\n Dx_major_scale_indexes: "+Dx_major_scale_indexes[i]+" ");
Dx_major_scale [i] = chromaticMusicalNotes[Dx_major_scale_indexes[i]];
//System.out.println("\n Dx major scale notes: "+Dx_major_scale[i]+" ");
}//end for i...


//*8***
int E_major_scale_indexes [] = new int [A_major_scale_indexes.length];
E_major_scale_indexes = indexes(7);

for(int i=0;i<A_major_scale_indexes.length;i++){
//System.out.println("\n E_major_scale_indexes: "+E_major_scale_indexes[i]+" ");
E_major_scale [i] = chromaticMusicalNotes[E_major_scale_indexes[i]];
//System.out.println("\n E major scale notes: "+E_major_scale[i]+" ");
}//end for i...


//*9***
int F_major_scale_indexes [] = new int [A_major_scale_indexes.length];
F_major_scale_indexes = indexes(8);

for(int i=0;i<A_major_scale_indexes.length;i++){
//System.out.println("\n F_major_scale_indexes: "+F_major_scale_indexes[i]+" ");
F_major_scale [i] = chromaticMusicalNotes[F_major_scale_indexes[i]];
//System.out.println("\n F major scale notes: "+F_major_scale[i]+" ");
}//end for i...


//*10***
int Fx_major_scale_indexes [] = new int [A_major_scale_indexes.length];
Fx_major_scale_indexes = indexes(9);

for(int i=0;i<A_major_scale_indexes.length;i++){
//System.out.println("\n Fx_major_scale_indexes: "+Fx_major_scale_indexes[i]+" ");
Fx_major_scale [i] = chromaticMusicalNotes[Fx_major_scale_indexes[i]];
//System.out.println("\n Fx major scale notes: "+Fx_major_scale[i]+" ");
}//end for i...


//*11***
int G_major_scale_indexes [] = new int [A_major_scale_indexes.length];
G_major_scale_indexes = indexes(10);

for(int i=0;i<A_major_scale_indexes.length;i++){
//System.out.println("\n G_major_scale_indexes: "+G_major_scale_indexes[i]+" ");
G_major_scale [i] = chromaticMusicalNotes[G_major_scale_indexes[i]];
//System.out.println("\n G major scale notes: "+G_major_scale[i]+" ");
}//end for i...


//*12***
int Gx_major_scale_indexes [] = new int [A_major_scale_indexes.length];
Gx_major_scale_indexes = indexes(11);

for(int i=0;i<A_major_scale_indexes.length;i++){
//System.out.println("\n Gx_major_scale_indexes: "+Gx_major_scale_indexes[i]+" ");
Gx_major_scale [i] = chromaticMusicalNotes[Gx_major_scale_indexes[i]];
//System.out.println("\n Gx major scale notes: "+Gx_major_scale[i]+" ");
}//end for i...


}//end method majorScalesCreator...


//method which returns indexes for a particular tonic note index from chromaticMusicalNotes [] array
public int[] indexes(int tonicNoteIndex){
int major_scale_indexes [] = new int [A_major_scale_indexes.length];
int new_index = 0;
for(int i=0;i<7;i++){

int index = A_major_scale_indexes[i] + tonicNoteIndex;

if(index > 11){
new_index = (index - 11) - 1;
}//end if... 
else{
new_index = index;
}//end else...

major_scale_indexes [i] = new_index; 

}//end for i

return major_scale_indexes;
}//end method indexes... 




//method...
public String melodiesGenerator(){

//calculate number of rests

//get the selected scale note and type...

selectedScaleNoteAndType = new String [C_major_scale.length];

if(selectedScaleType.equals("major")){

if(selectedScaleNote.equals("A")){
selectedScaleNoteAndType = A_major_scale;
}//end if...

if(selectedScaleNote.equals("A#")){
selectedScaleNoteAndType = A_major_scale;
}//end if...

if(selectedScaleNote.equals("B")){
selectedScaleNoteAndType = B_major_scale;
}//end if...

if(selectedScaleNote.equals("C")){
selectedScaleNoteAndType = C_major_scale;
}//end if...

if(selectedScaleNote.equals("C#")){
selectedScaleNoteAndType = Cx_major_scale;
}//end if...

if(selectedScaleNote.equals("D")){
selectedScaleNoteAndType = D_major_scale;
}//end if...

if(selectedScaleNote.equals("D#")){
selectedScaleNoteAndType = Dx_major_scale;
}//end if...

if(selectedScaleNote.equals("E")){
selectedScaleNoteAndType = E_major_scale;
}//end if...

if(selectedScaleNote.equals("F")){
selectedScaleNoteAndType = F_major_scale;
}//end if...

if(selectedScaleNote.equals("F#")){
selectedScaleNoteAndType = Fx_major_scale;
}//end if...

if(selectedScaleNote.equals("G")){
selectedScaleNoteAndType = G_major_scale;
}//end if...

if(selectedScaleNote.equals("G#")){
selectedScaleNoteAndType = Gx_major_scale;
}//end if...


}//end if...

numberOfRests = (100 - density)/10;
String melodyNotesAndRests [] = new String[selectedScaleNoteAndType.length+numberOfRests];
for(int i =0; i<selectedScaleNoteAndType.length; i++){
melodyNotesAndRests [i] = selectedScaleNoteAndType[i];
//System.out.println("\n melodyNotesAndRests: "+melodyNotesAndRests[i]+" ");
}//end for i

for(int i =selectedScaleNoteAndType.length; i<melodyNotesAndRests.length; i++){
melodyNotesAndRests [i] = "_";
//System.out.println("\n melodyNotesAndRests: "+melodyNotesAndRests[i]+" ");
}//end for i

System.out.print("\n melodyNotesAndRests: ");
for(int i =0; i<melodyNotesAndRests.length; i++){
System.out.print(melodyNotesAndRests[i]+" ");
}//end for i


Random rand = new Random();
int melody_note = 0;
String barNotes = "";

for(int i =0; i<numberOfBars*16; i++){
     
// Create a random number generator,
// seeds with current time by default:

// '%' limits size to melodyNotesAndRests.lenght:
melody_note = Math.abs(rand.nextInt() % melodyNotesAndRests.length);
//melody_note = Math.abs(rand.nextInt() % 7);


barNotes = barNotes + melodyNotesAndRests [melody_note]+" ";
//barNotes = barNotes + C_major_scale [melody_note]+" ";
}//end for i

melodies = barNotes;
barNotes = "";
System.out.println("\n Generated Melody: "+melodies+" ");
//}//end for j

return melodies; 
}//end method melodiesGenerator....


//method...
public void previewMelody(String melodyToPreview){
System.out.println("\n Previewing Melody: "+melodyToPreview+" ");


//long before = System.currentTimeMillis();
//play back the audio clips [musical notes]
StringTokenizer noteAudioClip = new StringTokenizer(melodyToPreview);
  while (noteAudioClip.hasMoreTokens()) {

String notePlaying = noteAudioClip.nextToken();
String filename = notePlaying+".wav";
//System.out.println("filename: "+filename);


Clip newClip = loadAudioClips(filename);
//System.out.println("newClip "+newClip);

//System.out.println("notePlayin: "+notePlaying);
gainControl = (FloatControl)newClip.getControl(FloatControl.Type.MASTER_GAIN);
gainControl.setValue(gainValue);

// '%' limits size to humanizeValue:
randomHumaniser = new Random();
int humanizeValue2 = randomHumaniser.nextInt() % humanizeValue;
System.out.println("humanizeValue2: "+humanizeValue2);
gainControl.setValue(humanizeValue2); 

newClip.start();

tempo(selectedTempo);
}//end while
 
}//end method previewMelody

//Method...
public void tempo(long theTempo){
// Delay:
long t = System.currentTimeMillis() + theTempo;
while(System.currentTimeMillis() < t){}

}//end method tempo...


//****method... This method loads all the notes and then open them ready for preview....

public Clip loadAudioClips(String filename){

Clip audioClip = null;

File soundFile = new File(filename);

//creating an AudioInputStream object which referes to the sound file
AudioInputStream audioFileInputStream = null;
try{
audioFileInputStream = AudioSystem.getAudioInputStream(soundFile);

} catch(Exception e){
e.printStackTrace();
}//end catch...

//Obtain the digital audio formate (sample rate, no. of channels,sample resolution)
AudioFormat audioFileFormat = audioFileInputStream.getFormat(); 
DataLine.Info info = new DataLine.Info(Clip.class,audioFileFormat);//getting additional info

//open the clip and load it onto the RAM
try{
audioClip = (Clip)AudioSystem.getLine(info);
audioClip.open(audioFileInputStream);
}catch(Exception e){
e.printStackTrace();
}//end catch

//System.out.println("audioClip"+ audioClip);
return audioClip;
}//end method loadAudioClips


public static void main(String args[]){
new MelodyRandomizer();

//Reading from standard input device [keyboard]
BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
String s;
try {
s = in.readLine();
System.out.println(s);
s = in.readLine();
// An empty line terminates the program
} catch(Exception e) {
e.printStackTrace();
}


}//end main
}//end class