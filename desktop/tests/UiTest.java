package ir.parspack.sms;
import javax.swing.*;
import java.lang.reflect.*;
import java.util.concurrent.atomic.AtomicReference;
public class UiTest {
 static Object field(Object o,String n)throws Exception{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);}
 public static void main(String[] args)throws Exception{
  AtomicReference<DesktopApp> ref=new AtomicReference<>();
  String s="  سلام\r\nHello\t🙂  ";
  SwingUtilities.invokeAndWait(()->{try{DesktopApp d=new DesktopApp();ref.set(d);d.show();JFrame window=(JFrame)field(d,"frame");if(!window.getTitle().equals("MsgFold · 2.1.0")||window.getIconImage()==null)throw new AssertionError("Brand or icon missing");JTextArea in=(JTextArea)field(d,"input");in.setText(s);if(!s.equals(in.getText()))throw new AssertionError("input altered");((JButton)field(d,"action")).doClick();}catch(Exception e){throw new RuntimeException(e);}});
  DesktopApp d=ref.get();String result="";
  for(int i=0;i<100;i++){AtomicReference<String> v=new AtomicReference<>();SwingUtilities.invokeAndWait(()->{try{v.set(((JTextArea)field(d,"output")).getText());}catch(Exception e){throw new RuntimeException(e);}});result=v.get();if(!result.isEmpty())break;Thread.sleep(100);}
  if(!s.equals(Codec.decode(result)))throw new AssertionError("UI result not reversible");
  SwingUtilities.invokeAndWait(()->{try{((JFrame)field(d,"frame")).dispose();}catch(Exception e){throw new RuntimeException(e);}});
  System.out.println("PASS: Swing window, multiline input, compression button and output recovery on Linux virtual display.");System.exit(0);
 }
}
