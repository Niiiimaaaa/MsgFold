package ir.parspack.sms;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
import java.util.Arrays;

/** Offline desktop interface. Uses the identical Android wire codec. No persistent data. */
public final class DesktopApp {
    private static final String VERSION="3.1.0";
    private static final Color BG=new Color(0x10151d), CARD=new Color(0x19232f), INK=new Color(0xeef4f7), MUTED=new Color(0x9caebd), MINT=new Color(0x85e0c3), DARK=new Color(0x102d27);
    private final JFrame frame=new JFrame("MsgFold · " + VERSION);
    private final JTextArea input=area(true), output=area(false);
    private final JLabel stats=new JLabel(" "), inLabel=new JLabel("متن اصلی"), outLabel=new JLabel("پیام آماده ارسال"), inCount=new JLabel(" "), outCount=new JLabel(" ");
    private final JComboBox<String> mode=new JComboBox<>(new String[]{"فشرده‌سازی / Compress", "بازیابی / Restore"});
    private final JComboBox<String> alphabet=new JComboBox<>(new String[]{"English · GSM-85", "فارسی · Adaptive"});
    private final JCheckBox encryption=new JCheckBox("رمزنگاری / Encrypt");
    private final JButton action=button("فشرده‌سازی / Compress",true), paste=button("PASTE",false), clear=button("CLEAR",false), copy=button("COPY",false);
    private boolean busy;private int compatibilityTarget=40;
    public static void main(String[] args) {
        if(args.length==1 && args[0].equals("--self-test")) { DesktopTest.run(); return; }
        SwingUtilities.invokeLater(()->new DesktopApp().show());
    }
    private static JTextArea area(boolean edit) {
        JTextArea a=new JTextArea(5,36); a.setEditable(edit); a.setLineWrap(true); a.setWrapStyleWord(false);
        a.setFont(new Font(Font.DIALOG,Font.PLAIN,17)); a.setForeground(INK);a.setBackground(BG);a.setCaretColor(MINT);a.setSelectionColor(new Color(0x37665e));a.setBorder(new EmptyBorder(10,10,10,10));return a;
    }
    private static JButton button(String name,boolean primary){JButton b=new JButton(name);b.setBackground(primary?MINT:CARD);b.setForeground(primary?DARK:INK);b.setFocusPainted(true);b.setFont(new Font(Font.DIALOG,Font.BOLD,13));return b;}
    private static JPanel panel(LayoutManager lm){JPanel p=new JPanel(lm);p.setBackground(CARD);p.setBorder(new EmptyBorder(8,10,8,10));return p;}
    private JPanel editor(JTextArea a,JLabel title,JLabel count,JButton... buttons){
        JPanel p=panel(new BorderLayout(6,6)), head=new JPanel(new BorderLayout()), controls=new JPanel(new FlowLayout(FlowLayout.RIGHT,4,0));head.setOpaque(false);controls.setOpaque(false);title.setForeground(INK);head.add(title,BorderLayout.CENTER);for(JButton b:buttons)controls.add(b);head.add(controls,BorderLayout.EAST);p.add(head,BorderLayout.NORTH);p.add(new JScrollPane(a),BorderLayout.CENTER);count.setForeground(MUTED);p.add(count,BorderLayout.SOUTH);return p;
    }
    void show(){
        java.net.URL iconUrl=DesktopApp.class.getResource("/msgfold-icon.png");
        if(iconUrl!=null) frame.setIconImage(new ImageIcon(iconUrl).getImage());
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);frame.setMinimumSize(new Dimension(560,510));
        JPanel root=new JPanel(new BorderLayout(8,8));root.setBackground(BG);root.setBorder(new EmptyBorder(12,12,12,12));
        JPanel header=panel(new BorderLayout());JButton brand=button("MsgFold · "+VERSION,false);brand.setHorizontalAlignment(SwingConstants.LEFT);brand.addActionListener(e->about());brand.setToolTipText("About MsgFold");header.add(brand,BorderLayout.WEST);JLabel privacy=new JLabel("OFFLINE · NO MESSAGE HISTORY");privacy.setForeground(MUTED);header.add(privacy,BorderLayout.EAST);root.add(header,BorderLayout.NORTH);
        JPanel center=new JPanel(new GridBagLayout());center.setOpaque(false);GridBagConstraints c=new GridBagConstraints();c.gridx=0;c.weightx=1;c.fill=GridBagConstraints.BOTH;c.insets=new Insets(0,0,6,0);c.gridy=0;c.weighty=1;center.add(editor(input,inLabel,inCount,paste,clear),c);
        JPanel controls=panel(new GridLayout(2,2,6,6));controls.add(mode);controls.add(alphabet);encryption.setBackground(CARD);encryption.setForeground(INK);controls.add(encryption);controls.add(action);c.gridy=1;c.weighty=0;center.add(controls,c);c.gridy=2;c.weighty=1;c.insets=new Insets(0,0,0,0);center.add(editor(output,outLabel,outCount,copy),c);root.add(center,BorderLayout.CENTER);stats.setForeground(MINT);root.add(stats,BorderLayout.SOUTH);
        paste.addActionListener(e->{try{Object s=Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);input.setText((String)s);input.setCaretPosition(0);}catch(Exception ex){error("Clipboard unavailable / کلیپ‌بورد در دسترس نیست");}});
        clear.addActionListener(e->input.setText(""));copy.addActionListener(e->{try{Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(output.getText()),null);stats.setText("Copied / کپی شد");}catch(Exception ex){error("Clipboard unavailable");}});
        input.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){changed();}public void removeUpdate(DocumentEvent e){changed();}public void changedUpdate(DocumentEvent e){changed();}});
        mode.addActionListener(e->{refresh();invalidateResult();});alphabet.addActionListener(e->invalidateResult());encryption.addActionListener(e->{refresh();invalidateResult();});action.addActionListener(e->process());refresh();copy.setEnabled(false);frame.setContentPane(root);frame.setSize(760,690);frame.setLocationRelativeTo(null);frame.setVisible(true);
    }
    // GSM-7 default and extension tables; estimates only, not carrier billing.
    static int smsParts(String s){return Codec.smsParts(s);}
    private void about(){if(busy)return;JComboBox<String> compatible=new JComboBox<>(new String[]{"Advanced (v3.1+)","Compatibility with v3.0.x","Compatibility with v2.0–v2.1"});compatible.setSelectedIndex(compatibilityTarget==40?0:compatibilityTarget==32?1:2);JPanel panel=new JPanel(new BorderLayout(6,6));panel.add(new JLabel("<html>MsgFold "+VERSION+"<br>Designed &amp; Developed by Nima<br>Offline by default.<br>Compression is not encryption.</html>"),BorderLayout.NORTH);panel.add(compatible,BorderLayout.SOUTH);int choice=JOptionPane.showConfirmDialog(frame,panel,"About MsgFold",JOptionPane.OK_CANCEL_OPTION,JOptionPane.INFORMATION_MESSAGE);if(choice==JOptionPane.OK_OPTION){compatibilityTarget=compatible.getSelectedIndex()==0?40:compatible.getSelectedIndex()==1?32:24;invalidateResult();}}
    private void changed(){inCount.setText(input.getText().isEmpty()?" ":input.getText().length()+" UTF-16 units · "+smsParts(input.getText())+" est. SMS*");invalidateResult();}
    private void invalidateResult(){output.setText("");outCount.setText(" ");stats.setText(compatibilityTarget==24?"Compatibility mode: v2.0–v2.1":compatibilityTarget==32?"Compatibility mode: v3.0.x":" ");copy.setEnabled(false);}
    private void refresh(){boolean d=mode.getSelectedIndex()==1;alphabet.setEnabled(!busy&&!d);encryption.setEnabled(!busy&&!d);inLabel.setText(d?"پیام دریافتی":"متن اصلی");outLabel.setText(d?"متن بازیابی‌شده":"پیام آماده ارسال");action.setText(d?"بازیابی / Restore":encryption.isSelected()?"Compress & Encrypt":"فشرده‌سازی / Compress");}
    private void error(String msg){JOptionPane.showMessageDialog(frame,msg,"MsgFold",JOptionPane.WARNING_MESSAGE);}
    private char[] password(boolean decode){
        JPasswordField p=new JPasswordField(24);JCheckBox visible=new JCheckBox("Show password");char echo=p.getEchoChar();visible.addActionListener(e->p.setEchoChar(visible.isSelected()?(char)0:echo));JPanel panel=new JPanel(new BorderLayout(5,5));panel.add(new JLabel("Shared passphrase (not saved)"),BorderLayout.NORTH);panel.add(p,BorderLayout.CENTER);JPanel bottom=new JPanel(new FlowLayout(FlowLayout.LEFT));bottom.add(visible);if(!decode){JButton random=new JButton("Generate");random.addActionListener(e->p.setText(Codec.randomPassword()));bottom.add(random);}panel.add(bottom,BorderLayout.SOUTH);
        int result=JOptionPane.showConfirmDialog(frame,panel,"Shared password",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);char[] chars=p.getPassword();p.setText("");if(result!=JOptionPane.OK_OPTION||chars.length==0){Arrays.fill(chars,'\0');return null;}return chars;
    }
    private void setBusy(boolean b){busy=b;input.setEditable(!b);mode.setEnabled(!b);paste.setEnabled(!b);clear.setEnabled(!b);action.setEnabled(!b);refresh();}
    private void process(){if(busy)return;final String s=input.getText();if(s.isEmpty()){error("Enter a message / متن را وارد کنید");return;}final boolean d=mode.getSelectedIndex()==1, fa=alphabet.getSelectedIndex()==1;final int target=compatibilityTarget;final boolean secure;try{secure=d?Codec.isProtected(s):encryption.isSelected();}catch(Exception ex){error("Invalid message format / فرمت نامعتبر");return;}final char[] pass=secure?password(d):null;if(secure&&pass==null)return;invalidateResult();setBusy(true);stats.setText("Processing…");new SwingWorker<String,Void>(){
        private Codec.Encoded comparison;
        @Override protected String doInBackground() throws Exception{try{if(d)return Codec.decode(s,pass);comparison=Codec.encodeCompared(s,fa,secure,pass,target);return comparison.text;}finally{if(pass!=null)Arrays.fill(pass,'\0');}}
        @Override protected void done(){try{String r=get();output.setText(r);output.setCaretPosition(0);int before=smsParts(s),after=smsParts(r);outCount.setText(r.length()+" UTF-16 units · "+after+" est. SMS*");copy.setEnabled(!r.isEmpty());stats.setText(d?"Restored / بازیابی شد":(before+" → "+after+" estimated SMS*"+(target<40?" · Compatibility mode":"")+(after>=before?" · No segment savings":"")+" · FA "+comparison.persianSms+" / EN "+comparison.englishSms+" SMS*"));}catch(Exception ex){stats.setText("Failed / ناموفق");error("Invalid message or incorrect password / پیام یا رمز نامعتبر");}finally{setBusy(false);}}
        }.execute();}
    static String transform(String text,boolean decode,boolean persian,boolean secure,char[] pass)throws Exception{return transform(text,decode,persian,secure,pass,false);}
    static String transform(String text,boolean decode,boolean persian,boolean secure,char[] pass,boolean legacy)throws Exception{return decode?Codec.decode(text,pass):secure?Codec.encodeProtected(text,persian,pass,legacy):persian?Codec.encode(text,true,legacy):Codec.encodeDense(text,legacy);}
}
