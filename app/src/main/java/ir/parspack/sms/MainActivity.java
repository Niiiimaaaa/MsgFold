package ir.parspack.sms;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MainActivity extends Activity {
    private static final int BG=0xff10151d, CARD=0xff19232f, STROKE=0xff32424f, INK=0xffeef4f7, MUTED=0xff9caebd, MINT=0xff85e0c3, DARK=0xff102d27;
    private EditText input; private TextView output, inCount, outCount, info, inputLabel, outputLabel; private Button action, enc, dec, copy;
    private boolean decoding=false, busy=false;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    @Override public void onCreate(Bundle state){super.onCreate(state);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,WindowManager.LayoutParams.FLAG_SECURE);
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(BG);
        LinearLayout root=column(); root.setPadding(dp(20),dp(22),dp(20),dp(26)); root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR); scroll.addView(root);setContentView(scroll);
        LinearLayout head=row(); LinearLayout brand=column(); TextView name=label("ParsPack",29,INK,true); brand.addView(name);brand.addView(label("OFFLINE  /  COMPRESSION ONLY",10,MUTED,true));head.addView(brand,new LinearLayout.LayoutParams(0,-2,1)); root.addView(head);space(root,22);
        LinearLayout modes=row(); modes.setBackground(round(CARD,16,STROKE));modes.setPadding(dp(4),dp(4),dp(4),dp(4));enc=button("فشرده‌سازی",false);dec=button("بازیابی",false);modes.addView(enc,new LinearLayout.LayoutParams(0,dp(43),1));modes.addView(dec,new LinearLayout.LayoutParams(0,dp(43),1));root.addView(modes);enc.setOnClickListener(v->mode(false));dec.setOnClickListener(v->mode(true));space(root,16);
        LinearLayout first=panel();LinearLayout bar=row();inputLabel=label("متن اصلی",14,INK,true);bar.addView(inputLabel,new LinearLayout.LayoutParams(0,-2,1));Button paste=button("PASTE",false);bar.addView(paste,new LinearLayout.LayoutParams(dp(86),dp(40)));Button clear=button("CLEAR",false);bar.addView(clear,new LinearLayout.LayoutParams(dp(80),dp(40)));first.addView(bar);space(first,7);
        input=new EditText(this);input.setTextSize(17);input.setTextColor(INK);input.setHintTextColor(MUTED);input.setHint("متن یا لینک را اینجا وارد کنید…");input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);input.setGravity(Gravity.TOP|Gravity.START);input.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);input.setBackground(round(BG,12,0));input.setPadding(dp(12),dp(12),dp(12),dp(12));input.setMinHeight(dp(156));input.setMaxLines(8);input.setSaveEnabled(false);input.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);input.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);first.addView(input,new LinearLayout.LayoutParams(-1,-2));space(first,8);inCount=label("۰ کاراکتر",12,MUTED,false);first.addView(inCount);root.addView(first);space(root,16);
        action=button("فشرده‌سازی",true);root.addView(action,new LinearLayout.LayoutParams(-1,dp(54)));action.setOnClickListener(v->runCodec());space(root,16);
        LinearLayout second=panel();LinearLayout outBar=row();outputLabel=label("پیام آماده ارسال",14,INK,true);outBar.addView(outputLabel,new LinearLayout.LayoutParams(0,-2,1));copy=button("COPY",false);outBar.addView(copy,new LinearLayout.LayoutParams(dp(86),dp(40)));second.addView(outBar);space(second,7);
        output=label("",17,INK,false);output.setTextIsSelectable(true);output.setSaveEnabled(false);output.setFreezesText(false);output.setGravity(Gravity.TOP|Gravity.START);output.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);output.setBackground(round(BG,12,0));output.setPadding(dp(12),dp(12),dp(12),dp(12));output.setMinHeight(dp(140));output.setHintTextColor(MUTED);output.setHint("خروجی اینجا نمایش داده می‌شود.");second.addView(output,new LinearLayout.LayoutParams(-1,-2));space(second,8);outCount=label("—",12,MINT,true);second.addView(outCount);root.addView(second);space(root,12);
        info=label("آفلاین · بدون رمزنگاری · بدون ذخیره پیام‌ها",12,MUTED,false);info.setGravity(Gravity.CENTER);root.addView(info);copy.setEnabled(false);
        paste.setOnClickListener(v->{if(busy)return;String s=readClipboard();if(s!=null){input.setText(s);input.setSelection(input.length());}else toast("متن قابل خواندن در کلیپ‌بورد نیست.");});clear.setOnClickListener(v->{if(!busy)input.setText("");});copy.setOnClickListener(v->{if(output.length()>0)copyText(output.getText().toString());});
        input.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){inCount.setText(s.length()+" واحد متنی · "+smsCount(s.toString())+" SMS تخمینی");clearOutput();}public void afterTextChanged(Editable e){}});
        mode(false);root.setFocusableInTouchMode(true);root.requestFocus();
    }
    private void mode(boolean decode){if(busy)return;decoding=decode;style(enc,!decode);style(dec,decode);inputLabel.setText(decode?"پیام دریافتی":"متن اصلی");outputLabel.setText(decode?"متن بازیابی‌شده":"پیام آماده ارسال");input.setHint(decode?"پیام فشرده را اینجا بچسبانید…":"متن یا لینک را اینجا وارد کنید…");action.setText(decode?"بازکردن و بازیابی":"فشرده‌سازی");clearOutput();}
    private void clearOutput(){output.setText("");outCount.setText("—");copy.setEnabled(false);info.setText("آفلاین · بدون رمزنگاری · بدون ذخیره پیام‌ها");}
    private void runCodec(){
        if(busy)return;
        String s=input.getText().toString();
        if(s.isEmpty()){toast("ابتدا متن را وارد کنید.");return;}
        final boolean d=decoding;
        busy=true; action.setEnabled(false); input.setEnabled(false); enc.setEnabled(false); dec.setEnabled(false);
        clearOutput(); info.setText("در حال پردازش…");
        worker.execute(()->{try{
            String result=d?Codec.decode(s):Codec.encode(s);
            runOnUiThread(()->{if(isDestroyed())return;
                output.setText(result);
                outCount.setText(d?result.length()+" کاراکتر بازیابی شد":result.length()+" کاراکتر · "+smsCount(result)+" SMS تخمینی");
                copy.setEnabled(true);
                if(d)info.setText("بازیابی موفق · بدون رمزنگاری");
                else {
                    int before=smsCount(s), after=smsCount(result);
                    String msg=before+" ← "+after+" SMS · بدون رمزنگاری";
                    if(after>before || (after==before && result.length()>=s.length()))msg+=" · صرفه‌جویی ندارد؛ ارسال متن اصلی را در نظر بگیرید.";
                    info.setText(msg);
                }
                finishWork();
            });
        }catch(Exception ex){runOnUiThread(()->{if(isDestroyed())return;info.setText(d?"پیام نامعتبر یا متعلق به نسخه رمزنگاری‌شده قدیمی است.":"پردازش ناموفق؛ طول متن را بررسی کنید.");finishWork();});}});
    }
    private void finishWork(){busy=false;action.setEnabled(true);input.setEnabled(true);enc.setEnabled(true);dec.setEnabled(true);}
    private String readClipboard(){ClipboardManager cm=(ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);if(!cm.hasPrimaryClip())return null;ClipData data=cm.getPrimaryClip();if(data==null||data.getItemCount()==0)return null;CharSequence s=data.getItemAt(0).getText();return s==null?null:s.toString();}
    private void copyText(String s){ClipData c=ClipData.newPlainText("ParsPack",s);PersistableBundle meta=new PersistableBundle();meta.putBoolean("android.content.extra.IS_SENSITIVE",true);c.getDescription().setExtras(meta);((ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(c);if(android.os.Build.VERSION.SDK_INT<33)toast("کپی شد.");}
    private int smsCount(String s){return s.isEmpty()?0:android.telephony.SmsMessage.calculateLength(s,false)[0];}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private LinearLayout panel(){LinearLayout l=column();l.setBackground(round(CARD,20,STROKE));l.setPadding(dp(13),dp(10),dp(13),dp(13));return l;}
    private void space(LinearLayout l,int n){l.addView(new View(this),new LinearLayout.LayoutParams(1,dp(n)));}
    private TextView label(String t,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return v;}
    private GradientDrawable round(int fill,int radius,int border){GradientDrawable g=new GradientDrawable();g.setColor(fill);g.setCornerRadius(dp(radius));if(border!=0)g.setStroke(dp(1),border);return g;}
    private Button button(String text,boolean primary){Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setTextSize(13);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setMinHeight(0);b.setMinimumHeight(0);b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(dp(6),0,dp(6),0);style(b,primary);return b;}
    private void style(Button b,boolean selected){b.setTextColor(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{MUTED,selected?DARK:MINT}));b.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x3379e0c3),round(selected?MINT:CARD,12,selected?0:STROKE),null));}
    @Override protected void onDestroy(){worker.shutdownNow();super.onDestroy();}
}
