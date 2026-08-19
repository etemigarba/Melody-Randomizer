import 	java.awt.*;
import 	java.awt.event.*;
import 	java.awt.image.*;
import 	java.util.*;
import 	java.io.*;
import 	java.text.*;
import 	javax.swing.*;
import 	javax.swing.event.*;
import	java.io.File;
import	java.io.IOException;
import	javax.sound.sampled.AudioFormat;
import	javax.sound.sampled.AudioInputStream;
import	javax.sound.sampled.AudioSystem;
import	javax.sound.sampled.Clip;
import	javax.sound.sampled.DataLine;
import	javax.sound.sampled.LineEvent;
import	javax.sound.sampled.LineListener;
import	javax.sound.sampled.LineUnavailableException;
import	javax.sound.sampled.*;


class SimpleDelay extends Frame implements ActionListener,LineListener,ChangeListener{
 public int playing = 0;
 public Image img;
 public JButton startButton,stopButton,closeButton;
 public JTextField fileNameTF,delayTF;  
 public JLabel delayLabel,fileNameLabel,statusLabel,undelayedstatusLabel,delayedstatusLabel,undelayedTimeLabel,delayedTimeLabel,feedbackLabel;
 public Clip		undelayedClip;
 public Clip		delayedClip;
 public FloatControl gainControl;
 public JProgressBar undelayedProgress;
 public JProgressBar delayedProgress;
 public JSlider feedbackSlider;
 public int minimumFeedback=-5;
 public int maximumFeedback=5;
 public int initFeedback=0;
 public int feedbackValue=0;
 public double timeInSeconds; 
 int i=0,j=0;
  
public SimpleDelay(){
      super("Simple Echo");
     setLayout(null);  
   
   
 
 startButton = new JButton("Start");
 startButton.setBounds(200,60,100,30); 
 add(startButton );
 startButton.setActionCommand("Start");
 startButton.addActionListener(this);

stopButton = new JButton("Stop");
stopButton.setBounds(200,100,100,30); 
add(stopButton);
stopButton.setActionCommand("Stop");
stopButton.addActionListener(this);
stopButton.setEnabled(false);

closeButton = new JButton("Close");
closeButton.setBounds(200,140,100,30); 
add(closeButton );
closeButton.setActionCommand("Close");
closeButton.addActionListener(this);

fileNameLabel = new JLabel("File");
fileNameLabel.setBounds(20,60,100,30); 
add(fileNameLabel);

fileNameTF = new JTextField("subwoofertest.wav");
fileNameTF.setBounds(80,60,100,30); 
add(fileNameTF);

delayLabel = new JLabel("Delay(ms)");
delayLabel.setBounds(20,100,100,30); 
add(delayLabel);

delayTF = new JTextField("11");
delayTF.setBounds(80,100,100,30); 
add(delayTF);

statusLabel = new JLabel("Status...");
statusLabel.setBounds(20,170,150,30); 
add(statusLabel);

undelayedstatusLabel = new JLabel("Undelayed:");
undelayedstatusLabel.setBounds(20,190,100,30); 
add(undelayedstatusLabel);

undelayedProgress = new JProgressBar();
undelayedProgress.setBounds(120,200,180,10); 
add(undelayedProgress);

undelayedTimeLabel=new JLabel();
undelayedTimeLabel.setBounds(310,190,100,30); 
add(undelayedTimeLabel);


delayedstatusLabel = new JLabel("Delayed:");
delayedstatusLabel.setBounds(20,230,100,30); 
add(delayedstatusLabel);

delayedProgress = new JProgressBar();
delayedProgress.setBounds(120,240,180,10); 
add(delayedProgress);

delayedTimeLabel=new JLabel();
delayedTimeLabel.setBounds(310,230,100,30); 
add(delayedTimeLabel);


feedbackSlider = new JSlider(JSlider.VERTICAL,minimumFeedback,maximumFeedback,initFeedback);
feedbackSlider.setBounds(310,80,30,120);
feedbackSlider.setMajorTickSpacing(1);
feedbackSlider.setPaintLabels(true); 
add(feedbackSlider);
feedbackSlider.addChangeListener(this); 

feedbackLabel = new JLabel("Feedback");
feedbackLabel.setBounds(310,55,100,30); 
add(feedbackLabel);


setSize(400,300);
setVisible(true);
 WindowListener wndCloser = new WindowAdapter() {
      public void windowClosing(WindowEvent e) {
        System.exit(0);
      }
    };
     addWindowListener(wndCloser);
}// method SimpleDelay

public void ClipPlayer(File clipFile,int delayValue2)
	{
		AudioInputStream	audioInputStream = null;
		AudioInputStream	audioInputStream2 = null;

		try
		{
			audioInputStream = AudioSystem.getAudioInputStream(clipFile);
			audioInputStream2 = AudioSystem.getAudioInputStream(clipFile);

		}
		catch (Exception e)
		{
		   JOptionPane.showMessageDialog(this,e,"Error...",JOptionPane.ERROR_MESSAGE);	
              playing=0;

       	}
		if (audioInputStream != null)
		{
			AudioFormat	format = audioInputStream.getFormat();
			DataLine.Info	info = new DataLine.Info(Clip.class, format);
			try
			{
				undelayedClip = (Clip) AudioSystem.getLine(info);
 				undelayedClip.addLineListener(this);
				undelayedClip.open(audioInputStream);
				undelayedProgress.setMinimum(0);
				undelayedProgress.setMaximum((int)undelayedClip.getMicrosecondLength()/1000000);
				
				delayedClip = (Clip) AudioSystem.getLine(info);
 				delayedClip.addLineListener(this);
				delayedClip.open(audioInputStream2);
				delayedProgress.setMinimum(0);
                        gainControl = (FloatControl)delayedClip.getControl(FloatControl.Type.MASTER_GAIN);
       			delayedProgress.setMaximum((int)delayedClip.getMicrosecondLength()/1000000);

			}catch (LineUnavailableException e)
                   {JOptionPane.showMessageDialog(this,e,"Error...",JOptionPane.ERROR_MESSAGE);
                                  playing=0;
                  }
			catch (IOException e)
                    {JOptionPane.showMessageDialog(this,e,"Error...",JOptionPane.ERROR_MESSAGE);
                                  playing=0;
                   }
                  
                   undelayedClip.loop(Clip.LOOP_CONTINUOUSLY);
                     
			try{
				Thread.sleep(delayValue2);
                		delayedClip.loop(Clip.LOOP_CONTINUOUSLY);
                		delayedClip.start();
                       
                        //delayTF.setText(delayedClip.getLevel()+" ");

 			   }catch(InterruptedException e){JOptionPane.showMessageDialog(this,e,"Error...",JOptionPane.ERROR_MESSAGE);
                        playing=0;
                    }//catch
        
                playing=1;
		}
		else
		{
	             JOptionPane.showMessageDialog(this,"can't get data from file " + clipFile.getName(),"Error...",JOptionPane.ERROR_MESSAGE);
	                           playing=0;
         }

}//ClipPlayer
 
// Line Event Listener...
public void update(LineEvent le){

while(undelayedClip.isRunning()){
undelayedTimeLabel.setText(" "+ (int)undelayedClip.getMicrosecondPosition()/1000000.0d+" Secs");
undelayedProgress.setValue((int)undelayedClip.getMicrosecondPosition()/1000000);

delayedTimeLabel.setText(" "+ (int)delayedClip.getMicrosecondPosition()/1000000.0d+" Secs");
delayedProgress.setValue((int)delayedClip.getMicrosecondPosition()/1000000);

///*****

AudioFormat origFormat = delayedClip.getFormat();
	// Now convert to PCM_SIGNED_BIG_ENDIAN so that can get double
	// representation of samples.
	float sampleRate = origFormat.getSampleRate();
	//System.out.println("SoundCapture: sampling rate = " +
	//	   sampleRate);
	
	int sampleSizeInBits = origFormat.getSampleSizeInBits();


///******

//delayTF.setText(gainControl.getValue()+" ");
delayTF.setText(sampleSizeInBits +" ");

}//while

}//update

public void actionPerformed(ActionEvent ae){

if(ae.getActionCommand()=="Start"){

String fStr = fileNameTF.getText();

if(fStr.equals("")){
 JOptionPane.showMessageDialog(this,"Input File name","Error...",JOptionPane.ERROR_MESSAGE);
}//if
else{ 
File fileName =new File(fileNameTF.getText());
int delayValue=0;
String delayStr = delayTF.getText();
try{  
delayValue = Integer.parseInt(delayStr);
if(delayValue<0){
 JOptionPane.showMessageDialog(this,"Delay value cant't be negative!","Error...",JOptionPane.ERROR_MESSAGE);
}//if
else{

ClipPlayer(fileName,delayValue);
stopButton.setEnabled(true);
startButton.setEnabled(false);
delayTF.setEnabled(false);
fileNameTF.setEnabled(false);
 

}//else
}catch(NumberFormatException e){
 JOptionPane.showMessageDialog(this,e,"Error...",JOptionPane.ERROR_MESSAGE);
 playing=0;
}//catch
}//else

}//if

if(ae.getActionCommand()=="Stop"){

undelayedClip.stop();
delayedClip.stop();
startButton.setEnabled(true);
delayTF.setEnabled(true);
fileNameTF.setEnabled(true);

}//if

if(ae.getActionCommand()=="Close"){
undelayedClip.close();
delayedClip.close();
 System.exit(0);
 }//if

}//action Performed...
 
public void stateChanged(ChangeEvent ce){
JSlider js = (JSlider)ce.getSource();
if(!js.getValueIsAdjusting()&& playing==1){
feedbackValue = js.getValue();
gainControl.setValue(feedbackValue);
}//if
}//stateChanged

public static void main (String [] args)throws Exception{
new SimpleDelay(); 
} 
}//SimpleDelay