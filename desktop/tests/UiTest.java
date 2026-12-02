package ir.parspack.sms;
import javax.swing.*;
import java.lang.reflect.*;
import java.util.concurrent.atomic.AtomicReference;
public class UiTest {
 static Object field(Object o,String n)throws Exception{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);}
 static void blank(DesktopApp d,String n)throws Exception {if(!((JLabel)field(d,n)).getText().isBlank())throw new AssertionError(n+" not blank");}
 static void shown(DesktopApp d,String n)throws Exception {if(!((JLabel)field(d,n)).getText().contains("est. SMS"))throw new AssertionError(n+" missing count");}
 public static void main(String[] args)throws Exception{
  AtomicReference<DesktopApp> ref=new AtomicReference<>();
  String s="  سلام\r\nHello\t🙂  ";
  SwingUtilities.invokeAndWait(()->{try{DesktopApp d=new DesktopApp();ref.set(d);d.show();JFrame window=(JFrame)field(d,"frame");if(!window.getTitle().equals("MsgFold · 3.1.0")||window.getIconImage()==null)throw new AssertionError("Brand or icon missing");blank(d,"inCount");blank(d,"outCount");JTextArea in=(JTextArea)field(d,"input");in.setText(s);if(!s.equals(in.getText()))throw new AssertionError("input altered");shown(d,"inCount");blank(d,"outCount");((JButton)field(d,"action")).doClick();}catch(Exception e){throw new RuntimeException(e);}});
  DesktopApp d=ref.get();String result="";
  for(int i=0;i<100;i++){AtomicReference<String> v=new AtomicReference<>();SwingUtilities.invokeAndWait(()->{try{v.set(((JTextArea)field(d,"output")).getText());}catch(Exception e){throw new RuntimeException(e);}});result=v.get();if(!result.isEmpty())break;Thread.sleep(100);}
  if(!s.equals(Codec.decode(result)))throw new AssertionError("UI result not reversible");
  SwingUtilities.invokeAndWait(()->{try{shown(d,"outCount");((JComboBox<?>)field(d,"mode")).setSelectedIndex(1);blank(d,"outCount");shown(d,"inCount");((JButton)field(d,"clear")).doClick();blank(d,"inCount");blank(d,"outCount");if(((JButton)field(d,"copy")).isEnabled())throw new AssertionError("copy enabled for empty output");((JFrame)field(d,"frame")).dispose();}catch(Exception e){throw new RuntimeException(e);}});
  System.out.println("PASS: empty counters, live input count, output count, mode switch, clear, multiline compression and exact recovery on Swing/Linux.");System.exit(0);
 }
}
