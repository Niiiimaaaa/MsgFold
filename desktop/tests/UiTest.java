package ir.parspack.sms;
import javax.swing.*;
import java.lang.reflect.*;
import java.util.concurrent.atomic.AtomicReference;
public class UiTest {
 static Object field(Object o,String n)throws Exception{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);}
 static void blank(DesktopApp d,String n)throws Exception {if(!((DesktopApp.StatStrip)field(d,n)).getText().isBlank())throw new AssertionError(n+" not blank");}
 static void shown(DesktopApp d,String n)throws Exception {if(!((DesktopApp.StatStrip)field(d,n)).getText().contains("Est. SMS count"))throw new AssertionError(n+" missing count");}
 public static void main(String[] args)throws Exception{
  AtomicReference<DesktopApp> ref=new AtomicReference<>();
  String s="  سلام\r\nHello\t🙂  ";
  SwingUtilities.invokeAndWait(()->{try{DesktopApp d=new DesktopApp();ref.set(d);d.show();JFrame window=(JFrame)field(d,"frame");if(!window.getTitle().equals("MsgFold · 5.1.0")||window.getIconImage()==null)throw new AssertionError("Brand or icon missing");blank(d,"inCount");blank(d,"outCount");JTextArea in=(JTextArea)field(d,"input");in.setText(s);if(!s.equals(in.getText()))throw new AssertionError("input altered");shown(d,"inCount");blank(d,"outCount");((JButton)field(d,"action")).doClick();}catch(Exception e){throw new RuntimeException(e);}});
  DesktopApp d=ref.get();String result="";
  for(int i=0;i<100;i++){AtomicReference<String> v=new AtomicReference<>();SwingUtilities.invokeAndWait(()->{try{v.set(((JTextArea)field(d,"output")).getText());}catch(Exception e){throw new RuntimeException(e);}});result=v.get();if(!result.isEmpty())break;Thread.sleep(100);}
  if(!s.equals(Codec.decode(result)))throw new AssertionError("UI result not reversible");
  SwingUtilities.invokeAndWait(()->{try{shown(d,"outCount");((JComboBox<?>)field(d,"mode")).setSelectedIndex(1);blank(d,"outCount");shown(d,"inCount");((JButton)field(d,"clear")).doClick();blank(d,"inCount");blank(d,"outCount");if(((JButton)field(d,"copy")).isEnabled())throw new AssertionError("copy enabled for empty output");((JFrame)field(d,"frame")).dispose();}catch(Exception e){throw new RuntimeException(e);}});
  SwingUtilities.invokeAndWait(()->{try{
      DesktopApp closing=new DesktopApp();closing.show();
      JFrame window=(JFrame)field(closing,"frame");
      ((JTextArea)field(closing,"input")).setText("abcdefghijklmnopqrstuvwxyz0123456789".repeat(1000));
      ((JButton)field(closing,"action")).doClick(0);
      SwingWorker<?,?> task=(SwingWorker<?,?>)field(closing,"activeWorker");
      if(task==null)throw new AssertionError("missing active worker");
      window.dispatchEvent(new java.awt.event.WindowEvent(window,java.awt.event.WindowEvent.WINDOW_CLOSING));
      if(window.isDisplayable()||!task.isCancelled())throw new AssertionError("close did not cancel worker");
  }catch(Exception e){throw new RuntimeException(e);}});
  SwingUtilities.invokeAndWait(()->{try{
      DesktopApp first=new DesktopApp();Method load=DesktopApp.class.getDeclaredMethod("loadSettings"),save=DesktopApp.class.getDeclaredMethod("saveSettings");load.setAccessible(true);save.setAccessible(true);load.invoke(first);
      Field tf=DesktopApp.class.getDeclaredField("tariff"),of=DesktopApp.class.getDeclaredField("objective"),ff=DesktopApp.class.getDeclaredField("outputFamily");tf.setAccessible(true);of.setAccessible(true);ff.setAccessible(true);tf.set(first,new SmsTariffEngine.Profile(201,601));of.set(first,Codec.Objective.SEGMENTS);ff.set(first,Optimizer5.Family.ENGLISH);save.invoke(first);
      DesktopApp second=new DesktopApp();load.invoke(second);SmsTariffEngine.Profile pp=(SmsTariffEngine.Profile)tf.get(second);if(pp.persian!=201||pp.english!=601||of.get(second)!=Codec.Objective.SEGMENTS||ff.get(second)!=Optimizer5.Family.ENGLISH)throw new AssertionError("Settings not persisted");
      tf.set(second,SmsTariffEngine.TESTED);of.set(second,Codec.Objective.COST);ff.set(second,Optimizer5.Family.AUTO);save.invoke(second);((JFrame)field(first,"frame")).dispose();((JFrame)field(second,"frame")).dispose();
  }catch(Exception e){throw new RuntimeException(e);}});
  SwingUtilities.invokeAndWait(()->{try{
      DesktopApp fa=new DesktopApp();fa.show();Field f=DesktopApp.class.getDeclaredField("ui");f.setAccessible(true);f.set(fa,new UiText("fa"));Method loc=DesktopApp.class.getDeclaredMethod("localize");loc.setAccessible(true);loc.invoke(fa);
      JFrame window=(JFrame)field(fa,"frame");if(window.getContentPane().getComponentOrientation().isLeftToRight())throw new AssertionError("Persian root must be RTL");
      if(!((JButton)field(fa,"settings")).getText().equals("تنظیمات"))throw new AssertionError("Persian settings label");
      ((JTextArea)field(fa,"input")).setText(s);if(!((DesktopApp.StatStrip)field(fa,"inCount")).getText().contains("هزینه تخمینی"))throw new AssertionError("Persian statistics label");
      if(!s.equals(((JTextArea)field(fa,"input")).getText()))throw new AssertionError("Localization changed message");window.dispose();
  }catch(Exception e){throw new RuntimeException(e);}});
  System.out.println("PASS: Persian UI root RTL, translated settings/statistics and unchanged mixed Unicode text.");
  System.out.println("PASS: non-sensitive desktop tariff, objective and output family settings persist across app instances.");
  System.out.println("PASS: closing desktop window requested worker cancellation (does not prove immediate termination).");
  System.out.println("PASS: empty counters, live input count, output count, mode switch, clear, multiline compression and exact recovery on Swing.");System.exit(0);
 }
}
