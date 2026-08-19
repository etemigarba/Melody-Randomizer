import  java.awt.Graphics.*;
import  java.awt.Graphics2D;
import  java.awt.print.*;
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
import	javax.sound.sampled.AudioFormat;
import	javax.sound.sampled.AudioInputStream;
import	javax.sound.sampled.AudioSystem;
import	javax.sound.sampled.Clip;
import	javax.sound.sampled.DataLine;
import	javax.sound.sampled.LineEvent;
import	javax.sound.sampled.LineListener;
import	javax.sound.sampled.LineUnavailableException;
import  javax.swing.JOptionPane;

public class MelodyRandomizerDesktop extends JWindow implements Serializable{
MelodyRandomizerFrame frame; 
//constructor...
//
public MelodyRandomizerDesktop(){

setSize(Toolkit.getDefaultToolkit().getScreenSize());//set window size to fullscreen...
setVisible(true);
validate();
//toFront();
//setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));
windowInit();
setBackground(Color.GRAY);

repaint();


frame = new MelodyRandomizerFrame("Melody Randomizer 1.0");
frame.toFront();


}//end constructor MelodyRandomizerDesktop...

public class MelodyRandomizerFrame extends JFrame implements ActionListener, Printable{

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
int numberOfRests = 0;
String selectedScaleNote = "E"; 
String selectedScaleType = "major"; 
int tonicOctaveValue = 4;
int octaveRangeValue = 3;
String selectedInstrument = "keyboard";
String selectedMeter = "4/4";
boolean loopContinuously = false;
boolean stopPreview = false;
public FloatControl gainControl;
int gainValue = 10; //in decibels 
int humanizeValue = 5; //in decibels !=0
int density = 50; // 0..100%
long selectedTempo = 250; //10ms=fastest  50ms=very fast, 150ms=fast, 250ms=mid, 350ms=slow, 500ms=very slow, 1000ms=slowest
public String strMelody = "";

Random randomHumaniser;

public Color defaultColor; 

public JSlider volumeSlider;
public JSlider tempoSlider;
public JSlider densitySlider;
public JSlider humanizeSlider;

public int minimumVolume = -10; //decibels
public int maximumVolume = 10;
public int initVolume = 0;

public int minimumTempo = 10; //ms
public int maximumTempo = 1000;
public int initTempo = 250;

public int minimumDensity = 0; //%
public int maximumDensity = 100;
public int initDensity = 50;

public int minimumHumanize = 1; //decibels
public int maximumHumanize = 5;
public int initHumanize = 1;


public Vector sequencerVector = new Vector();
public int maximumNumberOfBars = 1;

public Box sequencerBox;
public JPanel sequencerPanel; 

public JButton generateButton; 
public JButton previewButton;
public JButton stopButton;
public JComboBox keyComboBox; 
public JComboBox barComboBox;
public JComboBox tonicOctaveComboBox;
public JComboBox octaveRangeComboBox;
public JComboBox instrumentComboBox; 
public JComboBox meterComboBox;

public JRadioButton majorScale;

public Color frameBackground = Color.GRAY.brighter();
public Color textColor = Color.LIGHT_GRAY;


public JMenuItem  printMenu;

//contructor...
public MelodyRandomizerFrame (String applicationName){
super(applicationName);

//***
getContentPane().add(new MelodyGeneratorPanel());



//*** Menu Bar Components *******
JMenuBar mBar = new JMenuBar();
setJMenuBar(mBar);

JMenu mFile = new JMenu("File");
mBar.add(mFile);

JMenu mOptions = new JMenu("Options");
mBar.add(mOptions);

JMenu mHelp = new JMenu("Help");
mBar.add(mHelp);


//*** Menu Item Components & Action Listeners *******
JMenuItem  saveMelody = new JMenuItem("Save Melody",KeyEvent.VK_S);
saveMelody.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));
mFile.add(saveMelody);
saveMelody.addActionListener(this);
saveMelody.setActionCommand("savemelody");

JMenuItem  saveAsText = new JMenuItem("Save As Text",KeyEvent.VK_T);
saveAsText.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T, ActionEvent.CTRL_MASK));
mFile.add(saveAsText);
saveAsText.addActionListener(this);
saveAsText.setActionCommand("saveastext");

JMenuItem  loadMelody = new JMenuItem("Load Melody",KeyEvent.VK_L);
loadMelody.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, ActionEvent.CTRL_MASK));
loadMelody.addActionListener(this);
loadMelody.setActionCommand("loadmelody");

printMenu = new JMenuItem("Print...",KeyEvent.VK_P);
printMenu.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, ActionEvent.CTRL_MASK));
mFile.add(printMenu);
printMenu.addActionListener(this);
printMenu.setActionCommand("print");
//printMenu.setEnabled(false);

mFile.add(new JSeparator());

JMenuItem  exit = new JMenuItem("Exit",KeyEvent.VK_X);
exit.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
mFile.add(exit);
exit.addActionListener(this);
exit.setActionCommand("exit");


JMenuItem  resetVolume = new JMenuItem("Reset Volume",KeyEvent.VK_V);
resetVolume.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, ActionEvent.ALT_MASK));
mOptions.add(resetVolume);
resetVolume.addActionListener(this);
resetVolume.setActionCommand("resetvolume");

JMenuItem  resetTempo = new JMenuItem("Reset Tempo",KeyEvent.VK_T);
resetTempo.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T, ActionEvent.ALT_MASK));
mOptions.add(resetTempo);
resetTempo.addActionListener(this);
resetTempo.setActionCommand("resettempo");

JMenuItem  resetDensity = new JMenuItem("Reset Density",KeyEvent.VK_D);
resetDensity.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, ActionEvent.ALT_MASK));
mOptions.add(resetDensity);
resetDensity.addActionListener(this);
resetDensity.setActionCommand("resetdensity");


JMenuItem  resetHumanize = new JMenuItem("Reset Humanize",KeyEvent.VK_H);
resetHumanize.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, ActionEvent.ALT_MASK));
mOptions.add(resetHumanize);
resetHumanize.addActionListener(this);
resetHumanize.setActionCommand("resethumanize");


JMenuItem  contents = new JMenuItem("Contents",KeyEvent.VK_C);
contents.setAccelerator(KeyStroke.getKeyStroke("F1"));
mHelp.add(contents);
contents.addActionListener(this);
contents.setActionCommand("contents");


JMenuItem  faqs = new JMenuItem("FAQs",KeyEvent.VK_F);
faqs.setAccelerator(KeyStroke.getKeyStroke("F2"));
faqs.addActionListener(this);
faqs.setActionCommand("faqs");
mHelp.add(faqs);

mHelp.add(new JSeparator());

JMenuItem  about = new JMenuItem("About...");
about.addActionListener(this);
about.setActionCommand("about");
mHelp.add(about);


//**** Frame Settings ***************
setSize (750,330);
setVisible(true);

setFont(new Font("Tahoma", Font.PLAIN,20));

// Get the size of the screen
Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
    
// Determine the new location of the frame
int w = getSize().width;
int h = getSize().height;
int x = (dim.width-w)/2;
int y = (dim.height-h)/2;
    
// Move the frame
setLocation(x, y);

setResizable(false);
////setBackground(Color.DARK_GRAY.brighter());
////setBackground(frameBackground);
//repaint();

Image img = Toolkit.getDefaultToolkit().getImage("walkingBible.jpg");  
setIconImage(img); 

WindowListener windowCloser = new WindowAdapter (){
public void windowClosing (WindowEvent we){
saveSettingsOnExit();
}// end windowClosing
};//end WindowAdapter
this.addWindowListener(windowCloser);

}//end contructor

public void actionPerformed(ActionEvent ae){
String takeAction = ae.getActionCommand();

if(takeAction.equals("savemelody")){

JFileChooser fc = new JFileChooser();

// Save file dialog.
//fc.addChoosableFileFilter(new MelodyFileFormats(".mel"));
fc.setDialogTitle("Save Melody...");
fc.setFileFilter(new MelodyFileFormats(".mel")); 
fc.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES); 
fc.showSaveDialog(this);
System.out.println("fc.getSelectedFile():"+fc.getSelectedFile()); 

Vector tempVector = saveMelodyLine();

if(fc.getSelectedFile()!= null){
serializer(tempVector, fc.getSelectedFile().toString());
System.out.println("tempVector: "+tempVector); 
}//end if

//System.out.println("fc.getName():"+fc.getName(fc.getSelectedFile())); 
}//end if...


if(takeAction.equals("saveastext")){
try{
JFileChooser fc = new JFileChooser();

// Save file dialog.
//fc.addChoosableFileFilter(new MelodyFileFormats(".doc"));
fc.setDialogTitle("Save As Text...");
fc.setFileFilter(new MelodyFileFormats(".doc")); 
fc.showSaveDialog(this);
System.out.println("fc.getSelectedFile():"+fc.getSelectedFile()); 
System.out.println("fc.getName():"+fc.getName(fc.getSelectedFile())); 

if(fc.getSelectedFile()!= null){
FileWriter fw = new FileWriter(fc.getSelectedFile());
String source = saveMelodyAsText().getText();
fw.write(source);
fw.close();
}//end if

}//end try...
catch(Exception e){System.out.print(e);}//end catch...
    

}//end if...


if(takeAction.equals("loadmelody")){

JFileChooser fc = new JFileChooser();
// Open file dialog.
//fc.addChoosableFileFilter(new MelodyFileFormats(".mel"));
fc.setDialogTitle("Load Melody...");
fc.setFileFilter(new MelodyFileFormats(".mel")); 
fc.showOpenDialog(this);
System.out.println("fc.getSelectedFile():"+fc.getSelectedFile()); 

if(fc.getSelectedFile()!= null){
Vector tempVector =  (Vector)deserializer(fc.getSelectedFile().toString());
//System.out.println("Deserialized tempVector: "+tempVector); 
loadMelodyLine(tempVector);
}//end if

System.out.println("fc.getName():"+fc.getName(fc.getSelectedFile())); 
}//end if...


if(takeAction.equals("contents")||takeAction.equals("help")){
System.out.println("takeAction"+takeAction); 
new displayHTML("contents.htm");
}//end if...


if(takeAction.equals("faqs")){
   System.out.println("takeAction"+takeAction); 
new displayHTML("faqs.htm");
}//end if...


if(takeAction.equals("about")){
   System.out.println("takeAction"+takeAction); 

JPanel aboutPanel = new JPanel();
String str = "Programmer: E. J. Garba \nWebsite: www.audiophilia.net";
JTextArea aboutTextArea = new JTextArea(str);
aboutTextArea.setEditable(false);
aboutTextArea.setFont(new Font("Tahoma",Font.PLAIN,12));
aboutPanel.add(aboutTextArea);
JOptionPane.showMessageDialog(this,aboutPanel,"About Melody Randomizer 1.0",JOptionPane.PLAIN_MESSAGE);
}//end if...


if(takeAction.equals("resetvolume")){
System.out.println("takeAction"+takeAction); 
volumeSlider.setValue(initVolume);
}//end if...

if(takeAction.equals("resettempo")){
System.out.println("takeAction"+takeAction); 
tempoSlider.setValue(initTempo);
}//end if...

if(takeAction.equals("resetdensity")){
System.out.println("takeAction"+takeAction); 
densitySlider.setValue(initDensity);
}//end if...

if(takeAction.equals("resethumanize")){
System.out.println("takeAction"+takeAction); 
humanizeSlider.setValue(initHumanize);
}//end if...

if(takeAction.equals("exit")){
System.out.println("takeAction"+takeAction); 
saveSettingsOnExit();
}//end if...

if(takeAction.equals("print")){
System.out.println("takeAction"+takeAction); 
startPrinting();
}//end if...

}//end method actionPerformed


//class...
public class MelodyGeneratorPanel extends JPanel implements ActionListener, ItemListener,ChangeListener{

//constructor
public MelodyGeneratorPanel(){
setLayout(new BorderLayout());

//setBackground(Color.DARK_GRAY.brighter());
////setBackground(Color.LIGHT_GRAY.darker());
//setForeground(Color.WHITE.brighter());


Box allComponentsBox = new Box(BoxLayout.Y_AXIS);
add(allComponentsBox);
allComponentsBox.add(new JLabel("  "));


sequencerBox = new Box(BoxLayout.X_AXIS);
//sequencerBox.add(Box.createGlue());
allComponentsBox.add(sequencerBox);

Color labelColor = Color.LIGHT_GRAY;

JLabel label = new JLabel(" Sequencer: ");
sequencerBox.add(label);

sequencerCreator();

allComponentsBox.add(new JLabel("  "));
Box functionsBox = new Box(BoxLayout.X_AXIS);
allComponentsBox.add(functionsBox);

Box settingsBox = new Box(BoxLayout.Y_AXIS);
functionsBox.add(settingsBox);
functionsBox.add(new JLabel("  "));

settingsBox.add(new JLabel("  "));

Box scaleBox = new Box(BoxLayout.X_AXIS);
settingsBox.add(scaleBox);

label = new JLabel(" Scale: ");
scaleBox.add(label); 

String spacer = "         ";

majorScale = new JRadioButton("Major",true);
majorScale.addActionListener(this);
majorScale.setActionCommand("major");
scaleBox.add(majorScale); 
scaleBox.add(new JLabel(spacer));

JRadioButton minorScale = new JRadioButton("Minor");
//minorScale.addActionListener(this);
//minorScale.setActionCommand("minor");
minorScale.setEnabled(false);
scaleBox.add(minorScale); 
scaleBox.add(new JLabel(spacer));

JRadioButton seventhMajorScale = new JRadioButton("Major 7th");
//seventhMajorScale.addActionListener(this);
//seventhMajorScale.setActionCommand("seventhmajor");
seventhMajorScale.setEnabled(false);
scaleBox.add(seventhMajorScale); 
scaleBox.add(new JLabel(spacer));

JRadioButton seventhMinorScale = new JRadioButton("Minor 7th");
//seventhMinorScale.addActionListener(this);
//seventhMinorScale.setActionCommand("seventhminor");
seventhMinorScale.setEnabled(false);
scaleBox.add(seventhMinorScale); 

//***
ButtonGroup bg = new ButtonGroup();
bg.add(majorScale);
bg.add(minorScale);
bg.add(seventhMajorScale);
bg.add(seventhMinorScale);
//***

settingsBox.add(new JLabel("  "));

Box keyAndBarsBox = new Box(BoxLayout.X_AXIS);
settingsBox.add(keyAndBarsBox);

label = new JLabel(" Key: ");
keyAndBarsBox.add(label);

keyComboBox = new JComboBox();
for(int i=0;i<chromaticMusicalNotes.length;i++){
keyComboBox.addItem(chromaticMusicalNotes [i]+"");
}//end for i...
//keyComboBox.setEditable(false);
keyAndBarsBox.add(keyComboBox);

label = new JLabel("  Bars: ");
keyAndBarsBox.add(label);

barComboBox = new JComboBox();
for(int i=1;i<maximumNumberOfBars+1;i++){
barComboBox.addItem(i+"");
}//end for i...
keyAndBarsBox.add(barComboBox);
settingsBox.add(new JLabel("  "));


Box octaveBox = new Box(BoxLayout.X_AXIS);
settingsBox.add(octaveBox);

label = new JLabel(" Tonic Octave: ");
octaveBox.add(label);

tonicOctaveComboBox = new JComboBox();
for(int i=2;i<9;i++){
tonicOctaveComboBox.addItem(i+"");
}//end for i...
//tonicOctaveComboBox.addItemListener(this);
tonicOctaveComboBox.addActionListener(this);
tonicOctaveComboBox.setActionCommand("tonicoctave");
octaveBox.add(tonicOctaveComboBox);

label = new JLabel("  Octave Range: ");
octaveBox.add(label);

octaveRangeComboBox = new JComboBox();
for(int i=1;i<4;i++){
octaveRangeComboBox.addItem(i+"");
}//end for i...
//octaveRangeComboBox.addItemListener(this);
octaveRangeComboBox.addActionListener(this);
octaveRangeComboBox.setActionCommand("octaverange");
octaveBox.add(octaveRangeComboBox);
settingsBox.add(new JLabel("  "));

Box instrumentBox = new Box(BoxLayout.X_AXIS);
settingsBox.add(instrumentBox);

label = new JLabel(" Instrument: ");
instrumentBox.add(label);

instrumentComboBox = new JComboBox();
instrumentComboBox.addItem("Keyboard");
instrumentBox.add(instrumentComboBox);
settingsBox.add(new JLabel("  "));

label = new JLabel(" Meter: ");
instrumentBox.add(label);

meterComboBox = new JComboBox();
meterComboBox.addItem("4/4");
instrumentBox.add(meterComboBox);
settingsBox.add(new JLabel("  "));


Box buttonsBox = new Box(BoxLayout.X_AXIS);
settingsBox.add(buttonsBox);

generateButton = new JButton("Generate");
generateButton.setActionCommand("generate");
generateButton.addActionListener(this);
buttonsBox.add(generateButton);
buttonsBox.add(new JLabel("      "));

previewButton = new JButton("Preview");
previewButton.setActionCommand("preview");
previewButton.setEnabled(false);
previewButton.addActionListener(this);
buttonsBox.add(previewButton);
buttonsBox.add(new JLabel("      "));

stopButton = new JButton("Stop");
stopButton.setActionCommand("stop");
stopButton.addActionListener(this);
stopButton.setEnabled(false);
buttonsBox.add(stopButton);
buttonsBox.add(new JLabel("      "));

settingsBox.add(new JLabel("  "));

Box controlBox = new Box(BoxLayout.Y_AXIS);
functionsBox.add(controlBox);

label = new JLabel("Volume:					                                       ");
controlBox.add(label);

volumeSlider = new JSlider(JSlider.HORIZONTAL,minimumVolume,maximumVolume,initVolume);
volumeSlider.setMajorTickSpacing(2);
volumeSlider.setMinorTickSpacing(1);
volumeSlider.setPaintLabels(true); 
volumeSlider.setSnapToTicks(true);
controlBox.add(volumeSlider);
volumeSlider.addChangeListener(this); 

label = new JLabel("Tempo:                                                                           ");
controlBox.add(label);


tempoSlider = new JSlider(JSlider.HORIZONTAL,minimumTempo,maximumTempo,initTempo);
int tickValue = 150;
tempoSlider.setMajorTickSpacing(tickValue);
tempoSlider.setPaintLabels(true); 

// Retrieve current table
Dictionary tempoLabels = tempoSlider.getLabelTable();
//Dictionary tempoLabels = new Dictionary();
//System.out.println("tempoLabels:"+tempoLabels.elements());

// Set at desired positions
tempoLabels.put(new Integer(tempoSlider.getMinimum()), new JLabel("fastest"));
tempoLabels.put(new Integer(tempoSlider.getMinimum()+(1*tickValue)), new JLabel("very fast"));
tempoLabels.put(new Integer(tempoSlider.getMinimum()+(2*tickValue)), new JLabel("fast"));
tempoLabels.put(new Integer(tempoSlider.getMinimum()+(3*tickValue)), new JLabel("mid"));
tempoLabels.put(new Integer(tempoSlider.getMinimum()+(4*tickValue)), new JLabel("slow"));
tempoLabels.put(new Integer(tempoSlider.getMinimum()+(5*tickValue)), new JLabel("very slow"));
tempoLabels.put(new Integer(tempoSlider.getMinimum()+(6*tickValue)), new JLabel("slowest"));
    

tempoSlider.setLabelTable(tempoLabels);

controlBox.add(tempoSlider);
tempoSlider.addChangeListener(this); 

label = new JLabel("Density:                                                                           ");
controlBox.add(label);

densitySlider = new JSlider(JSlider.HORIZONTAL,minimumDensity,maximumDensity,initDensity);
densitySlider.setMajorTickSpacing(10);
densitySlider.setPaintLabels(true); 
densitySlider.setSnapToTicks(true);
controlBox.add(densitySlider);
densitySlider.addChangeListener(this); 

label = new JLabel("Humanize:                                                                           ");
controlBox.add(label);

humanizeSlider = new JSlider(JSlider.HORIZONTAL,minimumHumanize,maximumHumanize,initHumanize);
humanizeSlider.setMajorTickSpacing(1);
humanizeSlider.setPaintLabels(true); 
humanizeSlider.setSnapToTicks(true);
controlBox.add(humanizeSlider);
humanizeSlider.addChangeListener(this); 

//loading the default melody line...
Vector tempVector =  (Vector)deserializer("default melody.mel");
//System.out.println("Deserialized tempVector: "+tempVector); 
loadMelodyLine(tempVector);


}//end constructor

public void sequencerCreator(){


for(int i=0;i<maximumNumberOfBars*16;i++){
sequencerVector.add(new JTextField(""));
sequencerBox.add((JTextField)sequencerVector.get(i));
JTextField tempTF = (JTextField)sequencerVector.get(i);
tempTF.setEditable(false);

if(i<4 ||(i>7 && i<12)||(i>15 && i<20)||(i>23 && i<28)){
tempTF.setBackground(Color.LIGHT_GRAY);
}//end if...
}//end for i

}//end method sequencerCreator

public void clearSequencer(){
sequencerVector.clear();
sequencerBox.remove(1);
}//end method clear sequencer

public void actionPerformed(ActionEvent ae){

String takeAction = (String)ae.getActionCommand();

if(takeAction.equals("generate")){
System.out.println("Generate button pressed");

String chosenKey = keyComboBox.getSelectedItem().toString();
System.out.println("chosenKey: "+chosenKey);
selectedScaleNote = chosenKey;


String nBars = barComboBox.getSelectedItem().toString();
int n = Integer.parseInt(nBars );
numberOfBars =n;
System.out.println("numberOfBars: "+numberOfBars);

String tonicOctaveStr = tonicOctaveComboBox.getSelectedItem().toString();
int n2 = Integer.parseInt(tonicOctaveStr);
tonicOctaveValue =n2;
System.out.println("tonicOctaveValue: "+tonicOctaveValue);

String octaveRangeStr = octaveRangeComboBox.getSelectedItem().toString();
int n3 = Integer.parseInt(octaveRangeStr);
octaveRangeValue =n3;
System.out.println("octaveRangeValue: "+octaveRangeValue);

String instrumentStr = instrumentComboBox.getSelectedItem().toString();
selectedInstrument = instrumentStr;
System.out.println("selectedInstrument: "+selectedInstrument);

String meterStr = meterComboBox.getSelectedItem().toString();
selectedMeter = meterStr;
System.out.println("selectedMeter: "+selectedMeter);

majorScalesCreator();
strMelody  = melodiesGenerator();
previewButton.setEnabled(true);
printMenu.setEnabled(true);
}//end if...


if(takeAction.equals("major")){
selectedScaleType = "major";
System.out.println("selectedScaleType "+selectedScaleType );
}//end if...


if(takeAction.equals("preview")){
System.out.println("takeAction "+takeAction);

Thread curThread = Thread.currentThread(); 
System.out.println("curThread::: "+curThread.getName());
curThread.setPriority(Thread.NORM_PRIORITY);

stopButton.setEnabled(true);
getSliderValues();

previewMelody(strMelody);


}//end if...


if(takeAction.equals("stop")){
StopPreview stop = new StopPreview();
stop.start();
stopPreview = true;
System.out.println("takeAction "+takeAction);

}//end if...

if(takeAction.equals("tonicoctave")){
//octaveRangeComboBox 
//String selectedTonicOctave = (String)ie.tonicOctaveComboBox.getSelectedItem();
octaveRangeChecker();
}//end if...

if(takeAction.equals("octaverange")){
String selectedOctaveRange = tonicOctaveComboBox.getSelectedItem().toString();
octaveRangeValue = Integer.parseInt(selectedOctaveRange);
}//end if...

}//end method actionPerformed


public void stateChanged(ChangeEvent ce){
JSlider js = (JSlider)ce.getSource();
//System.out.println("js  "+ce.toString());
getSliderValues();

}//stateChanged


public void getSliderValues(){
gainValue = volumeSlider.getValue();
//System.out.println("gainValue:  "+gainValue);

selectedTempo = (long)tempoSlider.getValue();
//System.out.println("selectedTempo:  "+selectedTempo);

density = densitySlider.getValue();
//System.out.println("density:  "+density);

humanizeValue = humanizeSlider.getValue();
//System.out.println("humanizeValue:  "+humanizeValue);
}//end method

public void itemStateChanged(ItemEvent ie){


}//end method itemStateChanged


//method...
//method...
public void previewMelody(String melodyToPreview){
System.out.println("\n Previewing Melody: "+melodyToPreview+" ");

int sequencerIndex = 0;
boolean test =true;

NoteBeingPlayed p = new NoteBeingPlayed(sequencerIndex,true);
System.out.println("p: "+p);
p.setPriority(Thread.MAX_PRIORITY);
p.start();


//play back the audio clips [musical notes]
StringTokenizer noteAudioClip = new StringTokenizer(melodyToPreview);
while (noteAudioClip.hasMoreTokens()) {

String notePlaying = noteAudioClip.nextToken();
System.out.println("notePlaying: "+notePlaying);


String filename = notePlaying+".wav";
//System.out.println("filename: "+filename);


Clip newClip = loadAudioClips(filename);
//System.out.println("newClip "+newClip);

//System.out.println("notePlayin: "+notePlaying);
getSliderValues();
gainControl = (FloatControl)newClip.getControl(FloatControl.Type.MASTER_GAIN);
System.out.println("gainControl_1: "+gainControl);


// '%' limits size to humanizeValue:
randomHumaniser = new Random();
int humanizeValue2 = randomHumaniser.nextInt() % humanizeValue;
System.out.println("humanizeValue2: "+humanizeValue2);

int resultantGain = humanizeValue2+gainValue;
System.out.println("resultantGain: "+resultantGain);

gainControl.setValue(resultantGain);
System.out.println("gainControl_2: "+gainControl);

Thread curThread = Thread.currentThread(); 
curThread.setPriority(Thread.MIN_PRIORITY);
curThread.interrupt();

/*
//NoteBeingPlayed(int playingNoteIndex, boolean playingNoteColor)
NoteBeingPlayed p = new NoteBeingPlayed(sequencerIndex,true);
System.out.println("p: "+p);
p.setPriority(Thread.MAX_PRIORITY);
p.start();
*/

newClip.start();
tempo(selectedTempo);

/*p = new NoteBeingPlayed(sequencerIndex,false);
System.out.println("p: "+p);
p.setPriority(Thread.MAX_PRIORITY);
p.start();
*/
sequencerIndex = sequencerIndex +1;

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

}//end class


public JTextArea saveMelodyAsText(){

JTextArea saveAsTextTA = new JTextArea();
saveAsTextTA.setLineWrap(true); 
saveAsTextTA.setRows(50); 
saveAsTextTA.setWrapStyleWord(true); 
 
saveAsTextTA.append("\nMelody Line: "+strMelody); 
saveAsTextTA.append("\nNumber Of Bars: "+numberOfBars); 
saveAsTextTA.append("\nScale Note: "+selectedScaleNote); 
saveAsTextTA.append("\nScale Type: "+selectedScaleType); 
saveAsTextTA.append("\nTonic Octave Value: "+tonicOctaveValue); 
saveAsTextTA.append("\nOctave Range Value: "+octaveRangeValue); 
saveAsTextTA.append("\nInstrument: "+selectedInstrument); 
saveAsTextTA.append("\nMeter: "+selectedMeter); 
saveAsTextTA.append("\nVolume: "+gainValue); 
saveAsTextTA.append("\nHumanize Value: "+humanizeValue); 
saveAsTextTA.append("\nDensity: "+density); 
saveAsTextTA.append("\nTempo: "+selectedTempo); 

return saveAsTextTA;
}//end method loadMelodyLine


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
System.out.println("\n Gx major scale notes: "+Gx_major_scale[i]+" ");
}//end for i...

}//end method majorScalesCreator...



public void octaveRangeChecker(){
String selectedTonicOctave = tonicOctaveComboBox.getSelectedItem().toString();
System.out.println("\n selectedTonicOctave: "+selectedTonicOctave+" ");
tonicOctaveValue = Integer.parseInt(selectedTonicOctave);

if(selectedTonicOctave.equals("7") && octaveRangeComboBox.getItemCount()!=0){
octaveRangeComboBox.removeAllItems();
for(int i=1;i<3;i++){
octaveRangeComboBox.addItem(i+"");
}//end for i...
}//end if

if(selectedTonicOctave.equals("8") && octaveRangeComboBox.getItemCount()!=0){
octaveRangeComboBox.removeAllItems();
octaveRangeComboBox.addItem("1");
}//end if

int n = Integer.parseInt(selectedTonicOctave);
if(n<7 && octaveRangeComboBox.getItemCount()!=0){
octaveRangeComboBox.removeAllItems();
for(int i=1;i<4;i++){
octaveRangeComboBox.addItem(i+"");
}//end for i...
}//end if

}//end method octaveRangeChecker


public String melodiesGenerator(){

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

//calculate number of rests
numberOfRests = (100 - density)/10;

String melodyNotesAndRests [] = new String[selectedScaleNoteAndType.length+numberOfRests];

for(int i = 0; i<selectedScaleNoteAndType.length; i++){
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

//reset the sequencer...
for(int i =0; i<maximumNumberOfBars*16; i++){
JTextField tempTF = (JTextField)sequencerVector.get(i);
tempTF.setEditable(false);
tempTF.setText("");
}//end for i

int octaveRand = 0;
Random rand2 = new Random();

for(int i =0; i<numberOfBars*16; i++){
     
//get the octave of the note
octaveRand = Math.abs(rand2.nextInt() % (octaveRangeValue));
System.out.println("\n octaveRand: "+octaveRand+" ");

System.out.println("\n tonicOctaveValue: "+tonicOctaveValue+" ");
int noteOctave = octaveRand + tonicOctaveValue;
System.out.println("\n noteOctave: "+noteOctave+" ");

// Create a random number generator,
// '%' limits size to melodyNotesAndRests.lenght:
melody_note = Math.abs(rand.nextInt() % melodyNotesAndRests.length);

//this is where the sequencer is updated
JTextField tempTF = (JTextField)sequencerVector.get(i);
tempTF.setEditable(false);
if(melodyNotesAndRests [melody_note].equals("_")){
tempTF.setText(melodyNotesAndRests [melody_note]);
}//end if...
else{
tempTF.setText(melodyNotesAndRests [melody_note]+noteOctave);
}//end else...

tempTF.setFont(new Font("Tahoma", Font.BOLD,11));

if(melodyNotesAndRests [melody_note].equals("_")){
barNotes = barNotes + melodyNotesAndRests [melody_note]+" ";
}//end if...
else{
barNotes = barNotes + melodyNotesAndRests [melody_note]+noteOctave+" ";
}//end else...

}//end for i

melodies = barNotes;
barNotes = "";
System.out.println("\n Generated Melody: "+melodies+" ");

return melodies; 
}//end method melodiesGenerator....



public class displayHTML extends JFrame{

public displayHTML(String str){
super("Contents");

try {
        File fileStr = new File(str);
        URL url = fileStr.toURL();
        System.out.println("URL ="+url);       
        JEditorPane editorPane = new JEditorPane(url);
        editorPane.setEditable(false);
        
        getContentPane().add(new JScrollPane(editorPane), BorderLayout.CENTER);
     } catch (IOException e) {
     System.out.println("Error1 "+e);
   }//end catch...

setSize(Toolkit.getDefaultToolkit().getScreenSize());//set window size to fullscreen...
setVisible(true);

}//end constructor  

}//end class displayHTML 

//???????
public void saveSettingsOnExit(){
String msg = "Do you really want to exit?";

//create a confirmation dialog message...YES_NO_CANCEL
JOptionPane exitOptionPane = new JOptionPane();

int returnValue = JOptionPane.YES_OPTION;

while(returnValue!= JOptionPane.NO_OPTION){

returnValue = exitOptionPane.showConfirmDialog(this, msg,"Exiting Program!",JOptionPane.YES_NO_OPTION);

if(returnValue == JOptionPane.YES_OPTION){
//save and backup database...

System.exit(0);
}//end if...
else if (returnValue == JOptionPane.NO_OPTION){
//Do not exit
setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
}//else...
}//end while saveSettingsOnExit...

}//end method...


/**
* An inner class for melody file type filtering
*/

// this is an inner class for file filtering
public class MelodyFileFormats extends javax.swing.filechooser.FileFilter {
public String fileFormat ="";

public MelodyFileFormats(String fileFormat2){
fileFormat = fileFormat2;
}//end constructor

public boolean accept(File file) {
String filename = file.getName();
//System.out.println("filename:"+filename); 

return filename.endsWith(fileFormat);
}
public String getDescription() {
return "*"+fileFormat;
}
}//end class MelodyFileFormats


public Vector saveMelodyLine(){
Vector melodyVector = new Vector();

//save the sequencer settings...0
melodyVector.add(sequencerVector);

//save the melody line...1
melodyVector.add(strMelody);

//save number of bars...2
melodyVector.add(numberOfBars+"");

//save number of rests...3
melodyVector.add(numberOfRests+"");

//save selected Scale Note...4
melodyVector.add(selectedScaleNote);

//save selected Scale type...5
melodyVector.add(selectedScaleType);

//save tonic Octave Value...6
melodyVector.add(tonicOctaveValue+"");

//save octave Range Value...7
melodyVector.add(octaveRangeValue+"");

//save selected Instrument...8
melodyVector.add(selectedInstrument);

//save selected Meter...9
melodyVector.add(selectedMeter);

//save gain Value...10
melodyVector.add(gainValue+"");

//save humanize Value...11
melodyVector.add(humanizeValue+"");

//save density...12
melodyVector.add(density+"");

//save selectedTempo...13 [long]
melodyVector.add(selectedTempo+"");

return melodyVector;
}//end method saveMelodyLine


//load melody line...
public void loadMelodyLine(Vector melodyVector){

//load the sequencer settings...0
Vector tempVector = (Vector)melodyVector.get(0);

//update the sequencer...
for(int i =0; i<maximumNumberOfBars*16; i++){
JTextField tempTF = (JTextField)tempVector.get(i);
tempTF.setEditable(false);

JTextField tempTF2 = (JTextField)sequencerVector.get(i);
tempTF2.setText(tempTF.getText());
tempTF2.setFont(new Font("Tahoma", Font.BOLD,11));
tempTF2.setEditable(false);

//tempTF.getText();
//System.out.println("tempTF.getText(): "+tempTF.getText());
}//end for i


//load the melody line...1
strMelody = (String)melodyVector.get(1);

//load number of bars...2
numberOfBars = Integer.parseInt(melodyVector.get(2).toString());
barComboBox.setSelectedItem(numberOfBars+""); 

//load number of rests...3
numberOfRests = Integer.parseInt(melodyVector.get(3).toString());


//load selected Scale Note...4
selectedScaleNote = (String)melodyVector.get(4);
keyComboBox.setSelectedItem(selectedScaleNote); 

//load selected Scale type...5
selectedScaleType = (String)melodyVector.get(5);
majorScale.setSelected(true);

//load tonic Octave Value...6
tonicOctaveValue = Integer.parseInt(melodyVector.get(6).toString());
tonicOctaveComboBox.setSelectedItem(tonicOctaveValue+""); 

octaveRangeChecker();

//load octave Range Value...7
octaveRangeValue = Integer.parseInt(melodyVector.get(7).toString());
octaveRangeComboBox.setSelectedItem(octaveRangeValue+""); 


//load selected Instrument...8
selectedInstrument = (String)melodyVector.get(8);
instrumentComboBox.setSelectedItem(selectedInstrument); 


//load selected Meter...9
selectedMeter = (String)melodyVector.get(9);
meterComboBox.setSelectedItem(selectedMeter); 


//load gain Value...10
gainValue = Integer.parseInt(melodyVector.get(10).toString());
volumeSlider.setValue(gainValue);

//load humanize Value...11
humanizeValue = Integer.parseInt(melodyVector.get(11).toString());
humanizeSlider.setValue(humanizeValue);

//load density...12
density = Integer.parseInt(melodyVector.get(12).toString());
densitySlider.setValue(density);

//load selectedTempo...13
selectedTempo = Long.parseLong(melodyVector.get(13).toString());
tempoSlider.setValue((int)selectedTempo);

previewButton.setEnabled(true);
}//end method loadMelodyLine

//thread class for indicating the note being played on the sequencer
class NoteBeingPlayed extends Thread {
int index = 0;
boolean setColor = true; 

public NoteBeingPlayed(int playingNoteIndex, boolean playingNoteColor) {
index = playingNoteIndex;
setColor = playingNoteColor; 

Thread curThread = Thread.currentThread(); 
//curThread.setPriority(Thread.MIN_PRIORITY);
try{
curThread.yield(); 
}catch(Exception e){}//end catch...

System.out.println("curThread: "+curThread);
}//end constructor...
 
public void run() {

JTextField tempTF = (JTextField)sequencerVector.get(index);
defaultColor = tempTF.getBackground();

if(setColor){
//the playing note is identified by a green background
tempTF.setBackground(Color.GREEN);
System.out.println("Run is Running! - Green");         
}else{
//reset the default color
tempTF.setBackground(defaultColor);
System.out.println("Run is Running! - Default color");         
}//end else

}//end method run

}//end class NoteBeingPlayed


//thread class for stopping preview
class StopPreview extends Thread {

StopPreview(){
}//end constructor
 
public void run() {
Thread curThread = Thread.currentThread(); 
curThread = null;
}//end run method
}//end class StopPreview 
 
//printing method...
public void startPrinting(){
PrinterJob pjob = PrinterJob.getPrinterJob();

PageFormat pf = pjob.defaultPage();
pjob.setPrintable(this, pf);

try {
if (pjob.printDialog()) {
pjob.print();
}//end if
} catch (PrinterException e) {}//end catch
}//end method startPrinting... 


public int print(Graphics g, PageFormat pageFormat, int pageIndex) {
    if (pageIndex > 0) {
      return(NO_SUCH_PAGE);
    }else{ 
      //if(pageIndex ==0){
      Graphics2D g2d = (Graphics2D)g;
      g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
      Font normalFont = new Font ("serif", Font.PLAIN, 12);
      Font boldFont = new Font ("serif", Font.BOLD, 12);

   g2d.setFont (normalFont);
   g2d.drawString ("Melody Line: "+strMelody, 30, 30);
   g2d.drawString ("Number Of Bars: "+numberOfBars, 30, 40);
   g2d.drawString ("Scale Note: "+selectedScaleNote, 30, 50);
   g2d.drawString ("Scale Type: "+selectedScaleType, 30, 60);
   g2d.drawString ("Tonic Octave Value: "+tonicOctaveValue, 30, 70);
   g2d.drawString ("Octave Range Value: "+octaveRangeValue, 30, 80);
   g2d.drawString ("Instrument: "+selectedInstrument, 30, 90);
   g2d.drawString ("Meter: "+selectedMeter,30,100);
   g2d.drawString ("Volume: "+gainValue,30,110);
   g2d.drawString ("Humanize Value: "+humanizeValue,30,120);
   g2d.drawString ("Density: "+density,30,130);
   g2d.drawString ("Tempo: "+selectedTempo,30,140);
   //}//end if...
return(PAGE_EXISTS);
    }
}//end method print

}//end class MelodyRandomizerFrame

//create a serializing method...
public void serializer(Object objectToSerialize, String fileNameStr){
File fileName = new File(fileNameStr);
try{
ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileName));
out.reset();
out.writeObject(objectToSerialize);
out.flush();
out.close();
}//end try
catch(Exception e){
System.out.println("Error "+e);
//successfulSerialization = false;
JOptionPane.showMessageDialog(this, e+"!","Error!",JOptionPane.ERROR_MESSAGE);
}//end catch...
}//end serializer method... 


//create a deserializing method...
public Object deserializer(String fileNameStr){
File fileName = new File(fileNameStr);
System.out.println("fileName:"+fileName); 
Object obj = null;
try{
ObjectInputStream in = new ObjectInputStream(new FileInputStream(fileName)); 
obj = in.readObject();
}//end try
catch(Exception e){
System.out.println("Error "+e);

//successfulDeserialization = false;
JOptionPane.showMessageDialog(this, e+"!","Error!",JOptionPane.ERROR_MESSAGE);

}//end catch...
return obj;
}//end deserializer method...



public static void main(String args[]){
//choosing Look and Feel...
//"com.sun.java.swing.plaf.gtk.GTKLookAndFeel"
//"javax.swing.plaf.metal.MetalLookAndFeel" --default...
//"com.sun.java.swing.plaf.windows.WindowsLookAndFeel" 
//"com.sun.java.swing.plaf.motif.MotifLookAndFeel" 
//UIManager.getCrossPlatformLookAndFeelClassName()

System.setProperty("Quaqua.TabbedPane.design","jaguar");

try {
      //UIManager.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsLookAndFeel");
      //UIManager.setLookAndFeel("com.sun.java.swing.plaf.motif.MotifLookAndFeel");
      //UIManager.setLookAndFeel(QuaquaManager.getLookAndFeelClassName());
javax.swing.UIManager.setLookAndFeel("com.birosoft.liquid.LiquidLookAndFeel");
com.birosoft.liquid.LiquidLookAndFeel.setLiquidDecorations(true);
          
} catch(Exception e) {
      System.out.println("Error setting Java LAF: " + e);
}//end catch...



new MelodyRandomizerDesktop();
}//end method main


}//end class MelodyRandomizerDesktop
