package ir.parspack.sms;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.CheckBox;
import java.util.Arrays;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Rect;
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
import android.view.WindowInsets;
import android.view.ViewTreeObserver;
import android.view.inputmethod.InputMethodManager;
import android.os.Build;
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
    private EditText input; private TextView output, inCount, outCount, info, inputLabel, outputLabel; private Button action, enc, dec, copy, alphabet, alphabetFa, protection;
    private LinearLayout alphabetRow;
    private ScrollView outputScroll, screenScroll;
    private LinearLayout screenRoot, inputPanel;
    private Button doneTyping;
    private boolean typingMode=false;
    private ViewTreeObserver.OnGlobalLayoutListener keyboardListener;
    private KeyVault vault; private Button keySettings;
    private int compatibilityTarget=40;
    private boolean decoding=false, busy=false; private int wireMode=0; private boolean encrypted=false;
    
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    @Override public void onCreate(Bundle state){super.onCreate(state);
        vault=new KeyVault(getSharedPreferences("parspack_private_v2",Context.MODE_PRIVATE));
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,WindowManager.LayoutParams.FLAG_SECURE);
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(BG);
        LinearLayout root=column(); root.setPadding(dp(12),dp(8),dp(12),dp(8)); root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR); scroll.addView(root);setContentView(scroll);screenScroll=scroll;screenRoot=root;
        LinearLayout head=row(); LinearLayout brand=column(); TextView name=label("MsgFold",24,INK,true); brand.addView(name);brand.addView(label("OFFLINE · ZERO PERMISSIONS",10,MUTED,true));
        brand.setContentDescription("MsgFold — About / درباره برنامه");brand.setFocusable(true);
        brand.setOnClickListener(v->showAbout());brand.setOnLongClickListener(v->{new AlertDialog.Builder(this).setTitle("MsgFold").setMessage("Created by Nima\nPrivacy by design. Offline by default.").setPositiveButton("OK",null).show();return true;});head.addView(brand,new LinearLayout.LayoutParams(0,-2,1)); keySettings=button("KEY",false);head.addView(keySettings,new LinearLayout.LayoutParams(dp(76),dp(48)));keySettings.setOnClickListener(v->{if(!busy)manageKey();});root.addView(head);space(root,6);
        LinearLayout modes=row(); modes.setBackground(round(CARD,16,STROKE));modes.setPadding(dp(4),dp(4),dp(4),dp(4));enc=button("فشرده‌سازی",false);dec=button("بازیابی",false);modes.addView(enc,new LinearLayout.LayoutParams(0,dp(48),1));modes.addView(dec,new LinearLayout.LayoutParams(0,dp(48),1));root.addView(modes);enc.setOnClickListener(v->mode(false));dec.setOnClickListener(v->mode(true));space(root,6);
        LinearLayout first=panel();inputPanel=first;LinearLayout bar=row();inputLabel=label("متن اصلی",14,INK,true);bar.addView(inputLabel,new LinearLayout.LayoutParams(0,-2,1));Button paste=button("PASTE",false);bar.addView(paste,new LinearLayout.LayoutParams(dp(76),dp(48)));Button clear=button("CLEAR",false);bar.addView(clear,new LinearLayout.LayoutParams(dp(68),dp(48)));first.addView(bar);space(first,3);
        input=new EditText(this);input.setTextSize(17);input.setTextColor(INK);input.setHintTextColor(MUTED);input.setHint("متن یا لینک را اینجا وارد کنید…");input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);input.setGravity(Gravity.TOP|Gravity.START);input.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);input.setBackground(round(BG,12,0));input.setPadding(dp(8),dp(6),dp(8),dp(6));input.setMinHeight(0);input.setMinimumHeight(0);input.setVerticalScrollBarEnabled(true);input.setHorizontallyScrolling(false);keepInnerScroll(input,input);input.setSaveEnabled(false);input.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);input.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING|android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);first.addView(input,new LinearLayout.LayoutParams(-1,0,1));space(first,3);inCount=label("",12,MUTED,false);inCount.setMinLines(1);
        LinearLayout inputFooter=row();inputFooter.addView(inCount,new LinearLayout.LayoutParams(0,-2,1));
        doneTyping=button("پایان تایپ",true);doneTyping.setVisibility(View.GONE);
        inputFooter.addView(doneTyping,new LinearLayout.LayoutParams(dp(108),dp(48)));
        doneTyping.setOnClickListener(v->{InputMethodManager imm=(InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);if(imm!=null)imm.hideSoftInputFromWindow(input.getWindowToken(),0);});
        first.addView(inputFooter);root.addView(first,new LinearLayout.LayoutParams(-1,panelMinimum(),1));space(root,6);
        alphabetRow=row();alphabetRow.setBackground(round(CARD,16,STROKE));alphabetRow.setPadding(dp(4),dp(4),dp(4),dp(4));
        alphabet=button("انگلیسی · GSM-85",true);alphabetFa=button("فارسی · Adaptive",false);
        alphabetRow.addView(alphabet,new LinearLayout.LayoutParams(0,dp(48),1));alphabetRow.addView(alphabetFa,new LinearLayout.LayoutParams(0,dp(48),1));root.addView(alphabetRow);
        alphabet.setOnClickListener(v->selectAlphabet(0));alphabetFa.setOnClickListener(v->selectAlphabet(1));space(root,4);
        protection=button("رمزنگاری: خاموش",false);root.addView(protection,new LinearLayout.LayoutParams(-1,dp(48)));protection.setOnClickListener(v->{if(busy)return;encrypted=!encrypted;protection.setText(encrypted?"رمزنگاری: روشن":"رمزنگاری: خاموش");style(protection,encrypted);action.setText(encrypted?"فشرده‌سازی و رمزنگاری":"فشرده‌سازی");clearOutput();});space(root,4);
        action=button("فشرده‌سازی",true);root.addView(action,new LinearLayout.LayoutParams(-1,dp(48)));action.setOnClickListener(v->runCodec());space(root,6);
        LinearLayout second=panel();LinearLayout outBar=row();outputLabel=label("پیام آماده ارسال",14,INK,true);outBar.addView(outputLabel,new LinearLayout.LayoutParams(0,-2,1));copy=button("COPY",false);outBar.addView(copy,new LinearLayout.LayoutParams(dp(76),dp(48)));second.addView(outBar);space(second,3);
        output=label("",17,INK,false);output.setTextIsSelectable(true);output.setSaveEnabled(false);output.setFreezesText(false);output.setGravity(Gravity.TOP|Gravity.START);output.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);output.setBackground(round(BG,12,0));output.setPadding(dp(8),dp(6),dp(8),dp(6));output.setHintTextColor(MUTED);output.setHint("خروجی اینجا نمایش داده می‌شود.");outputScroll=new ScrollView(this);outputScroll.setFillViewport(true);outputScroll.setBackground(round(BG,12,0));outputScroll.setClipToPadding(true);outputScroll.addView(output,new ScrollView.LayoutParams(-1,-2));keepInnerScroll(output,outputScroll);keepInnerScroll(outputScroll,outputScroll);second.addView(outputScroll,new LinearLayout.LayoutParams(-1,0,1));space(second,3);outCount=label("",12,MINT,true);outCount.setMinLines(1);second.addView(outCount);root.addView(second,new LinearLayout.LayoutParams(-1,panelMinimum(),1));space(root,6);
        info=label("آفلاین · بدون مجوز · بدون ذخیره پیام‌ها",12,MUTED,false);info.setGravity(Gravity.CENTER);root.addView(info);copy.setEnabled(false);
        paste.setOnClickListener(v->{if(busy)return;String s=readClipboard();if(s!=null){input.setText(s);input.setSelection(input.length());}else toast("متن قابل خواندن در کلیپ‌بورد نیست.");});clear.setOnClickListener(v->{if(!busy)input.setText("");});copy.setOnClickListener(v->{if(output.length()>0)copyText(output.getText().toString());});
        input.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){inCount.setText(s.length()==0?"":s.length()+" واحد متنی · "+smsCount(s.toString())+" SMS تخمینی");clearOutput();}public void afterTextChanged(Editable e){}});
        refreshKey();mode(false);root.setFocusableInTouchMode(true);root.requestFocus();
        // Observe keyboard visibility without altering or consuming system insets.
        keyboardListener=()->updateTypingMode();
        screenScroll.getViewTreeObserver().addOnGlobalLayoutListener(keyboardListener);
        screenScroll.setOnApplyWindowInsetsListener((view,insets)->{
            view.post(this::updateTypingMode);
            return view.onApplyWindowInsets(insets);
        });
        input.setOnFocusChangeListener((v,focused)->screenScroll.post(this::updateTypingMode));
        screenScroll.requestApplyInsets();
    }
    private void showAbout(){
        new AlertDialog.Builder(this).setTitle("MsgFold").setMessage("Version " + "3.1.0" + "\nDesigned & Developed by Nima\n\nOffline text compression · Optional encryption\nZero Android permissions\n\nفشرده‌سازی به‌تنهایی محرمانه نیست.").setNeutralButton("سازگاری نسخه‌ها",(d,w)->chooseCompatibility()).setPositiveButton("OK",null).show();
    }
    private void chooseCompatibility(){
        if(busy)return;
        new AlertDialog.Builder(this).setTitle("حالت فشرده‌سازی").setSingleChoiceItems(new String[]{"پیشرفته (3.1.0 و جدیدتر)","سازگار با 3.0.x","سازگار با 2.0 تا 2.1"},compatibilityTarget==40?0:compatibilityTarget==32?1:2,(d,w)->{compatibilityTarget=w==0?40:w==1?32:24;clearOutput();d.dismiss();toast(compatibilityTarget<40?"حالت سازگار فعال شد":"حالت پیشرفته فعال شد");}).setNegativeButton("بستن",null).show();
    }
    /** API 30+ reports IME visibility directly; older Android uses resize/insets. */
    private boolean isKeyboardVisible(){
        WindowInsets insets=screenScroll.getRootWindowInsets();
        if(Build.VERSION.SDK_INT>=30 && insets!=null)
            return insets.isVisible(WindowInsets.Type.ime());
        if(insets!=null && insets.getSystemWindowInsetBottom()-insets.getStableInsetBottom()>dp(64))return true;
        Rect visible=new Rect();
        View decor=getWindow().getDecorView();
        decor.getWindowVisibleDisplayFrame(visible);
        int[] location=new int[2];decor.getLocationOnScreen(location);
        return location[1]+decor.getHeight()-visible.bottom>dp(100);
    }
    private void updateTypingMode(){
        if(isDestroyed() || screenScroll==null || !screenScroll.isAttachedToWindow())return;
        boolean next=input.hasFocus() && isKeyboardVisible();
        if(next==typingMode)return;
        typingMode=next;
        applyTypingLayout();
        if(next)screenScroll.post(()->{if(typingMode)screenScroll.scrollTo(0,0);});
    }
    private void applyTypingLayout(){
        // Keep the original EditText attached: selection, composition and text survive.
        for(int i=0;i<screenRoot.getChildCount();i++){
            View child=screenRoot.getChildAt(i);
            if(child==inputPanel)continue;
            boolean hide=typingMode || (decoding && (child==alphabetRow || child==protection));
            child.setVisibility(hide?View.GONE:View.VISIBLE);
        }
        doneTyping.setVisibility(typingMode?View.VISIBLE:View.GONE);
        LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)inputPanel.getLayoutParams();
        lp.height=typingMode?Math.max(panelMinimum(),dp(180)):panelMinimum();
        inputPanel.setLayoutParams(lp);
    }
    private void mode(boolean decode){if(busy)return;decoding=decode;applyTypingLayout();style(enc,!decode);style(dec,decode);inputLabel.setText(decode?"پیام دریافتی":"متن اصلی");outputLabel.setText(decode?"متن بازیابی‌شده":"پیام آماده ارسال");input.setHint(decode?"پیام فشرده را اینجا بچسبانید…":"متن یا لینک را اینجا وارد کنید…");action.setText(decode?"بازکردن و بازیابی":encrypted?"فشرده‌سازی و رمزنگاری":"فشرده‌سازی");clearOutput();}
    private void selectAlphabet(int choice){if(busy)return;wireMode=choice;style(alphabet,choice==0);style(alphabetFa,choice==1);clearOutput();}
    private void clearOutput(){output.setText("");outputScroll.scrollTo(0,0);outCount.setText("");copy.setEnabled(false);info.setText(compatibilityTarget==24?"حالت سازگار با نسخه‌های 2.0 تا 2.1":compatibilityTarget==32?"حالت سازگار با نسخه 3.0":"آفلاین · بدون مجوز · بدون ذخیره پیام‌ها");}
    private void runCodec(){
        if(busy)return;String s=input.getText().toString();if(s.isEmpty()){toast("ابتدا متن را وارد کنید.");return;}
        final boolean d=decoding;final int f=wireMode;final boolean secure;
        try{secure=d?Codec.isProtected(s):encrypted;}catch(Exception ex){info.setText("فرمت پیام نامعتبر است.");return;}
        if(!secure){process(s,d,f,false,null);return;}
        if(vault.has()){
            try{char[] saved=vault.load();if(saved!=null){process(s,d,f,true,saved,true);return;}}catch(Exception ex){toast("رمز ذخیره‌شده قابل خواندن نیست؛ رمز را وارد کنید.");}
        }
        passwordDialog(d,false,key->process(s,d,f,true,key));
    }
    private interface PasswordAction{void accept(char[] key);}
    private void manageKey(){
        new AlertDialog.Builder(this).setTitle(vault.has()?"رمز مشترک ذخیره شده است":"رمز مشترک ذخیره نشده است")
        .setMessage("رمز ذخیره‌شده برای پیام‌های رمزنگاری‌شده خودکار استفاده می‌شود. هیچ مجوز حافظه‌ای لازم نیست. با حذف برنامه رمز از دسترس خارج می‌شود.")
        .setPositiveButton("تنظیم / تغییر رمز",(d,w)->passwordDialog(false,true,key->{Arrays.fill(key,'\0');toast("رمز ذخیره شد.");refreshKey();}))
        .setNegativeButton("بستن",null)
        .setNeutralButton("حذف رمز ذخیره‌شده",(d,w)->new AlertDialog.Builder(this).setMessage("رمز ذخیره‌شده حذف شود؟ پیام‌های قبلی فقط با وارد کردن همان رمز باز می‌شوند.").setNegativeButton("لغو",null).setPositiveButton("حذف",(a,b)->{try{vault.forget();toast("رمز ذخیره‌شده حذف شد.");}catch(Exception ex){toast("حذف کامل رمز ناموفق بود.");}refreshKey();}).show()).show();
    }
    private void refreshKey(){keySettings.setText(vault.has()?"KEY ✓":"KEY");}
    private void passwordDialog(boolean decode,boolean settings,PasswordAction next){
        LinearLayout form=column();form.setPadding(dp(20),dp(10),dp(20),dp(10));
        TextView hint=label("رمز مشترک دلخواه را دقیقاً یکسان وارد کنید. ذخیره رمز اختیاری است. رمزهای کوتاه قابل حدس هستند.",13,INK,false);form.addView(hint);
        EditText key=new EditText(this);key.setSingleLine(true);key.setTextColor(INK);key.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);key.setSaveEnabled(false);key.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);key.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);key.setHint("رمز مشترک");form.addView(key);
        CheckBox show=new CheckBox(this);show.setText("نمایش رمز");form.addView(show);show.setOnCheckedChangeListener((b,on)->{key.setTransformationMethod(on?android.text.method.HideReturnsTransformationMethod.getInstance():android.text.method.PasswordTransformationMethod.getInstance());key.setSelection(key.length());});
        CheckBox remember=new CheckBox(this);remember.setText("ذخیره رمز در فضای خصوصی برنامه");remember.setChecked(settings);form.addView(remember);if(settings)remember.setEnabled(false);
        if(!decode){Button random=button("ساخت رمز تصادفی",false);form.addView(random);random.setOnClickListener(v->{key.setText(Codec.randomPassword());show.setChecked(true);});TextView note=label("رمز تصادفی را باید از مسیر امن با مخاطب هماهنگ کنید؛ رمز همراه پیام ارسال نمی‌شود.",12,MUTED,false);form.addView(note);Button copyKey=button("کپی رمز (اختیاری)",false);form.addView(copyKey);copyKey.setOnClickListener(v->{if(key.length()>0){copyText(key.getText().toString());toast("رمز در کلیپ‌بورد قرار گرفت؛ پس از استفاده پاک کنید.");}});}
        ScrollView dialogScroll=new ScrollView(this);dialogScroll.setFillViewport(true);dialogScroll.addView(form);
        AlertDialog dlg=new AlertDialog.Builder(this).setTitle(decode?"رمزگشایی":"رمز مشترک").setView(dialogScroll).setNegativeButton("لغو",null).setPositiveButton("ادامه",null).create();
        dlg.setOnDismissListener(v->key.getText().clear());dlg.show();dlg.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{int n=key.length();if(n==0){key.setError("رمز نمی‌تواند خالی باشد");return;}char[] p=new char[n];key.getText().getChars(0,n,p,0);if(remember.isChecked()){try{vault.save(p);refreshKey();}catch(Exception ex){Arrays.fill(p,'\0');key.setError("ذخیره رمز ناموفق؛ دوباره تلاش کنید یا ذخیره را غیرفعال کنید.");return;}}dlg.dismiss();next.accept(p);});
    }
    private void process(String s,boolean d,int f,boolean secure,char[] password){process(s,d,f,secure,password,false);}
    private void process(String s,boolean d,int f,boolean secure,char[] password,boolean usingSaved){
        final int target=compatibilityTarget;busy=true;action.setEnabled(false);input.setEnabled(false);enc.setEnabled(false);dec.setEnabled(false);clearOutput();info.setText("در حال پردازش…");
        worker.execute(()->{try{
            Codec.Encoded comparison=d?null:Codec.encodeCompared(s,f==1,secure,password,target);
            String result=d?Codec.decode(s,password):comparison.text;
            runOnUiThread(()->{if(isDestroyed())return;output.setText(result);outputScroll.scrollTo(0,0);outCount.setText(d?result.length()+" واحد متنی بازیابی شد":result.length()+" واحد · فارسی "+comparison.persianSms+" | انگلیسی "+comparison.englishSms+" SMS تخمینی");copy.setEnabled(true);
                if(d)info.setText(secure?"رمزگشایی و بازیابی موفق":"بازیابی موفق · بدون رمزنگاری");else{int before=smsCount(s),after=smsCount(result);String msg=before+" → "+after+" SMS · "+(secure?"رمزنگاری فعال":"بدون رمزنگاری و محرمانگی");if(target<40)msg+=" · سازگار";if(after>=before)msg+=" · کاهش تعداد پیامک ندارد.";if(result.length()>s.length())msg+=" · طول خروجی بیشتر است.";info.setText(msg);}finishWork();});
        }catch(Exception ex){runOnUiThread(()->{if(isDestroyed())return;info.setText(d?"رمز اشتباه، پیام آسیب‌دیده یا فرمت ناسازگار است.":"پردازش ناموفق؛ متن یا رمز را بررسی کنید.");finishWork();if(d&&usingSaved)passwordDialog(true,false,key->process(s,d,f,true,key));});}finally{if(password!=null)Arrays.fill(password,'\0');}});
    }
    private void finishWork(){busy=false;action.setEnabled(true);input.setEnabled(true);enc.setEnabled(true);dec.setEnabled(true);}
    private String readClipboard(){ClipboardManager cm=(ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);if(!cm.hasPrimaryClip())return null;ClipData data=cm.getPrimaryClip();if(data==null||data.getItemCount()==0)return null;CharSequence s=data.getItemAt(0).getText();return s==null?null:s.toString();}
    private void copyText(String s){ClipData c=ClipData.newPlainText("MsgFold",s);PersistableBundle meta=new PersistableBundle();meta.putBoolean("android.content.extra.IS_SENSITIVE",true);c.getDescription().setExtras(meta);((ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(c);if(android.os.Build.VERSION.SDK_INT<33)toast("کپی شد.");}
    private int smsCount(String s){return s.isEmpty()?0:android.telephony.SmsMessage.calculateLength(s,false)[0];}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private LinearLayout panel(){LinearLayout l=column();l.setBackground(round(CARD,20,STROKE));l.setPadding(dp(8),dp(5),dp(8),dp(5));return l;}
    // ScrollView.fillViewport gives the two weighted panels equal shares of spare height.
    // Their finite base heights keep the outer layout scrollable on very short windows.
    private int panelMinimum(){return dp(120*Math.max(1f,getResources().getConfiguration().fontScale));}
    private void keepInnerScroll(View touch,View scrolling){
        touch.setOnTouchListener((v,event)->{
            int a=event.getActionMasked();
            if(a==android.view.MotionEvent.ACTION_DOWN || a==android.view.MotionEvent.ACTION_MOVE){
                if(scrolling.canScrollVertically(-1)||scrolling.canScrollVertically(1))
                    scrolling.getParent().requestDisallowInterceptTouchEvent(true);
            }else if(a==android.view.MotionEvent.ACTION_UP || a==android.view.MotionEvent.ACTION_CANCEL){
                scrolling.getParent().requestDisallowInterceptTouchEvent(false);
            }
            return false;
        });
    }
    private void space(LinearLayout l,int n){l.addView(new View(this),new LinearLayout.LayoutParams(1,dp(n)));}
    private TextView label(String t,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return v;}
    private GradientDrawable round(int fill,int radius,int border){GradientDrawable g=new GradientDrawable();g.setColor(fill);g.setCornerRadius(dp(radius));if(border!=0)g.setStroke(dp(1),border);return g;}
    private Button button(String text,boolean primary){Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setTextSize(13);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setMinHeight(0);b.setMinimumHeight(0);b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(dp(6),0,dp(6),0);style(b,primary);return b;}
    private void style(Button b,boolean selected){b.setTextColor(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{MUTED,selected?DARK:MINT}));b.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x3379e0c3),round(selected?MINT:CARD,12,selected?0:STROKE),null));}
    @Override protected void onDestroy(){
        if(screenScroll!=null){
            ViewTreeObserver observer=screenScroll.getViewTreeObserver();
            if(keyboardListener!=null && observer.isAlive())observer.removeOnGlobalLayoutListener(keyboardListener);
            screenScroll.setOnApplyWindowInsetsListener(null);
        }
        worker.shutdownNow();super.onDestroy();
    }
}
