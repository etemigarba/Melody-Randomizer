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

/**
* WalkingBible is simple application software, which helps in memorizing the scriptures of the Bible
* with the use of illustrations (Images). That is, three vital elements of scripture memorization are used: 
* reference, passage (text) and illustration. 
* @version 1.00 December, 2004 
* @author E J Garba [Copyright(c) 2004]
* @E J Garba
*/

public class WalkingBibleDesktop extends JWindow implements Serializable{
private String [] interfaceString; 
private String currentLanguageCodeStr = "en";
private Color frameBackground = new Color(185,185,185);
private boolean successfulSerialization = true;
private boolean successfulDeserialization = true;  
private String chosenDatabaseFileName = "";
private WalkingBible wb;
private String currentUser = "";
private String currentLanguage = "ENG";
private String selectedTranslation = "NIV";

private Vector dailyRevisionVector = new Vector();//contains all the verses scheduled for daily review.
private Vector dailyVerseVector = new Vector(); //contains info about aparticular verse 
private Vector weeklyRevisionVector = new Vector();//contains all the verses scheduled for weekly review.
private Vector monthlyRevisionVector = new Vector();//contains all the verses scheduled for monthly review.
//contains the "rowIndex"es from the daily/weekly/monthlyRevisionVector;
//intended for today's review.
private Vector todaysVerseReviewVector = new Vector();

private Properties userDatabaseFileNameRecord = new Properties();
private Vector personalNoteVector = new Vector();
private Vector interfaceCustomizerVector = new Vector();
private WalkingBible walkingBibleInit;
private String languageCode = "";
private String localeStr = "";

public WalkingBibleDesktop(){

//get the current language locale...
localeStr = Locale.getDefault().toString();
System.out.println("localeStr = "+localeStr);
StringTokenizer st = new StringTokenizer(localeStr,"_");
languageCode = st.nextToken();
System.out.println("LanguageCode = "+languageCode);

//load(deserialize) the interface customizer vector...
if(deserializer(languageCode+"_icdb.vec")!=null){
interfaceCustomizerVector = (Vector)deserializer(languageCode+"_icdb.vec");
System.out.println("interfaceCustomizerVector = "+interfaceCustomizerVector); 
}//end if...
else{
interfaceCustomizerVector = (Vector)deserializer("en_icdb.vec");
System.out.println("interfaceCustomizerVector = "+interfaceCustomizerVector); 
}//end else...


interfaceString = new String[interfaceCustomizerVector.size()];

for(int i=0; i<interfaceCustomizerVector.size();i++){
//interfaceString[i] = interfaceCustomizerVector.get(i).toString().toUpperCase();  
interfaceString[i] = interfaceCustomizerVector.get(i).toString();  
System.out.println("interfaceString ["+i+"] = "+interfaceString[i]); 

}//end for...



setSize(Toolkit.getDefaultToolkit().getScreenSize());//set window size to fullscreen...
setVisible(true);
validate();
toFront();
//setCursor(new Cursor(Cursor.CROSSHAIR_CURSOR));
windowInit();
setBackground(Color.GRAY);
//setBackground(Color.WHITE);

repaint();

//initializes the appl. and check the user info...
walkingBibleInit = new WalkingBible();

wb = new WalkingBible(interfaceString[71]);
wb.toFront();

}//end WalkingBibleDesktop constructor... 


public WalkingBibleDesktop(String arg1, String arg2){
}// end constructor...2 WalkingBibleDesktop


//create an image for the window desktop...
public void paint(Graphics g){
/*
// Get the size of the screen
Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
// Determine the new location of the window
int w = getSize().width;
int h = getSize().height;
Image img = Toolkit.getDefaultToolkit().getImage("yosemite.jpg");  
g.drawImage(img,0,0,w,h,this);
*/
}//end method paint


public class WalkingBible extends JFrame implements ActionListener, ItemListener,Serializable{

// Create a border
EmptyBorder emptyBorder = (EmptyBorder)BorderFactory.createEmptyBorder();
LineBorder lineBorder = (LineBorder)BorderFactory.createLineBorder(Color.black);
EtchedBorder etchedBorder = (EtchedBorder)BorderFactory.createEtchedBorder();
BevelBorder raisedBevelBorder = (BevelBorder)BorderFactory.createBevelBorder(BevelBorder.RAISED, Color.LIGHT_GRAY,Color.BLACK);
BevelBorder loweredBevelBorder = (BevelBorder)BorderFactory.createLoweredBevelBorder();

private JButton practicePadButton; 
private JButton personalNoteButton;
private JRadioButton mansOpinionRadioButton;
private JRadioButton topicRadioButton;
private JRadioButton verseSummaryRadioButton; 
private List topicsList; 
protected JTree  topicsTree = null;
protected DefaultTreeModel topicsTreeModel = null;
protected JTree  booksTree = null;
protected DefaultTreeModel booksTreeModel = null;
protected boolean selectByTopics = true;
protected boolean selectByTopicsPrint = true;
protected JTabbedPane sectionsTabbedPane; 
protected JTextArea mansOpinionTextArea;
protected DefaultTreeCellRenderer renderer = null;

private ImageIcon godsOpionImageIcon; 
private JLabel godsOpinionImageLabel; 
private JTabbedPane godsTextPictureTabbedPane; 
private JTextArea godsOpinionTextArea; 
boolean firstTimeRunning = true;
private JPanel godsPicturePanel = new JPanel();
private JPanel godsTextPanel = new JPanel();
private JPanel referencePanel = new JPanel();
private JPanel mansTextPanel = new JPanel();


private JLabel referenceLabel; 
private JLabel verseSummaryLabel; 

private ArrayList userNameArrayList; 
private ArrayList userPasswordArrayList; 
private JOptionPane welcomeLoginOptionPane = new JOptionPane();
private JDialog welcomeLoginDialog = new JDialog(); 
private JPanel welcomeLoginPanel = new JPanel(); 
private JPanel dialogPanel; 
boolean userCleared = false;
boolean loginAgain = true;
boolean createAccountAgain = false;


private Properties userNamePasswordRecord = new Properties();
private Set userLoginInfo;

private JTextField referenceTextField;
 

private String todaysVerseReviewIndex = "0";
private String todayReviewTopicCode = "";
private String todayReviewTopic = "";
private String todayReviewBookCode = "0";
private String todayReviewBook = "";
private String todayReviewChapterVerse = "";
private String todayReviewMansOpinion = "";
private String todayReviewImage = "";
private String todayReviewVerseSummary = "";


private Date startTimeDate = null;
private long startTimeLong = 0;

private JButton acceptVerseButton;
private boolean insert = true;

private boolean firstTime = true;
private int reviewLevel = 1; // there are three review levels: 1-daily; 2-weekly; 3-monthly

private JTextArea practicePadTextArea;
private boolean stopPracticePadThread = false;
private String todayReviewText = "";
private boolean correctionByPhrase = false;

// Create a list that allows adds and removes
private DefaultListModel printListModel = new DefaultListModel();
private JList printList = new JList(printListModel);
private Vector printTextVector = new Vector();
private Vector printReferenceVector = new Vector();
private Vector printImageVector = new Vector();
private Vector printMansOpinionVector = new Vector();
private Vector printReviewDateVector = new Vector();
private Vector printTopicVector = new Vector();
private Vector tempDatabase = new Vector();

private boolean continuePrinting = false;

private  MenuItem whiteOnGreen;
private  MenuItem whiteOnBlue;
private  MenuItem redOnWhite;
private  MenuItem blackOnYellow;
private  MenuItem blackOnMagenta;
private  MenuItem blackOnPink;

private String rightClickedComponent;

private TreePath lastPathVisited = null;
private int lastRowVisited = 0;

private boolean verseIsAccepted = false;
private JButton addReviewButton;

private boolean resetTimer = false;
private boolean startTiming = false;

private int personalNoteDatabaseIndex =0; 

private JTextArea personalNoteTextArea;

private double lastLinePosition = 0;

private JMenuItem  printMenu;
 
private boolean reviewComplete = false;

private JCheckBoxMenuItem  confirmVerse;

private String userInfoFileName = "userInfo.pwd";

private boolean userAlreadyExist = false;

private JButton chooseDatabaseButton;
private JButton createAccountButton;
private JButton deleteAccountButton;
private int returnValue = 1;
private Iterator itr; 
private String userName = null;
private String userPassword = null;
private Object userNameArray []; 
private Object userPasswordArray []; 
private String pwd = null;
private boolean remain = false;
private JComboBox userNameComboBox;
private JPasswordField  passwordField; 

private JTextArea godsOpinionTAReview;

Thread runner;


//private String newUserName = null;

//Declare an attribute name.
// An attribute name is an object that extends AttributedCharacterIterator.Attribute.
// Author's note: A more appropriate name would be AttributedCharacterIterator.AttributeName
    
final AttributedCharacterIterator.Attribute colorText = new AttributedCharacterIterator.Attribute("COLOR") {};

//****** database*************
private String [] topicsString; 
/*private String [] topicsString = {
            "Temptation",//0
            "Happiness",//1
            "Trials"//2
            };
*/

//the books of the Bible  
private String [] booksString;
/*
private String [] booksString = {
            "Genesis",//0
            "Exodus",//1
            "Leviticus"//2
            };
*/

//complete database...
private String [][] database;
/*private String database [][]= {
//{"topic code_0 ","book code_1","chapter:verse_2","text_3","verse summary_4","man's opinion_5","image filename_6"},
{"0","0","002:12","Thy shall, not worship; stones and trees.","temp","why me?","runner.jpg"},//0
{"0","2","001:2","stand for the hour, is at; hand.","hope","no way!","flower.jpg"},//1
{"0","1","131:12","in all things, be standfast; and be strong.","withstand","i can't","sand.jpg"},//2
{"1","0","001:2","rejoice for your, salvation: is near.","happy","no need","cliff.jpg"},//3
{"1","1","033:7","be happy in all; things and, situations.","hope","no reason","yosemite.jpg"},//4
{"2","2","013:7","in all, trials bless, the Lord.","trying","quit!","smokey.jpg"},//5
{"2","0","001:4","trying ur; faith is, paramount.","keep up","oh no!","shed.jpg"}//6
};//end of database
*/

//create a default record...
private String selectedRowIndex = "";
private String selectedTopicCode = "";
private String selectedTopic = "";
private String selectedBookCode = "";
private String selectedBook = "";
private String selectedChapterVerse = "";
private String selectedText = "";
private String selectedVerseSummary = "";
private String selectedMansOpinion = "";
private String selectedImage = "";

private int bookIndex = 0;
      

//Constructor...1 WalkingBible
public WalkingBible (String applicationName){
super (applicationName);

// Show tool tips immediately 
ToolTipManager.sharedInstance().setInitialDelay(0); 


//load the topicsVector...
Vector temp1 = (Vector)deserializer(languageCode.toLowerCase()+"_topicsVector.vec");
if(temp1 == null){
System.out.println("topicsVector loaded! "+temp1);
temp1 = (Vector)deserializer("en_topicsVector.vec");
topicsString  = new String[temp1.size()];
for(int i=0; i<temp1.size();i++){
topicsString[i]= temp1.get(i)+"";
}//end for...
}//end if...
else{
System.out.println("topicsVector loaded! "+temp1);
topicsString  = new String[temp1.size()];
for(int i=0; i<temp1.size();i++){
topicsString[i]= temp1.get(i)+"";
}//end for...
}//end else...

//load the booksVector...
Vector temp = (Vector)deserializer(languageCode.toLowerCase()+"_"+selectedTranslation.toLowerCase()+"_booksVector.vec");
if(temp == null){
temp = (Vector)deserializer("en_niv_booksVector.vec");
System.out.println("English NIV books vector loaded! "+temp);
booksString  = new String[temp.size()];
for(int i=0; i<temp.size();i++){
booksString[i]= temp.get(i)+"";
}//end for...
}//end if...
else{
System.out.println(languageCode.toLowerCase()+" books Vector loaded! "+temp);
booksString  = new String[temp.size()];
for(int i=0; i<temp.size();i++){
booksString[i]= temp.get(i)+"";
}//end for...
}//end else...


//load the database...
loadDatabaseFileName(currentUser); 
System.out.println("databaseVector loaded! "+tempDatabase);
database = new String[tempDatabase.size()][7];

for(int i=0; i<tempDatabase.size();i++){
for(int j=0;j<7;j++){
database[i][j]= ((Vector)tempDatabase.get(i)).get(j)+""; 

System.out.println("database"+database[i][j]);
//getting the cell value from vector of vectors...
//String elementString = ((Vector)tempDatabase.get(i)).get(j)+""; 
}//end for...
}//end for...


//create a default record...
selectedRowIndex = "0";
selectedTopicCode = database [0][0];
selectedTopic = " ";
selectedBookCode = database [0][1];
selectedBook = "Genesis";
selectedChapterVerse = database [0][2];
selectedText = database [0][3];
selectedVerseSummary = database [0][4];
selectedMansOpinion = database [0][5];
selectedImage = database [0][6];
//selectedTranslation = "NIV";
bookIndex = 0;

//*** Menu Bar Components *******
JMenuBar mBar = new JMenuBar();
mBar.setBackground(frameBackground);
setJMenuBar(mBar);

//Vector interfaceCustomizerVector 
//JMenu mFile = new JMenu(interfaceCustomizerVector.get(0).toString());
JMenu mFile = new JMenu(interfaceString[32]);
mFile.setBackground(frameBackground);
mBar.add(mFile);

JMenu mEdit = new JMenu(interfaceString[33]);
mEdit.setBackground(frameBackground);
mBar.add(mEdit);


JMenu mOptions = new JMenu(interfaceString[34]);
mOptions.setBackground(frameBackground);
mBar.add(mOptions);

JMenu mHelp = new JMenu(interfaceString[7]);
//mBar.setHelpMenu(mHelp);
mHelp.setBackground(frameBackground);
mBar.add(mHelp);


//*** Menu Item Components & Action Listeners *******
JMenuItem  saveSettings = new JMenuItem(interfaceString[35],KeyEvent.VK_S);
saveSettings.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));
saveSettings.setBackground(frameBackground);
mFile.add(saveSettings);
saveSettings.addActionListener(this);
saveSettings.setActionCommand("savesettings");


JMenuItem  backupSettings = new JMenuItem(interfaceString[36],KeyEvent.VK_B);
backupSettings.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_B, ActionEvent.CTRL_MASK));
backupSettings.setBackground(frameBackground);
backupSettings.addActionListener(this);
backupSettings.setActionCommand("backup");
mFile.add(backupSettings);


JMenuItem  restoreSettings = new JMenuItem(interfaceString[37],KeyEvent.VK_R);
restoreSettings.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, ActionEvent.CTRL_MASK));
restoreSettings.setBackground(frameBackground);
restoreSettings.addActionListener(this);
restoreSettings.setActionCommand("restore");
mFile.add(restoreSettings);

printMenu = new JMenuItem(interfaceString[38]+"...",KeyEvent.VK_P);
printMenu.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, ActionEvent.CTRL_MASK));
printMenu.setBackground(frameBackground);
mFile.add(printMenu);
printMenu.addActionListener(this);
printMenu.setActionCommand("printmain");
printMenu.setEnabled(false);

mFile.add(new JSeparator());

JMenuItem  exit = new JMenuItem(interfaceString[39],KeyEvent.VK_X);
exit.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
exit.setBackground(frameBackground);
mFile.add(exit);
exit.addActionListener(this);
exit.setActionCommand("exit");


JMenuItem  copyMenuItem = new JMenuItem(interfaceString[50],KeyEvent.VK_C);
copyMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, ActionEvent.CTRL_MASK));
copyMenuItem.setBackground(frameBackground);
mEdit.add(copyMenuItem);
copyMenuItem.addActionListener(this);
copyMenuItem.setActionCommand("copy");

JMenuItem  selectAll = new JMenuItem(interfaceString[53],KeyEvent.VK_A);
selectAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.CTRL_MASK));
selectAll.setBackground(frameBackground);
mEdit.add(selectAll);
selectAll.addActionListener(this);
selectAll.setActionCommand("selectall");


JMenuItem  searchVerse = new JMenuItem(interfaceString[54],KeyEvent.VK_S);
searchVerse.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, ActionEvent.CTRL_MASK));
searchVerse.setBackground(frameBackground);
mEdit.add(searchVerse);
searchVerse.addActionListener(this);
searchVerse.setActionCommand("searchverse");


confirmVerse = new JCheckBoxMenuItem(interfaceString[66],true);
confirmVerse.setMnemonic(KeyEvent.VK_C);
confirmVerse.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, ActionEvent.CTRL_MASK));
confirmVerse.setBackground(frameBackground);
mOptions.add(confirmVerse);
confirmVerse.addItemListener(this); 


JMenuItem  contents = new JMenuItem(interfaceString[67],KeyEvent.VK_C);
contents.setAccelerator(KeyStroke.getKeyStroke("F1"));
contents.setBackground(frameBackground);
mHelp.add(contents);
contents.addActionListener(this);
contents.setActionCommand("contents");


JMenuItem  faqs = new JMenuItem(interfaceString[69],KeyEvent.VK_F);
faqs.setAccelerator(KeyStroke.getKeyStroke("F2"));
faqs.setBackground(frameBackground);
faqs.addActionListener(this);
faqs.setActionCommand("faqs");
mHelp.add(faqs);

JMenuItem  hotKeys = new JMenuItem(interfaceString[68],KeyEvent.VK_K);
hotKeys.setBackground(frameBackground);
hotKeys.addActionListener(this);
hotKeys.setActionCommand("hotkeys");
mHelp.add(hotKeys);


mHelp.add(new JSeparator());

JMenuItem  about = new JMenuItem(interfaceString[70]+"...");
about.setBackground(frameBackground);
about.addActionListener(this);
about.setActionCommand("about");
mHelp.add(about);


//****** Tabbed Panes ********
sectionsTabbedPane = new JTabbedPane();
sectionsTabbedPane.addTab(interfaceString[76],new TopicsSelect());
sectionsTabbedPane.addTab(interfaceString[87],new VervesRevision());
//sectionsTabbedPane.addTab("Schedules ",new Schedules());
sectionsTabbedPane.addTab(interfaceString[139]+" ",new PrintCards());
getContentPane().add(sectionsTabbedPane);
//sectionsTabbedPane.setSelectedIndex(2);
//repaint();
//sectionsTabbedPane.setSelectedIndex(0);
//repaint();


//**** Frame Settings ***************
//setLayout(null);
//setFont(new Font("Dialog",Font.BOLD,16));
setSize (580,540);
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
//setBackground(Color.LIGHT_GRAY);
setBackground(frameBackground);
//frameInit();
repaint();

Image img = Toolkit.getDefaultToolkit().getImage("walkingBible.jpg");  
setIconImage(img); 

//setFrameIcon(new ImageIcon(img));


WindowListener windowCloser = new WindowAdapter (){
public void windowClosing (WindowEvent we){
saveSettingsOnExit();
}// end windowClosing
};//end WindowAdapter
this.addWindowListener(windowCloser);

//load personalNoteVector...
if((Vector)deserializer(currentUser+"_pnv.vec") != null){
personalNoteVector = (Vector)deserializer(currentUser+"_pnv.vec");
}//end if...
else{
//initialize the personalNoteVector
for(int i=0;i<database.length;i++){
personalNoteVector.add("");
System.out.println("personalNoteVector"+personalNoteVector);
}//end for(i)
}//end else...

}//end constructor...1 WalkingBible


//Constructor...2 WalkingBible
public WalkingBible(){
//display the user identification dialog
userIdentification();
System.out.println("\n Current User: "+currentUser);
System.out.println("Selected Translation: "+selectedTranslation);
}//end Constructor...2 WalkingBible


//Constructor...3 WalkingBible
public WalkingBible(String arg1, String arg2){
Image img = Toolkit.getDefaultToolkit().getImage("walkingBible.jpg");  
setIconImage(img); 
System.out.println("constructor...3");
}//end Constructor...3 WalkingBible



public void itemStateChanged(ItemEvent ie){

//enable the deleteAccountButton
Object defaultUserNameObj = userNameComboBox.getSelectedItem();
String defaultUserNameString = defaultUserNameObj.toString(); 
System.out.println("defaultUserNameString: "+defaultUserNameString);
if(defaultUserNameString.equals("Administrator")||defaultUserNameString.equals("Guest")){
//welcomeLoginDialog.dispose();
//new WalkingBible();
deleteAccountButton.setEnabled(false);
}//end if...
else{
deleteAccountButton.setEnabled(true);
}//end else...
System.out.println("Item state changed... ");
}//end itemStateChanged method...

//actionPerformed...
public void actionPerformed(ActionEvent ae){

String takeAction = (String)ae.getActionCommand();

if(takeAction.equals("deleteaccount")){
Object defaultUserNameObj = userNameComboBox.getSelectedItem();
String defaultUserNameString = defaultUserNameObj.toString(); 
System.out.println("defaultUserNameString: "+defaultUserNameString);

//create a confirmation dialog message...YES_NO_OPTION
int returnValue = JOptionPane.YES_OPTION;

while(returnValue!= JOptionPane.NO_OPTION){

returnValue = JOptionPane.showConfirmDialog(this,interfaceString[17]+defaultUserNameString+interfaceString[18],interfaceString[16]+"!",JOptionPane.YES_NO_OPTION);

if(returnValue == JOptionPane.YES_OPTION){
//deleting...
Box deleteAccountBox = new Box(BoxLayout.Y_AXIS);
deleteAccountBox.add(new JLabel(interfaceString[19]+defaultUserNameString+"\"")); 
deleteAccountBox.add(new JLabel(interfaceString[20])); 
deleteAccountBox.add(new JLabel("  ")); 

JPasswordField pwdField = new JPasswordField();
deleteAccountBox.add(pwdField);

String pwdString = userNamePasswordRecord.getProperty(defaultUserNameString);

int returnValue2 = JOptionPane.showConfirmDialog(this , deleteAccountBox,interfaceString[16]+"!",JOptionPane.OK_CANCEL_OPTION);
System.out.println("returnValue "+returnValue);
if(returnValue2 == 2 || returnValue2 == -1){//ie CANCEL_OPTION
returnValue = JOptionPane.NO_OPTION;
}//end if...
if(returnValue2 == 0){
System.out.println("pwdString "+pwdString);
String str = new String(pwdField.getPassword());
System.out.println("pwdField.getPassword() "+str);

if(pwdString.equals(str)){
//call load...
loadDatabaseFileName(defaultUserNameString);

File deleteFile = new File(defaultUserNameString+"_"+selectedTranslation+"_"+"drv.vec");
System.out.println("deleteFile "+deleteFile);
deleteFile.delete();

deleteFile = new File(defaultUserNameString+"_"+selectedTranslation+"_"+"wrv.vec");
System.out.println("deleteFile "+deleteFile);
deleteFile.delete();

deleteFile = new File(defaultUserNameString+"_"+selectedTranslation+"_"+"mrv.vec");
System.out.println("deleteFile "+deleteFile);
deleteFile.delete();

deleteFile = new File(defaultUserNameString+"_pnv.vec");
System.out.println("deleteFile "+deleteFile);
deleteFile.delete();

userNamePasswordRecord.remove(defaultUserNameString);
System.out.println("userNamePasswordRecord "+userNamePasswordRecord);
//serialize the modified record...
serializer(userNamePasswordRecord,userInfoFileName);
userNameComboBox.removeItem(defaultUserNameString);
//new WalkingBible();

JOptionPane.showMessageDialog(this, interfaceString[24]+"!",interfaceString[23]+"!",JOptionPane.PLAIN_MESSAGE);
returnValue = JOptionPane.NO_OPTION;
}//end if...
else{
JOptionPane.showMessageDialog(this, interfaceString[22]+"!",interfaceString[21]+"!",JOptionPane.ERROR_MESSAGE);
}//end else...
}//end if...

}//end if...
else if (returnValue == JOptionPane.NO_OPTION){
//Do not delete...
}//else...
}//end while...
System.out.println("takeAction "+takeAction);
}//end if...

if(takeAction.equals("backup")){
//&&&&&&&&&&
JPanel backupPanel = new JPanel();
String str = interfaceString[41]+"\n"+interfaceString[42]+"\n"+interfaceString[43];
JTextArea backupTextArea = new JTextArea(str);
backupTextArea.setEditable(false);
backupTextArea.setBackground(new Color(204,204,204));
backupTextArea.setFont(new Font("Tahoma",Font.PLAIN,12));
backupPanel.add(backupTextArea);

JComboBox backupComboBox = new JComboBox();
File[] roots = File.listRoots();
for (int k=0; k < roots.length; k++){
backupComboBox.addItem(roots[k].toString());
System.out.println("Root drive: "+roots[k]);
}
backupPanel.add(backupComboBox); 

//create a confirmation dialog message...YES_NO_OPTION
int returnValue = JOptionPane.YES_OPTION;

while(returnValue!= JOptionPane.NO_OPTION){

returnValue = JOptionPane.showConfirmDialog(this,backupPanel,interfaceString[36]+"!",JOptionPane.YES_NO_OPTION);

if(returnValue == JOptionPane.YES_OPTION){
//back up settings...
//save (serialize) the settings...
serializer(dailyRevisionVector,backupComboBox.getSelectedItem()+currentUser+"_"+selectedTranslation+"_"+"drv.vec");
serializer(weeklyRevisionVector,backupComboBox.getSelectedItem()+currentUser+"_"+selectedTranslation+"_"+"wrv.vec");
serializer(monthlyRevisionVector,backupComboBox.getSelectedItem()+currentUser+"_"+selectedTranslation+"_"+"mrv.vec");

if(successfulSerialization){
JOptionPane.showMessageDialog(this, interfaceString[44]+"!",interfaceString[36]+"!",JOptionPane.PLAIN_MESSAGE);
}//end if...
else{
JOptionPane.showMessageDialog(this, interfaceString[45]+"!",interfaceString[36]+"!",JOptionPane.PLAIN_MESSAGE);
successfulSerialization = true;
}//end if...

returnValue = JOptionPane.NO_OPTION;
}//end if...
else if (returnValue == JOptionPane.NO_OPTION){
//Do not back up settings...

}//else...
}//end while...


System.out.println("takeAction = "+takeAction); 
}//end if...

if(takeAction.equals("restore")){

//&&&&&&&&&&
JPanel restorePanel = new JPanel();
String str = interfaceString[46]+"\n"+interfaceString[47];
JTextArea restoreTextArea = new JTextArea(str);
restoreTextArea.setEditable(false);
restoreTextArea.setBackground(new Color(204,204,204));
restoreTextArea.setFont(new Font("Tahoma",Font.PLAIN,12));
restorePanel.add(restoreTextArea);

JComboBox restoreComboBox = new JComboBox();
File[] roots = File.listRoots();
for (int k=0; k < roots.length; k++){
restoreComboBox.addItem(roots[k].toString()+"");
System.out.println("Root drive: "+roots[k]);
}
restorePanel.add(restoreComboBox); 

//create a confirmation dialog message...YES_NO_OPTION
int returnValue = JOptionPane.YES_OPTION;

while(returnValue!= JOptionPane.NO_OPTION){

returnValue = JOptionPane.showConfirmDialog(this,restorePanel,interfaceString[37]+"!",JOptionPane.YES_NO_OPTION);

if(returnValue == JOptionPane.YES_OPTION){
//restore settings...

if((Vector)deserializer(restoreComboBox.getSelectedItem()+currentUser+"_"+selectedTranslation+"_"+"drv.vec") !=null){
dailyRevisionVector = (Vector)deserializer(restoreComboBox.getSelectedItem()+currentUser+"_"+selectedTranslation+"_"+"drv.vec");
}//end if...
else{
successfulDeserialization = false;
}//end else...

if((Vector)deserializer(restoreComboBox.getSelectedItem()+currentUser+"_"+selectedTranslation+"_"+"wrv.vec") !=null){
weeklyRevisionVector = (Vector)deserializer(restoreComboBox.getSelectedItem()+currentUser+"_"+selectedTranslation+"_"+"wrv.vec");
}//end if...
else{
successfulDeserialization = false;
}//end else...

if((Vector)deserializer(restoreComboBox.getSelectedItem()+currentUser+"_"+selectedTranslation+"_"+"mrv.vec") !=null){
monthlyRevisionVector = (Vector)deserializer(restoreComboBox.getSelectedItem()+currentUser+"_"+selectedTranslation+"_"+"mrv.vec");
}//end if...
else{
successfulDeserialization = false;
}//end else...


if(successfulDeserialization){
JOptionPane.showMessageDialog(this, interfaceString[48]+"!",interfaceString[37]+"!",JOptionPane.PLAIN_MESSAGE);
}//end if...
else{
JOptionPane.showMessageDialog(this, interfaceString[49]+"!",interfaceString[37]+"!",JOptionPane.PLAIN_MESSAGE);
successfulDeserialization = true;
}//end if...

returnValue = JOptionPane.NO_OPTION;
}//end if...
else if (returnValue == JOptionPane.NO_OPTION){
//Do not restore settings...

}//else...
}//end while...

System.out.println("takeAction = "+takeAction); 
}//end if...


//*****
if(takeAction.equals("searchverse")){

//wb.toBack();
new SearchVerse();
//wb.toBack();

System.out.println("takeAction = "+takeAction);
}//end if...


if(takeAction.equals("savesettings")){
//save (serialize) the settings...
serializer(dailyRevisionVector,currentUser+"_"+selectedTranslation+"_"+"drv.vec");
serializer(weeklyRevisionVector,currentUser+"_"+selectedTranslation+"_"+"wrv.vec");
serializer(monthlyRevisionVector,currentUser+"_"+selectedTranslation+"_"+"mrv.vec");

JOptionPane.showMessageDialog(this, interfaceString[40]+"!",interfaceString[35]+"!",JOptionPane.PLAIN_MESSAGE);

System.out.println("takeAction = "+takeAction);
}//end if...


if(takeAction.equals("exit")){
saveSettingsOnExit();
}//end if

//display the create account dialog...
if(takeAction.equals("createaccount")){
System.out.println("takeAction"+takeAction); 


//welcomeLoginDialog.dispose();
//welcomeLoginDialog.setVisible(false);
createAccountDialog();
//new WalkingBible(); 
welcomeLoginPanel.removeAll();
welcomeLoginPanel.repaint();
reLoadUserAccountsInfo();
userNameComboBox.setSelectedItem(currentUser);
welcomeLoginPanel.repaint();
welcomeLoginOptionPane.repaint();

//welcomeLoginPanel.add(new JLabel("changes...")); 

}//end if...


//Object source = ae.getSource();
//System.out.println("source = "+source);

//System.out.println("takeAction = "+takeAction);


if(takeAction.equals("printmain")){
continuePrinting = true;
PrintCards pCards = new PrintCards("printing cards");
pCards.printNow();
   System.out.println("takeAction"+takeAction); 
}//end if


if(takeAction.equals("contents")||takeAction.equals("help")){
   System.out.println("takeAction"+takeAction); 
new displayHTML("contents.htm");
}//end if...


if(takeAction.equals("faqs")){
   System.out.println("takeAction"+takeAction); 
new displayHTML("faqs.htm");
}//end if...

if(takeAction.equals("hotkeys")){
   System.out.println("takeAction"+takeAction); 
new displayHTML("hotkeys.htm");
}//end if...


if(takeAction.equals("about")){
   System.out.println("takeAction"+takeAction); 

JPanel aboutPanel = new JPanel();
String str = interfaceString[71]+"\n"+interfaceString[72]+":  www.walkingbible.com\n"+interfaceString[73]+"\n"+interfaceString[74]+"\n"+interfaceString[156]+"\n"+interfaceString[157]+"\n"+interfaceString[75];
JTextArea aboutTextArea = new JTextArea(str);
aboutTextArea.setEditable(false);
aboutTextArea.setBackground(Color.LIGHT_GRAY);
aboutTextArea.setFont(new Font("Tahoma",Font.PLAIN,12));
aboutPanel.add(aboutTextArea);
JOptionPane.showMessageDialog(this,aboutPanel,interfaceString[70]+" "+interfaceString[71],JOptionPane.PLAIN_MESSAGE);
}//end if...



if(takeAction.equals("choosedatabase")){

chosenDatabaseFileName = loadDatabaseFile(this, interfaceString[6]+"...", ".\\", "*_db.vec");
System.out.println("chosenDatabaseFileName: "+chosenDatabaseFileName); 

System.out.println("takeAction: "+takeAction); 
}//end if...


if(takeAction.equals(interfaceString[50])){
//godsTextPictureTabbedPane.setSelectedIndex(0);

int index = sectionsTabbedPane.getSelectedIndex();

if(index == 0){
godsOpinionTextArea.requestFocus();
godsOpinionTextArea.copy();
}//end if...
else{
godsOpinionTAReview.requestFocus();
godsOpinionTAReview.copy();
}//end else...  


 System.out.println("takeAction"+takeAction); 
}//end if...

if(takeAction.equals("selectall")){

int index = sectionsTabbedPane.getSelectedIndex();

if(index == 0){
godsOpinionTextArea.requestFocus();
godsOpinionTextArea.selectAll();  
}//end if...
else{
godsOpinionTAReview.requestFocus();
godsOpinionTAReview.selectAll();
}//end else...  

   System.out.println("takeAction"+takeAction); 
}//end if...

System.out.println("takeAction"+takeAction); 


}//end actionPerformed 

//???????
public void saveSettingsOnExit(){
String msg = "";

if(reviewComplete){
msg = interfaceString[144]+"\n"+interfaceString[145]+"!";
}//end if...
else{
msg = interfaceString[144]+"\n"+interfaceString[146]+"!";
}//end else...

//create a confirmation dialog message...YES_NO_CANCEL
int returnValue = JOptionPane.YES_OPTION;

while(returnValue!= JOptionPane.NO_OPTION){

returnValue = JOptionPane.showConfirmDialog(this, msg,interfaceString[143]+"!",JOptionPane.YES_NO_OPTION);

if(returnValue == JOptionPane.YES_OPTION){
//save (serialize) the changes, then exit
serializer(dailyRevisionVector,currentUser+"_"+selectedTranslation+"_"+"drv.vec");
serializer(weeklyRevisionVector,currentUser+"_"+selectedTranslation+"_"+"wrv.vec");
serializer(monthlyRevisionVector,currentUser+"_"+selectedTranslation+"_"+"mrv.vec");

//serializer(wb,currentUser+"_"+selectedTranslation+".rev");
System.exit(0);
}//end if...
else if (returnValue == JOptionPane.NO_OPTION){
//Do not exit
setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
}//else...
}//end while saveSettingsOnExit...

}//end method...



//******

public void userIdentification(){


//logon as a registered user...
userCleared = true;
welcomeLoginDialog();

}//end method userIdentification


//*******Welcome/Login Dialog ********
public void welcomeLoginDialog(){

welcomeLoginPanel = new JPanel();
//load user accounts info...
loadUserAccountsInfo();

ImageIcon img = new ImageIcon("walkingbible.jpg");
//returnValue = 0, if OK_OPTION
returnValue = welcomeLoginOptionPane.showConfirmDialog(walkingBibleInit , welcomeLoginPanel,interfaceString[25],JOptionPane.OK_CANCEL_OPTION);

System.out.println("returnValue "+returnValue);

if(returnValue == 2){//ie CANCEL_OPTION
System.exit(0);
}//end if...

if(returnValue == 0 || returnValue == -1){
pwd = new String(passwordField.getPassword());
System.out.println("Password: "+pwd);

String userNameStr = new String((String)userNameComboBox.getSelectedItem());
System.out.println("User Name: "+userNameStr);

currentUser = userNameStr;
System.out.println("currentUser "+currentUser);


for(int i =0; i<userNameArray.length; i++){
if(userNameStr.equals(userNameArray[i])){
if(pwd.equals(userPasswordArray[i]) ){
loginAgain = false;
//call verse revision status dialog...
welcomeLoginDialog.dispose();
//congratuationDialog(userNameStr);
revisionStatusDialog(userNameStr);
}//end if...
else{
loginAgain = true;
}//end else...
}//end if...
}//end for

if(loginAgain == true){
//show the message dialog...
JOptionPane.showMessageDialog(this, interfaceString[15]+"!",interfaceString[14]+"!",JOptionPane.ERROR_MESSAGE);
welcomeLoginDialog.dispose();
new WalkingBible();
}//end if...
}//end if...

//}//end while...


}//end welcomeLoginDialog 

//%%%%%%%%
public void loadUserAccountsInfo(){

Box loginBox = new Box(BoxLayout.Y_AXIS);
welcomeLoginPanel.add(loginBox); 

Box userNameLabelBox = new Box(BoxLayout.X_AXIS);
//userNameLabelBox.add(new JLabel(interfaceString[2]+"                "));
//userNameLabelBox.add(new JLabel("                           "));
//userNameLabelBox.add(new JLabel("                           "));
loginBox.add(userNameLabelBox);

userNameComboBox = new JComboBox(); 
userNameComboBox.addItemListener(this);
userNameLabelBox.add(new JLabel(interfaceString[2]+" "));

userNameLabelBox.add(userNameComboBox);

loginBox.add(userNameLabelBox);

loginBox.add(new JLabel("  "));
Box passwordLabelBox = new Box(BoxLayout.X_AXIS);
passwordLabelBox.add(new JLabel(interfaceString[3]+" "));
//passwordLabelBox.add(new JLabel("                           "));
//passwordLabelBox.add(new JLabel("                           "));
loginBox.add(passwordLabelBox);
passwordField = new JPasswordField(18);
passwordLabelBox.add(passwordField);
loginBox.add(passwordLabelBox);
passwordField.setToolTipText(interfaceString[134]+"!"); 
loginBox.add(new JLabel("  "));

Box alignBox = new Box(BoxLayout.X_AXIS);
loginBox.add(alignBox);

createAccountButton = new JButton(interfaceString[0]);
createAccountButton.addActionListener(this);
createAccountButton.setActionCommand("createaccount");
alignBox.add(createAccountButton); 

//alignBox = new Box(BoxLayout.X_AXIS);
//loginBox.add(alignBox);

deleteAccountButton = new JButton(interfaceString[124]);
deleteAccountButton.addActionListener(this);
deleteAccountButton.setEnabled(false);
deleteAccountButton.setActionCommand("deleteaccount");
alignBox.add(deleteAccountButton); 


//deserialize old userinfo...
if((Properties)deserializer(userInfoFileName) != null){
userNamePasswordRecord = (Properties)deserializer(userInfoFileName);
System.out.println("userNamePasswordRecord after deserialization: "+userNamePasswordRecord);
}//end if...
else{
userNamePasswordRecord.put("Guest","g");
userNamePasswordRecord.put("Administrator","a");
serializer(userNamePasswordRecord,userInfoFileName);
}//end else...


//show the user names and their passwords in a hashtable
userLoginInfo = userNamePasswordRecord.keySet();//set-view of keys
itr = userLoginInfo.iterator(); 
userName = null;
userPassword = null;
userNameArrayList = new ArrayList(); 
userPasswordArrayList = new ArrayList(); 


//create user name options for the welcome login dialog
while(itr.hasNext()){
userName = (String)itr.next();
userPassword = (String)userNamePasswordRecord.getProperty(userName);
System.out.println("User Name:"+userName+" User Password: "+userPassword );
userNameComboBox.addItem(userName);
userNameArrayList.add(userName);
userPasswordArrayList.add(userPassword);
}//end while...

//enable the deleteAccountButton
Object defaultUserNameObj = userNameComboBox.getItemAt(0);
String defaultUserNameString = defaultUserNameObj.toString(); 

if(defaultUserNameString.equals("Administrator")||defaultUserNameString.equals("Guest")){
deleteAccountButton.setEnabled(false);
}//end if...
else{
deleteAccountButton.setEnabled(true);
}//end else...

userNameArray = new Object[userNameArrayList.size()];
userNameArray = userNameArrayList.toArray(); 

userPasswordArray = new Object[userPasswordArrayList.size()];
userPasswordArray = userPasswordArrayList.toArray(); 

pwd = null;
remain = false;
}//end method loadUserAccountsInfo...


//item state changed...
//public void itemStateChanged(ItemEvent ie){
//}//enditemStateChanged method...

//relaod loadUserAccountsInfo, incase a new account was just created....
public void reLoadUserAccountsInfo(){
userNameComboBox = new JComboBox();
loadUserAccountsInfo();
}//end method reLoadUserAccountsInfo...


//
public void loadDatabaseFileName(String currentUser){

//load user database file info...
if((Properties)deserializer("userDatabaseFileNameRecord.rec") !=null ){
Properties tempRecord = (Properties)deserializer("userDatabaseFileNameRecord.rec");
System.out.println("\ntempRecord "+tempRecord+"\n");
if(tempRecord.containsKey(currentUser)){
String dbFileName = tempRecord.getProperty(currentUser);
System.out.println("\ndbFileName "+dbFileName+"\n");
tempDatabase = (Vector)deserializer(dbFileName);

StringTokenizer st = new StringTokenizer(dbFileName,"_.");
currentLanguageCodeStr = st.nextToken();
System.out.println("currentLanguageCodeStr***: "+currentLanguageCodeStr); 
selectedTranslation = st.nextToken().toUpperCase(); 
System.out.println("selectedTranslation***: "+selectedTranslation); 
}//end if...
else{
tempDatabase = (Vector)deserializer("en_niv_db.vec");
}//end else...
}//end if...
else{
tempDatabase = (Vector)deserializer("en_niv_db.vec");
}//end else...

System.out.println("tempDatabase "+tempDatabase);

}//end loadDatabaseFileName...

//******* Create verse revision status dialog ************
public void revisionStatusDialog(String user){

loadDatabaseFileName(user);

//load the previous review session...
if((Vector)deserializer(user+"_"+selectedTranslation+"_"+"drv.vec") !=null){
dailyRevisionVector = (Vector)deserializer(user+"_"+selectedTranslation+"_"+"drv.vec");
}//end if...

if((Vector)deserializer(user+"_"+selectedTranslation+"_"+"wrv.vec") !=null){
weeklyRevisionVector = (Vector)deserializer(user+"_"+selectedTranslation+"_"+"wrv.vec");
}//end if...

if((Vector)deserializer(user+"_"+selectedTranslation+"_"+"mrv.vec") !=null){
monthlyRevisionVector = (Vector)deserializer(user+"_"+selectedTranslation+"_"+"mrv.vec");
}//end if...


String dateStr = todaysDate(true);

JPanel revisionStatusPanel = new JPanel();

Box revisionStatusBox = new Box(BoxLayout.Y_AXIS);
revisionStatusPanel.add(revisionStatusBox);

JTextArea revisionStatusTextArea = new JTextArea(8,30); 
revisionStatusBox.add(revisionStatusTextArea);
revisionStatusTextArea.setText(dateStr);
revisionStatusTextArea.append("\n\n"+interfaceString[26]+" "+user+"!\n"+interfaceString[27]+":"); 
revisionStatusTextArea.append("\n"+dailyRevisionVector.size()+" "+interfaceString[28]); 
revisionStatusTextArea.append("\n"+weeklyRevisionVector.size()+" "+interfaceString[29]); 
revisionStatusTextArea.append("\n"+monthlyRevisionVector.size()+" "+interfaceString[30]); 
//revisionStatusTextArea.append("\n\n Verse blessing of the day"); 

revisionStatusTextArea.setEditable(false);    
revisionStatusTextArea.setWrapStyleWord(true);
revisionStatusTextArea.setLineWrap(true);  

revisionStatusTextArea.setBackground(new Color(110,110,110));
revisionStatusTextArea.setForeground(new Color(255,255,255));
revisionStatusTextArea.setFont(new Font("Tahoma",Font.PLAIN,12));

 // Set the border
revisionStatusTextArea.setBorder(raisedBevelBorder);

JOptionPane.showMessageDialog(this,revisionStatusPanel,interfaceString[31],JOptionPane.PLAIN_MESSAGE);

}// end revisionStatusDialog...

//********* create today's date object ******************
public String todaysDate(boolean FULL){

Date tDate = new Date();
String dateString = null;
DateFormat dFormat; 
SimpleDateFormat sdf;

if(FULL){
dFormat = DateFormat.getDateInstance(DateFormat.FULL);
dateString = dFormat.format(tDate); 
}//end if...
else{
dFormat = DateFormat.getDateInstance(DateFormat.SHORT);
sdf = new SimpleDateFormat("dd-MM-yyyy"); 
dateString = sdf.format(tDate);
}//end else...


return dateString;
}//end todaysDate...


//*******Create Account Dialog ********
public void createAccountDialog(){
String usrn = null;
String pwd = null;
String cpwd = null;
JPanel createAccountPanel = new JPanel();

Box loginBox = new Box(BoxLayout.Y_AXIS);
createAccountPanel.add(loginBox);

Box userNameLabelBox = new Box(BoxLayout.X_AXIS);
userNameLabelBox.add(new JLabel(interfaceString[2]+" "));
//userNameLabelBox.add(new JLabel("                        "));
//userNameLabelBox.add(new JLabel("                        "));
loginBox.add(userNameLabelBox);
JTextField  userNameField = new JTextField();
userNameLabelBox.add(userNameField);
loginBox.add(userNameLabelBox);

loginBox.add(new JLabel("  "));


Box passwordLabelBox = new Box(BoxLayout.X_AXIS);
passwordLabelBox.add(new JLabel(interfaceString[3]+" "));
//passwordLabelBox.add(new JLabel("                        "));
//passwordLabelBox.add(new JLabel("                        "));
loginBox.add(passwordLabelBox);
JPasswordField  passwordField = new JPasswordField();
//loginBox.add(passwordField);
passwordLabelBox.add(passwordField);
loginBox.add(passwordLabelBox);

loginBox.add(new JLabel("  "));
passwordField.setToolTipText(interfaceString[134]+"!"); 

Box confirmPasswordLabelBox = new Box(BoxLayout.X_AXIS);
confirmPasswordLabelBox.add(new JLabel(interfaceString[4]+" "));
//confirmPasswordLabelBox.add(new JLabel("                 "));
//confirmPasswordLabelBox.add(new JLabel("                 "));
loginBox.add(confirmPasswordLabelBox);
JPasswordField  confirmPasswordField = new JPasswordField();
confirmPasswordLabelBox.add(confirmPasswordField);
loginBox.add(confirmPasswordLabelBox);

confirmPasswordField.setToolTipText(interfaceString[134]+"!"); 

loginBox.add(new JLabel("  "));
Box helpBox = new Box(BoxLayout.X_AXIS);
loginBox.add(helpBox);

chooseDatabaseButton = new JButton("         "+interfaceString[5]+"...      ");
chooseDatabaseButton.setActionCommand("choosedatabase");
chooseDatabaseButton.addActionListener(this);
helpBox.add(chooseDatabaseButton);
  
loginBox.add(new JLabel("  "));
ImageIcon helpImageIcon = new ImageIcon("greenleaf.jpg");
JButton helpButton = new JButton(interfaceString[7]);
helpButton.setMnemonic('B');
helpButton.setActionCommand("help");
helpButton.addActionListener(this);
//***dont delete//helpBox.add(helpButton);

//create a input dialog message...OK_CANCEL
int returnValue = 1;
while(returnValue == 1){


JOptionPane createAccountOptionPane = new JOptionPane();
returnValue = createAccountOptionPane.showConfirmDialog(this, createAccountPanel,interfaceString[1]+"...",JOptionPane.OK_CANCEL_OPTION);

System.out.println("User Name:"+returnValue);

usrn = new String(userNameField.getText());
System.out.println("User Name:"+usrn);

pwd = new String(passwordField.getPassword());
System.out.println("Password:"+pwd);

cpwd = new String(confirmPasswordField.getPassword());
System.out.println("Confirm Password:"+cpwd);


//deserialize old userinfo...
if((Properties)deserializer(userInfoFileName) != null){
userNamePasswordRecord = (Properties)deserializer(userInfoFileName);
System.out.println("userNamePasswordRecord after deserialization: "+userNamePasswordRecord);


//check whether the new user name is used...
//show the user names and their passwords in a hashtable

userLoginInfo = userNamePasswordRecord.keySet();//set-view of keys
Iterator itr = userLoginInfo.iterator(); 
String userName = null;
String userPassword = null;

/*
while(itr.hasNext()){
userName = (String)itr.next();
System.out.println("User Name:"+userName);

if(usrn.equals(userName) && !userAlreadyExist){
userAlreadyExist = true;
}//end if
}//end while...
*/

if(userNamePasswordRecord.containsKey(usrn)){
userAlreadyExist = true;
System.out.println("User name already exist!");
}//end if...

}//end if...
else{
userNamePasswordRecord.put("Guest","g");
userNamePasswordRecord.put("Administrator","a");
serializer(userNamePasswordRecord,userInfoFileName);
}//end else...


if(returnValue == 2){
System.exit(0);
}//end if...

if(!cpwd.equals(pwd) || cpwd.equals("")||pwd.equals("")||usrn.equals("") ||userAlreadyExist||chosenDatabaseFileName.equals("")){
 //show the message dialog...
JOptionPane.showMessageDialog(this, interfaceString[8]+"\n"+interfaceString[9]+"\n"+interfaceString[10],interfaceString[11]+"!",
JOptionPane.ERROR_MESSAGE);
userAlreadyExist = false;
returnValue = 1; 
createAccountAgain = true;
}//end if...
else{
//set the current user string...
currentUser = usrn;
System.out.println("currentUser "+currentUser);

//load old records...
if((Properties)deserializer("userDatabaseFileNameRecord.rec") !=null){
userDatabaseFileNameRecord = (Properties)deserializer("userDatabaseFileNameRecord.rec");
}//end if...

//save the database file name for the current user...
userDatabaseFileNameRecord.put(usrn,chosenDatabaseFileName);
//serialize the record...
serializer(userDatabaseFileNameRecord,"userDatabaseFileNameRecord.rec");
System.out.println("userDatabaseFileNameRecord.rec: "+userDatabaseFileNameRecord);

//add the new user name & password to the "userNamePasswordRecord"
userNamePasswordRecord.put(usrn,cpwd);
System.out.println("userNamePasswordRecord before serialization: "+userNamePasswordRecord);

//serialize the latest userNamePasswordRecord...
serializer(userNamePasswordRecord,userInfoFileName);

createAccountAgain = false;
//returnValue = 1;
//createAccountAgain = true;
}//end else...

//}//end else...


}//end while...

//call the congratulatory dialog message...
congratuationDialog(usrn);

}//end createAccountDialog

//%%%%%%%%%%%%%
//*******Change Account Dialog ********
public void changeAccountDialog(){
String usrn = null;
String pwd = null;
String cpwd = null;
JPanel createAccountPanel = new JPanel();

Box loginBox = new Box(BoxLayout.Y_AXIS);
createAccountPanel.add(loginBox);

Box userNameLabelBox = new Box(BoxLayout.X_AXIS);
userNameLabelBox.add(new JLabel(interfaceString[2]));
userNameLabelBox.add(new JLabel("                     "));
userNameLabelBox.add(new JLabel("                    "));
loginBox.add(userNameLabelBox);
JTextField  userNameField = new JTextField();
loginBox.add(userNameField);
loginBox.add(new JLabel("  "));


Box passwordLabelBox = new Box(BoxLayout.X_AXIS);
passwordLabelBox.add(new JLabel(interfaceString[3]));
passwordLabelBox.add(new JLabel("                      "));
passwordLabelBox.add(new JLabel("                     "));
loginBox.add(passwordLabelBox);
JPasswordField  passwordField = new JPasswordField();
loginBox.add(passwordField);
loginBox.add(new JLabel("  "));
passwordField.setToolTipText(interfaceString[134]+"!"); 

Box confirmPasswordLabelBox = new Box(BoxLayout.X_AXIS);
confirmPasswordLabelBox.add(new JLabel(interfaceString[4]));
confirmPasswordLabelBox.add(new JLabel("             "));
confirmPasswordLabelBox.add(new JLabel("             "));
loginBox.add(confirmPasswordLabelBox);
JPasswordField  confirmPasswordField = new JPasswordField();
loginBox.add(confirmPasswordField);
confirmPasswordField.setToolTipText(interfaceString[134]+"!"); 

loginBox.add(new JLabel("  "));
ImageIcon helpImageIcon = new ImageIcon("greenleaf.jpg");
Box helpBox = new Box(BoxLayout.X_AXIS);
loginBox.add(helpBox);
JButton helpButton = new JButton("                     "+interfaceString[7]+"                  ",helpImageIcon);
helpButton.setMnemonic('B');
helpButton.setActionCommand("help");
//helpBox.add(helpButton);

//create a input dialog message...OK_CANCEL
int returnValue = 1;
while(returnValue == 1){

JOptionPane createAccountOptionPane = new JOptionPane();
returnValue = createAccountOptionPane.showConfirmDialog(this, createAccountPanel,
"Changing user account...",JOptionPane.OK_CANCEL_OPTION);

System.out.println("User Name:"+returnValue);

usrn = new String(userNameField.getText());
System.out.println("User Name:"+usrn);

pwd = new String(passwordField.getPassword());
System.out.println("Password:"+pwd);

cpwd = new String(confirmPasswordField.getPassword());
System.out.println("Confirm Password:"+cpwd);


if(returnValue == 2 ||returnValue == -1){
returnValue = 2; 
}//end if...
else if(!cpwd.equals(pwd) || cpwd.equals("")||pwd.equals("")||usrn.equals("") ){
 //show the message dialog...
JOptionPane.showMessageDialog(this, "Input the passwords/user name again","Passwords/user name violation!",
JOptionPane.ERROR_MESSAGE);
returnValue = 1; 
createAccountAgain = true;
}//end if...
else{

//remove the current user...
userNamePasswordRecord.remove(currentUser);

//set the current user string...
currentUser = usrn;
System.out.println("currentUser "+currentUser);

//add the new user name & password to the "userNamePasswordRecord"
userNamePasswordRecord.put(usrn,cpwd);
System.out.println("userNamePasswordRecord before serialization: "+userNamePasswordRecord);


//serialize the latest userNamePasswordRecord...
serializer(userNamePasswordRecord,userInfoFileName);
createAccountAgain = false;

//display a dialog indicating the need to restart the application, for the changes to take effect...
JOptionPane.showMessageDialog(this, "restart the application, for the changes to take effect...","Restart Application!",
JOptionPane.ERROR_MESSAGE);


}//end else...

}//end while...


}//end changeAccountDialog


// create congratulatory dialog message...
public void congratuationDialog(String newUserName){

JPanel congratulationPanel = new JPanel();

Box allComponentsBox = new Box(BoxLayout.Y_AXIS);
congratulationPanel.add(allComponentsBox);

JTextArea congratulationTextArea = new JTextArea(6,30);
allComponentsBox.add(congratulationTextArea); 
congratulationTextArea.setText(interfaceString[12]+" "+newUserName+"!"); 
congratulationTextArea.append("\n\n"+interfaceString[13]); 
//congratulationTextArea.setResizable(false);
congratulationTextArea.setEditable(false);    
congratulationTextArea.setWrapStyleWord(true);
congratulationTextArea.setLineWrap(true);  

congratulationTextArea.setBackground(new Color(110,110,110));
congratulationTextArea.setForeground(new Color(255,255,255));
congratulationTextArea.setFont(new Font("Tahoma",Font.PLAIN,12));

congratulationTextArea.setBorder(raisedBevelBorder);  


allComponentsBox.add(new JLabel("   ")); 

JOptionPane.showMessageDialog(this,congratulationPanel,interfaceString[12]+"!",JOptionPane.PLAIN_MESSAGE);

}//end congratulatory dialog message...


//SearchVerse class

/**
* This class searches for verse(s) in the main database that meet the search criteria: 
*  - Search for a PARTICULAR word; 
*  - Search for ANY of the words; 
*  - Search for ALL the words.
*/

public class SearchVerse extends Frame implements ActionListener{
private JTextField searchKeywordTF; 
private JButton searchButton;
private List searchResultsList;
private JButton previewVerseButton;
private Vector searchResultsVector;
private int searchCriteria =1;//default:keyword=1, phrase[OR]=2, phrase[AND]=3, exactOrder=4
//constructor SearchVerse...
public SearchVerse(){
super("Search Verse");
//Insets borderMe = new Insets(20,20,20,20);
new Insets(20,20,20,20);

Box allComponentsBox = new Box(BoxLayout.Y_AXIS);
add(allComponentsBox);

allComponentsBox.add(new JLabel("   ")); 
Box leftAlignBox1 = new Box(BoxLayout.X_AXIS);
allComponentsBox.add(leftAlignBox1);
leftAlignBox1.add(new JLabel(interfaceString[55]+"...          ")); 

Box searchBox = new Box(BoxLayout.X_AXIS);
allComponentsBox.add(searchBox);

allComponentsBox.add(new JLabel("   ")); 
searchBox.add(new JLabel("  ")); 
searchKeywordTF = new JTextField();
//searchKeywordTF.setBackground(new Color(110,110,110));
searchKeywordTF.setFont(new Font("Tahoma", Font.BOLD,12));
searchKeywordTF.setBackground(Color.GRAY);
searchKeywordTF.setForeground(Color.WHITE);
searchKeywordTF.setCaretColor(Color.WHITE);
searchBox.add(searchKeywordTF);

searchBox.add(new JLabel("  ")); 
searchButton = new JButton(interfaceString[60]);
searchButton.addActionListener(this);
searchButton.setActionCommand("search");
searchBox.add(searchButton); 
searchBox.add(new JLabel("  ")); 

Box leftAlignBox2 = new Box(BoxLayout.X_AXIS);
allComponentsBox.add(leftAlignBox2);
leftAlignBox2.add(new JLabel(interfaceString[56]+"...                                              ")); 

Box leftAlignBox3 = new Box(BoxLayout.X_AXIS);
allComponentsBox.add(leftAlignBox3);
Box searchCriteriaBox = new Box(BoxLayout.Y_AXIS);
leftAlignBox3.add(searchCriteriaBox);
leftAlignBox3.add(new JLabel("                 "));

JRadioButton searchByKeyword = new JRadioButton(interfaceString[57],true);
searchByKeyword.addActionListener(this);
searchByKeyword.setActionCommand("keyword");
searchByKeyword.setBackground(frameBackground);
searchCriteriaBox.add(searchByKeyword); 

JRadioButton searchByPhraseOr = new JRadioButton(interfaceString[58]);
searchByPhraseOr.addActionListener(this);
searchByPhraseOr.setActionCommand("phraseor");
searchByPhraseOr.setBackground(frameBackground);
searchCriteriaBox.add(searchByPhraseOr); 

JRadioButton searchByPhraseAnd = new JRadioButton(interfaceString[59]);
searchByPhraseAnd.addActionListener(this);
searchByPhraseAnd.setActionCommand("phraseand");
searchByPhraseAnd.setBackground(frameBackground);
searchCriteriaBox.add(searchByPhraseAnd); 

//***
ButtonGroup bg = new ButtonGroup();
bg.add(searchByKeyword);
bg.add(searchByPhraseOr);
bg.add(searchByPhraseAnd);
//***

allComponentsBox.add(new JLabel("                                                                                ")); 

Box leftAlignBox4 = new Box(BoxLayout.X_AXIS);
allComponentsBox.add(leftAlignBox4);
leftAlignBox4.add(new JLabel(interfaceString[61]+"...                                           ")); 

Box leftAlignBox5 = new Box(BoxLayout.X_AXIS);
allComponentsBox.add(leftAlignBox5);
JLabel hint = new JLabel(interfaceString[62]);
hint.setFont(new Font("Tahoma", Font.ITALIC,11));
//hint.setForeground(frameBackground);
leftAlignBox5.add(hint); 


searchResultsList = new List(10);
searchResultsList.setBackground(new Color(220,220,220));
allComponentsBox.add(searchResultsList);

allComponentsBox.add(new JLabel("   ")); 
previewVerseButton = new JButton("Preview Verse");
previewVerseButton.addActionListener(this);
previewVerseButton.setActionCommand("previewverse");
previewVerseButton.setEnabled(false);
//allComponentsBox.add(previewVerseButton);  
 
allComponentsBox.add(new JLabel("   ")); 


//**** Frame Settings ***************
setSize (380,410);
setVisible(true);
setResizable(false);

setBackground(frameBackground);
//setBackground(Color.LIGHT_GRAY);
Image img = Toolkit.getDefaultToolkit().getImage("walkingBible.jpg");  
setIconImage(img); 

WindowListener windowCloser = new WindowAdapter (){
public void windowClosing (WindowEvent we){
setVisible(false);
//System.exit(0);
}// end windowClosing
};//end WindowAdapter
addWindowListener(windowCloser);

}//end constructor SearchVerse...

//>>>>>
public void actionPerformed(ActionEvent ae){
String takeAction = ae.getActionCommand();

if(takeAction.equals("keyword")){
searchCriteria = 1;
System.out.println("searchCriteria = "+searchCriteria);
System.out.println("takeAction = "+takeAction);
}//end if...

if(takeAction.equals("phraseor")){
searchCriteria = 2;
System.out.println("searchCriteria = "+searchCriteria);
System.out.println("takeAction = "+takeAction);
}//end if...

if(takeAction.equals("phraseand")){
searchCriteria = 3;
System.out.println("searchCriteria = "+searchCriteria);
System.out.println("takeAction = "+takeAction);
}//end if...

if(takeAction.equals("search")){

if(searchResultsList.getItemCount()>0){
searchResultsList.removeAll();
}//end if...

switch(searchCriteria){

case 1:
       searchByKeyword();
       System.out.println("takeAction = "+takeAction);
       break;
case 2:
       searchByPhrase();
       System.out.println("takeAction = "+takeAction);
       break;
case 3:
       searchByPhrase();
       System.out.println("takeAction = "+takeAction);
       break;
default:
}//end switch


}//end if...


}//end actionPerformed method...


public void searchByKeyword(){
int resultNumber =0;
searchResultsVector = new Vector();

for(int i=0;i<database.length;i++){
ArrayList tempArrayList = new ArrayList();

String phraseDelimeter = "\n\r,;-:. ";
StringTokenizer st = new StringTokenizer(database[i][3],phraseDelimeter);

System.out.println("st.countTokens() = "+st.countTokens());
while(st.hasMoreTokens()){
tempArrayList.add(st.nextToken().toLowerCase()); 
}//end while...
System.out.println("tempArrayList"+tempArrayList);

Object tempArray[] = tempArrayList.toArray();
Arrays.sort(tempArray);//sort the passage strings...

for(int f = 0; f<tempArray.length;f++){
System.out.println("tempArray = "+tempArray[f]);
}//end for...

System.out.println("searchKeywordTF.getText() "+searchKeywordTF.getText());

int searchResultIndex = Arrays.binarySearch(tempArray,(Object)searchKeywordTF.getText().toLowerCase());
System.out.println("searchResultIndex"+searchResultIndex);

if(searchResultIndex >=0){
searchResultsVector.add(i+""); 
System.out.println("searchResultsVector"+searchResultsVector);

String topic = "";
for(int t=0;t<topicsString.length;t++){

if(database[i][0].equals(t+"")){
topic = topicsString[t];
}//end if...

}//end for...

searchResultsList.add((++resultNumber)+".  "+topic+" -==> "+database[i][4]+" -==> "+database[i][3]); 
searchResultsList.setFont(new Font("Tahoma", Font.PLAIN,12));
System.out.println("searchResultsList"+searchResultsList);
searchResultsList.select(0);
}//end if...
else{
System.out.println("searchResultIndex"+searchResultIndex);
}//end else... 

}// end for(i)...

if(searchResultsList.getItemCount()>0){
JOptionPane.showMessageDialog(this, resultNumber+interfaceString[65],interfaceString[63]+"!",JOptionPane.PLAIN_MESSAGE);
}//end if...
else{
JOptionPane.showMessageDialog(this, interfaceString[64]+"!",interfaceString[63]+"!",JOptionPane.PLAIN_MESSAGE);
}//end else...

}//end searchByKeyword method...

//########
public void searchByPhrase(){
String phraseDelimeter = "\n\r,;-:. ";
int resultNumber =0;
searchResultsVector = new Vector();

for(int i=0;i<database.length;i++){
ArrayList tempArrayList = new ArrayList();
int phrasesFound = 0;
int wordsCountInPhrase = -1;
Vector searchPhraseVector = new Vector();
int searchResultIndex = -1;

StringTokenizer st = new StringTokenizer(database[i][3],phraseDelimeter);

System.out.println("st.countTokens() = "+st.countTokens());

while(st.hasMoreTokens()){
tempArrayList.add(st.nextToken().toLowerCase()); 
}//end while...
System.out.println("tempArrayList"+tempArrayList);

Object tempArray[] = tempArrayList.toArray();
Arrays.sort(tempArray);//sort the passage strings...

for(int f = 0; f<tempArray.length;f++){
System.out.println("tempArray = "+tempArray[f]);
}//end for...

System.out.println("searchKeywordTF.getText() "+searchKeywordTF.getText());

//get the phrase from the searchKeywordTF...
String searchPrase = searchKeywordTF.getText();
StringTokenizer st2 = new StringTokenizer(searchPrase,phraseDelimeter);  

wordsCountInPhrase = st2.countTokens();
System.out.println("st2.countTokens() = "+st2.countTokens());

while(st2.hasMoreTokens()){
searchPhraseVector.add(st2.nextToken().toLowerCase()); 
}//end while...
System.out.println("tempArrayList"+tempArrayList);

for(int p=0;p<wordsCountInPhrase;p++){
searchResultIndex = Arrays.binarySearch(tempArray,searchPhraseVector.get(p));
System.out.println("searchResultIndex = "+searchResultIndex);

if(searchResultIndex >=0){
phrasesFound = phrasesFound +1;
System.out.println("phrasesFound = "+phrasesFound);
}//end if...
}//end for...

if(phrasesFound >=1 && searchCriteria ==2 && wordsCountInPhrase !=0){//search by phrase [OR]
searchResultsVector.add(i+""); 
System.out.println("searchResultsVector"+searchResultsVector);

String topic = "";
for(int t=0;t<topicsString.length;t++){
if(database[i][0].equals(t+"")){
topic = topicsString[t];
}//end if...
}//end for...

searchResultsList.add((++resultNumber)+".  "+topic+" -==> "+database[i][4]+" -==> "+database[i][3]); 
searchResultsList.setFont(new Font("Tahoma", Font.PLAIN,12));
System.out.println("searchResultsList"+searchResultsList);
searchResultsList.select(0);
}//end if...
else if(phrasesFound == wordsCountInPhrase && searchCriteria ==3 && wordsCountInPhrase !=0){//search by phrase [AND]
searchResultsVector.add(i+""); 
System.out.println("searchResultsVector"+searchResultsVector);

String topic = "";
for(int t=0;t<topicsString.length;t++){
if(database[i][0].equals(t+"")){
topic = topicsString[t];
}//end if...
}//end for...

searchResultsList.add((++resultNumber)+".  "+topic+" -==> "+database[i][4]+" -==> "+database[i][3]); 
searchResultsList.setFont(new Font("Tahoma", Font.PLAIN,12));
System.out.println("searchResultsList"+searchResultsList);
searchResultsList.select(0);
}//end if...
else{
System.out.println("searchResultIndex = "+searchResultIndex);
}//end else... 

}// end for(i)...

if(searchResultsList.getItemCount()>0){
JOptionPane.showMessageDialog(this, resultNumber+" verse(s) found","Search Complete!",JOptionPane.PLAIN_MESSAGE);
}//end if...
else{
JOptionPane.showMessageDialog(this, "No verse found!","Search Complete!",JOptionPane.PLAIN_MESSAGE);
}//end else...

}//end searchByPhraseOr method...



}//end class... 



//****** Tabbed Panes classes********
//1...

/**
* The “Verse Selection” section is displayed by default whenever the application is launched. 
* You can preview the available verses by either topics or books. 
* The “topics” tree is a two-level structure: the topic with its corresponding “verse summary”. 
* On the other hand, sixty-six books of the Bible make up the “books” tree, where each book has its reference.
*/

public class TopicsSelect extends JPanel implements ItemListener, ActionListener, MouseListener{

//private PopupMenu topicsTreePopupMenu;  
//private PopupMenu mansOpinionPopupMenu;  
//private PopupMenu godsOpinionPopupMenu;  

//private Menu colorSettings; 

private Box booksBox; 
private Box topicsBox;
private Object[] nodes = new Object[1];
private Box topicsSelectBox = new Box(BoxLayout.X_AXIS); 

private JComboBox selectByComboBox;

transient private StringTokenizer st;

//constructor...1(the initial)
public TopicsSelect(){

//setLayout(new FlowLayout(FlowLayout.LEFT));

setLayout(new BorderLayout());
setBackground(frameBackground);
//add(new JButton("TopicsSelect"));

//topicsSelectBox = new Box(BoxLayout.X_AXIS); 
add(topicsSelectBox);
//add(topicsSelectBox);

//@@@@@@@@

selectByComboBox = new JComboBox();

if(selectByTopics){
selectByComboBox.addItem(interfaceString[78]);
selectByComboBox.addItem(interfaceString[79]);
}//end if...
else{
selectByComboBox.addItem(interfaceString[79]);
selectByComboBox.addItem(interfaceString[78]);
}//end else...

selectByComboBox.addItemListener(this); 


//create the topicsTreePopupMenu
//topicsTreePopupMenu = new PopupMenu();

///colorSettings = new Menu("Color Settings");
//topicsTreePopupMenu.add(colorSettings);

//colorMenuItems(colorSettings);


booksBox = new Box(BoxLayout.Y_AXIS); 
topicsBox = new Box(BoxLayout.Y_AXIS);

topicsSelectBox.add(new JLabel("   ") ); 

//Select by Topics...

if(selectByTopics){
topicsSelectBox.add(topicsBox, BorderLayout.WEST); 
topicsBox.add(new JLabel("  ")); 
Box alignLeftBox = new Box(BoxLayout.X_AXIS);
topicsBox.add(alignLeftBox);
alignLeftBox.add(new JLabel(interfaceString[77]+"...                                                   "));
topicsBox.add(selectByComboBox);

topicsBox.add(new JLabel("  ")); 

//~~~~~topics tree creation starts....
topicsTreeCreator();
//topicsBox.add(new JLabel("  "));
topicsBox.add(new JLabel("  "));

}// end if...

//Select by books...
if(!selectByTopics){
topicsSelectBox.add(booksBox, BorderLayout.WEST); 
booksBox.add(new JLabel("  ")); 
Box alignLeftBox = new Box(BoxLayout.X_AXIS);
booksBox.add(alignLeftBox);
alignLeftBox.add(new JLabel(interfaceString[77]+"...                                                   "));
booksBox.add(selectByComboBox);
//booksBox.add(new JLabel("   ")); 
//booksBox.add(new JLabel("Reference:")); 
//Box referenceBox = new Box(BoxLayout.Y_AXIS);
//booksBox.add(referenceBox);
booksBox.add(new JLabel("   ")); 

//node.setBackground(Color.PINK);  
//~~~~~books tree creation starts...

booksTreeCreator();
//booksBox.add(new JLabel("  ")); 
booksBox.add(new JLabel("  ")); 

}// end if...

///^^^^^^
topicsSelectBox.add(new JLabel("     ") ); 

Box previewBox = new Box(BoxLayout.Y_AXIS); 
topicsSelectBox.add(previewBox , BorderLayout.EAST); 

//long space
//previewBox.add(new JLabel("                                                               "), BorderLayout.EAST); 
previewBox.add(new JLabel("  "), BorderLayout.EAST); 

//mansTextPanel = new JPanel();
godsPicturePanel = new JPanel();
godsTextPanel = new JPanel();

String mansOpionStr = "bad times";
String godsOpionStr = "good times";

//if(firstTimeRunning){
godsOpionImageIcon = new ImageIcon(selectedImage);
godsOpinionImageLabel = new JLabel(godsOpionImageIcon);      
godsPicturePanel.add(godsOpinionImageLabel);

//}//if

System.out.println(firstTimeRunning);

//previewBox.add(new JLabel("   ")); 
Box alignLeftBox = new Box(BoxLayout.X_AXIS);
previewBox.add(alignLeftBox);
alignLeftBox.add(new JLabel(interfaceString[80]+"                                                                          ")); 


mansOpinionTextArea = new JTextArea (); 
mansOpinionTextArea.setMargin(new Insets(10,10,10,10));
previewBox.add(mansOpinionTextArea, BorderLayout.WEST);
mansOpinionTextArea.setText(selectedMansOpinion); 

//default settings
mansOpinionTextArea.setFont(new Font("Tahoma",Font.PLAIN,12));
mansOpinionTextArea.setForeground(Color.BLACK);
mansOpinionTextArea.setBackground(new Color(215,215,215));


mansOpinionTextArea.setEditable(false);    
mansOpinionTextArea.setWrapStyleWord(true);
mansOpinionTextArea.setLineWrap(true);  
mansOpinionTextArea.setBorder(loweredBevelBorder);


//previewBox.add(new JLabel("   ")); 
previewBox.add(new JLabel("   ")); 

if(selectedChapterVerse.startsWith("00")){
selectedChapterVerse = selectedChapterVerse.substring(2);
}//end
else if(selectedChapterVerse.startsWith("0")){
selectedChapterVerse = selectedChapterVerse.substring(1);
}//end


godsOpinionTextArea = new JTextArea (14,28); 
godsTextPanel.add(godsOpinionTextArea, BorderLayout.SOUTH);
godsOpinionTextArea.setText(selectedText+"\n\n"+interfaceString[84]+": "+selectedBook+" "+selectedChapterVerse); 

//default settings
godsOpinionTextArea.setFont(new Font("Tahoma",Font.PLAIN,12));
godsOpinionTextArea.setForeground(new Color(255,255,255));
godsOpinionTextArea.setBackground(new Color(110,110,110));
godsOpinionTextArea.setBorder(etchedBorder);

/*godsOpinionTextArea.addMouseListener(this);
godsOpinionPopupMenu = new PopupMenu();
colorSettings = new Menu("Color Settings");
godsOpinionPopupMenu.add(colorSettings);
colorMenuItems(colorSettings);
godsOpinionTextArea.add(godsOpinionPopupMenu);
*/


godsOpinionTextArea.setEditable(false);    
godsOpinionTextArea.setWrapStyleWord(true);
godsOpinionTextArea.setLineWrap(true);  


JTabbedPane mansTextPictureTabbedPane = new JTabbedPane();

godsTextPictureTabbedPane = new JTabbedPane();
godsTextPictureTabbedPane.add(interfaceString[81],godsPicturePanel);

referenceTextField = new JTextField("          "+selectedBook+" "+selectedChapterVerse);
referenceTextField.setEditable(false); 
Font f = new Font("Dialog",Font.BOLD,25);
referenceTextField.setFont(f);
//referenceTextField.setForeground(Color.RED);

//referenceLabel = new JLabel("        "+interfaceString[84]+": "+selectedBook+" "+verseChapterStr2);
//referenceLabel.setHorizontalTextPosition(SwingConstants.CENTER);
godsTextPictureTabbedPane.add(interfaceString[83],referenceTextField);

godsTextPictureTabbedPane.add(interfaceString[82],godsTextPanel);

//godsTextPictureTabbedPane.setTabPlacement(SwingConstants.BOTTOM);
previewBox.add(godsTextPictureTabbedPane); 

JPanel topicalVersesPanel = new JPanel();
JPanel mansOpinionPanel = new JPanel();
JPanel godsOpinionPanel = new JPanel();

previewBox.add(new JLabel("   ")); 


Box referenceBox = new Box(BoxLayout.X_AXIS);
previewBox.add(referenceBox); 
referenceLabel = new JLabel(interfaceString[84]+": "+selectedBook+" "+selectedChapterVerse);
referenceBox.add(referenceLabel);
previewBox.add(new JLabel("   ")); 

Box verseSummaryBox = new Box(BoxLayout.X_AXIS);
previewBox.add(verseSummaryBox); 
verseSummaryLabel = new JLabel(interfaceString[85]+": "+selectedVerseSummary);
verseSummaryBox.add(verseSummaryLabel);
previewBox.add(new JLabel("   ")); 


acceptVerseButton = new JButton(interfaceString[86]);
acceptVerseButton.setEnabled(false);
acceptVerseButton.addActionListener(this);
acceptVerseButton.setActionCommand("accept");

Box controlButtonBox = new Box(BoxLayout.X_AXIS); 
controlButtonBox.add(new JLabel("      ")); 
controlButtonBox.add(acceptVerseButton); 
previewBox.add(controlButtonBox); 

previewBox.add(new JLabel("   ")); 


topicsSelectBox.add(new JLabel("   ") ); 

//%%%%%%%
//add mouse event listener...
 MouseListener ml = new MouseAdapter() {
     public void mousePressed(MouseEvent e) {
             if(e.getClickCount() == 1) {
              godsTextPictureTabbedPane.setSelectedIndex(2);
              System.out.println("Single Clicking "+e.getClickCount());
             }
             else if(e.getClickCount() == 2) {
             godsTextPictureTabbedPane.setSelectedIndex(2);
             System.out.println("Double Clicking "+e.getClickCount());
             }
      
      }
 };
 godsOpinionImageLabel.addMouseListener(ml);
topicsSelectBox.add(new JLabel("   ") ); 

}//end constructor...1 TopicsSelect


//accept verse by double clicking the mouse...
public MouseListener acceptVerseByMouse(){
MouseListener ml = new MouseAdapter() {
     public void mousePressed(MouseEvent e) {
             if(e.getClickCount() == 1) {
              System.out.println("Single Clicking "+e.getClickCount());
             }
             else if(e.getClickCount() == 2) {
              System.out.println("Double Clicking "+e.getClickCount());
               if(acceptVerseButton.isEnabled()){
                if(confirmVerse.getState()){

                 //create a confirmation dialog message...YES_NO_CANCEL
                 int returnValue = JOptionPane.YES_OPTION;

                  while(returnValue!= JOptionPane.NO_OPTION){

                  returnValue = JOptionPane.showConfirmDialog(new WalkingBible("arg1", "arg2"), interfaceString[148],interfaceString[147]+"!",JOptionPane.YES_NO_OPTION);

                  if(returnValue == JOptionPane.YES_OPTION){
                  //accept the selected verse...
                  acceptVerse();
                  reviewComplete = false;
                  returnValue = JOptionPane.NO_OPTION;
                  }//end if...
                  else if (returnValue == JOptionPane.NO_OPTION){
                  //Do not the selected verse...
                   }//else...
                  }//end while...
                 }//end if...
               }//end if...
               else{
               System.out.println("Verse ALREADY accepted for review!");
               topicsTree.setToolTipText("Verse ALREADY accepted for review!"); 
               }//end else... 
              
            }//end else...
      }
 };

return ml;
}//end method acceptVerseByMouse...



///*****topicsTreeCreator
public void topicsTreeCreator(){

DefaultMutableTreeNode allTopics, topic, verseSummary,node;
renderer = new DefaultTreeCellRenderer();
JScrollPane treeScrollPane = new JScrollPane();
DefaultMutableTreeNode top = null; 
TreePath path = null;

top = new DefaultMutableTreeNode(new NodeInfo(1, interfaceString[151]));
            nodes[0] = top;

            //topic #1
            boolean newTopic = true;
            int topicIndex = 0;
            int databaseTopicIndex = 0; 
            allTopics = top;
            int verseSummaryId= 0;

            //use this for loop to create the tree: for selection by TOPIC
            for(int i=0;i<database.length;i++){
            
            databaseTopicIndex = Integer.parseInt(database[i][0]); 
            //System.out.println("databaseTopicIndex: " +databaseTopicIndex);
            if(topicIndex != databaseTopicIndex){
            topicIndex = databaseTopicIndex; 
            //System.out.println("topicIndex: " +topicIndex);
            newTopic = true;
            }//end if...            
            
            if(newTopic){
            allTopics = top;
            node = new DefaultMutableTreeNode(new NodeInfo(topicIndex , topicsString[topicIndex]));
		allTopics.add(node);
            allTopics= node;
		newTopic = false;
            }//if...

   //*^^$$$$ add a mark to those verses that are already in the dailyRevisionVector...
         
           if(dailyRevisionVector.size()!=0){

             for(int t=0; t<dailyRevisionVector.size();t++){
               //getting the cell value from vector of vectors...
               int index = Integer.parseInt(((Vector)dailyRevisionVector.get(t)).get(0)+""); 
               if(index ==i){
                 verseSummaryId = Integer.parseInt(""+i+""+4); 
                 //setForeground(Color.RED);
                 node = new DefaultMutableTreeNode(new NodeInfo(verseSummaryId, "* "+database [i][4]));
                 allTopics.add(node);
                 verseIsAccepted = true;
              }//end if
                
             }//end for(t)           

               if(!verseIsAccepted){
                 verseSummaryId = Integer.parseInt(""+i+""+4); 
                 node = new DefaultMutableTreeNode(new NodeInfo(verseSummaryId, database [i][4]));
                 allTopics.add(node);
                 verseIsAccepted = false;
               }//end if...
                else{
                 verseIsAccepted = false;
                }//end else... 

           }//end if
           else{
                  verseSummaryId = Integer.parseInt(""+i+""+4); 
                 node = new DefaultMutableTreeNode(new NodeInfo(verseSummaryId, database [i][4]));
                 allTopics.add(node);
      	   }//end else
  //*^^$$$$ add a mark...
            
            }//end of for...

                //top.setBackground(Color.PINK);  
                    
		topicsTreeModel = new DefaultTreeModel(top);
		topicsTree = new JTree(topicsTreeModel);
                topicsTree.putClientProperty("JTree.lineStyle", "Angled"); 
                
                //set the default color settings 
                topicsTree.setBackground(new Color(110,110,110));
                topicsTree.setFont(new Font("Tahoma",Font.PLAIN,12));
                renderer.setBackgroundNonSelectionColor(new Color(110,110,110));
                renderer.setBackgroundSelectionColor(new Color(117,117,255));
                renderer.setTextNonSelectionColor(Color.WHITE);      
                renderer.setTextSelectionColor(Color.WHITE);      

                //topicsTree.add(topicsTreePopupMenu);   
                //event...
                //enableEvents(AWTEvent.MOUSE_EVENT_MASK);
                //topicsTree.addMouseListener(this);

		//DefaultTreeCellRenderer renderer = new DefaultTreeCellRenderer();
		renderer.setOpenIcon(new ImageIcon("opened.gif"));
		renderer.setClosedIcon(new ImageIcon("closed.gif"));
                renderer.setLeafIcon(new ImageIcon("leaf.jpg"));
                

            //renderer.setLeafIcon(new ImageIcon("greenleaf.jpg"));
            //renderer.setLeafIcon(new ImageIcon("redleaf.jpg"));
        	
            topicsTree.setCellRenderer(renderer);

		topicsTree.setShowsRootHandles(true); 
		topicsTree.setEditable(false);
		path = new TreePath(nodes);
		topicsTree.setSelectionPath(path);
                
                /*
                if(lastPathVisited !=null){
                System.out.println("lastPathVisited = "+lastPathVisited);
                //topicsTree.setSelectionRow(topicsTree.getRowForPath(lastPathVisited));
                //topicsTree.expandRow(1);
                System.out.println("Row for Path = "+lastRowVisited);
                 topicsTree.expandRow(lastRowVisited);
                topicsTree.setSelectionPath(new TreePath(lastPathVisited));
                }*/
    
                topicsTree.addTreeSelectionListener(new treeSelectionListener());

		treeScrollPane.getViewport().add(topicsTree);
		topicsBox.add(treeScrollPane);

//add mouse event listener...
MouseListener accept = acceptVerseByMouse();
  topicsTree.addMouseListener(accept);

}//end topicsTreeCreator method

//@@@@@@ 
public void booksTreeCreator(){
DefaultMutableTreeNode allTopics, topic, verseSummary,node;
renderer = new DefaultTreeCellRenderer();
JScrollPane treeScrollPane = new JScrollPane();
DefaultMutableTreeNode top = null; 
TreePath path = null;



// creating the tree for selecting by BOOKs...
            top = new DefaultMutableTreeNode(new NodeInfo(1, interfaceString[152]));
		DefaultMutableTreeNode allBooks;
            nodes[0] = top;

            //topic #1
            boolean newBook = true;
            
            allBooks = top;
            int chapterVerseId = 0;
            int databaseBookIndex = 0; 
            //use this for loop to create the tree: for selection by BOOK


        for(int j=0;j<booksString.length;j++){
           newBook = true;
           bookIndex = j;
           ArrayList tempArrayList = new ArrayList();

           for(int i=0;i<database.length;i++){
                 
                 databaseBookIndex = Integer.parseInt(database [i][1]); 
                 //bookIndex = Integer.parseInt(booksString[bookIndex]); 

                 if(bookIndex == databaseBookIndex){
                   System.out.println("bookIndex : " +bookIndex );
                   tempArrayList.add(database[i][2]);//use this list to hold the chapterVerse strings of a book
                 }//end if...

           }// end for(i)...

            Object tempArray[] = tempArrayList.toArray();
            Arrays.sort(tempArray);//sort the chapterVerse strings...

            //the symbol ":"
            //String withoutSymbol [] = new String[tempArray.length];
            
            if(newBook){
            allBooks = top;
            node = new DefaultMutableTreeNode(new NodeInfo(bookIndex , booksString[bookIndex]));
		allBooks.add(node);
            allBooks= node;
		newBook = false;
            }//if...
                 
                 for(int k=0; k<tempArray.length;k++){
                    for(int l=0;l<database.length;l++){
                    databaseBookIndex = Integer.parseInt(database[l][1]); 
                    if(tempArray[k].equals(database[l][2])&& (bookIndex == databaseBookIndex)){
                    chapterVerseId = Integer.parseInt(""+l+""+2); 
                    String verseChapterStr = (String)tempArray[k];

                    //*^^$$$$ add a mark to those verses that are already in the dailyRevisionVector...
         
           if(dailyRevisionVector.size()!=0){

             for(int t=0; t<dailyRevisionVector.size();t++){
               //getting the cell value from vector of vectors...
               int index = Integer.parseInt(((Vector)dailyRevisionVector.get(t)).get(0)+""); 
               if(index ==l){
                 if(verseChapterStr.startsWith("00")){
                       String verseChapterStr2 = verseChapterStr.substring(2);
                       //verseChapterStr2.setForeground(Color.RED); 
                       node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,"* "+verseChapterStr2));
                       allBooks.add(node);
                      }//end if...
                      else if(verseChapterStr.startsWith("0")){
                       String verseChapterStr2 = verseChapterStr.substring(1);
                       //verseChapterStr2.setForeground(Color.RED); 
                       node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,"* "+verseChapterStr2));
                       allBooks.add(node);
                      }//end if...
                       else {                    
                       node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,"* "+(String)tempArray[k]));
                       allBooks.add(node);
                       }//end else... 

                 verseIsAccepted = true;
              }//end if
                
             }//end for(t)           

               if(!verseIsAccepted){
                 if(verseChapterStr.startsWith("00")){
                       String verseChapterStr2 = verseChapterStr.substring(2);
                       //verseChapterStr2.setForeground(Color.RED); 
                       node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,verseChapterStr2));
                       allBooks.add(node);
                      }//end if...
                       else if(verseChapterStr.startsWith("0")){
                       String verseChapterStr2 = verseChapterStr.substring(1);
                       //verseChapterStr2.setForeground(Color.RED); 
                       node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,verseChapterStr2));
                       allBooks.add(node);
                       }//end if...
                       else {                    
                         node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,(String)tempArray[k]));
                         allBooks.add(node);
                      }//end else... 
                 verseIsAccepted = false;
               }//end if...
                else{
                 verseIsAccepted = false;
                }//end else... 

           }//end if
           else{
                  if(verseChapterStr.startsWith("00")){
                       String verseChapterStr2 = verseChapterStr.substring(2);
                       //verseChapterStr2.setForeground(Color.RED); 
                       node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,verseChapterStr2));
                       allBooks.add(node);
                      }//end if...
                      else if(verseChapterStr.startsWith("0")){
                       String verseChapterStr2 = verseChapterStr.substring(1);
                       //verseChapterStr2.setForeground(Color.RED); 
                       node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,verseChapterStr2));
                       allBooks.add(node);
                      }//end if...
                       else {                    
                       node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,(String)tempArray[k]));
                       allBooks.add(node);
                       }//end else... 

      	   }//end else
  //*^^$$$$ add a mark...
            

                      
                    }//end if...
                    }//end for(l)...
                 }//end for(k)...

        }//end of for(j)...




                      
		booksTreeModel = new DefaultTreeModel(top);
		booksTree = new JTree(booksTreeModel);
                booksTree.putClientProperty("JTree.lineStyle", "Angled"); 


                //set the default color settings 
                booksTree.setBackground(new Color(110,110,110));
                booksTree.setFont(new Font("Tahoma",Font.PLAIN,12));
                renderer.setBackgroundNonSelectionColor(new Color(110,110,110));
                renderer.setBackgroundSelectionColor(new Color(117,117,255));
                renderer.setTextNonSelectionColor(Color.WHITE);      
                renderer.setTextSelectionColor(Color.WHITE);      

                //booksTree.add(topicsTreePopupMenu);   
                //event...
                //enableEvents(AWTEvent.MOUSE_EVENT_MASK);
                booksTree.addMouseListener(this);
                booksTree.setFont(new Font("Dialog",Font.PLAIN,12));

		
		renderer.setOpenIcon(new ImageIcon("opened.gif"));
		renderer.setClosedIcon(new ImageIcon("closed.gif"));
            renderer.setLeafIcon(new ImageIcon("leaf.jpg"));

            //renderer.setLeafIcon(new ImageIcon("greenleaf.jpg"));
            //renderer.setLeafIcon(new ImageIcon("redleaf.jpg"));
        	
            booksTree.setCellRenderer(renderer);

		booksTree.setShowsRootHandles(true); 
		booksTree.setEditable(false);
		path = new TreePath(nodes);
		booksTree.setSelectionPath(path);

		booksTree.addTreeSelectionListener(new treeSelectionListener());

		treeScrollPane.getViewport().add(booksTree);
		booksBox.add(treeScrollPane);
		//booksBox.add(booksTree);

//add mouse event listener...
MouseListener accept = acceptVerseByMouse();
booksTree.addMouseListener(accept);


}//end booksTreeCreator method


//&&&&&&&&&
public void actionPerformed(ActionEvent ae){

String takeAction = ae.getActionCommand();

if(takeAction.equals("accept")){

if(confirmVerse.getState()){

//create a confirmation dialog message...YES_NO_CANCEL
int returnValue = JOptionPane.YES_OPTION;

while(returnValue!= JOptionPane.NO_OPTION){

returnValue = JOptionPane.showConfirmDialog(this, "Do you want to accept this verse for review?","Confirm Verse Acceptance!",JOptionPane.YES_NO_OPTION);

if(returnValue == JOptionPane.YES_OPTION){
//accept the selected verse...
acceptVerse();
reviewComplete = false;
returnValue = JOptionPane.NO_OPTION;
}//end if...
else if (returnValue == JOptionPane.NO_OPTION){
//Do not the selected verse...

}//else...
}//end while...

}//end if...
else{
acceptVerse();
reviewComplete = false;
}//end else...

}//end if...


}//end actionPerformed...


//???????
public void acceptVerse(){

//show the "Verse revision"...
sectionsTabbedPane.setSelectedIndex(1);

firstTime = true;

//get the date when the verse was accepted...
String acceptedDate = todaysDate(false);
String lastReviewDate = acceptedDate; 
String currentReviewDay = "1"; //default

System.out.println("where...");

//if(!dailyVerseVector.contains(selectedRowIndex)){
dailyVerseVector = new Vector();
dailyVerseVector.add(selectedRowIndex); //0
dailyVerseVector.add(acceptedDate); //1
dailyVerseVector.add(lastReviewDate); //2
dailyVerseVector.add(currentReviewDay); //3

System.out.println("dailyVerseVector Size="+dailyVerseVector.size());

dailyRevisionVector.add(dailyVerseVector); 
System.out.println("dailyRevisionVector Size="+dailyRevisionVector.size());
acceptVerseButton.setEnabled(false);
System.out.println(">0 Verse Accepted for review!");

//populate todaysVerseReviewVector
//setTodaysVerseReviewVector();

//}//end if...

//rebuild the topics / books trees... 
sectionsTabbedPane.setComponentAt(0,new TopicsSelect()); 
//System.out.println("lastPathVisited"+lastPathVisited); 

//~~~~
//display the content of vector as an array...
Object arrayStr[] = dailyRevisionVector.toArray();

for(int i=0;i<arrayStr.length;i++){
String str = arrayStr[i]+"";
//System.out.println(str.substring(1,2));
System.out.println(str);

//getting the cell value from vector of vectors...
String elementString = ((Vector)dailyRevisionVector.get(i)).get(0)+""; 
System.out.println(elementString);
}//end for...

//update the PrintCards tab...
sectionsTabbedPane.setComponentAt(2,new PrintCards()); 

//enable the addReviewButton for printing...
addReviewButton.setEnabled(true);


}//end acceptVerse method...


//^^^^^^^^

public void mousePressed(MouseEvent me){

/*System.out.println("component = "+me.getComponent());
System.out.println("\nparam string = "+me.paramString());
System.out.println("\n source = "+me.getSource());
System.out.println("\n id = "+me.getID());

if(me.getModifiers() == InputEvent.BUTTON3_MASK){

  if(me.getComponent().toString().startsWith("javax.swing.JTree")){ 
   rightClickedComponent = "treeVerseSelection";
   topicsTreePopupMenu.show(me.getComponent(),me.getX(),me.getY());
  }//end if

  if(me.getComponent().toString().startsWith("javax.swing.JTextArea")){ 
   rightClickedComponent = "textVerseSelection";
   godsOpinionPopupMenu.show(me.getComponent(),me.getX(),me.getY());
  }//end if
}//end if
*/

}//end mousePressed method

public void mouseClicked(MouseEvent me){};
public void mouseReleased(MouseEvent me){};
public void mouseEntered(MouseEvent me){};
public void mouseExited(MouseEvent me){};


//@@@@@@@@@ Topic select
public void itemStateChanged(ItemEvent ie){

String selectionMethod = (String)ie.getItem();

if(selectionMethod.equals(interfaceString[79]) ){
selectByTopics = false;
System.out.println(selectByTopics+" 1" );
//booksTreeCreator();
sectionsTabbedPane.setComponentAt(0,new TopicsSelect()); 
//topicsTreeModel.reload();
}//end if...
else{
selectByTopics = true;
System.out.println(selectByTopics+" 2" );
sectionsTabbedPane.setComponentAt(0,new TopicsSelect()); 
}//end else...

}//end itemStateChanged...


private class treeSelectionListener implements TreeSelectionListener 
	{
		public void valueChanged(TreeSelectionEvent e)
		{
			TreePath path = e.getPath();
                        //if(path.getPathCount() ==2){
                        //lastPathVisited = e.getOldLeadSelectionPath();
                        //System.out.println("lastRowVisited = "+lastPathVisited);
                        //}//end if
                        //lastRowVisited = lastPathVisited.getPathCount()-2;
                        //System.out.println("lastRowVisited"+lastRowVisited); 
			int pathCount = path.getPathCount();
                  Object[] nodes = path.getPath();
			String oid = "";
                  int id =0;
			NodeInfo nd = null; 
                  for (int k=0; k < nodes.length; k++)
			{
				DefaultMutableTreeNode node = 
					(DefaultMutableTreeNode)nodes[k];
				nd = (NodeInfo)node.getUserObject();
				//oid += "."+nd.getId()+nd.getName();
			}
			oid = ""+nd.getId()+" "+nd.getName();
                  id = nd.getId();
                  //oid = ""+path.getLastPathComponent();
                 // m_display.setText(oid);

		
//get selected item in the database...
//for TOPICs /BOOKs
//if(!selectByTopics){
int rowColId = 0;
String s = null;

//display the content of vector as an array...
   Object arrayStr[] = dailyRevisionVector.toArray();
   int sizeArray = arrayStr.length;


for(int i=0; i<database.length;i++){

if(!selectByTopics){
s = ""+i+""+2;
}//end if...
else{
s = ""+i+""+4;
}//end else...

if((pathCount <3)){
acceptVerseButton.setEnabled(false);
}//end if..

rowColId = Integer.parseInt(s); 
 
if((id == rowColId) && (pathCount == 3)){
System.out.println("ok"+id+" "+rowColId);

selectedRowIndex = i+"";
System.out.println("selectedRowIndex="+selectedRowIndex);

selectedTopicCode = new String(database[i][0]);
System.out.println("selectedTopicCode="+selectedTopicCode);

selectedBookCode = new String(database[i][1]);
System.out.println("selectedBookCode="+selectedBookCode);

selectedChapterVerse = new String(database[i][2]);
System.out.println("selectedChapterVerse="+selectedChapterVerse);

selectedText = new String(database[i][3]);
System.out.println("selectedText="+selectedText);

selectedVerseSummary = new String(database[i][4]);
System.out.println("selectedVerseSummary="+selectedVerseSummary);

selectedMansOpinion = new String(database[i][5]);
System.out.println("selectedMansOpinion="+selectedMansOpinion);

selectedImage = new String(database[i][6]);
System.out.println("selectedImage="+selectedImage);
}//end if...
}//end for

if(pathCount == 3){
for(int j =0; j<topicsString.length;j++){
if(selectedTopicCode.equals(""+j)){
selectedTopic = new String(topicsString[j]);
System.out.println("selectedTopic="+selectedTopic);
}//end if...
}//end for...

for(int k =0; k<booksString.length;k++){
if(selectedBookCode.equals(""+k)){
selectedBook = new String(booksString[k]);
System.out.println("selectedBook="+selectedBook);
}//end if...
}//end for...


if((pathCount == 3)){
acceptVerseButton.setEnabled(true);

   for(int z=0;z<arrayStr.length;z++){

   //getting the cell value from vector of vectors...
   String elementString = ((Vector)dailyRevisionVector.get(z)).get(0)+""; 
      if(selectedRowIndex.equals(elementString)){
          acceptVerseButton.setEnabled(false);
          System.out.println("This Verse is already Accepted for review!");
         //insert = true;
      }//end if...    
     
  }//end for...
}//end if...
else{
acceptVerseButton.setEnabled(false);
}//end else...

firstTimeRunning = false;

godsTextPictureTabbedPane.setSelectedIndex(0);

st = new StringTokenizer(selectedText);
int numOfTokens = st.countTokens();
String firstThreeWords = "";
Cursor cur = new Cursor(Cursor.HAND_CURSOR);

// Create the attributed string
AttributedString astr = new AttributedString("the hot pot");
    
// Add the COLOR attribute on the... 
astr.addAttribute(colorText, Color.RED);
//astr.addAttribute(new AttributedCharacterIterator.Attribute("COLOR"), "Red");


if(numOfTokens>3){
  for(int g=0;g<3;g++){
   firstThreeWords = firstThreeWords + st.nextToken() +" ";
  }//end for...
godsOpinionImageLabel.setToolTipText(firstThreeWords +"...");
  godsOpinionImageLabel.setCursor(cur);

Font f = new Font("Tahoma",Font.BOLD,22);
godsOpionImageIcon = new ImageIcon(selectedImage);
godsOpinionImageLabel.repaint();
godsOpinionImageLabel.setIcon(godsOpionImageIcon);
godsOpinionImageLabel.setFont(f);
godsOpinionImageLabel.setForeground(Color.RED);
//godsOpinionImageLabel.setText(astr+"...");
godsOpinionImageLabel.setText(firstThreeWords+"...");
godsOpinionImageLabel.setHorizontalTextPosition(SwingConstants.CENTER);

}//end if...
else{
godsOpinionImageLabel.setToolTipText(selectedText+"...");
}//end else...

}//end if...

//String verseChapterStr2 = selectedChapterVerse.substring(1);

if(selectedChapterVerse.startsWith("00")){
selectedChapterVerse = selectedChapterVerse.substring(2);
}//end if...
else if(selectedChapterVerse.startsWith("0")){
selectedChapterVerse = selectedChapterVerse.substring(1);
}//end if...
 

Font f = new Font("Dialog",Font.BOLD,25);
referenceTextField.setFont(f);
//referenceTextField.setForeground(Color.RED);


sectionsTabbedPane.repaint();
if(!selectByTopics){
referenceLabel.setText("TOPIC: "+selectedTopic);
verseSummaryLabel.setText(interfaceString[85]+": "+selectedVerseSummary);
referenceTextField.setText("    "+selectedBook+" "+selectedChapterVerse); 
}//end if...
else{
referenceLabel.setText(interfaceString[84]+": "+selectedBook+" "+selectedChapterVerse);
verseSummaryLabel.setText(interfaceString[85]+": "+selectedVerseSummary);
referenceTextField.setText("    "+selectedBook+" "+selectedChapterVerse); 
}//end else...


godsOpinionTextArea.setText(selectedText+"\n\n"+interfaceString[84]+": "+selectedBook+" "+selectedChapterVerse); 
//godsOpinionTextArea.setText(selectedText);
mansOpinionTextArea.setText("   "+selectedMansOpinion); 

//}//end if...select by topic

 }//end contructor
	
}//end class



}// end class TopicsPreview


//******
public void colorMenuItems(Menu colorSettings){
whiteOnGreen = new MenuItem("White text on Green backgroung");
whiteOnGreen.addActionListener(this);
whiteOnGreen.setActionCommand("whiteongreen");
colorSettings.add(whiteOnGreen);

whiteOnBlue = new MenuItem("White text on Blue backgroung");
whiteOnBlue.addActionListener(this);
whiteOnBlue.setActionCommand("whiteonblue");
colorSettings.add(whiteOnBlue);

redOnWhite = new MenuItem("Red text on White backgroung");
redOnWhite.addActionListener(this);
redOnWhite.setActionCommand("redonwhite");
colorSettings.add(redOnWhite);

blackOnYellow = new MenuItem("Black text on Yellow backgroung");
blackOnYellow.addActionListener(this);
blackOnYellow.setActionCommand("blackonyellow");
colorSettings.add(blackOnYellow);

blackOnMagenta = new MenuItem("Black text on Magenta backgroung");
blackOnMagenta.addActionListener(this);
blackOnMagenta.setActionCommand("blackonmagenta");
colorSettings.add(blackOnMagenta);

blackOnPink = new MenuItem("Black text on Black backgroung");
blackOnPink.addActionListener(this);
blackOnPink.setActionCommand("blackonpink");
colorSettings.add(blackOnPink);

}//end colorMenuItems method


//+++++++++ create a method for populating the "todaysVerseReviewVector"
public int setTodaysVerseReviewVector(){

todaysVerseReviewVector = new Vector();
String currentRevionDay2 = "";
int num = 0;
String rowIndex = "";
String lastReviewDate2 = "";
int daysInterval = 0;


if(dailyRevisionVector.size()!=0){//getting data from dailyRevisionVector
for(int i=0;i<dailyRevisionVector.size();i++){

currentRevionDay2 = ((Vector)dailyRevisionVector.get(i)).get(3)+""; 
num = Integer.parseInt(currentRevionDay2); 

if(num <=5){
rowIndex = ((Vector)dailyRevisionVector.get(i)).get(0)+"";
todaysVerseReviewVector.add("1 "+rowIndex);// that is, revision level + rowIndex in the database
}//end if...
}//end for(i)...
System.out.println("todaysVerseReviewVector Size="+todaysVerseReviewVector.size());
System.out.println("todaysVerseReviewVector Content="+todaysVerseReviewVector);
}//end if...

System.out.println("weeklyRevisionVector size="+weeklyRevisionVector.size());


if(weeklyRevisionVector.size()!=0){//get data from from weeklyRevisionVector
for(int j=0;j<weeklyRevisionVector.size();j++){

currentRevionDay2 = ((Vector)weeklyRevisionVector.get(j)).get(3)+""; 
num = Integer.parseInt(currentRevionDay2); 

lastReviewDate2 = ((Vector)weeklyRevisionVector.get(j)).get(2)+""; 

daysInterval = getDaysInterval(lastReviewDate2);
if(daysInterval >=7 && num <=5){
rowIndex = ((Vector)weeklyRevisionVector.get(j)).get(0)+"";
todaysVerseReviewVector.add("2 "+rowIndex);
System.out.println("todaysVerseReviewVector Size="+todaysVerseReviewVector.size());
System.out.println("todaysVerseReviewVector Content="+todaysVerseReviewVector);
}//end if...

}//end for(j)...

}//end if...

if(monthlyRevisionVector.size()!=0){//get data from from monthlyRevisionVector

System.out.println("monthlyRevisionVectorContent = "+monthlyRevisionVector);

for(int k=0;k<monthlyRevisionVector.size();k++){

currentRevionDay2 = ((Vector)monthlyRevisionVector.get(k)).get(3)+""; 
num = Integer.parseInt(currentRevionDay2); 

lastReviewDate2 = ((Vector)monthlyRevisionVector.get(k)).get(2)+""; 
System.out.println("lastReviewDate2 ="+lastReviewDate2);

daysInterval = getDaysInterval(lastReviewDate2);
if(daysInterval >=30){
rowIndex = ((Vector)monthlyRevisionVector.get(k)).get(0)+"";
todaysVerseReviewVector.add("3 "+rowIndex);
System.out.println("todaysVerseReviewVector Size="+todaysVerseReviewVector.size());
System.out.println("todaysVerseReviewVector Content="+todaysVerseReviewVector);

}//end if...

}//end for(k)...

}//end if...

return todaysVerseReviewVector.size();
}//end method setTodaysVerseReviewVector...

//create method to get days interval
public int getDaysInterval(String lastReviewDate){

SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy"); 

long lastReviewDateLong = 0;
Date nowDate = new Date();
long nowDateLong = nowDate.getTime();
long daysInterval = 0;

try{
Date d = sdf.parse(lastReviewDate); 
lastReviewDateLong = d.getTime();
System.out.println("Time interval long = "+(nowDateLong-lastReviewDateLong)); 
}//end try
catch(ParseException e){
System.out.println("Unable to parse "+lastReviewDate);
}//end catch...

daysInterval = (nowDateLong-lastReviewDateLong)/(86400*1000);
System.out.println("Days Interval = "+daysInterval); 

return (int)daysInterval;

}//end mothod getDaysInterval...


//Class for tree node...
class NodeInfo
{
	protected int    nodeId;
	protected String nodeName;

	public NodeInfo(int id, String name)
	{
		nodeId = id;
		nodeName = name;
	}

	public int getId() 
	{ 
		return nodeId;
	}

	public String getName() 
	{ 
		return nodeName;
	}

	public String toString() 
	{ 
		return nodeName;
	}
}


//2...

/**
* This section is the heart of this application; this is where the verse review or scripture memorization takes place. 
* In addition, it is fully loaded with lots of functions for flexibility, fun and variety.
*/

public class VervesRevision extends JPanel implements ActionListener, KeyListener,FocusListener{

public boolean firstUser = true;
private JTextArea mansOpinionTopicToggleTA = new JTextArea(1,1);
private boolean toggle = true;
private JButton mansOpinionButton;
private JTabbedPane godsTextPictureReferenceTP;
private int nextReviewVerse = -1; //default
private JTextArea verseReviewInfoTA;
private JTextArea scheduleInfoTA;
private JLabel godsOpinionImageLabel;  
private JButton previousVerseButton;
private JButton nextVerseButton;

private JTextField totaysRefereceTextField; 
private ImageIcon todayReviewImageIcon;
private int databaseIndex = 0;
private JButton showPhraseButton;
private JButton hidePhraseButton;
transient private StringTokenizer showHidePhraseToken;
private Vector showHidePhraseVector = new Vector();
private int howManyPhraseToShow =-1;
private boolean clearTextArea = true;
//private Date startTimeDate = new Date();
private Box labelBox;
private Box timeRemainingLabelBox;
transient private StringTokenizer st;
//private TimeRemainingPanel trp = new TimeRemainingPanel();
private String ref ="";

//constructor...1
public VervesRevision(){
setLayout(new BorderLayout());
setBackground(frameBackground);
//add(new JButton("VervesRevision"));

addKeyListener(this);
requestFocus();
addFocusListener(this);
//this.setRequestFocusEnabled(true);


//@@@@@
Box allComponentsBox = new Box(BoxLayout.Y_AXIS);
add(allComponentsBox);
//^^^^
Box toggleTopicMansOpinionBox = new Box(BoxLayout.X_AXIS);
toggleTopicMansOpinionBox.add(new JLabel("  "));
allComponentsBox.add(new JLabel(" "));
allComponentsBox.add(toggleTopicMansOpinionBox);


Box verseRevisionBox = new Box(BoxLayout.X_AXIS);
allComponentsBox.add(verseRevisionBox);
verseRevisionBox.requestFocus();
verseRevisionBox.addKeyListener(this);
verseRevisionBox.add(new JLabel("  "));

//%%%%%
Box revisionSchedulesBox = new Box(BoxLayout.Y_AXIS);
verseRevisionBox.add(revisionSchedulesBox);

labelBox = new Box(BoxLayout.X_AXIS);
//revisionSchedulesBox.add(new JLabel("   "));
//revisionSchedulesBox.add(new JLabel("   "));
//revisionSchedulesBox.add(new JLabel("   "));
revisionSchedulesBox.add(new JLabel("   "));
labelBox = new Box(BoxLayout.X_AXIS);
revisionSchedulesBox.add(labelBox);
labelBox.add(new JLabel(interfaceString[91]+":                                               "));
scheduleInfoTA = new JTextArea(interfaceString[153]);
revisionSchedulesBox.add(new JScrollPane(scheduleInfoTA));

//default settings
scheduleInfoTA.setFont(new Font("Tahoma",Font.PLAIN,12));
scheduleInfoTA.setForeground(new Color(255,255,255));
scheduleInfoTA.setBackground(new Color(110,110,110));


scheduleInfoTA.setEditable(false);    
scheduleInfoTA.setWrapStyleWord(true);
scheduleInfoTA.setLineWrap(true);  
scheduleInfoTA.setBorder(loweredBevelBorder);

//revisionSchedulesBox.add(new JLabel("   "));
revisionSchedulesBox.add(new JLabel("   "));
labelBox = new Box(BoxLayout.X_AXIS);
revisionSchedulesBox.add(labelBox);
labelBox.add(new JLabel(interfaceString[92]+":                                          "));

verseReviewInfoTA = new JTextArea(interfaceString[154]);
revisionSchedulesBox.add(new JScrollPane(verseReviewInfoTA));
revisionSchedulesBox.add(new JLabel("   "));

//default settings
verseReviewInfoTA.setFont(new Font("Tahoma",Font.PLAIN,12));
verseReviewInfoTA.setForeground(new Color(255,255,255));
verseReviewInfoTA.setBackground(new Color(110,110,110));

verseReviewInfoTA.setEditable(false);    
verseReviewInfoTA.setWrapStyleWord(true);
verseReviewInfoTA.setLineWrap(true);  
verseReviewInfoTA.setBorder(loweredBevelBorder);

verseRevisionBox.add(new JLabel("  "));
//&&&&&&

Box reviewBox = new Box(BoxLayout.Y_AXIS);
verseRevisionBox.add(reviewBox);

reviewBox.add(new JLabel("  "));
//reviewBox.add(new JLabel("  "));

Box forRadioButtonsBox = new Box(BoxLayout.Y_AXIS);
toggleTopicMansOpinionBox.add(forRadioButtonsBox);

verseSummaryRadioButton = new JRadioButton(interfaceString[88],true);
forRadioButtonsBox.add(verseSummaryRadioButton);
verseSummaryRadioButton.addActionListener(this);
verseSummaryRadioButton.setActionCommand("showversesummary");
verseSummaryRadioButton.setBackground(frameBackground);
toggleTopicMansOpinionBox.add(new JLabel("  "));


topicRadioButton = new JRadioButton(interfaceString[90]);
forRadioButtonsBox.add(topicRadioButton);
topicRadioButton.addActionListener(this);
topicRadioButton.setActionCommand("showtopic");
topicRadioButton.setBackground(frameBackground);
toggleTopicMansOpinionBox.add(new JLabel("  "));

mansOpinionRadioButton = new JRadioButton(interfaceString[89]);
forRadioButtonsBox.add(mansOpinionRadioButton);
mansOpinionRadioButton.addActionListener(this);
mansOpinionRadioButton.setActionCommand("showmansopinion");
mansOpinionRadioButton.setBackground(frameBackground);
//toggleTopicMansOpinionBox.add(new JLabel("  "));


ButtonGroup bg = new ButtonGroup();
bg.add(mansOpinionRadioButton);
bg.add(topicRadioButton);
bg.add(verseSummaryRadioButton);


//reviewBox.add(new JLabel("  "));
mansOpinionTopicToggleTA = new JTextArea(interfaceString[155]+"!",2,2);
mansOpinionTopicToggleTA.setBackground(new Color(220,220,220));
mansOpinionTopicToggleTA.setForeground(Color.BLACK);
mansOpinionTopicToggleTA.setFont(new Font("Tahoma",Font.PLAIN,12));
toggleTopicMansOpinionBox.add(mansOpinionTopicToggleTA);
mansOpinionTopicToggleTA.setEditable(false);    
mansOpinionTopicToggleTA.setWrapStyleWord(true);
mansOpinionTopicToggleTA.setLineWrap(true);  
mansOpinionTopicToggleTA.setBorder(loweredBevelBorder);
toggleTopicMansOpinionBox.add(new JLabel("  "));


//@@@@@@@@

godsPicturePanel = new JPanel();
godsTextPanel = new JPanel();
referencePanel = new JPanel();

totaysRefereceTextField = new JTextField("                              ");
referencePanel.add(totaysRefereceTextField);
totaysRefereceTextField.setEditable(false);
 
String mansOpionStr = "bad times";
String godsOpionStr = "good times";

Cursor cur = new Cursor(Cursor.HAND_CURSOR);

Image godsOpionImage = Toolkit.getDefaultToolkit().getImage("shed.jpg");  
ImageIcon godsOpionImageIcon = new ImageIcon(godsOpionImage);
godsOpinionImageLabel = new JLabel(godsOpionImageIcon);      
godsOpinionImageLabel.setCursor(cur);
godsPicturePanel.add(godsOpinionImageLabel);
//reviewBox.add(new JLabel("  "));

godsOpinionTAReview = new JTextArea (15,28); 
godsTextPanel.add(godsOpinionTAReview, BorderLayout.WEST);

//default settings
godsOpinionTAReview.setFont(new Font("Tahoma",Font.PLAIN,12));
godsOpinionTAReview.setForeground(new Color(0,0,0));
godsOpinionTAReview.setBackground(Color.LIGHT_GRAY);

godsOpinionTAReview.setEditable(false);    
godsOpinionTAReview.setWrapStyleWord(true);
godsOpinionTAReview.setLineWrap(true);  
//godsOpinionTAReview.setBorder(raisedBevelBorder);

godsTextPictureReferenceTP = new JTabbedPane();
godsTextPictureReferenceTP.add(interfaceString[81],godsPicturePanel);
godsTextPictureReferenceTP.add(interfaceString[83],totaysRefereceTextField);
godsTextPictureReferenceTP.add(interfaceString[82],godsTextPanel);
reviewBox.add(godsTextPictureReferenceTP);

//@@@@@@@


reviewBox.add(new JLabel("  "));
//reviewBox.add(new JLabel("Display phrase: "+"6"));
//reviewBox.add(new JLabel("  "));

Box displayPhaseButtonBox = new Box(BoxLayout.X_AXIS);

hidePhraseButton = new JButton("<< "+interfaceString[113]);
hidePhraseButton.addActionListener(this);
hidePhraseButton.setActionCommand("hide");
hidePhraseButton.addKeyListener(this);
hidePhraseButton.requestFocus();
displayPhaseButtonBox.add(hidePhraseButton);
reviewBox.add(displayPhaseButtonBox);
displayPhaseButtonBox.add(new JLabel("  "));

showPhraseButton = new JButton(interfaceString[114]+" >>");
showPhraseButton.addActionListener(this);
showPhraseButton.setActionCommand("show");
showPhraseButton.addKeyListener(this);
showPhraseButton.requestFocus();
displayPhaseButtonBox.add(showPhraseButton);
reviewBox.add(displayPhaseButtonBox);
displayPhaseButtonBox.add(new JLabel("  "));
reviewBox.add(new JLabel("  "));

Box previewButtonBox = new Box(BoxLayout.X_AXIS);
reviewBox.add(previewButtonBox);

previousVerseButton = new JButton("v  "+interfaceString[115]);
previousVerseButton.addActionListener(this);
previousVerseButton.setActionCommand("previous");
previousVerseButton.setEnabled(false);
previousVerseButton.addKeyListener(this);
previousVerseButton.requestFocus();
previewButtonBox.add(previousVerseButton);
previewButtonBox.add(new JLabel("  "));

nextVerseButton = new JButton(interfaceString[116]+"   ^      ");
nextVerseButton.addActionListener(this);
nextVerseButton.setActionCommand("next");
nextVerseButton.addKeyListener(this);
nextVerseButton.requestFocusInWindow();
nextVerseButton.addFocusListener(this);
nextVerseButton.setRequestFocusEnabled(true);
previewButtonBox.add(nextVerseButton);


previewButtonBox.add(new JLabel("  "));

reviewBox.add(new JLabel("  "));

timeRemainingLabelBox = new Box(BoxLayout.X_AXIS);
reviewBox.add(timeRemainingLabelBox);

revisionSchedulesBox.add(new JScrollPane(new TimeRemainingPanel()));
revisionSchedulesBox.add(new JLabel("   "));

verseRevisionBox.add(new JLabel("  "));

Box controlBox = new Box(BoxLayout.X_AXIS);
revisionSchedulesBox.add(controlBox);


personalNoteButton = new JButton(interfaceString[99]);
controlBox.add(personalNoteButton);
personalNoteButton.addActionListener(this);
personalNoteButton.setActionCommand("personalnote");
personalNoteButton.setEnabled(false);
controlBox.add(new JLabel("       "));

practicePadButton = new JButton(interfaceString[100]);
controlBox.add(practicePadButton);
practicePadButton.addActionListener(this);
practicePadButton.setActionCommand("practice");
practicePadButton.setEnabled(false);
revisionSchedulesBox.add(new JLabel("  "));

verseRevisionBox.add(new JLabel("  "));

//%%%%%%%
//add mouse event listener...
 MouseListener ml = new MouseAdapter() {
     public void mousePressed(MouseEvent e) {
             if(e.getClickCount() == 1) {
              godsTextPictureReferenceTP.setSelectedIndex(2);
              System.out.println("Single Clicking "+e.getClickCount());
             }
             else if(e.getClickCount() == 2) {
             godsTextPictureReferenceTP.setSelectedIndex(2);
             System.out.println("Double Clicking "+e.getClickCount());
             }
        
     }
 };
 godsOpinionImageLabel.addMouseListener(ml);

pack();
}//end constructor...1 VervesRevision

//constructor...2 VervesRevision
public VervesRevision(String arg){
System.out.println("Default constructor...VersesRevision");
}//end constructor...2 VervesRevision

//@@@@@
public void keyPressed(KeyEvent ke){
int pressedKey = ke.getKeyCode();
System.out.println(pressedKey);

if(pressedKey == KeyEvent.VK_UP){
godsTextPictureReferenceTP.setSelectedIndex(0);
nextVerseButton.requestFocus();
nextButtonPressed();
System.out.println(pressedKey);
}//end if...

if(pressedKey == KeyEvent.VK_DOWN){
godsTextPictureReferenceTP.setSelectedIndex(0);
previousVerseButton.requestFocus();
previousButtonPressed();
System.out.println(pressedKey);
}//end if...

if(pressedKey == KeyEvent.VK_RIGHT){
nextVerseButton.requestFocus();

int index = godsTextPictureReferenceTP.getSelectedIndex();
if(index == 2){
index =0;
}//end if
else{
index++;
}//end else...

godsTextPictureReferenceTP.setSelectedIndex(index);
System.out.println(pressedKey);
}//end if...


if(pressedKey == KeyEvent.VK_LEFT){
previousVerseButton.requestFocus();

int index = godsTextPictureReferenceTP.getSelectedIndex();
if(index == 0){
index =2;
}//end if
else{
index--;
}//end else...

godsTextPictureReferenceTP.setSelectedIndex(index);
System.out.println(pressedKey);
}//end if...


if(pressedKey == KeyEvent.VK_INSERT){
showPhraseButton.requestFocus();
showPhraseButtonPressed();
System.out.println(pressedKey);
}//end if...

if(pressedKey == KeyEvent.VK_DELETE){
hidePhraseButton.requestFocus();
hidePhraseButtonPressed();
System.out.println(pressedKey);
}//end if...

}//end method keyPressed...

public void keyReleased(KeyEvent ke){
}//end method keyReleased...

public void keyTyped(KeyEvent ke){
}//end method keyTyped...


//#######
public void actionPerformed(ActionEvent ae){

String takeAction = (String)ae.getActionCommand();

System.out.println("takeAction = "+takeAction);


if(takeAction.equals("personalnote")){
System.out.println("lu jah!");
nextVerseButton.setEnabled(false);
previousVerseButton.setEnabled(false);
ref = new String(todayReviewBook+" "+todayReviewChapterVerse+" ("+selectedTranslation+")"+" - "+interfaceString[99]);
new PersonalNote(ref);

personalNoteTextArea.setText(personalNoteVector.get(personalNoteDatabaseIndex)+"");
}//end if...

if(takeAction.equals("practice")){
new PracticePad(interfaceString[108]);
stopPracticePadThread = false;
new PracticePadCorrectionMode();
}// end if...


//^^^^^^1
if(takeAction.equals("next")){
godsTextPictureReferenceTP.setSelectedIndex(0);
nextButtonPressed();
previousVerseButton.setEnabled(true);
}//end if...

//^^^^^^^2
if(takeAction.equals("previous")){
godsTextPictureReferenceTP.setSelectedIndex(0);
previousButtonPressed();
}//end if...

if(takeAction.equals("showversesummary")){
mansOpinionTopicToggleTA.setText("   "+todayReviewVerseSummary); 
toggle = false;
}//end if...


if(takeAction.equals("showmansopinion")){
mansOpinionTopicToggleTA.setText("   "+todayReviewMansOpinion); 
toggle = false;
}//end if...

if(takeAction.equals("showtopic")){
mansOpinionTopicToggleTA.setText("   "+todayReviewTopic); 
toggle = true;
}//end if...

if(takeAction.equals("show")){
showPhraseButtonPressed();
}//end if...

if(takeAction.equals("hide")){
hidePhraseButtonPressed();
}//end if...

}//end actionPerformed

//%%%%%%%
public void showPhraseButtonPressed(){
godsTextPictureReferenceTP.setSelectedIndex(2);
howManyPhraseToShow = howManyPhraseToShow +1;
if(howManyPhraseToShow >showHidePhraseVector.size()){
howManyPhraseToShow = 0;
}//end if...

godsOpinionTAReview.setText("");
String str = "";
for(int i=0;i<howManyPhraseToShow;i++){
str = str+" "+showHidePhraseVector.get(i);
if(str.endsWith(".")){
if(todayReviewChapterVerse.startsWith("00")){
todayReviewChapterVerse = todayReviewChapterVerse.substring(2);
}//end if
else if(todayReviewChapterVerse.startsWith("0")){
todayReviewChapterVerse = todayReviewChapterVerse.substring(1);
}//end if


str = str+"\n\n"+interfaceString[84]+": "+todayReviewBook+" "+todayReviewChapterVerse;

godsOpinionTAReview.setText(str);
}//end if...
else{
godsOpinionTAReview.setText(str+"...");
}//end if...
}//end for...
}//end method showPhraseButtonPressed...

///######
public void hidePhraseButtonPressed(){
godsTextPictureReferenceTP.setSelectedIndex(2);
howManyPhraseToShow = howManyPhraseToShow - 1;
if(howManyPhraseToShow <0){
howManyPhraseToShow = showHidePhraseVector.size();
}//end if...

godsOpinionTAReview.setText("");
String str = "";
for(int i=0;i<howManyPhraseToShow;i++){
str = str+" "+showHidePhraseVector.get(i);
if(str.endsWith(".")){

if(todayReviewChapterVerse.startsWith("00")){
todayReviewChapterVerse = todayReviewChapterVerse.substring(2);
}//end if
else if(todayReviewChapterVerse.startsWith("0")){
todayReviewChapterVerse = todayReviewChapterVerse.substring(1);
}//end if


str = str+"\n\n"+interfaceString[84]+": "+todayReviewBook+" "+todayReviewChapterVerse;
godsOpinionTAReview.setText(str);
}//end if...
else{
godsOpinionTAReview.setText(str+"...");
}//end if...
}//end for...
}//end method hidePhraseButtonPressed...


//&&&&&&&
public void nextButtonPressed(){

if(setTodaysVerseReviewVector() >0 ){//check the size of this vector....

if(firstTime){//first time execution 
//populate todaysVerseReviewVector
startTimeDate = new Date();
startTimeLong = startTimeDate.getTime();

firstTime = false;
}//end if...

//Start timing
startTiming = true;

nextReviewVerse = nextReviewVerse + 1;
System.out.println("nextReviewVerse = "+nextReviewVerse);
if(nextReviewVerse >=todaysVerseReviewVector.size()){
reviewComplete = true;

//display an info message dialog        
if(todaysVerseReviewVector.size() !=0){
JOptionPane.showMessageDialog(this, interfaceString[125]+"!",interfaceString[12]+"!",JOptionPane.PLAIN_MESSAGE);
}//end if...

updateDailyRevisionVector();
updateWeeklyRevisionVector();
updateMonthlyRevisionVector();
//firstTime = true;
nextReviewVerse = 0;
}//end if... 

reviewTodaysVerses(nextReviewVerse);
practicePadButton.setEnabled(true); 
personalNoteButton.setEnabled(true); 

}//end if...check size of this vector...
else{
//display dialog message indicating the need to new verses for review
JOptionPane.showMessageDialog(this, interfaceString[123],interfaceString[122]+"!",JOptionPane.PLAIN_MESSAGE);
//set the verse selection tab...
sectionsTabbedPane.setSelectedIndex(0);
}//end else...


System.out.println("It's next");

}//end method nextButtonPressed

//@@@@@@@
public void previousButtonPressed(){

if(setTodaysVerseReviewVector() >0 ){//check the size of this vector....

//Start timing
startTiming = true;

if(firstTime){//first time execution
//populate todaysVerseReviewVector
setTodaysVerseReviewVector();
firstTime = false;
}//end if...

nextReviewVerse = nextReviewVerse - 1;
System.out.println("nextReviewVerse = "+nextReviewVerse);
if(nextReviewVerse <0){
nextReviewVerse = todaysVerseReviewVector.size()-1;
}//end if... 

reviewTodaysVerses(nextReviewVerse);
practicePadButton.setEnabled(true); 
personalNoteButton.setEnabled(true); 

}//end if...check size of this vector...
else{
//display dialog message indicating the need to new verses for review
JOptionPane.showMessageDialog(this, interfaceString[123],interfaceString[122]+"!",JOptionPane.PLAIN_MESSAGE);
//set the verse selection tab...
sectionsTabbedPane.setSelectedIndex(0);
}//end else...

System.out.println("It's previous");

}//end method previousButtonPressed

//######
public void focusGained(FocusEvent e){}
public void focusLost(FocusEvent e){}

//method review today's verses...
public void reviewTodaysVerses(int currentVerse){
nextReviewVerse = currentVerse;
if(todaysVerseReviewVector.size()>0){
todaysVerseReviewIndex = todaysVerseReviewVector.get(nextReviewVerse)+"";
System.out.println("todaysVerseReviewVector size = "+todaysVerseReviewVector.size());
System.out.println("todaysVerseReviewIndex = "+todaysVerseReviewIndex);

st = new StringTokenizer(todaysVerseReviewIndex); 
System.out.println("countTokens() = "+st.countTokens());

//reviewLevel = Integer.parseInt(todaysVerseReviewIndex.substring(0,1));
reviewLevel = Integer.parseInt(st.nextToken());
System.out.println("reviewLevel = "+reviewLevel);

//databaseIndex = Integer.parseInt(todaysVerseReviewIndex.substring(1));
databaseIndex = Integer.parseInt(st.nextToken());
personalNoteDatabaseIndex = databaseIndex;
System.out.println("databaseIndex = "+databaseIndex);

todayReviewTopicCode = new String(database[databaseIndex][0]);
System.out.println("todayReviewTopicCode = "+todayReviewTopicCode);
//get the topic name...
for(int j =0; j<topicsString.length;j++){
if(todayReviewTopicCode.equals(""+j)){
todayReviewTopic = new String(topicsString[j]);
System.out.println("todayReviewTopic = "+todayReviewTopic);
mansOpinionTopicToggleTA.setText("   "+todayReviewTopic); 
//mansOpinionButton.setText("Show man's opinion");
toggle = !toggle;
}//end if...
}//end for...

todayReviewBookCode = new String(database[databaseIndex][1]);
System.out.println("todayReviewBookCode = "+todayReviewBookCode);
// the book name...
for(int k =0; k<booksString.length;k++){
if(todayReviewBookCode.equals(""+k)){
todayReviewBook = new String(booksString[k]);
System.out.println("todayReviewBook = "+todayReviewBook);
}//end if...
}//end for...

todayReviewChapterVerse = new String(database[databaseIndex][2]);
System.out.println("todayReviewChapterVerse = "+todayReviewChapterVerse);

//set the reference text

if(todayReviewChapterVerse.startsWith("00")){
todayReviewChapterVerse = todayReviewChapterVerse.substring(2);
}//end if
else if(todayReviewChapterVerse.startsWith("0")){
todayReviewChapterVerse = todayReviewChapterVerse.substring(1);
}//end if


totaysRefereceTextField.setText("     "+todayReviewBook+" "+todayReviewChapterVerse+"   ");
totaysRefereceTextField.setFont(new Font("Dialog",Font.BOLD,26));
//totaysRefereceTextField.setForeground(Color.RED);

//set the text
todayReviewText = new String(database[databaseIndex][3]);
showHidePhraseToken = new StringTokenizer(todayReviewText); 
//transfer the tokens into a vector object
showHidePhraseVector = new Vector();
while(showHidePhraseToken.hasMoreTokens()){
showHidePhraseVector.add(showHidePhraseToken.nextToken());
}//end while

System.out.println("todayReviewText = "+todayReviewText);

if(todayReviewChapterVerse.startsWith("00")){
todayReviewChapterVerse = todayReviewChapterVerse.substring(2);
}//end if
else if(todayReviewChapterVerse.startsWith("0")){
todayReviewChapterVerse = todayReviewChapterVerse.substring(1);
}//end if

godsOpinionTAReview.setText(todayReviewText+"\n\n"+interfaceString[84]+": "+todayReviewBook+" "+todayReviewChapterVerse); 
clearTextArea = true;

//set verse summary
todayReviewVerseSummary = new String(database[databaseIndex][4]);
System.out.println("todayReviewVerseSummary = "+todayReviewVerseSummary);


//set man's opinion
todayReviewMansOpinion = new String(database[databaseIndex][5]);
System.out.println("todayReviewMansOpinion = "+todayReviewMansOpinion);

if(mansOpinionRadioButton.isSelected()){
//mansOpinionRadioButton.setSelected(true);
mansOpinionTopicToggleTA.setText("   "+todayReviewMansOpinion); 
}//end if...

if(topicRadioButton.isSelected()){
//topicRadioButton.setSelected(true);
mansOpinionTopicToggleTA.setText("   "+todayReviewTopic); 
}//end if...

if(verseSummaryRadioButton.isSelected()){
//verseSummaryRadioButtonRadioButton.setSelected(true);
mansOpinionTopicToggleTA.setText("   "+todayReviewVerseSummary); 
}//end if...

//set Image
todayReviewImage = new String(database[databaseIndex][6]);
System.out.println("todayReviewImage ="+todayReviewImage);
todayReviewImageIcon = new ImageIcon(todayReviewImage);
godsOpinionImageLabel.setIcon(todayReviewImageIcon);

}//end if...
else{
System.out.println("todaysVerseReviewVector is empty!");
}//end else...

//Display schedules' info:
int numberOfVerses = dailyRevisionVector.size();
scheduleInfoTA.setText("");
scheduleInfoTA.append("\n"+interfaceString[27]+": \n"+dailyRevisionVector.size()+" "+interfaceString[28]); 
scheduleInfoTA.append("\n"+weeklyRevisionVector.size()+" "+interfaceString[29]); 
scheduleInfoTA.append("\n"+monthlyRevisionVector.size()+" "+interfaceString[30]+"\n"); 


//Display verse Review Info    
String index ="";
int maxReviewTime = 0;
for(int p=0;p<dailyRevisionVector.size();p++){
index = ((Vector)dailyRevisionVector.get(p)).get(0)+""; 
if((todaysVerseReviewIndex.substring(2)).equals(index)){

//((Vector)dailyRevisionVector.get(p)).get(1)+""
String str = localDateFormat("05-09-2004");
System.out.println("Local Time: "+str);

if(reviewLevel == 1){//reviewLevel = 1-daily
maxReviewTime = Integer.parseInt(((Vector)dailyRevisionVector.get(p)).get(3)+"");
verseReviewInfoTA.setText("\n"+interfaceString[117]+": "+localDateFormat(((Vector)dailyRevisionVector.get(p)).get(1)+""));    
verseReviewInfoTA.append("\n"+interfaceString[118]+": "+localDateFormat(((Vector)dailyRevisionVector.get(p)).get(2)+""));    
if(maxReviewTime >5){
verseReviewInfoTA.append("\n"+interfaceString[119]+": 5\n");    
}//end if...
else{
verseReviewInfoTA.append("\n"+interfaceString[119]+": "+((Vector)dailyRevisionVector.get(p)).get(3)+"\n");    
}//end else...
}//end if...

if(reviewLevel == 2){//reviewLevel = 2-weekly
//verseReviewInfoTA.setText("");
maxReviewTime = Integer.parseInt(((Vector)weeklyRevisionVector.get(p)).get(3)+"");
verseReviewInfoTA.setText("\n"+interfaceString[117]+": "+localDateFormat(((Vector)weeklyRevisionVector.get(p)).get(1)+""));    
verseReviewInfoTA.append("\n"+interfaceString[118]+": "+localDateFormat(((Vector)weeklyRevisionVector.get(p)).get(2)+""));    
if(maxReviewTime >5){
verseReviewInfoTA.append("\n"+interfaceString[121]+": 5\n");    
}//end if...
else{
verseReviewInfoTA.append("\n"+interfaceString[121]+": "+((Vector)weeklyRevisionVector.get(p)).get(3)+"\n");    
}//end else...
}//end if...

if(reviewLevel == 3){//reviewLevel = 3-monthly
verseReviewInfoTA.setText("\n"+interfaceString[117]+": "+localDateFormat(((Vector)monthlyRevisionVector.get(p)).get(1)+""));    
verseReviewInfoTA.append("\n"+interfaceString[118]+": "+localDateFormat(((Vector)monthlyRevisionVector.get(p)).get(2)+""));    
verseReviewInfoTA.append("\n"+interfaceString[120]+": "+((Vector)monthlyRevisionVector.get(p)).get(3)+"");    
}//end if...

}//end if...

}//end for

}//end reviewTodaysVerses method...

//create method to update the dailyRevisionVector,
//after review; when nextReviewVerse=MAX - that is, before setting it to 0.
public void updateDailyRevisionVector(){
String lastReviewDate = "";
String currentRevisionDay = "";
String tDate = todaysDate(false);
int crDay = 0;
Vector tempVector, tempVector2;

System.out.println("tDate = "+tDate);

for(int i=0;i<dailyRevisionVector.size();i++){
lastReviewDate = ((Vector)dailyRevisionVector.get(i)).get(2)+""; 
System.out.println("lastReviewDate = "+lastReviewDate);

currentRevisionDay = ((Vector)dailyRevisionVector.get(i)).get(3)+""; 
System.out.println("currentRevisionDay for daily = "+currentRevisionDay);
crDay = Integer.parseInt(currentRevisionDay);

if(!tDate.equals(lastReviewDate)&& crDay <=5){
tempVector = new Vector();
tempVector = (Vector)dailyRevisionVector.get(i);
System.out.println("tempVector old daily = "+tempVector);

//increment the current review day...
crDay = crDay +1;
if(crDay >5){
tempVector.set(3,crDay+"");//incrementing the current revision day 
System.out.println("tempVector new = "+tempVector);

//then add it to weeklyRevisionVector
System.out.println("Time to update weeklyRevisionVector!");
tempVector2 = new Vector(tempVector);
tempVector2.set(3,"0");
weeklyRevisionVector.add(tempVector2); 
//firstTime = true;
System.out.println("weeklyRevisionVector:"+weeklyRevisionVector);

//populate todaysVerseReviewVector
//setTodaysVerseReviewVector();

}//end if...
else{
tempVector.set(2,tDate);//setting a new review date 
System.out.println("tempVector new = "+tempVector);

tempVector.set(3,crDay+"");//incrementing the current revision day 
System.out.println("tempVector new = "+tempVector);
}//end else...

System.out.println("Time to update dailyRevisionVector!");
dailyRevisionVector.set(i,tempVector);//update dailyRevisionVector
}//end if...

}//end for(i)...

}//end updateDailyRevisionVector...

//@@@@@@@
//update weeklyRevisionVector...
public void updateWeeklyRevisionVector(){

Vector tempVector, tempVector2;
String currentRevisionDay = "";
int crDay = 0;
String lastReviewDate = "";

for(int i=0;i<weeklyRevisionVector.size();i++){

lastReviewDate = ((Vector)weeklyRevisionVector.get(i)).get(2)+""; 

currentRevisionDay = ((Vector)weeklyRevisionVector.get(i)).get(3)+""; 
System.out.println("currentRevisionDay for weekly = "+currentRevisionDay);
crDay = Integer.parseInt(currentRevisionDay);

//add date condition!!!
if(crDay <=5 && getDaysInterval(lastReviewDate)>=7){
tempVector = (Vector)weeklyRevisionVector.get(i);
System.out.println("tempVector old weekly = "+tempVector);

crDay = crDay +1;
if(crDay>5){
tempVector.set(3,crDay+"");
tempVector2 = new Vector(tempVector);
tempVector2.set(3,"0");
monthlyRevisionVector.add(tempVector2);
System.out.println("monthlyRevisionVector: "+monthlyRevisionVector);
}//end if...
else{
lastReviewDate = todaysDate(false);
tempVector.set(2,lastReviewDate);
tempVector.set(3,crDay+"");

}//end else...
weeklyRevisionVector.set(i,tempVector);

}//end if...

System.out.println("weeklyRevisionVector: "+weeklyRevisionVector);
}//end for...

}//end method updateWeeklyRevisionVector...

//&&&&&&&
//update the monthlyRevisionVector
public void updateMonthlyRevisionVector(){
Vector tempVector;
String currentRevisionDay = "";
int crDay = 0;
String lastReviewDate = "";

for(int i=0;i<monthlyRevisionVector.size();i++){

lastReviewDate = ((Vector)monthlyRevisionVector.get(i)).get(2)+""; 

currentRevisionDay = ((Vector)monthlyRevisionVector.get(i)).get(3)+""; 
System.out.println("currentRevisionDay for weekly = "+currentRevisionDay);
crDay = Integer.parseInt(currentRevisionDay);

//add date condition!!!
if(getDaysInterval(lastReviewDate)>=30){

tempVector = (Vector)monthlyRevisionVector.get(i);
System.out.println("tempVector old monthly = "+tempVector);

crDay = crDay +1;

lastReviewDate = todaysDate(false);
tempVector.set(2,lastReviewDate);
tempVector.set(3,crDay+"");
monthlyRevisionVector.set(i,tempVector);
System.out.println("monthlyRevisionVector = "+monthlyRevisionVector);

}//end if...

System.out.println("weeklyRevisionVector: "+weeklyRevisionVector);
}//end for...

 }//end method updateMonthlyRevisionVector



// frame class for personal note...
private class PersonalNote extends JFrame implements Printable,ActionListener, ItemListener{

//private JButton refreshButton;
private JButton closeButton;
private Checkbox includeTopicCB,includeTextCB;
//private double lastLinePosition = 0;
PrinterJob printerJob = PrinterJob.getPrinterJob();
private JOptionPane printDialog = new JOptionPane();
//--- Create a string and assign the text
String text = new String ();


public PersonalNote(String currentReference){
super(currentReference);
getContentPane().setLayout(new BorderLayout());
setBackground(frameBackground);
//*** Menu Bar Components *******
JMenuBar mBar = new JMenuBar();
setJMenuBar(mBar);

JMenu mFile = new JMenu(interfaceString[32]);
mBar.add(mFile);

JMenu mEdit = new JMenu(interfaceString[33]);
//mEdit.setBackground(frameBackground);
mBar.add(mEdit);

//JMenu mHelp = new JMenu(interfaceString[7]);
//mHelp.setBackground(frameBackground);
//mBar.add(mHelp);


//*** Menu Item Components & Action Listeners *******
JMenuItem  saveAs = new JMenuItem(interfaceString[101]+"...",KeyEvent.VK_S);
saveAs.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));
mFile.add(saveAs);
saveAs.addActionListener(this);
saveAs.setActionCommand("saveas");

JMenuItem  print = new JMenuItem(interfaceString[103],KeyEvent.VK_P);
print.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, ActionEvent.CTRL_MASK));
mFile.add(print);
print.addActionListener(this);
print.setActionCommand("printnote");


mFile.add(new JSeparator());

JMenuItem  close = new JMenuItem(interfaceString[107],KeyEvent.VK_C);
close.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
mFile.add(close);
close.addActionListener(this);
close.setActionCommand("close");


JMenuItem  copyMenuItem = new JMenuItem(interfaceString[50],KeyEvent.VK_C);
copyMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, ActionEvent.CTRL_MASK));
//copyMenuItem.setBackground(frameBackground);
mEdit.add(copyMenuItem);
copyMenuItem.addActionListener(this);
copyMenuItem.setActionCommand("copy");

JMenuItem  cutMenuItem = new JMenuItem(interfaceString[51],KeyEvent.VK_T);
cutMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, ActionEvent.CTRL_MASK));
//cutMenuItem.setBackground(frameBackground);
mEdit.add(cutMenuItem);
cutMenuItem.addActionListener(this);
cutMenuItem.setActionCommand("cut");

JMenuItem  pasteMenuItem = new JMenuItem(interfaceString[52],KeyEvent.VK_P);
pasteMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, ActionEvent.CTRL_MASK));
//pasteMenuItem.setBackground(frameBackground);
mEdit.add(pasteMenuItem);
pasteMenuItem.addActionListener(this);
pasteMenuItem.setActionCommand("paste");

JMenuItem  selectAll = new JMenuItem(interfaceString[53],KeyEvent.VK_A);
selectAll.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, ActionEvent.CTRL_MASK));
//selectAll.setBackground(frameBackground);
mEdit.add(selectAll);
selectAll.addActionListener(this);
selectAll.setActionCommand("selectall");


Box personalNoteBox = new Box(BoxLayout.Y_AXIS);
getContentPane().add(personalNoteBox);

personalNoteTextArea = new JTextArea(); 
personalNoteBox.add(new JScrollPane(personalNoteTextArea,JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,JScrollPane.HORIZONTAL_SCROLLBAR_NEVER  ));
personalNoteTextArea.setEditable(true);    
personalNoteTextArea.setWrapStyleWord(true);
personalNoteTextArea.setLineWrap(true);  

personalNoteTextArea.setFont(new Font("Tahoma",Font.PLAIN,12));
//personalNoteTextArea.setForeground(Color.BLACK);
//personalNoteTextArea.setBackground(Color.CYAN);


personalNoteBox.add(new JLabel("  "));

Box controllButtonBox = new Box(BoxLayout.X_AXIS);
personalNoteBox.add(controllButtonBox);

closeButton = new JButton(interfaceString[107]);
controllButtonBox.add(closeButton);
closeButton.addActionListener(this);
closeButton.setActionCommand("close");

JButton helpButton = new JButton(interfaceString[7]);
//controllButtonBox.add(helpButton);


personalNoteBox.add(new JLabel("  "));


//**** Frame Settings ***************
setSize (400,400);
setVisible(true);
//setResizable(false);
setBackground(Color.LIGHT_GRAY);
Image img = Toolkit.getDefaultToolkit().getImage("walkingBible.jpg");  
this.setIconImage(img); 


WindowListener windowCloser = new WindowAdapter (){
public void windowClosing (WindowEvent we){
personalNoteVector.set(personalNoteDatabaseIndex,personalNoteTextArea.getText());
serializer(personalNoteVector,currentUser+"_pnv.vec");

//personalNoteVector.add(personalNoteDatabaseIndex+personalNoteTextArea.getText());
System.out.println("personalNoteVector = "+personalNoteVector);

setVisible(false);
nextVerseButton.setEnabled(true);
previousVerseButton.setEnabled(true);
}// end windowClosing
};//end WindowAdapter
addWindowListener(windowCloser);


//setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

}//end constructor PersonalNote

//*** Action Performed...
public void actionPerformed(ActionEvent ae){

String takeAction = ae.getActionCommand();

//if(takeAction.equals("personalrefresh")){
//personalNoteTextArea.setText("");
//}//end if...

if(takeAction.equals("saveas")){
    try{
    FileDialog saveAsFileDialog = new FileDialog(this,interfaceString[102],FileDialog.SAVE);
    System.out.println("ref = "+ref);
    //saveAsFileDialog.setDirectory(ref+".doc");
    //saveAsFileDialog.setFile(ref+".doc");
    //saveAsFileDialog.setBackground(frameBackground);
    //saveAsFileDialog.repaint();
    saveAsFileDialog.setVisible(true);
    
    if(saveAsFileDialog.getFile()!=null){
    File personalNoteFile = new File(saveAsFileDialog.getDirectory(),saveAsFileDialog.getFile());
    System.out.print(saveAsFileDialog);
    FileWriter fw = new FileWriter(personalNoteFile);
    //Document doc = personalNoteTextArea.getDocument();
    //String source = doc.getText(0,doc.getLength());
    personalNoteTextArea.selectAll();
    String source = personalNoteTextArea.getSelectedText();
    fw.write(source);
    fw.close();


    //char buffer[] = new char[source.length()];
    //source.getChars(0,source.length(),buffer,0);
    //fw.write(buffer);
    }//end if...
    else{
    System.out.print(saveAsFileDialog);
    }//end else...
    }//end try...
    catch(Exception e){System.out.print(e);}//end catch...

}//end if...


if(takeAction.equals("close")){
//save the content of the text area b4 closing...

personalNoteVector.set(personalNoteDatabaseIndex,personalNoteTextArea.getText());
serializer(personalNoteVector,currentUser+"_pnv.vec");

//personalNoteVector.add(personalNoteDatabaseIndex+personalNoteTextArea.getText());
System.out.println("personalNoteVector = "+personalNoteVector);

setVisible(false);
nextVerseButton.setEnabled(true);
previousVerseButton.setEnabled(true);
}//end if...


if(takeAction.equals("printnote")){
PrintPersonalNote();
}//end if

if(takeAction.equals("chooseprinter")){

printerJob = PrinterJob.getPrinterJob();
System.out.println("printer name ="+printerJob);

printerJob.printDialog();

printerJob.setCopies(printerJob.getCopies());
System.out.println("number of copies ="+printerJob.getCopies());
}//end if 


if(takeAction.equals("copy")){
personalNoteTextArea.copy();
}//end if

if(takeAction.equals("cut")){
personalNoteTextArea.cut();
}//end if

if(takeAction.equals("paste")){
personalNoteTextArea.paste();
}//end if

if(takeAction.equals("selectall")){
personalNoteTextArea.selectAll();
}//end if


}//end actionPerformed...

public void itemStateChanged(ItemEvent ie){
}//end itemStateChanged


public void PrintPersonalNote(){
//create other components for the confirmation dialod...
Box printDialogBox =new Box(BoxLayout.Y_AXIS);

printDialogBox.add(new JLabel("   "));
Box buttonBox = new Box(BoxLayout.X_AXIS);
printDialogBox.add(buttonBox);
includeTopicCB = new Checkbox(interfaceString[105],true);
includeTopicCB.addItemListener(this);
buttonBox.add(includeTopicCB);

printDialogBox.add(new JLabel("                                            "));
buttonBox = new Box(BoxLayout.X_AXIS);
printDialogBox.add(buttonBox);
includeTextCB = new Checkbox(interfaceString[106],true);
includeTextCB.addItemListener(this);
buttonBox.add(includeTextCB);


printDialogBox.add(new JLabel("   "));
buttonBox = new Box(BoxLayout.X_AXIS);
printDialogBox.add(buttonBox);


JButton choosePrinterButton = new JButton("  "+interfaceString[142]+" ");
choosePrinterButton.addActionListener(this);
choosePrinterButton.setActionCommand("chooseprinter");
buttonBox.add(choosePrinterButton);

printDialogBox.add(new JLabel("   "));

buttonBox = new Box(BoxLayout.X_AXIS);
printDialogBox.add(buttonBox);

JButton helpButton = new JButton("            "+interfaceString[7]+"           ");
//buttonBox.add(helpButton);


  //create a confirmation dialog...
int returnValue = JOptionPane.CANCEL_OPTION;



while(returnValue !=0){
returnValue = printDialog.showConfirmDialog(this,printDialogBox, interfaceString[104], JOptionPane.OK_CANCEL_OPTION);

System.out.println("returnValue ="+returnValue);

if(returnValue ==0){
    System.out.println("printer name ="+printerJob);
    printerJob.setPrintable(this);
    
      try {
         printerJob.print();
         } catch (PrinterException e) {
        e.printStackTrace();
      }//end catch
    
}//end if
else{
returnValue = 0;
System.out.println("returnValue ="+returnValue);
}//end if

}//end while


//System.exit(0);

//System.exit(0);
    
}//end PrintPersonalNote


public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
   
     System.out.println("number of copies ="+printerJob.getCopies());
     System.out.println("pageIndex ="+pageIndex);
    
    if (pageIndex >=1) {
      return Printable.NO_SUCH_PAGE;
    }//end if

    // Translate coordiantes to drawable area
    g.translate((int) pf.getImageableX(), (int) pf.getImageableY());
    Graphics2D g2d = (Graphics2D)g;

int pageWidth = (int)pf.getImageableWidth();
int pageHeight = (int)pf.getImageableHeight();

if(includeTopicCB.getState()){
printText(g2d,"Topic: "+todayReviewTopic, pageWidth, 0, 0);
System.out.println("lastLinePosition after topic = "+lastLinePosition);
}//end if


if(includeTextCB.getState()){
printText(g2d,todayReviewBook +" "+todayReviewChapterVerse+" -  "+todayReviewText, pageWidth, 0, lastLinePosition);
System.out.println("lastLinePosition after text = "+lastLinePosition);
}//end if


//g2d.drawString(text,20,20);  
printText(g2d,interfaceString[99]+": "+personalNoteTextArea.getText(), pageWidth,0 ,lastLinePosition);
System.out.println("lastLinePosition after personal note = "+lastLinePosition);
return Printable.PAGE_EXISTS;
}//end print method 




}//end class PersonalNote...


// frame class for Practice pad...

/**
* Another interesting and vital tool in the “Verse Revision” section is the “Practice Pad”. Click the “Practice Pad” button to display its window. Use it to memorize the passage by typing the words/phrases one after the other; as you begin to type, the practice pad correcting function starts to check your text for correction. If any word is typed wrongly, it will be corrected. However, note that there are two types of correction modes: word-by-word and phrase-by-phrase. You can choose anyone of them from the “Options” menu and then “Correction Mode”.
*/
public class PracticePad extends JFrame implements ActionListener, ItemListener{

//private JButton refreshButton;
private JButton closeButton;
private JCheckBoxMenuItem  phrase;


public PracticePad(String currentReference){
super(currentReference);
getContentPane().setLayout(new BorderLayout());
setBackground(frameBackground);
//*** Menu Bar Components *******
JMenuBar mBar = new JMenuBar();
setJMenuBar(mBar);

//.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));

JMenu mFile = new JMenu(interfaceString[32]);
mBar.add(mFile);

JMenu mOptions = new JMenu(interfaceString[34]+"...");
mBar.add(mOptions);

JMenu mCorrectionMode = new JMenu(interfaceString[109]);
mOptions.add(mCorrectionMode);

//*** Menu Item Components & Action Listeners *******

ButtonGroup bg = new ButtonGroup();

JRadioButtonMenuItem wordByWordMenuItem = new JRadioButtonMenuItem(interfaceString[111]);
wordByWordMenuItem.setMnemonic(KeyEvent.VK_W);
wordByWordMenuItem.setSelected(true);
wordByWordMenuItem.addActionListener(this);
wordByWordMenuItem.setActionCommand("wordbyword");
bg.add(wordByWordMenuItem);
mCorrectionMode.add(wordByWordMenuItem);

JRadioButtonMenuItem phraseByPhraseMenuItem = new JRadioButtonMenuItem(interfaceString[112]);
phraseByPhraseMenuItem.setMnemonic(KeyEvent.VK_P);
phraseByPhraseMenuItem.addActionListener(this);
phraseByPhraseMenuItem.setActionCommand("phrasebyphrase");
bg.add(phraseByPhraseMenuItem);
mCorrectionMode.add(phraseByPhraseMenuItem);


//mCorrectionMode.add(new JSeparator());

JMenuItem  close = new JMenuItem(interfaceString[110],KeyEvent.VK_C);
close.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
mFile.add(close);
close.addActionListener(this);
close.setActionCommand("close");


Box practicePadBox = new Box(BoxLayout.Y_AXIS);
getContentPane().add(practicePadBox);

practicePadTextArea = new JTextArea(); 
practicePadBox.add(new JScrollPane(practicePadTextArea,JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,JScrollPane.HORIZONTAL_SCROLLBAR_NEVER  ));
practicePadTextArea.setEditable(true);    
practicePadTextArea.setWrapStyleWord(true);
practicePadTextArea.setLineWrap(true);  
practicePadTextArea.setCaretColor(Color.WHITE);

//default settings
practicePadTextArea.setFont(new Font("Tahoma",Font.PLAIN,12));
practicePadTextArea.setForeground(Color.WHITE);
practicePadTextArea.setBackground(new Color(110,110,110));

practicePadBox.add(new JLabel("  "));

Box controllButtonBox = new Box(BoxLayout.X_AXIS);
practicePadBox.add(controllButtonBox);

closeButton = new JButton(interfaceString[110]);
controllButtonBox.add(closeButton);
closeButton.addActionListener(this);
closeButton.setActionCommand("close");

JButton helpButton = new JButton(interfaceString[7]);
//controllButtonBox.add(helpButton);

practicePadBox.add(new JLabel("  "));


//**** Frame Settings ***************
setSize (300,300);
setVisible(true);
toFront();
setResizable(false);
setBackground(Color.LIGHT_GRAY);
Image img = Toolkit.getDefaultToolkit().getImage("walkingBible.jpg");  
this.setIconImage(img); 

WindowListener windowCloser = new WindowAdapter (){
public void windowClosing (WindowEvent we){
setVisible(false);
stopPracticePadThread = true;
}// end windowClosing
};//end WindowAdapter
addWindowListener(windowCloser);

}//end constructor PracticePad


//**** Handle item event
public void itemStateChanged(ItemEvent ie){
}//end itemStateChanged

//*** Action Performed...
public void actionPerformed(ActionEvent ae){
String takeAction = ae.getActionCommand();

if(takeAction.equals("close")){
setVisible(false);
stopPracticePadThread = true;
}//end if...

if(takeAction.equals("wordbyword")){
correctionByPhrase = false;
System.out.println("correctionByPhrase "+correctionByPhrase);
System.out.println("takeAction = "+takeAction);
}//end if...

if(takeAction.equals("phrasebyphrase")){
correctionByPhrase = true;
System.out.println("correctionByPhrase "+correctionByPhrase);
System.out.println("takeAction = "+takeAction);
}//end if...


}//end actionPerformed...

}//end class PracticePad...

//TimeRemainingPanel class

/**
This class is used to time the user during review. By default, the timer for a review session is get to 5 minutes. Once the “Next v” button is pressed, the timer starts ticking while the time remaining is being displayed as well. If you want to change these default settings, right-click the “Time Remaining” label to display a context menu.
*/

public class TimeRemainingPanel extends JPanel implements Runnable, ActionListener,MouseListener {
//Thread runner;
private JLabel timeRemainingLabel = new JLabel(interfaceString[93]+": -:--       ");
private long reviewDuration = 5*60*1000;
private JPopupMenu timeRemainingPopupMenu;
private JMenu durationMenu;
private long timeElapsed = 0; 
private long timeRemaining = 0; 
private long pauseTime = 0;
private Date nowDate = null;
private long nowLong = 0;

private JMenuItem fiveMinutesMenu;
private JMenuItem tenMinutesMenu;
private JMenuItem fifteenMinutesMenu;
private JMenuItem twentyMinutesMenu;

private JMenuItem stopTimingMenu;
private JMenuItem startTimingMenu;
private JMenuItem resetTimingMenu;

TimeRemainingPanel(){

//add(new JLabel("  "));
add(timeRemainingLabel);
//timeRemainingLabel.setForeground(Color.RED);
timeRemainingLabel.setFont(new Font("Tahoma",Font.PLAIN,12));
timeRemainingLabel.addMouseListener(this);
//timeRemainingLabel.setBorder(raisedBevelBorder);

timeRemainingPopupMenu = new JPopupMenu("ReviewTimePopup");
timeRemainingLabel.add(timeRemainingPopupMenu);


durationMenu = new JMenu(interfaceString[94]);
durationMenu.setBackground(Color.LIGHT_GRAY);

fiveMinutesMenu = new JMenuItem("5 "+interfaceString[98]);
durationMenu.add(fiveMinutesMenu);
fiveMinutesMenu.addActionListener(this);
fiveMinutesMenu.setActionCommand("fiveminutes");

tenMinutesMenu = new JMenuItem("10 "+interfaceString[98]);
durationMenu.add(tenMinutesMenu);
tenMinutesMenu.addActionListener(this);
tenMinutesMenu.setActionCommand("tenminutes");

fifteenMinutesMenu = new JMenuItem("15 "+interfaceString[98]);
durationMenu.add(fifteenMinutesMenu);
fifteenMinutesMenu.addActionListener(this);
fifteenMinutesMenu.setActionCommand("fifteenminutes");

twentyMinutesMenu = new JMenuItem("20 "+interfaceString[98]);
durationMenu.add(twentyMinutesMenu);
twentyMinutesMenu.addActionListener(this);
twentyMinutesMenu.setActionCommand("twentyminutes");

timeRemainingPopupMenu.add(durationMenu);

stopTimingMenu = new JMenuItem(interfaceString[95]);
timeRemainingPopupMenu.add(stopTimingMenu);
stopTimingMenu.addActionListener(this);
stopTimingMenu.setActionCommand("stoptiming");
stopTimingMenu.setEnabled(false); 

startTimingMenu = new JMenuItem(interfaceString[96]);
timeRemainingPopupMenu.add(startTimingMenu);
startTimingMenu.addActionListener(this);
startTimingMenu.setActionCommand("starttiming");
startTimingMenu.setEnabled(false); 

resetTimingMenu = new JMenuItem(interfaceString[97]);
timeRemainingPopupMenu.add(resetTimingMenu);
resetTimingMenu.addActionListener(this);
resetTimingMenu.setActionCommand("resettiming");
resetTimingMenu.setEnabled(false);

if(runner == null){
 runner = new Thread(this);
 runner.start();
}//end if
}//end constructor TimeRemainingPanel

public void run(){
while(runner != null){
 //call the timeRemaining method
  repaint();
 timeRemaining();
try{
    Thread.sleep(10);
 }//end try
 catch(InterruptedException e){ }//end catch

}//end while
}//end method run

//create the timeRemaining method
public void timeRemaining(){

if(resetTimer){
startTimeDate = new Date();
startTimeLong = startTimeDate.getTime();
resetTimer = false;
}//end if

if(startTiming){
nowDate = new Date();
nowLong = nowDate.getTime();
timeElapsed = nowLong - startTimeLong; 
timeRemaining = reviewDuration - timeElapsed; 
}//end if...
else{
nowDate = new Date();
pauseTime = nowDate.getTime() - nowLong; 
}//end else

if(timeRemaining <=0 && startTiming){
//display message
JOptionPane.showMessageDialog(this, interfaceString[127]+"!",interfaceString[126]+"!",JOptionPane.PLAIN_MESSAGE);
//runner = null;
startTiming = false;
resetTimer = true;
startTimingMenu.setEnabled(true);
stopTimingMenu.setEnabled(false);

}//end if
else if(startTiming){
//timeRemainingLabel.setBorder(raisedBevelBorder);
timeRemainingLabel.setText(interfaceString[93]+": "+timeUnit(timeRemaining)+"     ");
//System.out.println("reviewDuration"+reviewDuration);
stopTimingMenu.setEnabled(true); 
resetTimingMenu.setEnabled(true);
}//end else

}//end method timeRemaining method


//create time unit method
public String timeUnit(long timeInMilliseconds){
long timeInSeconds = timeInMilliseconds/1000;

int hours = 0, minutes = 0, seconds = 0;

hours = (int)timeInSeconds/3600;
timeInSeconds = timeInSeconds - (hours*3600);
minutes = (int)timeInSeconds/60;
timeInSeconds = timeInSeconds - (minutes*60);
seconds = (int)timeInSeconds; 

if(seconds <=9){
return minutes+":"+"0"+seconds;  
}//end if
else{
return minutes+":"+seconds;  
}//end

}//end method timeUnit

///#####
public void actionPerformed(ActionEvent ae){

String takeAction = ae.getActionCommand();

if(takeAction.equals("fiveminutes")){
System.out.println("takeAction = "+takeAction);
reviewDuration = 5*60*1000;
}//end if...

if(takeAction.equals("tenminutes")){
System.out.println("takeAction = "+takeAction);
reviewDuration = 10*60*1000;
}//end if...

if(takeAction.equals("fifteenminutes")){
System.out.println("takeAction = "+takeAction);
reviewDuration = 15*60*1000;
}//end if...

if(takeAction.equals("twentyminutes")){
System.out.println("takeAction = "+takeAction);
reviewDuration = 20*60*1000;
}//end if...


if(takeAction.equals("starttiming")){
System.out.println("takeAction = "+takeAction);
startTimeLong = startTimeLong + pauseTime;
startTiming = true;
startTimingMenu.setEnabled(false);
stopTimingMenu.setEnabled(true);
}//end if...


if(takeAction.equals("stoptiming")){
System.out.println("takeAction = "+takeAction);
startTiming = false;
startTimingMenu.setEnabled(true);
stopTimingMenu.setEnabled(false);
}//end if...


if(takeAction.equals("resettiming")){
System.out.println("takeAction = "+takeAction);
startTimeDate = new Date();
startTimeLong = startTimeDate.getTime();
}//end if...


}//end actionPerformed method


//%%%%%
public void mousePressed(MouseEvent me){

System.out.println("component = "+me.getComponent());
System.out.println("\nparam string = "+me.paramString());
System.out.println("\n source = "+me.getSource());
System.out.println("\n id = "+me.getID());

if(me.getModifiers() == InputEvent.BUTTON3_MASK){
timeRemainingPopupMenu.show(me.getComponent(),me.getX(),me.getY());
}//end if

}//end mousePressed method

public void mouseClicked(MouseEvent me){};
public void mouseReleased(MouseEvent me){};
public void mouseEntered(MouseEvent me){};
public void mouseExited(MouseEvent me){};


}//end class TimeRemainingPanel 

}// end class VervesRevision

//+++++

/**
* This class is used to correct the user input when working with "Practice Pad".
*/

public class PracticePadCorrectionMode implements Runnable {
Thread runner;
transient private StringTokenizer st;
transient private StringTokenizer todayReviewTextToken;

PracticePadCorrectionMode(){
if(runner == null){
 runner = new Thread(this);
 runner.start();
}//end if
}//end constructor PracticePadCorrectionMode

public void run(){

if(stopPracticePadThread){
runner = null;
}//end if

while(runner != null){
 //call the practicePadCorrector method
if(!stopPracticePadThread){
practicePadCorrector();
}//end if
else{Thread.yield();}//end else

try{
    Thread.sleep(1500);
 }//end try
 catch(InterruptedException e){ }//end catch

}//end while
}//end method run

//create the practicePadCorrector method
public void practicePadCorrector(){
String phraseDelimeter = "\n\r,;-:";
String practiceText = practicePadTextArea.getText();    
int wordsWritten = 0;

if(practiceText.equals("")){
System.out.println("No Text!");
}//end if...
else{
if(correctionByPhrase){
st = new StringTokenizer(practiceText,phraseDelimeter,true); 
wordsWritten = st.countTokens();
System.out.println("There is Text! "+wordsWritten);

todayReviewTextToken = new StringTokenizer(todayReviewText,phraseDelimeter,true); 
System.out.println("todayReviewText= "+todayReviewTextToken.countTokens());
}//end if...
else{
st = new StringTokenizer(practiceText); 
wordsWritten = st.countTokens();
System.out.println("There is Text! "+wordsWritten);

todayReviewTextToken = new StringTokenizer(todayReviewText); 
System.out.println("todayReviewText= "+todayReviewTextToken.countTokens());
}//end else...


if(wordsWritten > todayReviewTextToken.countTokens()){
wordsWritten = todayReviewTextToken.countTokens();
}//end if

practicePadTextArea.setText(""); 
for(int i=0;i<wordsWritten;i++){
if(correctionByPhrase){
practicePadTextArea.append(todayReviewTextToken.nextToken()); 
int position = (int)practicePadTextArea.getText().length();
practicePadTextArea.setCaretPosition(position);
}//end if
else{
practicePadTextArea.append(todayReviewTextToken.nextToken()+" "); 
int position = (int)practicePadTextArea.getText().length();
practicePadTextArea.setCaretPosition(position);

}//end else...
}//end for

}//end else...

}//end practicePadCorrector

}//end class PracticePadCorrectionMode


//3...

/**
* The entire frequency of verse review for memorization is broken down into three levels – daily, weekly, and monthly. 
* Daily Schedule:  
* At the daily level (daily schedule) a particular verse is reviewed for five revision days. Note that the increment in days depends on the change in the date and the current revision day. That is, if a verse was accepted for review on January 1, no matter how many times it is reviewed on this day, the revision day for the verse is still day one. Thus, the revision day can only be incremented on a different date; this means that if you were not opportune to review the verse on January 2, and then you decided to do that on the 4th, then the revision day would be equal to two (i.e. the second revision day).
* Weekly Schedule:  
* After five revision days, the verse is promoted to the weekly level (weekly schedule). Here, a verse is reviewed for five revision weeks with an interval of not less than a week between review sessions. That is, if a verse were promoted to the weekly level on January 1, the next review session for this verse would be on any day not later than January 8; that is, if you decided to review the verse on January 9, the current revision week would be equal to two. In other words, a verse, at this level, is reviewed for five weeks; after which it’s promoted to the next level – the monthly schedule.
*
* Monthly Schedule:  
* At the “monthly level”, you will see a verse for review once in a month. Here, there is no upper boundary; that is, you keep on reviewing the verse forever till thy kingdom come!
*
* Note: Each day before you commence your review session, the application creates a queue for those verses that are due for revision. It’s automatic.
*/

public class Schedules extends JPanel{
//constructor...
public Schedules(){
setLayout(new BorderLayout());
setBackground(frameBackground);
//add(new JButton("Schedules "));

Box schedulesBox = new Box(BoxLayout.Y_AXIS);
add(schedulesBox); 
schedulesBox.add(new JLabel("  ")); 

final String [] columnHeads = {"Topic","Reference","Date"}; 
Object [][] data = {{"Topic","Reference","Date"}};
JTable schedulesTable = new JTable(data, columnHeads){ 
public boolean isCellEditable(int rowIndex, int vColIndex) { return false; } }; 

//schedulesTable.isCellEditable(1,1);
//public boolean isCellEditable(int nRow, int nCol) {
//    return false;
//}

//schedulesTable.setEditable(false);    
schedulesBox.add(new JScrollPane(schedulesTable)); 

schedulesBox.add(new JLabel("  ")); 
Box sortingBox = new Box(BoxLayout.X_AXIS);
schedulesBox.add(sortingBox);

sortingBox.add(new JLabel("Sort by...  ")); 

JRadioButton topicRadioButton = new JRadioButton("Topic",true); 
JRadioButton dateRadioButton = new JRadioButton("Date"); 
JRadioButton bookRadioButton = new JRadioButton("Book"); 

sortingBox.add(topicRadioButton);
sortingBox.add(dateRadioButton);
sortingBox.add(bookRadioButton);

ButtonGroup sortingButtonGroup = new ButtonGroup(); 
sortingButtonGroup.add(topicRadioButton);
sortingButtonGroup.add(dateRadioButton);
sortingButtonGroup.add(bookRadioButton);

schedulesBox.add(new JLabel("  ")); 

JCheckBox descendingOrderCB = new JCheckBox("Descending Order");
sortingBox.add(new JLabel("    ")); 
sortingBox.add(descendingOrderCB); 

JButton removeVerseButton = new JButton("    Remove Verse    ");
Box removeVerseBox = new Box(BoxLayout.X_AXIS); 
removeVerseBox.add(removeVerseButton);
removeVerseBox.add(new JLabel(" "));
schedulesBox.add(removeVerseBox); 
schedulesBox.add(new JLabel("  ")); 

}//end constructor Schedules 



}// end class Schedules 


//4...

/**
This class is used for print review cards.
*/

public class PrintCards extends JPanel implements Printable,ItemListener, ActionListener{

private String selectedRowIndex = "";
private String selectedTopicCode = "";
private String selectedTopic = "";
private String selectedBookCode = "";
private String selectedBook = "";
private String selectedChapterVerse = "";
private String selectedText = "";
private String selectedVerseSummary = "";
private String selectedMansOpinion = "";
private String selectedImage = "";
private String selectedTranslation = "";
private String selectedReviewDate = "";

private int bookIndex = 0;

private JButton addToPrintButton;
private JButton removeFromPrintButton;
private JButton clearPrintButton;
private JButton printButton;

private Image img;
private Image img2 []; 
//String defaultPrinter = ""; 
PrinterJob printerJob = PrinterJob.getPrinterJob();
private boolean reversePage = false;
private JOptionPane printDialog = new JOptionPane();

private int printVectorSize = 0;
private int numberOfPages = 0;
private int remainder = 0;
private int verseIndexFrontPage = -1;
private int verseIndexReversePage = -1;
private int printVectorIndexFrontPage = -1;
private int printVectorIndexReversePage = -1;
private int startPosition = 0;
private boolean printOnce = false;
private int oddPage = 0;
private Checkbox includeReviewDateCB,includePerforationCB;
private Box printCardsBox;
private Box topicsSelectBox;
private Box booksBox; 
private Box topicsBox; 
private JComboBox selectByComboBox;
 
private Object[] nodes = new Object[1];
private DefaultMutableTreeNode allTopics, topic, verseSummary,node;
private JScrollPane treeScrollPane = new JScrollPane();
private DefaultMutableTreeNode top = null; 
private TreePath path = null;

//--- Create a string and assign the text
          String text = new String ();


//constructor...1
public PrintCards(){
setLayout(new BorderLayout());
setBackground(frameBackground);

printCardsBox = new Box(BoxLayout.X_AXIS);
add(printCardsBox);

printCardsBox.add(new JLabel("   "));

topicsSelectBox = new Box(BoxLayout.Y_AXIS);
printCardsBox.add(topicsSelectBox);

//topicsSelectBox.add(new JLabel("Topics"));


//@@@@@@@@

selectByComboBox = new JComboBox();
topicsSelectBox.add(selectByComboBox);
 
if(selectByTopicsPrint){
selectByComboBox.addItem(interfaceString[78]);
selectByComboBox.addItem(interfaceString[79]);
}//end if...
else{
selectByComboBox.addItem(interfaceString[79]);
selectByComboBox.addItem(interfaceString[78]);
}//end else...

selectByComboBox.addItemListener(this); 


booksBox = new Box(BoxLayout.Y_AXIS); 
topicsBox = new Box(BoxLayout.Y_AXIS); 

topicsSelectBox.add(new JLabel("   ") ); 

//&&&&&&&&&
//Select by Topics...
renderer = new DefaultTreeCellRenderer();

if(selectByTopicsPrint){
//create the topics tree...
topicsTreePrint();
}// end if...

///&&&&&&&

//Select by books...
if(!selectByTopicsPrint){
//&&& create books tree for printing...
booksTreePrint();
}// end if...



///$$$$$$$$

printCardsBox.add(new JLabel("  "));

Box passagesBox = new Box(BoxLayout.Y_AXIS);
printCardsBox.add(passagesBox);

passagesBox.add(new JLabel("   ")); 


//printList = new List();

//default settings
printList.setFont(new Font("Tahoma",Font.PLAIN,12));
printList.setForeground(Color.BLACK);
printList.setBackground(new Color(220,220,220));

//printListModel.setSize(20);
Box leftAlign = new Box(BoxLayout.X_AXIS);
passagesBox.add(leftAlign);
leftAlign.add(new JLabel(interfaceString[129]+":                                                "));
passagesBox.add(new JScrollPane(printList), BorderLayout.WEST);
passagesBox.add(new JLabel("  "));

//printTextVector = new Vector();

printCardsBox.add(new JLabel("  "));

Box printOptionsBox = new Box(BoxLayout.Y_AXIS);
printCardsBox.add(printOptionsBox);


Box addReviewBox = new Box(BoxLayout.X_AXIS);
printOptionsBox.add(addReviewBox); 

addReviewButton = new JButton(" "+interfaceString[128]+"... ");
addReviewButton.setToolTipText(interfaceString[130]); 
addReviewButton.addActionListener(this); 
addReviewButton.setActionCommand("addreview");
if(dailyRevisionVector.size()==0){
addReviewButton.setEnabled(false);
}//end if...
addReviewBox.add(addReviewButton);
printOptionsBox.add(new JLabel("   ")); 

Box addRemovePrintBox = new Box(BoxLayout.X_AXIS);
printOptionsBox.add(addRemovePrintBox); 

removeFromPrintButton = new JButton("<<");
addRemovePrintBox.add(removeFromPrintButton); 
removeFromPrintButton.addActionListener(this); 
removeFromPrintButton.setActionCommand("removefromprint");
removeFromPrintButton.setToolTipText(interfaceString[132]+"..."); 
if(printList.getModel().getSize()==0){
removeFromPrintButton.setEnabled(false);
}//end if
addRemovePrintBox.add(new JLabel("      ")); 

addToPrintButton = new JButton(">>");
addToPrintButton.addActionListener(this); 
addToPrintButton.setActionCommand("addtoprint");
//if(!continuePrinting){
addToPrintButton.setEnabled(false);
//}//end if
addRemovePrintBox.add(addToPrintButton); 
addToPrintButton.setToolTipText(interfaceString[131]+"..."); 


printOptionsBox.add(new JLabel("   ")); 

Box clearPrintBox = new Box(BoxLayout.X_AXIS);
printOptionsBox.add(clearPrintBox); 

clearPrintButton = new JButton(interfaceString[133]);
clearPrintButton.addActionListener(this); 
clearPrintButton.setActionCommand("clear");
if(printList.getModel().getSize()==0){
clearPrintButton.setEnabled(false); 
}//end if
clearPrintBox.add(clearPrintButton );
printOptionsBox.add(new JLabel("   ")); 


Box printBox = new Box(BoxLayout.X_AXIS);
printOptionsBox.add(printBox); 

printButton = new JButton("         "+interfaceString[38]+"         ");
printButton.addActionListener(this); 
printButton.setActionCommand("print");
if(printList.getModel().getSize()==0){
printButton.setEnabled(false); 
}//end if
printBox.add(printButton);

printCardsBox.add(new JLabel("   "));

}//end constructor...1 PrintCards

// constructor...2 PrintCards
public PrintCards(String arg){
System.out.println("Default constructor...PrintCards");
}//end constructor...2 PrintCards



//add verse to print list by double clicking the mouse
public MouseListener addToPrintListByMouse(){
//add mouse event listener...
 MouseListener ml = new MouseAdapter() {
     public void mousePressed(MouseEvent e) {
             if(e.getClickCount() == 1) {
              System.out.println("Single Clicking "+e.getClickCount());
             }
             else if(e.getClickCount() == 2) {
              if(addToPrintButton.isEnabled()){
              addVerseToPrintList();
              }
              System.out.println("Double Clicking "+e.getClickCount());
             }
        }
 };
return ml;
}//end method addToPrintListByMouse...


//### create topicsTreePrint...
public void topicsTreePrint(){
topicsSelectBox.add(topicsBox, BorderLayout.WEST); 
Box alignLeftBox = new Box(BoxLayout.X_AXIS);
topicsBox.add(alignLeftBox);
alignLeftBox.add(new JLabel(interfaceString[77]+"...                                                   "));
topicsBox.add(selectByComboBox);

topicsBox.add(new JLabel("  ")); 
top = new DefaultMutableTreeNode(new NodeInfo(1, interfaceString[151]));
            nodes[0] = top;

            //topic #1
            boolean newTopic = true;
            int topicIndex = 0;
            int databaseTopicIndex = 0; 
            allTopics = top;
            int verseSummaryId= 0;

            //use this for loop to create the tree: for selection by TOPIC
            for(int i=0;i<database.length;i++){
            
            databaseTopicIndex = Integer.parseInt(database[i][0]); 
            //System.out.println("databaseTopicIndex: " +databaseTopicIndex);
            if(topicIndex != databaseTopicIndex){
            topicIndex = databaseTopicIndex; 
            //System.out.println("topicIndex: " +topicIndex);
            newTopic = true;
            }//end if...            
            
            if(newTopic){
            allTopics = top;
            node = new DefaultMutableTreeNode(new NodeInfo(topicIndex , topicsString[topicIndex]));
		allTopics.add(node);
            allTopics= node;
		newTopic = false;
            }//if...
                    
//*^^$$$$ add a mark to those verses that are already in the dailyRevisionVector...
         
           if(dailyRevisionVector.size()!=0){

             for(int t=0; t<dailyRevisionVector.size();t++){
               //getting the cell value from vector of vectors...
               int index = Integer.parseInt(((Vector)dailyRevisionVector.get(t)).get(0)+""); 
               if(index ==i){
                 verseSummaryId = Integer.parseInt(""+i+""+4); 
                 node = new DefaultMutableTreeNode(new NodeInfo(verseSummaryId, "* "+database [i][4]));
                 allTopics.add(node);
                 verseIsAccepted = true;
              }//end if
                
             }//end for(t)           

               if(!verseIsAccepted){
                 verseSummaryId = Integer.parseInt(""+i+""+4); 
                 node = new DefaultMutableTreeNode(new NodeInfo(verseSummaryId, database [i][4]));
                 allTopics.add(node);
                 verseIsAccepted = false;
               }//end if...
                else{
                 verseIsAccepted = false;
                }//end else... 

           }//end if
           else{
                  verseSummaryId = Integer.parseInt(""+i+""+4); 
                 node = new DefaultMutableTreeNode(new NodeInfo(verseSummaryId, database [i][4]));
                 allTopics.add(node);
      	   }//end else
  //*^^$$$$ add a mark...
      	                 
            }//end of for...

                      
		topicsTreeModel = new DefaultTreeModel(top);
		//topicsTreeModel.setBackground(Color.RED);
            topicsTree = new JTree(topicsTreeModel);
            topicsTree.putClientProperty("JTree.lineStyle", "Angled"); 

                //set the default color settings 
                topicsTree.setBackground(new Color(110,110,110));
                topicsTree.setFont(new Font("Tahoma",Font.PLAIN,12));
                renderer.setBackgroundNonSelectionColor(new Color(110,110,110));
                renderer.setBackgroundSelectionColor(new Color(117,117,255));
                renderer.setTextNonSelectionColor(Color.WHITE);      
                renderer.setTextSelectionColor(Color.WHITE);      


		//DefaultTreeCellRenderer renderer = new DefaultTreeCellRenderer();
		renderer.setOpenIcon(new ImageIcon("opened.gif"));
		renderer.setClosedIcon(new ImageIcon("closed.gif"));
            renderer.setLeafIcon(new ImageIcon("leaf.jpg"));

            //renderer.setLeafIcon(new ImageIcon("greenleaf.jpg"));
            //renderer.setLeafIcon(new ImageIcon("redleaf.jpg"));
        	
            topicsTree.setCellRenderer(renderer);

		topicsTree.setShowsRootHandles(true); 
		topicsTree.setEditable(false);
		path = new TreePath(nodes);
		topicsTree.setSelectionPath(path);

		topicsTree.addTreeSelectionListener(new treeSelectionListener());

		treeScrollPane.getViewport().add(topicsTree);
		topicsBox.add(treeScrollPane);
topicsBox.add(new JLabel("  "));
//topicsBox.add(new JLabel("  "));

MouseListener add = addToPrintListByMouse();
topicsTree.addMouseListener(add);

}//end topicsTreePrint method...

//create books tree for printing...
public void booksTreePrint(){

topicsSelectBox.add(booksBox, BorderLayout.WEST); 
//booksBox.add(new JLabel("  ")); 
Box alignLeftBox = new Box(BoxLayout.X_AXIS);
booksBox.add(alignLeftBox);
alignLeftBox.add(new JLabel(interfaceString[77]+"...                                                   "));
booksBox.add(selectByComboBox);
booksBox.add(new JLabel("   ")); 
//booksBox.add(new JLabel("Reference:")); 
//Box referenceBox = new Box(BoxLayout.Y_AXIS);
//booksBox.add(referenceBox);
//booksBox.add(new JLabel("   ")); 

// creating the tree for selecting by BOOKs...
            top = new DefaultMutableTreeNode(new NodeInfo(1, interfaceString[152]));
		DefaultMutableTreeNode allBooks;
            nodes[0] = top;

            //topic #1
            boolean newBook = true;
            //int bookIndex = 0;
            allBooks = top;
            int chapterVerseId = 0;
            int databaseBookIndex = 0; 
            //use this for loop to create the tree: for selection by BOOK


        for(int j=0;j<booksString.length;j++){
           newBook = true;
           bookIndex = j;
           ArrayList tempArrayList = new ArrayList();

           for(int i=0;i<database.length;i++){
                 
                 databaseBookIndex = Integer.parseInt(database [i][1]); 
                 //bookIndex = Integer.parseInt(booksString[bookIndex]); 

                 if(bookIndex == databaseBookIndex){
                   System.out.println("bookIndex : " +bookIndex );
                   tempArrayList.add(database[i][2]);
                 }//end if...

           }// end for(i)...

            Object tempArray[] = tempArrayList.toArray();
            Arrays.sort(tempArray);

            //the symbol ":"
            String withoutSymbol [] = new String[tempArray.length];
            
            if(newBook){
            allBooks = top;
            node = new DefaultMutableTreeNode(new NodeInfo(bookIndex , booksString[bookIndex]));
		allBooks.add(node);
            allBooks= node;
		newBook = false;
            }//if...
                 
                 for(int k=0; k<tempArray.length;k++){
                    for(int l=0;l<database.length;l++){
                    databaseBookIndex = Integer.parseInt(database[l][1]); 
                    if(tempArray[k].equals(database[l][2])&& (bookIndex == databaseBookIndex)){
                    chapterVerseId = Integer.parseInt(""+l+""+2); 
                    String verseChapterStr = (String)tempArray[k];

                        //*^^$$$$ add a mark to those verses that are already in the dailyRevisionVector...
         
           if(dailyRevisionVector.size()!=0){

             for(int t=0; t<dailyRevisionVector.size();t++){
               //getting the cell value from vector of vectors...
               int index = Integer.parseInt(((Vector)dailyRevisionVector.get(t)).get(0)+""); 
               if(index ==l){
                 if(verseChapterStr.startsWith("00")){
                       String verseChapterStr2 = verseChapterStr.substring(2);
                       //verseChapterStr2.setForeground(Color.RED); 
                       node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,"* "+verseChapterStr2));
                       allBooks.add(node);
                      }//end if...
                      else  if(verseChapterStr.startsWith("0")){
                       String verseChapterStr2 = verseChapterStr.substring(1);
                       //verseChapterStr2.setForeground(Color.RED); 
                       node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,"* "+verseChapterStr2));
                       allBooks.add(node);
                      }//end if...
                       else {                    
                       node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,"* "+(String)tempArray[k]));
                       allBooks.add(node);
                       }//end else... 

                 verseIsAccepted = true;
              }//end if
                
             }//end for(t)           

               if(!verseIsAccepted){
                 if(verseChapterStr.startsWith("00")){
                       String verseChapterStr2 = verseChapterStr.substring(2);
                       //verseChapterStr2.setForeground(Color.RED); 
                       node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,verseChapterStr2));
                       allBooks.add(node);
                      }//end if...
                      else if(verseChapterStr.startsWith("0")){
                       String verseChapterStr2 = verseChapterStr.substring(1);
                       //verseChapterStr2.setForeground(Color.RED); 
                       node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,verseChapterStr2));
                       allBooks.add(node);
                      }//end if...
                       else {                    
                       node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,(String)tempArray[k]));
                       allBooks.add(node);
                       }//end else... 
                 verseIsAccepted = false;
               }//end if...
                else{
                 verseIsAccepted = false;
                }//end else... 

           }//end if
           else{
                  if(verseChapterStr.startsWith("00")){
                       String verseChapterStr2 = verseChapterStr.substring(2);
                       //verseChapterStr2.setForeground(Color.RED); 
                       node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,verseChapterStr2));
                       allBooks.add(node);
                      }//end if...
                      else if(verseChapterStr.startsWith("0")){
                       String verseChapterStr2 = verseChapterStr.substring(1);
                       //verseChapterStr2.setForeground(Color.RED); 
                       node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,verseChapterStr2));
                       allBooks.add(node);
                      }//end if...
                       else {                    
                       node = new DefaultMutableTreeNode(new NodeInfo(chapterVerseId,(String)tempArray[k]));
                       allBooks.add(node);
                       }//end else... 

      	   }//end else
  //*^^$$$$ add a mark...
                   
                    }//end if...
                    }//end for(l)...
                 }//end for(k)...

        }//end of for(j)...




                      
		booksTreeModel = new DefaultTreeModel(top);
		booksTree = new JTree(booksTreeModel);
            booksTree.putClientProperty("JTree.lineStyle", "Angled"); 

                //set the default color settings 
                booksTree.setBackground(new Color(110,110,110));
                booksTree.setFont(new Font("Tahoma",Font.PLAIN,12));
                renderer.setBackgroundNonSelectionColor(new Color(110,110,110));
                renderer.setBackgroundSelectionColor(new Color(117,117,255));
                renderer.setTextNonSelectionColor(Color.WHITE);      
                renderer.setTextSelectionColor(Color.WHITE);      
		

		renderer.setOpenIcon(new ImageIcon("opened.gif"));
		renderer.setClosedIcon(new ImageIcon("closed.gif"));
            renderer.setLeafIcon(new ImageIcon("leaf.jpg"));

            //renderer.setLeafIcon(new ImageIcon("greenleaf.jpg"));
            //renderer.setLeafIcon(new ImageIcon("redleaf.jpg"));
        	
            booksTree.setCellRenderer(renderer);

		booksTree.setShowsRootHandles(true); 
		booksTree.setEditable(false);
		path = new TreePath(nodes);
		booksTree.setSelectionPath(path);

		booksTree.addTreeSelectionListener(new treeSelectionListener());

		treeScrollPane.getViewport().add(booksTree);
		booksBox.add(treeScrollPane);
		//booksBox.add(booksTree);
booksBox.add(new JLabel("   "));

MouseListener add = addToPrintListByMouse();
booksTree.addMouseListener(add);

}//end booksTreePrint... 

//action performed...
public void actionPerformed(ActionEvent ae){
String takeAction = ae.getActionCommand();

if(takeAction.equals("addreview")){
//todaysVerseReviewVector
//{"topic code_0 ","book code_1","chapter:verse_2","text_3","verse summary_4","man's opinion_5","image filename_6"},
//****

Box timeIntervalBox = new Box(BoxLayout.Y_AXIS);

Box alignLeft = new Box(BoxLayout.X_AXIS);
timeIntervalBox.add(alignLeft);
alignLeft.add(new JLabel(interfaceString[136]));

timeIntervalBox.add(new JLabel("   "));
Box startTimeIBox = new Box(BoxLayout.X_AXIS);
timeIntervalBox.add(startTimeIBox);
startTimeIBox.add(new JLabel(interfaceString[137]+": "));
JComboBox startDayComboBox = new JComboBox();
for(int i=1;i<=31;i++){
if(i<10){
startDayComboBox.addItem("0"+i);
}//end if...
else{
startDayComboBox.addItem(i+"");
}//end else...

}//end for...
startTimeIBox.add(startDayComboBox);

JComboBox startMonthComboBox = new JComboBox();
for(int i=1;i<=12;i++){
if(i<10){
startMonthComboBox.addItem("0"+i);
}//end if...
else{
startMonthComboBox.addItem(i+"");
}//end else...

}//end for...
startTimeIBox.add(startMonthComboBox);

JComboBox startYearComboBox = new JComboBox();
for(int i=2003;i<=2040;i++){
startYearComboBox.addItem(i+"");
}//end for...
startTimeIBox.add(startYearComboBox);

timeIntervalBox.add(new JLabel("   "));
Box endTimeIBox = new Box(BoxLayout.X_AXIS);
timeIntervalBox.add(endTimeIBox);
endTimeIBox.add(new JLabel(interfaceString[138]+":    "));
JComboBox endDayComboBox = new JComboBox();
for(int i=1;i<=31;i++){
if(i<10){
endDayComboBox.addItem("0"+i);
}//end if...
else{
endDayComboBox.addItem(i+"");
}//end else...

}//end for...
endTimeIBox.add(endDayComboBox);

JComboBox endMonthComboBox = new JComboBox();
for(int i=1;i<=12;i++){
if(i<10){
endMonthComboBox.addItem("0"+i);
}//end if...
else{
endMonthComboBox.addItem(i+"");
}//end else...

}//end for...
endTimeIBox.add(endMonthComboBox);

JComboBox endYearComboBox = new JComboBox();
for(int i=2003;i<=2040;i++){
endYearComboBox.addItem(i+"");
}//end for...
endTimeIBox.add(endYearComboBox);


 //create a confirmation dialog...
int returnValue = JOptionPane.CANCEL_OPTION;

while(returnValue !=0){
returnValue = printDialog.showConfirmDialog(this,timeIntervalBox, interfaceString[135], JOptionPane.OK_CANCEL_OPTION);

System.out.println("returnValue ="+returnValue);

if(returnValue == 0){

//****
//get the time interval 
String startTimeStr = startDayComboBox.getSelectedItem()+"-"+startMonthComboBox.getSelectedItem()+"-"+startYearComboBox.getSelectedItem();
long startTimeLong = dateStringToLong(startTimeStr);
System.out.println("startTimeLong: "+startTimeLong);
    
String endTimeStr = endDayComboBox.getSelectedItem()+"-"+endMonthComboBox.getSelectedItem()+"-"+endYearComboBox.getSelectedItem();
long endTimeLong = dateStringToLong(endTimeStr);
System.out.println("endTimeLong: "+endTimeLong);

long acceptedDateLong = 0;

//****
for(int i=0; i<dailyRevisionVector.size();i++){

acceptedDateLong = dateStringToLong(((Vector)dailyRevisionVector.get(i)).get(1)+"");
System.out.println("acceptedDateLong: "+acceptedDateLong);

if(acceptedDateLong >= startTimeLong && acceptedDateLong <= endTimeLong){

String str = ((Vector)dailyRevisionVector.get(i)).get(0)+"";
//str = str.substring(2);
int index = Integer.parseInt(str);
System.out.println("index= "+index);
String topicCode = database[index][0];
String bookCode = database[index][1];
String topic = "";
String book = "";


for(int j =0; j<topicsString.length;j++){

if(topicCode.equals(""+j)){
topic = new String(topicsString[j]);
System.out.println("Topic="+topic);
}//end if...
}//end for...

for(int k =0; k<booksString.length;k++){
if(bookCode.equals(""+k)){
book = new String(booksString[k]);
System.out.println("Book="+book);
}//end if...
}//end for...


String chapterVerse = database[index][2];
if(chapterVerse.startsWith("00")){
chapterVerse = chapterVerse.substring(2);
}//end if
else if(chapterVerse.startsWith("0")){
chapterVerse = chapterVerse.substring(1);
}//end if

printListModel.addElement(book+" "+chapterVerse+" "+topic);  

printTopicVector.add(topic);
System.out.println("printTopicVector"+printTopicVector);

printReferenceVector.add(book+" "+chapterVerse);
System.out.println("printReferenceVector"+printReferenceVector);

printTextVector.add(database[index][3]);
System.out.println("printTextVector"+printTextVector);

printMansOpinionVector.add(database[index][5]);
System.out.println("printMansOpinionVector"+printMansOpinionVector);

printImageVector.add(database[index][6]);
System.out.println("printImageVector"+printImageVector);

printReviewDateVector.add(((Vector)dailyRevisionVector.get(i)).get(1)+"");
System.out.println("printReviewDateVector"+printReviewDateVector);

//System.out.println(str);
}//end for(i)
}//end if

//System.out.println("printTextVector = "+printTextVector);
System.out.println("take action = "+takeAction);
if(printTextVector.size() !=0){
removeFromPrintButton.setEnabled(true);
clearPrintButton.setEnabled(true);
printButton.setEnabled(true);  
printMenu.setEnabled(true);
printList.setSelectedIndex(0);
}//end if

}//end if
else{
returnValue = 0;
System.out.println("returnValue ="+returnValue);
}//end if

}//end while


}//end if

if(takeAction.equals("addtoprint")){
addVerseToPrintList();
System.out.println("take action = "+takeAction);
}//end if


if(takeAction.equals("removefromprint")){
int index = printList.getSelectedIndex();
printListModel.remove(index);  

printList.setSelectedIndex(0);
//printTextVector.remove(index);

printTopicVector.remove(index);
System.out.println("printTopicVector"+printTopicVector);

printReferenceVector.remove(index);
System.out.println("printReferenceVector"+printReferenceVector);

printTextVector.remove(index);
System.out.println("printTextVector"+printTextVector);

printMansOpinionVector.remove(index);
System.out.println("printMansOpinionVector"+printMansOpinionVector);

printImageVector.remove(index);
System.out.println("printImageVector"+printImageVector);

printReviewDateVector.remove(index);
System.out.println("printReviewDateVector"+printReviewDateVector);


if(printTextVector.size()== 0){
removeFromPrintButton.setEnabled(false);
clearPrintButton.setEnabled(false);
printButton.setEnabled(false);  
printMenu.setEnabled(false);
}//end if

System.out.println("print vector = "+printTextVector);

System.out.println("take action = "+takeAction);
}//end if

if(takeAction.equals("clear")){
printListModel.clear();  

printTopicVector.removeAllElements();
System.out.println("printTopicVector"+printTopicVector);

printReferenceVector.removeAllElements();
System.out.println("printReferenceVector"+printReferenceVector);

printTextVector.removeAllElements();
System.out.println("printTextVector"+printTextVector);

printMansOpinionVector.removeAllElements();
System.out.println("printMansOpinionVector"+printMansOpinionVector);

printImageVector.removeAllElements();
System.out.println("printImageVector"+printImageVector);

printReviewDateVector.removeAllElements();
System.out.println("printReviewDateVector"+printReviewDateVector);

removeFromPrintButton.setEnabled(false);
clearPrintButton.setEnabled(false);
printButton.setEnabled(false);  
printMenu.setEnabled(false);  


System.out.println("take action = "+takeAction);
}//end if

if(takeAction.equals("print")){
continuePrinting = true;
printNow();
System.out.println("take action = "+takeAction);
}//end if


if(takeAction.equals("chooseprinter")){

printerJob = PrinterJob.getPrinterJob();
System.out.println("printer name ="+printerJob);

printerJob.printDialog();

printerJob.setCopies(printerJob.getCopies());
System.out.println("number of copies ="+printerJob.getCopies());

}//end if 


}//end actionPerformed method


public void addVerseToPrintList(){
if(selectedChapterVerse.startsWith("00")){
selectedChapterVerse = selectedChapterVerse.substring(2);
}//end if
else if(selectedChapterVerse.startsWith("0")){
selectedChapterVerse = selectedChapterVerse.substring(1);
}//end if

printListModel.addElement(selectedBook+" "+selectedChapterVerse+" "+selectedTopic);  
//printTextVector.add(selectedText);
//System.out.println("printTextVector = "+printTextVector);

printTopicVector.add(selectedTopic);
System.out.println("printTopicVector"+printTopicVector);

printReferenceVector.add(selectedBook+" "+selectedChapterVerse);
System.out.println("printReferenceVector"+printReferenceVector);

printTextVector.add(selectedText);
System.out.println("printTextVector"+printTextVector);

printMansOpinionVector.add(selectedMansOpinion);
System.out.println("printMansOpinionVector"+printMansOpinionVector);

printImageVector.add(selectedImage);
System.out.println("printImageVector"+printImageVector);

printReviewDateVector.add(selectedReviewDate);
System.out.println("printReviewDateVector"+printReviewDateVector);

removeFromPrintButton.setEnabled(true);
clearPrintButton.setEnabled(true);
printButton.setEnabled(true);  
printMenu.setEnabled(true);  

printList.setSelectedIndex(0);

}//end method addVerseToPrintList...


public void printNow(){
    
text += "Manipulating raw fonts would be too complicated to render paragraphs of ";
          text += "text. Trying to write an algorithm to fully justify text using ";         
          text += "proportional fonts is not trivial. Adding support for international ";    
          text += "characters adds to the complexity. That's why we will use the ";         
 
//creating the array of images...
img2 = new Image[printImageVector.size()];          
for(int i=0; i<printImageVector.size();i++){
    img2[i] = Toolkit.getDefaultToolkit().getImage(printImageVector.get(i)+"");
    System.out.println("source"+img2[i].getSource());

int imageWidth = img2[i].getWidth(null);
System.out.println("imageWidth array= "+imageWidth);

int imageHeight = img2[i].getHeight(null);
System.out.println("imageHeight array= "+imageHeight);

}//end for





/*img = Toolkit.getDefaultToolkit().getImage(printImageVector.get(0)+"");  

int imageWidth = img.getWidth(null);
System.out.println("imageWidth test= "+imageWidth);

int imageHeight = img.getHeight(null);
System.out.println("imageHeight test= "+imageHeight);
*/


   printVectorSize = printTextVector.size();
   //printVectorSize = 3;
   numberOfPages = printVectorSize/8;
   remainder = printVectorSize%8;
   if(remainder>0){
   numberOfPages = numberOfPages +1;
   System.out.println("numberOfPages="+numberOfPages);
   }//end if

//String defaultPrinter = "";
//JobAttributes jobAttributes = new JobAttributes();
//defaultPrinter = jobAttributes.getPrinter(); 

//create other components for the confirmation dialod...
Box printDialogBox =new Box(BoxLayout.Y_AXIS);


printDialogBox.add(new JLabel("   "));
includeReviewDateCB = new Checkbox(interfaceString[140]);
includeReviewDateCB.addItemListener(this);
printDialogBox.add(includeReviewDateCB);

printDialogBox.add(new JLabel("   "));
includePerforationCB = new Checkbox(interfaceString[141]);
includePerforationCB.addItemListener(this);
printDialogBox.add(includePerforationCB);

printDialogBox.add(new JLabel("                                                 "));
Box buttonBox = new Box(BoxLayout.X_AXIS);
printDialogBox.add(buttonBox);


buttonBox = new Box(BoxLayout.X_AXIS);
printDialogBox.add(buttonBox);


JButton choosePrinterButton = new JButton("  "+interfaceString[142]+"  ");
choosePrinterButton.addActionListener(this);
choosePrinterButton.setActionCommand("chooseprinter");
buttonBox.add(choosePrinterButton);

printDialogBox.add(new JLabel("   "));

buttonBox = new Box(BoxLayout.X_AXIS);
printDialogBox.add(buttonBox);

JButton helpButton = new JButton("            "+interfaceString[7]+"           ");
//buttonBox.add(helpButton);



/*JButton choosePrinterButton = new JButton(interfaceString[142]);
choosePrinterButton.addActionListener(this);
choosePrinterButton.setActionCommand("chooseprinter");
buttonBox.add(choosePrinterButton);

buttonBox.add(new JLabel("   "));
JButton helpButton = new JButton(interfaceString[7]);
buttonBox.add(helpButton);
*/

  //create a confirmation dialog...
int returnValue = JOptionPane.CANCEL_OPTION;


if(!reversePage){
while(returnValue !=0){
returnValue = printDialog.showConfirmDialog(this,printDialogBox, interfaceString[139], JOptionPane.OK_CANCEL_OPTION);

System.out.println("returnValue ="+returnValue);

if(returnValue ==0){
    System.out.println("printer name ="+printerJob);
    printerJob.setPrintable(this);
    
      try {
        //reversePage = false;  
        oddPage = 0;
        printerJob.print();
        System.out.println("Front Page Printed");
       
        reversePage = true; 
        } catch (PrinterException e) {
        e.printStackTrace();
      }//end catch
    
}//end if
else{
returnValue = 0;
System.out.println("returnValue ="+returnValue);
}//end if

}//end while
}//end if

//System.exit(0);

//printDialog.setVisible(false);

if(reversePage){
try{
//display an info message dialog        
        JOptionPane.showMessageDialog(this, interfaceString[150]+"!",interfaceString[149]+"!",
        JOptionPane.PLAIN_MESSAGE);

        oddPage = 0;          
        printerJob.print();
        System.out.println("Reverse Page Printed");

        //System.exit(0);
}//end try
catch (PrinterException e) {
        e.printStackTrace();
      }//end catch
}//end if



//System.exit(0);
    
}//end method printNow


public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
    //img = Toolkit.getDefaultToolkit().getImage("sand.jpg");  
     System.out.println("number of copies ="+printerJob.getCopies());
     System.out.println("pageIndex ="+pageIndex);
    
    
    if (pageIndex >=numberOfPages) {
      return Printable.NO_SUCH_PAGE;
    }//end if

    // Translate coordiantes to drawable area
    g.translate((int) pf.getImageableX(), (int) pf.getImageableY());
    Graphics2D g2d = (Graphics2D)g;

int pageWidth = (int)pf.getImageableWidth();
int pageHeight = (int)pf.getImageableHeight();
//int imageWidth = img.getWidth(this);
//int imageHeight = img.getHeight(this);

if(!reversePage){//print the front page

int maxNumber = 2*printVectorSize +(8 - remainder);
int checkOdd1 = 0;

for(int i=0; i<4;i++){

int yInc = i*160;

verseIndexFrontPage = verseIndexFrontPage +1;
System.out.println("verseIndexFrontPage = "+verseIndexFrontPage);

//printVectorIndexFrontPage = (verseIndexFrontPage) - 8*oddPage;
printVectorIndexFrontPage = printVectorIndexFrontPage +1;
System.out.println("printVectorIndexFrontPage  = "+printVectorIndexFrontPage );
//System.out.println("printVectorSize = "+printVectorSize);

//printVectorSize
checkOdd1 = oddPage%2;
if(verseIndexFrontPage <maxNumber && (checkOdd1 ==1)){

if(includeReviewDateCB.getState()){
g2d.drawString(printTopicVector.get(printVectorIndexFrontPage)+"                    "+printReviewDateVector.get(printVectorIndexFrontPage),0,10+yInc);  
}//end if
else{
g2d.drawString(""+printTopicVector.get(printVectorIndexFrontPage),0,10+yInc);  
}//end else

g2d.drawLine(0,12+yInc,pageWidth/2-9,12+yInc);

//g2d.drawString("Man's opinion"+printVectorIndexFrontPage ,0,25+yInc);  
printText(g2d, interfaceString[80]+": "+printMansOpinionVector.get(printVectorIndexFrontPage), pageWidth/4+pageWidth/16, 0,25+yInc);

startPosition = pageWidth/4+pageWidth/16;
img = Toolkit.getDefaultToolkit().getImage(printImageVector.get(printVectorIndexFrontPage)+"");  

int imageWidth = img.getWidth(null);
System.out.println("imageWidth = "+imageWidth);

int imageHeight = img.getHeight(null);
System.out.println("imageHeight = "+imageHeight);

//g2d.drawImage(img,startPosition,40+yInc,40, 40, this);
//g2d.drawImage(img,startPosition,40+yInc,imageWidth/4, imageHeight/4, this);
g2d.drawImage(img2[printVectorIndexFrontPage],startPosition,40+yInc,imageWidth/4, imageHeight/4, this);

//img.flush();
//System.gc();

g2d.drawLine(0,120+yInc,pageWidth/2-9,120+yInc);
g2d.drawString("Walking Bible www.walkingbible.com",0,135+yInc);  

if(includePerforationCB.getState()){
float [] dashLines = {5,10};
g2d.setStroke(new BasicStroke(1,BasicStroke.CAP_BUTT,BasicStroke.JOIN_BEVEL,10,dashLines,0));
g2d.draw(new Line2D.Double(0,145+yInc,pageWidth,145+yInc));
g2d.setStroke(new BasicStroke());//set the default stroke
}//end if

}//end if

verseIndexFrontPage =  verseIndexFrontPage +1;
System.out.println("verseIndexFrontPage = "+verseIndexFrontPage);
//printVectorIndexFrontPage = (verseIndexFrontPage) - 8*oddPage;
printVectorIndexFrontPage = printVectorIndexFrontPage +1;

System.out.println("printVectorIndexFrontPage  = "+printVectorIndexFrontPage );
//System.out.println("printVectorSize = "+printVectorSize);

if(verseIndexFrontPage < maxNumber  && (checkOdd1 ==1)){

//g2d.drawString("TOPIC"+"                    Review Date",pageWidth/2+9,10+yInc);  

if(includeReviewDateCB.getState()){
g2d.drawString(printTopicVector.get(printVectorIndexFrontPage)+"                    "+printReviewDateVector.get(printVectorIndexFrontPage),pageWidth/2+9,10+yInc);  
}//end if
else{
g2d.drawString(""+printTopicVector.get(printVectorIndexFrontPage),pageWidth/2+9,10+yInc);  
}//end else


g2d.drawLine(pageWidth/2+9,12+yInc,pageWidth,12+yInc);

//g2d.drawString("Man's opinion"+printVectorIndexFrontPage ,pageWidth/2+9,25+yInc);  
printText(g2d, interfaceString[80]+": "+printMansOpinionVector.get(printVectorIndexFrontPage), pageWidth/4+pageWidth/16, pageWidth/2+9,25+yInc);

startPosition = pageWidth/2+pageWidth/4+pageWidth/16+9;
Image img = Toolkit.getDefaultToolkit().getImage(printImageVector.get(printVectorIndexFrontPage)+"");  
int imageWidth = img.getWidth(null);
System.out.println("imageWidth = "+imageWidth);

int imageHeight = img.getHeight(null);
System.out.println("imageHeight = "+imageHeight);

g2d.drawImage(img2[printVectorIndexFrontPage],startPosition,40+yInc,imageWidth/4, imageHeight/4, this);
//img.flush();

g2d.drawLine(pageWidth/2+9,120+yInc,pageWidth,120+yInc);
g2d.drawString("Walking Bible www.walkingbible.com",pageWidth/2+9,135+yInc);  
}//end if


//printOnce = true;
}//end for (i)

if(checkOdd1 !=1){
printVectorIndexFrontPage = printVectorIndexFrontPage - 8;
}//end if

System.gc();

}//end if
else{                       //print the reverse page 

int maxNumber = 2*printVectorSize +(8 - remainder);
int checkOdd2 = 0;

for(int i=0; i<4;i++){
int yInc = i*160;

//printVectorSize
checkOdd2 = oddPage%2;

verseIndexReversePage =  verseIndexReversePage +1;
System.out.println("verseIndexReversePage = "+verseIndexReversePage);
printVectorIndexReversePage = printVectorIndexReversePage +1;

System.out.println("printVectorIndexReversePage  = "+printVectorIndexReversePage );
//System.out.println("printVectorSize = "+printVectorSize);

if(verseIndexReversePage < maxNumber  && (checkOdd2 ==1)){
g2d.drawString(printTopicVector.get(printVectorIndexReversePage)+"              "+printReferenceVector.get(printVectorIndexReversePage),pageWidth/2+9,10+yInc);  
g2d.drawLine(pageWidth/2+9,12+yInc,pageWidth,12+yInc);

//g2d.drawString("Text"+printVectorIndexReversePage ,pageWidth/2+9,25+yInc);  
printText(g2d, ""+printTextVector.get(printVectorIndexReversePage), pageWidth/2-9, pageWidth/2+9,25+yInc);

//startPosition = pageWidth/2+pageWidth/4+pageWidth/16;
//g2d.drawImage(img,startPosition,40+yInc,imageWidth/4, imageHeight/4, this);

g2d.drawLine(pageWidth/2+9,120+yInc,pageWidth,120+yInc);
g2d.drawString(""+printReferenceVector.get(printVectorIndexReversePage),pageWidth/2+9,135+yInc);  
}//end if

verseIndexReversePage = verseIndexReversePage +1;
System.out.println("verseIndexReversePage = "+verseIndexReversePage);

printVectorIndexReversePage = printVectorIndexReversePage +1;
System.out.println("printVectorIndexReversePage  = "+printVectorIndexReversePage );


if(verseIndexReversePage <maxNumber && (checkOdd2 ==1)){
//g2d.drawString("Topic       Reference",0,10+yInc);  
g2d.drawString(printTopicVector.get(printVectorIndexReversePage)+"              "+printReferenceVector.get(printVectorIndexReversePage),0,10+yInc);  
g2d.drawLine(0,12+yInc,pageWidth/2-9,12+yInc);

//g2d.drawString("Text"+printVectorIndexReversePage ,0,25+yInc);  
printText(g2d, ""+printTextVector.get(printVectorIndexReversePage), pageWidth/2-9,0,25+yInc);

//startPosition = pageWidth/4+pageWidth/16;
//g2d.drawImage(img,startPosition,40+yInc,imageWidth/4, imageHeight/4, this);

g2d.drawLine(0,120+yInc,pageWidth/2-9,120+yInc);
g2d.drawString(""+printReferenceVector.get(printVectorIndexReversePage),0,135+yInc);  
}//end if

//System.gc();
}//end for(i)

if(checkOdd2 !=1){
printVectorIndexReversePage = printVectorIndexReversePage - 8;
}//end iff


//reversePage = false;
System.gc();

}//end else

oddPage = oddPage +1;
//int rem = oddpage 
//if(){

//}//end if

return Printable.PAGE_EXISTS;
}//end print method 

    



//@@@@@@@@@ Print cards
public void itemStateChanged(ItemEvent ie){

String selectionMethod = (String)ie.getItem();

if(selectionMethod.equals(interfaceString[79]) ){
selectByTopicsPrint = false;
System.out.println(selectByTopics+" 1" );
sectionsTabbedPane.setComponentAt(2,new PrintCards()); 
//topicsTreeModel.reload();
}//end if...
else{
selectByTopicsPrint = true;
System.out.println(selectByTopics+" 2" );
sectionsTabbedPane.setComponentAt(2,new PrintCards()); 
}//end else...

}//end itemStateChanged...

private class treeSelectionListener implements TreeSelectionListener 
	{
		public void valueChanged(TreeSelectionEvent e)
		{
			TreePath path = e.getPath();
			int pathCount = path.getPathCount();
                  Object[] nodes = path.getPath();
			String oid = "";
                  int id =0;
			NodeInfo nd = null; 
                  for (int k=0; k < nodes.length; k++)
			{
				DefaultMutableTreeNode node = 
					(DefaultMutableTreeNode)nodes[k];
				nd = (NodeInfo)node.getUserObject();
				//oid += "."+nd.getId()+nd.getName();
			}
			oid = ""+nd.getId()+" "+nd.getName();
                  id = nd.getId();
                  

		
if(pathCount == 3){
addToPrintButton.setEnabled(true);
}//end
else{
addToPrintButton.setEnabled(false);
}//end else


int rowColId = 0;
String s = null;

for(int i=0; i<database.length;i++){

if(!selectByTopicsPrint){
s = ""+i+""+2;
}//end if...
else{
s = ""+i+""+4;
}//end else...

rowColId = Integer.parseInt(s); 
 
if((id == rowColId) && (pathCount == 3)){
System.out.println("ok"+id+" "+rowColId);

selectedTopicCode = new String(database[i][0]);
System.out.println("selectedTopicCode="+selectedTopicCode);

selectedBookCode = new String(database[i][1]);
System.out.println("selectedBookCode="+selectedBookCode);

selectedChapterVerse = new String(database[i][2]);
System.out.println("selectedChapterVerse="+selectedChapterVerse);

selectedText = new String(database[i][3]);
System.out.println("selectedText="+selectedText);

selectedVerseSummary = new String(database[i][4]);
System.out.println("selectedVerseSummary="+selectedVerseSummary);

selectedMansOpinion = new String(database[i][5]);
System.out.println("selectedMansOpinion="+selectedMansOpinion);

selectedImage = new String(database[i][6]);
System.out.println("selectedImage="+selectedImage);

//selectedReviewDate
boolean ok = false;
for(int h=0; h<dailyRevisionVector.size();h++){
String str = ((Vector)dailyRevisionVector.get(h)).get(0)+"";
System.out.println("str ="+str);

if(str.equals(i+"")){
selectedReviewDate = ((Vector)dailyRevisionVector.get(h)).get(1)+"";
System.out.println("selectedReviewDate = "+selectedReviewDate);
ok = true;
}//end if
else if(!ok){
selectedReviewDate = "Not Reviewed!";
System.out.println("selectedReviewDate = "+selectedReviewDate);
}//end else


}//end for

}//end if...
}//end for


if(pathCount == 3){
for(int j =0; j<topicsString.length;j++){
if(selectedTopicCode.equals(""+j)){
selectedTopic = new String(topicsString[j]);
System.out.println("selectedTopic="+selectedTopic);
}//end if...
}//end for...

for(int k =0; k<booksString.length;k++){
if(selectedBookCode.equals(""+k)){
selectedBook = new String(booksString[k]);
System.out.println("selectedBook="+selectedBook);
}//end if...
}//end for...

}

 }//end contructor selection listener...
	
}//end class selection listener...




}// end class PrintCards


///$$$$$$$$
public void printText(Graphics2D g2d, String text, double width, double penPositionX, double penPositionY) {
                     
          //--- Create a point object to set the top left corner of the TextLayout object
          Point2D.Double pen = new Point2D.Double (penPositionX,penPositionY);
 
           
          //--- Create an attributed string from the text string. We are creating an
          //--- attributed string because the LineBreakMeasurer needs an Iterator as
          //--- parameter.
          AttributedString paragraphText = new AttributedString (text);
 
          //--- Set the font for this text
          paragraphText.addAttribute (TextAttribute.FONT, new Font ("serif", Font.PLAIN, 9));
 
          //--- Create a LineBreakMeasurer to wrap the text for the TextLayout object
          //--- Note the second parameter, the FontRendereContext. I have set the second
          //--- parameter antiAlised to true and the third parameter useFractionalMetrics
          //--- to true to get the best possible output
          LineBreakMeasurer lineBreaker = new LineBreakMeasurer (paragraphText.getIterator(),new FontRenderContext (null, true, true));
 
          //--- Create the TextLayout object
          TextLayout layout;
 
          //--- LineBreakMeasurer will wrap each line to correct length and
          //--- return it as a TextLayout object
          while ((layout = lineBreaker.nextLayout ((float) width)) != null) {
 
             //--- Align the Y pen to the ascend of the font, remember that
             //--- the ascend is origin (0, 0) of a font. Refer to Figure 1
             pen.y += layout.getAscent ();
 
             //--- Draw the line of text
             layout.draw (g2d, (float) pen.x, (float) pen.y);
 
             //--- Move the pen to the next position adding the descent and
             //--- the leading of the font
             pen.y += layout.getDescent () + layout.getLeading ();
             lastLinePosition = pen.y +10;
            }//end while
 
          
}//end method printText


//create frame class for displaying HTML files...

/**
This class is used or displaying HTML files. 
*/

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

//create local date format method for displaying dates according to the locale...
public String localDateFormat(String programmingDateString){
String localDateString = "";
SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");

try{

Date d = sdf.parse(programmingDateString);
DateFormat df2 = DateFormat.getDateInstance();
SimpleDateFormat sdf2 = (SimpleDateFormat)df2;
localDateString = sdf2.format(d);

}//end try...
catch(Exception e){
System.out.println("Unable parse..."+programmingDateString+"\n"+e);
}//end catch...

return localDateString;
}//end method localDateFormat... 


//create long value from date string objects...
public long dateStringToLong(String programmingDateString){
long longDate = 0;
SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
try{
Date d = sdf.parse(programmingDateString);
longDate = d.getTime();
}//end try...
catch(Exception e){
System.out.println("Unable parse..."+programmingDateString+"\n"+e);
}//end catch...
return longDate;
}//end method dateStringToLong... 


}//end class WalkingBible...

//create a serializing method...
public void serializer(Object objectToSerialize, String fileName){
try{
ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileName));
out.reset();
out.writeObject(objectToSerialize);
out.flush();
out.close();
}//end try
catch(Exception e){
System.out.println("Error "+e);
StringTokenizer st = new StringTokenizer(e.getMessage().toString(),"()");
String str = "";
while(st.hasMoreTokens()){
str = st.nextToken();
System.out.println("Error str"+str);
}//end while...

if(str.startsWith("The device")){
successfulSerialization = false;
JOptionPane.showMessageDialog(this, str+"...",interfaceString[21]+"!",JOptionPane.ERROR_MESSAGE);
}//end if...
else{
successfulSerialization = false;
JOptionPane.showMessageDialog(this, str+"...",interfaceString[21]+"!",JOptionPane.ERROR_MESSAGE);
}//end else...

}//end catch...
}//end serializer method... 


//create a deserializing method...
public Object deserializer(String fileName){
Object obj = null;
try{
ObjectInputStream in = new ObjectInputStream(new FileInputStream(fileName)); 
obj = in.readObject();
}//end try
catch(Exception e){
System.out.println("Error "+e);

StringTokenizer st = new StringTokenizer(e.getMessage().toString(),"()");
String str = "";
while(st.hasMoreTokens()){
str = st.nextToken();
System.out.println("Error str"+str);
}//end while...

if(str.startsWith("The device")){
successfulDeserialization = false;
JOptionPane.showMessageDialog(this, str+"...",interfaceString[21]+"!",JOptionPane.ERROR_MESSAGE);
}//end if...

}//end catch...
return obj;
}//end deserializer method...


//a method for loading(opening) the database file....
public String loadDatabaseFile(Frame f, String title, String defDir, String fileType) {
     FileDialog fd = new FileDialog(f, title, FileDialog.LOAD);
     fd.setFile(fileType);
     fd.setDirectory(defDir);
     fd.setLocation(50, 50);
     fd.show();
     return fd.getFile();
}//end method loadDatabaseFile...

/**
* An inner class for database file type filtering
*/

// this is an inner class for file filtering
public class DatabaseFormats extends FileFilter{
// return true if it is a database file
public boolean accept(File f){
  if(f.isDirectory())
  return true;

  String filePath = f.getPath().toLowerCase();

  if(filePath.endsWith(".vec"))
  return true;  

return false;
}//end accept method 

//return file description
public String getDescription(){
return "Database Files(*.vec)";
}//end getDescription
}//end DatabaseFormats class


public static void main (String [] args){
//"com.sun.java.swing.plaf.gtk.GTKLookAndFeel"
//"javax.swing.plaf.metal.MetalLookAndFeel" --default...
//"com.sun.java.swing.plaf.windows.WindowsLookAndFeel" 
//"com.sun.java.swing.plaf.motif.MotifLookAndFeel" 
//UIManager.getCrossPlatformLookAndFeelClassName()
try {
      //UIManager.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsLookAndFeel");
      UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
    } catch(Exception e) {
      System.out.println("Error setting Java LAF: " + e);
    }//end catch...
new WalkingBibleDesktop();
}//end main...
}//end class WalkingBibleDesktop... 