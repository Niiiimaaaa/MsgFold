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
    private int BG=0xff101418, CARD=0xff1a222a, STROKE=0xff3b505a, INK=0xfff1f5f9, MUTED=0xffa4b2bf, MINT=0xff79e0c3, DARK=0xff102b23;
    private static final String RELEASE_LABEL="5.1.0";
    private android.app.Dialog settingsMenu; private String appearance="dark"; private boolean blockScreenshots=true;
    private boolean lightTheme(){return "light".equals(appearance)||("system".equals(appearance)&&(getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_NO);}
    private void applyPrivacy(android.view.Window window){if(window==null)return;if(blockScreenshots)window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);}
    AlertDialog.Builder dialogBuilder(){return new AlertDialog.Builder(this){@Override public AlertDialog create(){AlertDialog d=super.create();applyPrivacy(d.getWindow());if(d.getWindow()!=null)d.getWindow().getDecorView().setLayoutDirection(ui.fa?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);return d;}};}
    int surfaceColor(){return CARD;} int borderColor(){return STROKE;} int accentColor(){return MINT;} int textColor(){return INK;} int secondaryColor(){return MUTED;} int backgroundColor(){return BG;}
    GradientDrawable uiCard(int radius){return round(CARD,radius,STROKE);}
    void styleSmsButton(Button b,boolean primary){if(b==null)return;style(b,primary);b.setAllCaps(false);b.setTextSize(13);b.setMinHeight(dp(44));b.setMinimumHeight(dp(44));b.setPadding(dp(10),dp(7),dp(10),dp(7));}

    private EditText input; private TextView output, info, inputLabel, outputLabel; private Button action, enc, dec, copy, alphabet, alphabetFa, protection;
    private LinearLayout alphabetRow, primaryActions;
    private Button technicalDetails; private String technicalReport="";
    private StatStrip inCount,outCount; private SmsTools smsTools; private Button sendOriginal,sendOutput; private boolean outputSecure;
    private ScrollView outputScroll, screenScroll;
    private LinearLayout screenRoot, inputPanel, inputHeader, editTools, editToolsSlot, outputActions;
    private Button pasteTool, copyInputTool, clearTool;
    private Button doneTyping;
    private boolean typingMode=false;
    private ViewTreeObserver.OnGlobalLayoutListener keyboardListener;
    private KeyVault vault; private Button keySettings;
    private int compatibilityTarget=50;
    private UiText ui=new UiText("system"); private String language="system"; private Optimizer5.Family outputFamily=Optimizer5.Family.AUTO; private Optimizer5.Mode selectionMode=Optimizer5.Mode.FULL_AUTO; private long allowedMethods=Optimizer5.ALL_METHODS; private int allowedWires=Optimizer5.ALL_WIRES; private boolean detail=false; private Button goalButton,legacyRetry; private boolean legacyRetryVisible;
    private String tr(String en,String fa){return ui.t(en,fa);}
    private Optimizer5.Config config(){return new Optimizer5.Config(selectionMode,objective,allowedMethods,allowedWires,compatibilityTarget,outputFamily);}
    private SmsTariffEngine.Profile tariff=SmsTariffEngine.TESTED; private Codec.Objective objective=Codec.Objective.COST; private android.content.SharedPreferences prefs;
    private boolean decoding=false, busy=false; private boolean encrypted=false;

    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final ExecutorService counterWorker=Executors.newSingleThreadExecutor();
    private final android.os.Handler counterHandler=new android.os.Handler(android.os.Looper.getMainLooper());
    private java.util.concurrent.Future<?> countJob;
    private long countGeneration;
    private void updateInputCount(CharSequence s){
        final long generation=++countGeneration;
        counterHandler.removeCallbacksAndMessages(null);
        if(countJob!=null)countJob.cancel(true);
        int n=s.length();
        if(n==0){inCount.setEstimate(null);return;}
        if(n<=2000){inCount.setEstimate(SmsTariffEngine.estimate(s.toString(),tariff));return;}
        inCount.setEstimate(null);
        counterHandler.postDelayed(()->{
            if(isDestroyed()||generation!=countGeneration)return;
            final String snapshot=input.getText().toString();
            try{countJob=counterWorker.submit(()->{
                final SmsTariffEngine.Estimate estimate=SmsTariffEngine.estimate(snapshot,tariff);
                runOnUiThread(()->{if(!isDestroyed()&&generation==countGeneration)inCount.setEstimate(estimate);});
            });}catch(java.util.concurrent.RejectedExecutionException ignored){}
        },200);
    }
    @Override public void onConfigurationChanged(android.content.res.Configuration config){
        super.onConfigurationChanged(config);
        if(screenScroll!=null)screenScroll.post(this::updateTypingMode);
    }
    @Override public void onCreate(Bundle state){
        appearance=getSharedPreferences("msgfold_tariff_v1",Context.MODE_PRIVATE).getString("appearance51","dark");
        if(lightTheme()){setTheme(R.style.AppThemeLight);BG=0xfff1f5f5;CARD=0xffffffff;STROKE=0xffa9bdbb;INK=0xff172c30;MUTED=0xff4b6269;MINT=0xff076653;DARK=0xffffffff;}
        super.onCreate(state);
        vault=new KeyVault(getSharedPreferences("parspack_private_v2",Context.MODE_PRIVATE));
        prefs=getSharedPreferences("msgfold_tariff_v1",Context.MODE_PRIVATE);loadTariffSettings();smsTools=new SmsTools(this,ui,this::refreshSend);
        blockScreenshots=prefs.getBoolean("block_screenshots",true);applyPrivacy(getWindow());
        if(Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(BG);
        LinearLayout root=column(); root.setPadding(dp(8),dp(3),dp(8),dp(3)); root.setLayoutDirection(ui.fa?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR); scroll.addView(root);setContentView(scroll);screenScroll=scroll;screenRoot=root;
        LinearLayout head=mainRow(); LinearLayout brand=column(); brand.setPaddingRelative(dp(4),0,dp(6),0);TextView name=label("MsgFold",22,INK,true);name.setTextDirection(View.TEXT_DIRECTION_LTR); brand.addView(name);brand.addView(label(RELEASE_LABEL,10,MUTED,true));
        brand.setContentDescription(tr("MsgFold — About","MsgFold — درباره برنامه"));brand.setFocusable(true);brand.setMinimumHeight(dp(48));brand.setGravity(Gravity.CENTER_VERTICAL);
        brand.setOnClickListener(v->showAbout());brand.setOnLongClickListener(v->{dialogBuilder().setTitle("MsgFold").setMessage(tr("Created by Nima\nPrivacy by design. Offline by default.","ساخته Nima\nحریم خصوصی از ابتدا؛ آفلاین.")).setPositiveButton(tr("OK","تأیید"),null).show();return true;});head.addView(brand,new LinearLayout.LayoutParams(0,-2,1)); keySettings=compactButton(tr("Key","کلید رمز"),false);keySettings.setMinWidth(dp(72));keySettings.setMinimumWidth(dp(72));head.addView(keySettings,new LinearLayout.LayoutParams(-2,-2));keySettings.setOnClickListener(v->{if(!busy)manageKey();});Button settings=compactButton(tr("Settings","تنظیمات"),false);settings.setMinWidth(dp(72));settings.setMinimumWidth(dp(72));head.addView(settings,new LinearLayout.LayoutParams(-2,-2));settings.setOnClickListener(v->showSettingsMenu());root.addView(head);space(root,1);
        LinearLayout modes=mainRow(); modes.setBackground(round(CARD,16,STROKE));modes.setPadding(dp(2),0,dp(2),0);enc=compactButton(tr("Compress","فشرده‌سازی"),false);dec=compactButton(tr("Restore","بازیابی"),false);setIcon(enc,R.drawable.ic_compress);setIcon(dec,R.drawable.ic_restore);modes.addView(enc,new LinearLayout.LayoutParams(0,-2,1));modes.addView(dec,new LinearLayout.LayoutParams(0,-2,1));root.addView(modes);enc.setOnClickListener(v->mode(false));dec.setOnClickListener(v->mode(true));space(root,1);
        alphabetRow=mainRow();goalButton=compactButton("",false);goalButton.setTag("compact-goal");style(goalButton,false);goalButton.setSingleLine(false);goalButton.setTextSize(12);setCenteredIcon(goalButton,R.drawable.ic_expand_more,true,false,16);alphabetRow.addView(goalButton,new LinearLayout.LayoutParams(-1,-2));root.addView(alphabetRow);goalButton.setOnClickListener(v->showGoalMenu());refreshAlphabet();space(root,1);
        LinearLayout first=panel();inputPanel=first;inputLabel=label(tr("Original text","متن اصلی"),15,INK,true);inputHeader=mainRow();inputHeader.addView(inputLabel,new LinearLayout.LayoutParams(0,-2,1));first.addView(inputHeader);space(first,2);
        Button paste=pasteTool=quietButton(tr("Paste","چسباندن"),false),copyInput=copyInputTool=quietButton(tr("Copy","کپی"),false),clear=clearTool=quietButton(tr("Clear","پاک کردن"),false);
        input=new EditText(this);input.setTextSize(15);input.setTextColor(INK);input.setHintTextColor(MUTED);input.setHint(tr("Enter text or a link…","متن یا لینک خود را وارد کنید…"));input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);input.setGravity(Gravity.TOP|Gravity.START);input.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);input.setBackground(round(BG,12,0));input.setPadding(dp(8),dp(5),dp(8),dp(5));input.setMinHeight(0);input.setMinimumHeight(0);input.setVerticalScrollBarEnabled(true);input.setHorizontallyScrolling(false);keepInnerScroll(input,input);input.setSaveEnabled(false);input.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);input.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING|android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);first.addView(input,new LinearLayout.LayoutParams(-1,editorMinimum(),1));space(first,2);
        setIcon(paste,R.drawable.ic_paste);setIcon(copyInput,R.drawable.ic_copy);setIcon(clear,R.drawable.ic_clear);editTools=mainRow();addTool(editTools,paste);addTool(editTools,copyInput);addTool(editTools,clear);editToolsSlot=column();editToolsSlot.addView(editTools,new LinearLayout.LayoutParams(-1,-2));first.addView(editToolsSlot);copyInput.setOnClickListener(v->{if(input.length()>0)copyText(input.getText().toString());});space(first,2);inCount=new StatStrip(MUTED);
        LinearLayout inputFooter=row();inputFooter.addView(inCount,new LinearLayout.LayoutParams(0,-2,1));
        doneTyping=compactButton(tr("Done typing","پایان تایپ"),true);doneTyping.setVisibility(View.GONE);
        inputHeader.addView(doneTyping,new LinearLayout.LayoutParams(-2,-2));
        doneTyping.setOnClickListener(v->{InputMethodManager imm=(InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);if(imm!=null)imm.hideSoftInputFromWindow(input.getWindowToken(),0);});
        first.addView(inputFooter);sendOriginal=compactButton(tr("Send original long text via SMS","ارسال متن اصلی طولانی از طریق پیامک"),false);setCenteredIcon(sendOriginal,R.drawable.ic_send,true,true,16);sendOriginal.setContentDescription(tr("Send the original long text by SMS, without compression or encryption","ارسال متن اصلی طولانی از طریق پیامک، بدون فشرده‌سازی یا رمزنگاری"));sendOriginal.setSingleLine(false);sendOriginal.setTextSize(13);sendOriginal.setOnClickListener(v->{if(!busy&&!decoding&&input.length()>0)smsTools.open(input.getText().toString(),false,false,encrypted,tariff);});root.addView(first,new LinearLayout.LayoutParams(-1,-2,1));root.addView(sendOriginal,new LinearLayout.LayoutParams(-1,-2));space(root,1);
        primaryActions=mainRow();boolean stack=getResources().getConfiguration().screenWidthDp<350||getResources().getConfiguration().fontScale>1.15f; if(stack)primaryActions.setOrientation(LinearLayout.VERTICAL);
        protection=compactButton(tr("Encryption: Off","رمزنگاری: غیرفعال"),false); protection.setTextSize(13);LinearLayout.LayoutParams protectLp=stack?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,2);if(stack)protectLp.bottomMargin=dp(3);else protectLp.setMarginEnd(dp(4));primaryActions.addView(protection,protectLp);styleProtection();protection.setOnClickListener(v->{if(busy)return;encrypted=!encrypted;protection.setText(encrypted?tr("Encryption: On","رمزنگاری: فعال"):tr("Encryption: Off","رمزنگاری: غیرفعال"));styleProtection();refreshAction();clearOutput();});
        action=compactButton(tr("Compress","فشرده‌سازی"),true);action.setTextSize(14);action.setSingleLine(false);refreshAction();primaryActions.addView(action,stack?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,3));root.addView(primaryActions,new LinearLayout.LayoutParams(-1,-2));action.setOnClickListener(v->runCodec());action.setOnLongClickListener(v->{if(decoding&&!busy&&input.length()>0){String snapshot=input.getText().toString();passwordDialog(true,false,key->process(snapshot,true,0,true,key));return true;}return false;});legacyRetry=button(tr("Restore with key","بازیابی با کلید"),false);legacyRetry.setVisibility(View.GONE);legacyRetry.setOnClickListener(v->{if(!busy&&decoding)passwordDialog(true,false,key->process(input.getText().toString(),true,0,true,key));});root.addView(legacyRetry);space(root,1);
        LinearLayout second=panel();outputLabel=label(tr("Compressed message","متن فشرده"),14,INK,true);second.addView(outputLabel,new LinearLayout.LayoutParams(-1,-2));space(second,2);copy=quietButton(tr("Copy","کپی"),false);setIcon(copy,R.drawable.ic_copy);
        output=label("",15,INK,false);output.setTextIsSelectable(true);output.setSaveEnabled(false);output.setFreezesText(false);output.setGravity(Gravity.TOP|Gravity.START);output.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);output.setBackground(round(BG,12,0));output.setPadding(dp(8),dp(5),dp(8),dp(5));output.setHintTextColor(MUTED);output.setHint(tr("Result appears here.","نتیجه اینجا نمایش داده می‌شود."));outputScroll=new ScrollView(this);outputScroll.setFillViewport(true);outputScroll.setBackground(round(BG,12,0));outputScroll.setClipToPadding(true);outputScroll.addView(output,new ScrollView.LayoutParams(-1,-2));keepInnerScroll(output,outputScroll);keepInnerScroll(outputScroll,outputScroll);second.addView(outputScroll,new LinearLayout.LayoutParams(-1,editorMinimum(),1));space(second,2);outCount=new StatStrip(MINT);second.addView(outCount);sendOutput=compactButton(tr("Send compressed SMS","ارسال پیام فشرده از طریق پیامک"),false);sendOutput.setSingleLine(false);sendOutput.setTextSize(13);sendOutput.setTextColor(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{MUTED,MINT}));controlSurface(sendOutput,CARD,MINT,false);setCenteredIcon(sendOutput,R.drawable.ic_send,true,true,16);sendOutput.setContentDescription(tr("Send exact MsgFold output","ارسال دقیق خروجی MsgFold"));sendOutput.setOnClickListener(v->{if(!busy&&!decoding&&copy.isEnabled()&&output.length()>0)smsTools.open(output.getText().toString(),true,outputSecure,encrypted,tariff);});LinearLayout outActions=outputActions=mainRow();LinearLayout.LayoutParams copyLp=new LinearLayout.LayoutParams(-2,-2);copyLp.setMarginEnd(dp(3));outActions.addView(copy,copyLp);outActions.addView(sendOutput,new LinearLayout.LayoutParams(0,-2,1));second.addView(outActions,new LinearLayout.LayoutParams(-1,-2));root.addView(second,new LinearLayout.LayoutParams(-1,-2,1));space(root,2);
        LinearLayout resultFooter=mainRow();resultFooter.setBackground(round(CARD,10,STROKE));resultFooter.setPadding(dp(6),dp(3),dp(6),dp(3));
        info=label(tr("Works offline","بدون نیاز به اینترنت"),11,MUTED,false);info.setGravity(Gravity.CENTER);info.setTextDirection(ui.fa?View.TEXT_DIRECTION_RTL:View.TEXT_DIRECTION_LTR);info.setIncludeFontPadding(false);resultFooter.addView(info,new LinearLayout.LayoutParams(0,-2,1));
        technicalDetails=button(tr("Details","جزئیات فنی"),false);technicalDetails.setVisibility(View.GONE);technicalDetails.setOnClickListener(v->{if(!technicalReport.isEmpty()){AlertDialog d=dialogBuilder().setTitle(tr("Technical details","جزئیات فنی")).setMessage(technicalReport).setPositiveButton(tr("Close","بستن"),null).create();d.show();applyPrivacy(d.getWindow());styleSmsButton(d.getButton(AlertDialog.BUTTON_POSITIVE),true);}});resultFooter.addView(technicalDetails,new LinearLayout.LayoutParams(-2,-2));root.addView(resultFooter);copy.setEnabled(false);
        paste.setOnClickListener(v->{if(busy)return;String s=readClipboard();if(s!=null){input.setText(s);input.setSelection(input.length());}else toast(tr("No readable text in clipboard.","متن قابل خواندن در کلیپ‌بورد نیست."));});clear.setOnClickListener(v->{if(!busy)input.setText("");});copy.setOnClickListener(v->{if(output.length()>0)copyText(output.getText().toString());});
        input.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){updateMessageDirection(input,decoding);updateInputCount(s);clearOutput();}public void afterTextChanged(Editable e){}});
        output.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){updateMessageDirection(output,!decoding);}public void afterTextChanged(Editable e){}});
        refreshKey();mode(false);if(getLastNonConfigurationInstance() instanceof SessionState){SessionState old=(SessionState)getLastNonConfigurationInstance();encrypted=old.encrypted;protection.setText(encrypted?tr("Encryption: On","رمزنگاری: فعال"):tr("Encryption: Off","رمزنگاری: غیرفعال"));styleProtection();mode(old.decode);input.setText(old.text);}root.setFocusableInTouchMode(true);root.requestFocus();
        // Observe keyboard visibility without altering or consuming system insets.
        keyboardListener=()->{updateTypingMode();updateInputTools();updatePrimaryLayout();};
        screenScroll.getViewTreeObserver().addOnGlobalLayoutListener(keyboardListener);
        screenScroll.setOnApplyWindowInsetsListener((view,insets)->{
            if(Build.VERSION.SDK_INT>=30){android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());android.graphics.Insets ime=insets.getInsets(WindowInsets.Type.ime());view.setPadding(bars.left,bars.top,bars.right,Math.max(bars.bottom,ime.bottom));}
            view.post(this::updateTypingMode);
            return insets;
        });
        input.setOnFocusChangeListener((v,focused)->screenScroll.post(this::updateTypingMode));
        screenScroll.requestApplyInsets();
    }
    private static final class SessionState {final String text;final boolean decode,encrypted;SessionState(String t,boolean d,boolean e){text=t;decode=d;encrypted=e;}}
    @Override public Object onRetainNonConfigurationInstance(){return input==null?null:new SessionState(input.getText().toString(),decoding,encrypted);}
    private void showAbout(){
        LinearLayout form=column();form.setPadding(dp(14),dp(10),dp(14),dp(10));LinearLayout card=settingsSection(form);
        TextView version=label("MsgFold "+RELEASE_LABEL,20,MINT,true);version.setTextDirection(View.TEXT_DIRECTION_LTR);version.setGravity(Gravity.CENTER);card.addView(version);
        card.addView(label(tr("Offline text compression and optional encryption.","فشرده‌سازی آفلاین متن و رمزنگاری اختیاری."),14,INK,false));
        card.addView(label(tr("Optional SMS permissions. Compression alone is not confidential.","مجوزهای پیامک اختیاری هستند. فشرده‌سازی به‌تنهایی محرمانه نیست."),13,MUTED,false));
        // Preserve the existing author credit without mixing scripts in a Persian sentence.
        TextView author=label(tr("Designed & developed by Nima","طراحی و توسعه")+ (ui.fa?"\nNima":""),13,MUTED,false);card.addView(author);
        ScrollView scroll=new ScrollView(this);scroll.addView(form);SettingsPage page=settingsPage(tr("About","درباره برنامه"),scroll,tr("Close","بستن"),false,false);page.positive.setOnClickListener(v->page.dialog.dismiss());
    }
    private void loadTariffSettings(){
        language=prefs.getString("language5","system");ui=new UiText(language);
        try{tariff=new SmsTariffEngine.Profile(prefs.getLong("fa",234),prefs.getLong("en",524));objective=Codec.Objective.valueOf(prefs.getString("objective","COST"));}catch(RuntimeException ex){tariff=SmsTariffEngine.TESTED;objective=Codec.Objective.COST;}
        try{outputFamily=Optimizer5.Family.valueOf(prefs.getString("family51","AUTO"));}catch(RuntimeException invalidFamily){outputFamily=Optimizer5.Family.AUTO;}
        try{selectionMode=Optimizer5.Mode.valueOf(prefs.getString("mode5","FULL_AUTO"));allowedMethods=prefs.getLong("methods5",Optimizer5.ALL_METHODS);allowedWires=prefs.getInt("wires5",Optimizer5.ALL_WIRES);compatibilityTarget=prefs.getInt("target5",50);detail=prefs.getBoolean("detail5",false);config();}catch(RuntimeException ex){selectionMode=Optimizer5.Mode.FULL_AUTO;allowedMethods=Optimizer5.ALL_METHODS;allowedWires=Optimizer5.ALL_WIRES;compatibilityTarget=50;}
    }
    private void saveTariffSettings(){prefs.edit().putLong("fa",tariff.persian).putLong("en",tariff.english).putString("objective",objective.name()).putInt("target5",compatibilityTarget).putString("mode5",selectionMode.name()).putLong("methods5",allowedMethods) .putInt("wires5",allowedWires).putString("family51",outputFamily.name()).putBoolean("detail5",detail).putString("language5",language).apply();}
    // Shared selector skin, including SIM selector, with checked rows and theme-aware border.
    android.widget.ArrayAdapter<String> choiceAdapter(String[] items,java.util.function.IntSupplier selectedIndex){
        return new android.widget.ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,items){
            @Override public View getView(int pos,View recycled,android.view.ViewGroup parent){return choiceRow(getItem(pos),false,false);}
            @Override public View getDropDownView(int pos,View recycled,android.view.ViewGroup parent){
                boolean selected=selectedIndex.getAsInt()==pos;
                return choiceRow(getItem(pos),true,selected);
            }
        };
    }
    private View choiceRow(String text,boolean popup,boolean selected){
        TextView t=label(text,14,selected?MINT:INK,selected);t.setLayoutDirection(ui.fa?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);t.setGravity(Gravity.CENTER_VERTICAL|(ui.fa?Gravity.RIGHT:Gravity.LEFT));t.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);t.setPadding(dp(12),dp(8),dp(12),dp(8));t.setMinimumHeight(dp(48));
        if(!popup){android.graphics.drawable.Drawable arrow=getDrawable(R.drawable.ic_expand_more).mutate();arrow.setTint(MUTED);arrow.setBounds(0,0,dp(16),dp(16));t.setCompoundDrawablesRelative(null,null,arrow,null);t.setCompoundDrawablePadding(dp(6));return t;}
        t.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x3379e0c3),round(CARD,9,selected?MINT:STROKE),null));
        LinearLayout wrap=column();wrap.setPadding(dp(4),dp(2),dp(4),dp(2));wrap.addView(t,new LinearLayout.LayoutParams(-1,-2));return wrap;
    }
    android.widget.Spinner choices(String[] items,int selected){
        android.widget.Spinner s=new android.widget.Spinner(this,android.widget.Spinner.MODE_DROPDOWN);
        s.setLayoutDirection(ui.fa?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
        s.setBackground(round(BG,10,STROKE));s.setPopupBackgroundDrawable(round(CARD,12,STROKE));
        s.setAdapter(choiceAdapter(items,s::getSelectedItemPosition));s.setSelection(selected);s.setMinimumHeight(dp(48));return s;
    }
    void styleSettingChoice(android.widget.CompoundButton choice){
        choice.setTextColor(INK);choice.setLayoutDirection(ui.fa?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);choice.setMinimumHeight(dp(48));choice.setPadding(dp(8),dp(5),dp(8),dp(5));
        android.graphics.drawable.StateListDrawable bg=new android.graphics.drawable.StateListDrawable();bg.addState(new int[]{android.R.attr.state_checked},round(CARD,9,MINT));bg.addState(new int[]{},round(CARD,9,STROKE));choice.setBackground(bg);
    }
    private void chooseMask(String title,String[] names,long mask,java.util.function.LongConsumer accept){
        LinearLayout form=column();form.setPadding(dp(8),dp(8),dp(8),dp(8));CheckBox[] checks=new CheckBox[names.length];
        for(int i=0;i<names.length;i++){CheckBox c=new CheckBox(this);checks[i]=c;c.setText(names[i]);c.setTextColor(INK);c.setChecked((mask&(1L<<i))!=0);styleSettingChoice(c);form.addView(c,new LinearLayout.LayoutParams(-1,-2));space(form,4);}
        ScrollView scroll=new ScrollView(this);scroll.addView(form);SettingsPage page=settingsPage(title,scroll,tr("OK","تأیید"),true,false);
        page.positive.setOnClickListener(v->{long m=0;for(int i=0;i<checks.length;i++)if(checks[i].isChecked())m|=1L<<i;if(m==0){toast(tr("Select at least one option.","حداقل یک گزینه را انتخاب کنید."));return;}accept.accept(m);page.dialog.dismiss();});
    }
    private void settingLabel(LinearLayout form,String text){form.addView(label(text,14,INK,true));}
    private void showSettingsMenu(){if(busy||settingsMenu!=null&&settingsMenu.isShowing())return;
        LinearLayout form=column();form.setPadding(dp(14),dp(12),dp(14),dp(12));form.setBackgroundColor(BG);form.setLayoutDirection(ui.fa?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
        ScrollView scroll=new ScrollView(this);scroll.addView(form);
        String[] names={tr("General","عمومی"),tr("Appearance","ظاهر برنامه"),tr("Compression","فشرده‌سازی"),tr("Encryption","رمزنگاری"),tr("SMS","پیامک"),tr("SMS rates","تعرفه پیامک"),tr("Privacy","حریم خصوصی"),tr("Advanced settings","تنظیمات پیشرفته"),tr("About","درباره برنامه")};
        String[] subtitles={tr("App language and preferences","زبان و تنظیمات برنامه"),tr("Light, dark or system theme","تم روشن، تاریک یا دستگاه"),tr("Goal, algorithm and output format","هدف، الگوریتم و فرمت خروجی"),tr("Shared passphrase management","مدیریت کلید رمز مشترک"),tr("Sending method and delivery reports","روش ارسال و گزارش تحویل"),tr("Persian and English SMS costs","هزینه پیامک فارسی و انگلیسی"),tr("Screenshots and permissions","اسکرین‌شات و مجوزها"),tr("Compatibility and result details","سازگاری و جزئیات نتیجه"),tr("Version and app information","نسخه و اطلاعات برنامه")};
        int[] symbols={R.drawable.ic_settings,R.drawable.ic_appearance,R.drawable.ic_layers,R.drawable.ic_lock,R.drawable.ic_sms,R.drawable.ic_rates,R.drawable.ic_shield,R.drawable.ic_sliders,R.drawable.ic_info};

        for(int i=0;i<names.length;i++){final int index=i;LinearLayout tile=row();tile.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x3379e0c3),round(CARD,14,STROKE),null));tile.setPadding(dp(10),dp(6),dp(10),dp(6));tile.setMinimumHeight(dp(56));android.widget.ImageView icon=new android.widget.ImageView(this);icon.setImageResource(symbols[i]);icon.setColorFilter(MINT);icon.setPadding(dp(7),dp(7),dp(7),dp(7));icon.setBackground(round(BG,10,STROKE));tile.addView(icon,new LinearLayout.LayoutParams(dp(36),dp(36)));LinearLayout text=column();text.setPaddingRelative(dp(8),0,dp(8),0);text.addView(label(names[i],15,INK,true));text.addView(label(subtitles[i],11,MUTED,false));tile.addView(text,new LinearLayout.LayoutParams(0,-2,1));tile.addView(label(ui.fa?"‹":"›",24,MUTED,false));tile.setFocusable(true);tile.setContentDescription(names[i]+". "+subtitles[i]);tile.setOnClickListener(v->{if(index==3)manageKey();else if(index==4)smsTools.settings();else if(index==8)showAbout();else showTariffSettings(index);});form.addView(tile,new LinearLayout.LayoutParams(-1,-2));space(form,5);}
        TextView version=label("MsgFold "+RELEASE_LABEL,12,MINT,true);version.setGravity(Gravity.CENTER);form.addView(version);SettingsPage page=settingsPage(tr("Settings","تنظیمات"),scroll,tr("Back","بازگشت"),false,false);android.app.Dialog dlg=page.dialog;settingsMenu=dlg;page.positive.setOnClickListener(v->dlg.dismiss());dlg.setOnDismissListener(d->{if(settingsMenu==dlg)settingsMenu=null;});
    }
    void showFull(AlertDialog dlg){dlg.show();applyPrivacy(dlg.getWindow());dlg.getWindow().setLayout(-1,-1);dlg.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(BG));dlg.getWindow().getDecorView().setLayoutDirection(ui.fa?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);styleSmsButton(dlg.getButton(AlertDialog.BUTTON_POSITIVE),true);styleSmsButton(dlg.getButton(AlertDialog.BUTTON_NEGATIVE),false);styleSmsButton(dlg.getButton(AlertDialog.BUTTON_NEUTRAL),false);}
    // A real, fixed action bar: only the body scrolls. No system AlertDialog text-button panel.
    final class SettingsPage {
        final android.app.Dialog dialog;final Button positive,cancel,reset;
        SettingsPage(android.app.Dialog dialog,Button positive,Button cancel,Button reset){this.dialog=dialog;this.positive=positive;this.cancel=cancel;this.reset=reset;}
    }
    SettingsPage settingsPage(String title,ScrollView content,String positiveText,boolean cancelAction,boolean resetAction){
        android.app.Dialog dlg=new android.app.Dialog(this);dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        LinearLayout page=column();page.setBackgroundColor(BG);page.setLayoutDirection(ui.fa?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);page.setPadding(dp(12),dp(8),dp(12),dp(8));
        TextView heading=label(title,20,INK,true);heading.setPadding(dp(4),dp(4),dp(4),dp(8));page.addView(heading,new LinearLayout.LayoutParams(-1,-2));
        content.setFillViewport(false);page.addView(content,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout footer=column();footer.setBackground(round(CARD,12,STROKE));footer.setPadding(dp(6),dp(6),dp(6),dp(6));page.addView(footer,new LinearLayout.LayoutParams(-1,-2));
        Button yes=button(positiveText,true),no=cancelAction?button(tr("Cancel","لغو"),false):null,reset=resetAction?button(tr("Reset","بازنشانی"),false):null;
        if(no!=null||reset!=null){LinearLayout secondary=row();if(no!=null){addTool(secondary,no);no.setOnClickListener(v->dlg.dismiss());}if(reset!=null)addTool(secondary,reset);footer.addView(secondary,new LinearLayout.LayoutParams(-1,-2));space(footer,4);}
        yes.setMinHeight(dp(48));yes.setMinimumHeight(dp(48));footer.addView(yes,new LinearLayout.LayoutParams(-1,-2));yes.setOnClickListener(v->dlg.dismiss());
        dlg.setContentView(page);applyPrivacy(dlg.getWindow());dlg.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);dlg.show();applyPrivacy(dlg.getWindow());dlg.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(BG));dlg.getWindow().setLayout(-1,-1);
        return new SettingsPage(dlg,yes,no,reset);
    }
    private LinearLayout settingsSection(LinearLayout form){LinearLayout card=panel();card.setPadding(dp(14),dp(12),dp(14),dp(12));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(10);form.addView(card,lp);return card;}
    private void showTariffSettings(int category){if(busy)return;
        ScrollView scroll=new ScrollView(this);LinearLayout form=column();form.setLayoutDirection(ui.fa?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);form.setPadding(dp(18),dp(10),dp(18),dp(10));scroll.addView(form);
        form.setBackgroundColor(BG);LinearLayout general=settingsSection(form),theme=settingsSection(form),compression=settingsSection(form),rates=settingsSection(form),privacy=settingsSection(form),advanced=settingsSection(form);
        settingLabel(general,tr("General","عمومی"));
        settingLabel(general,tr("App language","زبان برنامه"));android.widget.Spinner lang=choices(new String[]{tr("System default","زبان دستگاه"),"فارسی","English"},"fa".equals(language)?1:"en".equals(language)?2:0);general.addView(lang);settingLabel(theme,tr("Appearance","ظاهر برنامه"));android.widget.Spinner themeChoice=choices(new String[]{tr("Dark mode","حالت تاریک"),tr("Light mode","حالت روشن"),tr("Follow system","مطابق تنظیمات دستگاه")},"light".equals(appearance)?1:"system".equals(appearance)?2:0);theme.addView(themeChoice);
        settingLabel(privacy,tr("Privacy","حریم خصوصی"));android.widget.Switch screenshot=new android.widget.Switch(this);screenshot.setText(tr("Block screenshots","جلوگیری از اسکرین‌شات"));screenshot.setChecked(blockScreenshots);styleSettingChoice(screenshot);privacy.addView(screenshot);privacy.addView(label(tr("Prevent screenshots and screen recording to protect private messages and sensitive information.","از تصویربرداری و ضبط صفحه برای محافظت از پیام‌ها و اطلاعات محرمانه جلوگیری می‌کند."),13,MUTED,false));Button permissions=button(tr("Manage permissions","مدیریت مجوزها"),false);privacy.addView(permissions);permissions.setOnClickListener(v->smsTools.settingsPage());
        settingLabel(compression,tr("Optimization goal","هدف فشرده‌سازی"));android.widget.Spinner opt=choices(ui.goals(),objective.ordinal());compression.addView(opt);
        settingLabel(compression,tr("Output format","فرمت خروجی"));android.widget.Spinner family=choices(ui.families(),outputFamily.ordinal());compression.addView(family);
        compression.addView(label(tr("Independent of the goal. English uses GSM-7 symbols only; Persian uses Persian letters/digits; Unicode uses Ultra or Hybrid. Incompatible manual or legacy choices must be changed before saving.","مستقل از هدف؛ انگلیسی فقط نمادهای سازگار با GSM-7، فارسی حروف و اعداد فارسی، و یونیکد اولترا یا ترکیبی است. در صورت ناسازگاری، انتخاب دستی یا نسخه مقصد را پیش از ذخیره تغییر دهید."),12,MUTED,false));
        rates.addView(label(tr("SMS costs are estimated using the configured rates. Actual charges may vary by carrier.","هزینه پیامک بر اساس تعرفه‌های واردشده تخمین زده می‌شود. هزینه واقعی ممکن است با توجه به اپراتور متفاوت باشد."),13,MUTED,false));
        EditText fa=new EditText(this),en=new EditText(this);fa.setInputType(InputType.TYPE_CLASS_NUMBER);en.setInputType(InputType.TYPE_CLASS_NUMBER);fa.setText(Long.toString(tariff.persian));en.setText(Long.toString(tariff.english));
        settingLabel(rates,tr("Persian SMS rate (IRR)","تعرفه پیامک فارسی (ریال)"));rates.addView(fa);settingLabel(rates,tr("English SMS rate (IRR)","تعرفه پیامک انگلیسی (ریال)"));rates.addView(en);
        settingLabel(compression,tr("Algorithm selection","حالت انتخاب الگوریتم"));android.widget.Spinner mode=choices(ui.modes(),selectionMode.ordinal());compression.addView(mode);
        LinearLayout compatCard=category==2?compression:advanced;settingLabel(compatCard,tr("Legacy compatibility","سازگاری با نسخه‌های قدیمی"));android.widget.Spinner compat=choices(ui.targets(),UiText.targetIndex(compatibilityTarget));compatCard.addView(compat);compatCard.addView(label(tr("Legacy versions apply only to outgoing messages. Incoming message formats are detected automatically.","نسخه‌های قدیمی فقط برای ارسال پیام انتخاب می‌شوند. برنامه فرمت پیام‌های دریافتی را به‌صورت خودکار تشخیص می‌دهد."),13,MUTED,false));
        LinearLayout manual=column(),custom=column();compression.addView(manual);compression.addView(custom);
        android.widget.Spinner method=choices(ui.methods(),Long.numberOfTrailingZeros(allowedMethods==0?1:allowedMethods));android.widget.Spinner wire=choices(ui.wires(),Integer.numberOfTrailingZeros(allowedWires==0?1:allowedWires));settingLabel(manual,tr("Compression algorithm","الگوریتم فشرده‌سازی"));manual.addView(method);settingLabel(manual,tr("Transport encoding","کدگذاری انتقال"));manual.addView(wire);
        final long[] methods={allowedMethods};final int[] wires={allowedWires};Button methodsButton=button("",false),wiresButton=button("",false);custom.addView(methodsButton);custom.addView(wiresButton);
        Runnable labels=()->{methodsButton.setText(tr("Allowed compressors: ","فشرده‌سازهای مجاز: ")+Long.bitCount(methods[0]));wiresButton.setText(tr("Allowed transports: ","روش‌های انتقال مجاز: ")+Integer.bitCount(wires[0]));};labels.run();
        methodsButton.setOnClickListener(v->chooseMask(tr("Allowed compressors","فشرده‌سازهای مجاز"),ui.methods(),methods[0],m->{methods[0]=m;labels.run();}));
        wiresButton.setOnClickListener(v->chooseMask(tr("Allowed transports","روش‌های انتقال مجاز"),ui.wires(),wires[0],m->{wires[0]=(int)m;labels.run();}));
        Runnable visibility=()->{manual.setVisibility(mode.getSelectedItemPosition()==2?View.VISIBLE:View.GONE);custom.setVisibility(mode.getSelectedItemPosition()==1?View.VISIBLE:View.GONE);};mode.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(android.widget.AdapterView<?> a,View v,int pos,long id){visibility.run();}public void onNothingSelected(android.widget.AdapterView<?> a){}});visibility.run();
        CheckBox details=new CheckBox(this);details.setText(tr("Show technical details","نمایش جزئیات فنی"));details.setChecked(detail);styleSettingChoice(details);advanced.addView(details);
        advanced.addView(label(tr("After compression, tap Details below the output on the main screen to view the algorithm, byte sizes, processing time and SMS breakdown.","پس از فشرده‌سازی، دکمه «جزئیات فنی» زیر خروجی در صفحه اصلی ظاهر می‌شود. با لمس آن، الگوریتم، حجم بر حسب بایت، زمان پردازش و تفکیک پیامک‌ها نمایش داده می‌شوند."),12,MUTED,false));
        TextView standard=label("AES-256-GCM",12,MINT,true);standard.setTextDirection(View.TEXT_DIRECTION_LTR);standard.setGravity(Gravity.START);advanced.addView(standard);advanced.addView(label(tr("Fixed security parameters. Older output profiles use historical encryption.","پارامترهای امنیتی ثابت هستند. پروفایل‌های قدیمی از روش‌های رمزنگاری نسخه‌های پیشین استفاده می‌کنند."),12,MUTED,false));
        LinearLayout[] sections={general,theme,compression,rates,privacy,advanced};int[] cats={0,1,2,5,6,7};for(int i=0;i<sections.length;i++)sections[i].setVisibility(category==cats[i]||(category==7&&cats[i]==2)?View.VISIBLE:View.GONE);
        String title=category==0?tr("General","عمومی"):category==1?tr("Appearance","ظاهر برنامه"):category==2?tr("Compression","فشرده‌سازی"):category==5?tr("SMS rates","تعرفه پیامک"):category==6?tr("Privacy","حریم خصوصی"):tr("Advanced settings","تنظیمات پیشرفته");
        SettingsPage page=settingsPage(title,scroll,tr("Save settings","ذخیره تنظیمات"),true,true);android.app.Dialog dlg=page.dialog;
        page.reset.setOnClickListener(v->{if(category==5){fa.setText("234");en.setText("524");}else if(category==0)lang.setSelection(0);else if(category==1)themeChoice.setSelection(0);else if(category==6)screenshot.setChecked(true);else if(category==2||category==7){if(category==7)details.setChecked(false);compat.setSelection(0);opt.setSelection(0);family.setSelection(0);mode.setSelection(0);methods[0]=Optimizer5.ALL_METHODS;wires[0]=Optimizer5.ALL_WIRES;labels.run();}});
        page.positive.setOnClickListener(v->{long fp,ep;try{fp=Long.parseLong(fa.getText().toString());new SmsTariffEngine.Profile(fp,0);}catch(RuntimeException e){fa.setError(tr("Invalid price","هزینه نامعتبر"));return;}try{ep=Long.parseLong(en.getText().toString());new SmsTariffEngine.Profile(0,ep);}catch(RuntimeException e){en.setError(tr("Invalid price","هزینه نامعتبر"));return;}
            try{Optimizer5.Mode m=Optimizer5.Mode.values()[mode.getSelectedItemPosition()];long am=m==Optimizer5.Mode.FULL_MANUAL?1L<<method.getSelectedItemPosition():methods[0];int aw=m==Optimizer5.Mode.FULL_MANUAL?1<<wire.getSelectedItemPosition():wires[0];Optimizer5.Config cfg=new Optimizer5.Config(m,Codec.Objective.values()[opt.getSelectedItemPosition()],am,aw,UiText.TARGETS[compat.getSelectedItemPosition()],Optimizer5.Family.values()[family.getSelectedItemPosition()]);String nextLang=new String[]{"system","fa","en"}[lang.getSelectedItemPosition()];String nextTheme=new String[]{"dark","light","system"}[themeChoice.getSelectedItemPosition()];boolean nextPrivacy=screenshot.isChecked();boolean change=!language.equals(nextLang)||!appearance.equals(nextTheme);tariff=new SmsTariffEngine.Profile(fp,ep);objective=cfg.goal;compatibilityTarget=cfg.target;selectionMode=cfg.mode;outputFamily=cfg.family;allowedMethods=cfg.methods;allowedWires=cfg.wires;detail=details.isChecked();language=nextLang;appearance=nextTheme;blockScreenshots=nextPrivacy;prefs.edit().putString("appearance51",appearance).putBoolean("block_screenshots",blockScreenshots).apply();applyPrivacy(getWindow());if(settingsMenu!=null)applyPrivacy(settingsMenu.getWindow());saveTariffSettings();dlg.dismiss();if(change){if(settingsMenu!=null)settingsMenu.dismiss();recreate();return;}if(category==2||category==5||category==7){refreshAlphabet();updateInputCount(input.getText());clearOutput();}toast(tr("Settings saved.","تنظیمات ذخیره شد."));}catch(RuntimeException e){String msg=e.getMessage();if(msg!=null&&msg.contains("Output family"))toast(tr("Output format conflicts with the receiver version or selected transports. Adjust these in this page.","فرمت خروجی با نسخه مقصد یا روش‌های انتقال انتخاب‌شده سازگار نیست. همین‌جا تنظیمات را اصلاح کنید."));else toast(tr("Select compatible algorithms, transports and receiver version.","الگوریتم، روش انتقال و نسخه مقصد سازگار انتخاب کنید."));}});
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
            boolean hide=typingMode || (decoding && child==alphabetRow) || (child==legacyRetry && !legacyRetryVisible);
            child.setVisibility(hide?View.GONE:View.VISIBLE);
        }
        doneTyping.setVisibility(typingMode?View.VISIBLE:View.GONE);protection.setVisibility(decoding?View.GONE:View.VISIBLE);refreshSend();
        updateInputTools();
    }
    private void updateInputTools(){
        if(inputHeader==null||editTools==null)return;
        int width=screenScroll.getWidth()-screenScroll.getPaddingLeft()-screenScroll.getPaddingRight();
        if(width<=0)width=dp(getResources().getConfiguration().screenWidthDp);
        Button[] tools={pasteTool,copyInputTool,clearTool};
        int maxToolWidth=0;
        for(Button tool:tools){
            // Measure actual localized text and reserve identical space on both sides.
            int needed=(int)Math.ceil(tool.getPaint().measureText(tool.getText().toString()))+dp(2*(14+3)+10+3);
            maxToolWidth=Math.max(maxToolWidth,needed);
        }
        int titleWidth=(int)Math.ceil(inputLabel.getPaint().measureText(inputLabel.getText().toString()))+dp(6);
        int available=width-screenRoot.getPaddingLeft()-screenRoot.getPaddingRight()-inputPanel.getPaddingLeft()-inputPanel.getPaddingRight();
        boolean inline=!typingMode && getResources().getConfiguration().fontScale<=1.15f && available>=titleWidth+3*maxToolWidth;
        LinearLayout target=inline?inputHeader:editToolsSlot;
        if(editTools.getParent()==target)return;
        ((android.view.ViewGroup)editTools.getParent()).removeView(editTools);
        LinearLayout.LayoutParams titleLp=inline?new LinearLayout.LayoutParams(-2,-2):new LinearLayout.LayoutParams(0,-2,1);
        if(inline)titleLp.setMarginEnd(dp(6));
        inputLabel.setLayoutParams(titleLp);
        target.addView(editTools,inline?new LinearLayout.LayoutParams(0,-2,1):new LinearLayout.LayoutParams(-1,-2));
        editToolsSlot.setVisibility(inline?View.GONE:View.VISIBLE);
    }
    private void updatePrimaryLayout(){
        if(primaryActions==null)return;
        int width=screenScroll.getWidth()-screenScroll.getPaddingLeft()-screenScroll.getPaddingRight();
        if(width<=0)width=dp(getResources().getConfiguration().screenWidthDp);
        boolean stack=width<dp(350)||getResources().getConfiguration().fontScale>1.15f;
        int orientation=stack?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL;
        if(primaryActions.getOrientation()!=orientation){
            primaryActions.setOrientation(orientation);
            LinearLayout.LayoutParams pp=stack?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,2);
            if(stack)pp.bottomMargin=dp(2);else pp.setMarginEnd(dp(3));
            protection.setLayoutParams(pp);action.setLayoutParams(stack?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,3));
        }
        if(outputActions!=null&&outputActions.getOrientation()!=orientation){
            outputActions.setOrientation(orientation);
            LinearLayout.LayoutParams cp=stack?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(-2,-2);
            if(!stack)cp.setMarginEnd(dp(3));copy.setLayoutParams(cp);
            sendOutput.setLayoutParams(stack?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,1));
        }
    }
    private void mode(boolean decode){if(busy)return;decoding=decode;style(enc,!decode);style(dec,decode);setIcon(enc,R.drawable.ic_compress);setIcon(dec,R.drawable.ic_restore);inputLabel.setText(decode?tr("Received message","پیام دریافتی"):tr("Original text","متن اصلی"));outputLabel.setText(decode?tr("Restored text","متن بازیابی‌شده"):tr("Compressed message","متن فشرده"));input.setHint(decode?tr("Enter received message…","پیام دریافتی را وارد کنید…"):tr("Enter text or a link…","متن یا لینک خود را وارد کنید…"));updateMessageDirection(input,decode);updateMessageDirection(output,!decode);refreshAction();clearOutput();applyTypingLayout();}
    private void updateMessageDirection(TextView field,boolean wire){
        boolean empty=field.length()==0;
        int direction=empty?(ui.fa?View.TEXT_DIRECTION_RTL:View.TEXT_DIRECTION_LTR):wire?View.TEXT_DIRECTION_LTR:View.TEXT_DIRECTION_FIRST_STRONG;
        int alignment=empty?View.TEXT_ALIGNMENT_GRAVITY:View.TEXT_ALIGNMENT_TEXT_START;
        int gravity=Gravity.TOP|(empty?(ui.fa?Gravity.RIGHT:Gravity.LEFT):wire?Gravity.LEFT:Gravity.START);
        if(field.getTextDirection()!=direction)field.setTextDirection(direction);
        if(field.getTextAlignment()!=alignment)field.setTextAlignment(alignment);
        if(field.getGravity()!=gravity)field.setGravity(gravity);
    }
    private void refreshAction(){
        if(action==null)return;
        action.setText(decoding?tr("Restore message","بازیابی پیام"):encrypted?tr("Compress & encrypt","فشرده‌سازی و رمزنگاری"):tr("Compress","فشرده‌سازی"));
        setIcon(action,decoding?R.drawable.ic_restore:encrypted?R.drawable.ic_compress_lock:R.drawable.ic_compress);
    }
    private void refreshAlphabet(){goalButton.setText(tr("Goal: ","هدف: ")+ui.goal(objective));}
    private void showGoalMenu(){
        if(busy)return;
        android.widget.ListPopupWindow popup=new android.widget.ListPopupWindow(this);
        Codec.Objective[] goals=Codec.Objective.values();
        popup.setAnchorView(goalButton);popup.setModal(true);int width=goalButton.getWidth();popup.setWidth(width>0?width:android.widget.ListPopupWindow.WRAP_CONTENT);popup.setBackgroundDrawable(round(CARD,12,STROKE));
        popup.setAdapter(new android.widget.ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,ui.goals()){
            @Override public View getView(int pos,View recycled,android.view.ViewGroup parent){return choiceRow(getItem(pos),true,goals[pos]==objective);}
        });
        popup.setOnItemClickListener((parent,view,pos,id)->{
            popup.dismiss();if(busy)return;
            Codec.Objective next=goals[pos];if(next==objective)return;
            try{new Optimizer5.Config(selectionMode,next,allowedMethods,allowedWires,compatibilityTarget,outputFamily);}
            catch(RuntimeException e){toast(tr("Select a compatible output format, algorithm and receiver version.","فرمت خروجی، الگوریتم و نسخه مقصد سازگار انتخاب کنید."));return;}
            objective=next;saveTariffSettings();refreshAlphabet();clearOutput();
        });popup.show();
    }
    private void clearOutput(){legacyRetryVisible=false;output.setText("");outputScroll.scrollTo(0,0);outCount.setEstimate(null);copy.setEnabled(false);outputSecure=false;technicalReport="";if(technicalDetails!=null)technicalDetails.setVisibility(View.GONE);refreshSend();if(legacyRetry!=null)legacyRetry.setVisibility(View.GONE);info.setTextColor(MUTED);info.setText(tr("Works offline","بدون نیاز به اینترنت"));}
    private void runCodec(){
        if(busy)return;String s=input.getText().toString();if(s.isEmpty()){toast(tr("Enter a message first.","ابتدا متن را وارد کنید."));return;}
        final boolean d=decoding;final boolean secure;try{secure=d?Codec.isProtected(s):encrypted;}catch(Exception ex){info.setText(tr("Invalid message format.","فرمت پیام نامعتبر است."));return;}
        if(d&&secure&&Codec.possibleLegacy(s)){try{char[] old=KeyVault.loadLegacy(getSharedPreferences("key",MODE_PRIVATE));if(old!=null){process(s,d,0,true,old,true);return;}}catch(Exception ignored){/* Original exported key can still be entered. */}}
        if(!secure){process(s,d,0,false,null);return;}
        if(vault.has()){try{char[] saved=vault.load();if(saved!=null){process(s,d,0,true,saved,true);return;}}catch(Exception ex){toast(tr("Saved password unavailable; enter it again.","رمز ذخیره‌شده قابل خواندن نیست؛ رمز را وارد کنید."));}}
        passwordDialog(d,false,key->process(s,d,0,true,key));
    }
    private interface PasswordAction{void accept(char[] key);}
    private void manageKey(){passwordDialog(false,true,key->{Arrays.fill(key,'\0');toast(tr("Passphrase saved.","کلید رمز ذخیره شد."));refreshKey();});}
    private void refreshKey(){
        String title=tr("Key","کلید رمز");boolean saved=vault.has();
        android.text.SpannableString text=new android.text.SpannableString(saved?title+" ✓":title);
        if(saved)text.setSpan(new android.text.style.ForegroundColorSpan(MINT),text.length()-1,text.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        keySettings.setText(text);keySettings.setContentDescription(saved?tr("Key — saved","کلید رمز — ذخیره شده"):title);
    }
    private void passwordDialog(boolean decode,boolean settings,PasswordAction next){
        LinearLayout form=panel();form.setLayoutDirection(ui.fa?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);form.setPadding(dp(20),dp(10),dp(20),dp(10));
        TextView hint=label(tr("Enter the identical shared passphrase. Saving is optional. Weak passphrases are guessable.","رمز مشترک دلخواه را دقیقاً یکسان وارد کنید. ذخیره رمز اختیاری است. رمزهای کوتاه قابل حدس هستند."),13,INK,false);form.addView(hint);if(decode)form.addView(label(ui.legacyHint(),12,MUTED,false));
        EditText key=new EditText(this);key.setSingleLine(true);key.setTextColor(INK);key.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);key.setSaveEnabled(false);key.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);key.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);key.setHint(tr("Shared passphrase","کلید رمز مشترک"));form.addView(key);
        CheckBox show=new CheckBox(this);show.setText(tr("Show passphrase","نمایش کلید رمز"));styleSettingChoice(show);form.addView(show);space(form,4);show.setOnCheckedChangeListener((b,on)->{key.setTransformationMethod(on?android.text.method.HideReturnsTransformationMethod.getInstance():android.text.method.PasswordTransformationMethod.getInstance());key.setSelection(key.length());});
        CheckBox remember=new CheckBox(this);remember.setText(tr("Securely save passphrase","ذخیره امن کلید رمز"));remember.setChecked(settings);styleSettingChoice(remember);form.addView(remember);space(form,4);if(settings){remember.setEnabled(false);if(vault.has()){TextView saved=label(tr("Passphrase saved. Enter a new value or load the saved passphrase explicitly.","کلید رمز ذخیره شده است. کلید جدید وارد کنید یا کلید ذخیره‌شده را بارگذاری کنید."),13,MINT,false);form.addView(saved);Button load=button(tr("Load saved passphrase","بارگذاری کلید ذخیره‌شده"),false);form.addView(load);load.setOnClickListener(v->{char[] existing=null;try{existing=vault.load();if(existing!=null){key.getText().clear();key.getText().append(java.nio.CharBuffer.wrap(existing));show.setChecked(false);}}catch(Exception ex){toast(tr("Saved passphrase unavailable.","کلید ذخیره‌شده در دسترس نیست."));}finally{if(existing!=null)Arrays.fill(existing,'\0');}});Button delete=button(tr("Delete saved passphrase","حذف کلید ذخیره‌شده"),false);form.addView(delete);delete.setOnClickListener(v->dialogBuilder().setMessage(tr("Delete saved passphrase? Older messages still require the same passphrase.","آیا از حذف کلید رمز مطمئن هستید؟ پیام‌های قبلی همچنان به همان کلید نیاز دارند.")).setNegativeButton(tr("Cancel","لغو"),null).setPositiveButton(tr("Delete","حذف"),(d,w)->{try{vault.forget();key.getText().clear();saved.setVisibility(View.GONE);load.setVisibility(View.GONE);delete.setVisibility(View.GONE);refreshKey();toast(tr("Saved passphrase removed.","کلید ذخیره‌شده حذف شد."));}catch(Exception ex){toast(tr("Could not remove saved passphrase completely.","حذف کامل کلید ناموفق بود."));}}).show());}}
        if(!decode){Button random=button(tr("Generate random passphrase","ساخت کلید تصادفی"),false);form.addView(random);random.setOnClickListener(v->{key.setText(Codec.randomPassword());show.setChecked(true);});TextView note=label(tr("Exchange the random passphrase over a secure channel. It is not sent with the message.","رمز تصادفی را باید از مسیر امن با مخاطب هماهنگ کنید؛ رمز همراه پیام ارسال نمی‌شود."),12,MUTED,false);form.addView(note);Button copyKey=button(tr("Copy passphrase","کپی کلید رمز"),false);form.addView(copyKey);copyKey.setOnClickListener(v->{if(key.length()>0){copyText(key.getText().toString());toast(tr("Passphrase copied; clear clipboard after use.","رمز در کلیپ‌بورد قرار گرفت؛ پس از استفاده پاک کنید."));}});}
        ScrollView dialogScroll=new ScrollView(this);dialogScroll.setFillViewport(true);dialogScroll.addView(form);
        final android.app.Dialog dlg;final Button positive;
        if(settings){SettingsPage page=settingsPage(tr("Shared passphrase","کلید رمز مشترک"),dialogScroll,tr("Securely save passphrase","ذخیره امن کلید رمز"),true,false);dlg=page.dialog;positive=page.positive;}
        else{AlertDialog prompt=dialogBuilder().setTitle(decode?tr("Decrypt","رمزگشایی"):tr("Shared passphrase","کلید رمز مشترک")).setView(dialogScroll).setNegativeButton(tr("Cancel","لغو"),null).setPositiveButton(tr("Continue","ادامه"),null).create();prompt.show();dlg=prompt;positive=prompt.getButton(AlertDialog.BUTTON_POSITIVE);styleSmsButton(positive,true);styleSmsButton(prompt.getButton(AlertDialog.BUTTON_NEGATIVE),false);}
        dlg.setOnDismissListener(v->key.getText().clear());applyPrivacy(dlg.getWindow());
        positive.setOnClickListener(v->{int n=key.length();if(n==0){key.setError(tr("Passphrase cannot be empty","کلید رمز نباید خالی باشد."));return;}char[] p=new char[n];key.getText().getChars(0,n,p,0);if(remember.isChecked()){try{vault.save(p);refreshKey();}catch(Exception ex){Arrays.fill(p,'\0');key.setError(tr("Could not save passphrase; retry or disable saving.","ذخیره رمز ناموفق؛ دوباره تلاش کنید یا ذخیره را غیرفعال کنید."));return;}}dlg.dismiss();next.accept(p);});
    }
    private void process(String s,boolean d,int f,boolean secure,char[] password){process(s,d,f,secure,password,false);}
    private void process(String s,boolean d,int f,boolean secure,char[] password,boolean usingSaved){
        final Optimizer5.Config cfg=d?null:config();final SmsTariffEngine.Profile price=tariff;busy=true;action.setEnabled(false);input.setEnabled(false);enc.setEnabled(false);dec.setEnabled(false);clearOutput();info.setText(tr("Processing…","در حال پردازش…"));
        try{worker.execute(()->{try{
            Optimizer5.Result comparison=d?null:Optimizer5.encode(s,secure,password,cfg,price);
            String result=d?(secure?Codec.decodeAuthenticated(s,password):Codec.decode(s,null)):comparison.text;
            final SmsTariffEngine.Estimate beforeCost=SmsTariffEngine.estimate(s,price),afterCost=SmsTariffEngine.estimate(result,price);boolean possible=d&&!secure&&Codec.possibleLegacy(s);
            runOnUiThread(()->{if(isDestroyed())return;output.setText(result);outputScroll.scrollTo(0,0);outCount.setEstimate(afterCost);outputSecure=secure;copy.setEnabled(true);
                if(d){info.setText(secure?tr("Authenticated and restored","احراز اصالت و بازیابی موفق"):tr("Restored without cryptographic authentication","بازیابی بدون احراز اصالت رمزنگاری"));legacyRetryVisible=possible;legacyRetry.setVisibility(possible&&!typingMode?View.VISIBLE:View.GONE);}else{String msg=ui.change(beforeCost.cost,comparison.estimate.cost)+" · "+(secure?tr("Encrypted","رمزنگاری‌شده"):tr("Not encrypted — no confidentiality","بدون رمزنگاری — غیرمحرمانه"))+"\n"+tr("Output format: ","فرمت خروجی: ")+ui.wires()[comparison.wire.ordinal()];
                    if(detail){technicalReport=technicalReport(comparison,beforeCost);technicalDetails.setVisibility(View.VISIBLE);}
                    if(smsCount(result)!=afterCost.count())msg+="\n"+tr("Android segment estimate differs","تخمین تعداد پیامک‌ها در اندروید متفاوت است");info.setTextColor(comparison.estimate.cost<beforeCost.cost?MINT:INK);info.setText(msg);}finishWork();});
        }catch(Exception ex){runOnUiThread(()->{if(isDestroyed())return;info.setText(ui.failure(d));finishWork();if(d&&usingSaved)passwordDialog(true,false,key->process(s,d,f,true,key));});}finally{if(password!=null)Arrays.fill(password,'\0');}});}catch(java.util.concurrent.RejectedExecutionException ex){if(password!=null)Arrays.fill(password,'\0');finishWork();info.setText(tr("Processing cancelled","پردازش لغو شد."));}
    }
    private String technicalReport(Optimizer5.Result r,SmsTariffEngine.Estimate before){
        android.text.BidiFormatter bidi=android.text.BidiFormatter.getInstance(ui.fa);
        android.text.TextDirectionHeuristic ltr=android.text.TextDirectionHeuristics.LTR;
        return ui.result(r,before,false)+"\n"+tr("Codec: ","الگوریتم: ")+bidi.unicodeWrap(Codec.methodName(r.method)+" ("+r.method+")",ltr)+"\n"+
            tr("Input / payload / frame (bytes): ","ورودی / فشرده / فریم (بایت): ")+bidi.unicodeWrap(r.inputBytes+" / "+r.payloadBytes+" / "+r.frameBytes,ltr)+"\n"+
            tr("Processing (ms): ","پردازش (میلی‌ثانیه): ")+bidi.unicodeWrap(Long.toString(r.elapsedNanos/1_000_000),ltr)+"\n"+
            tr("Persian / English SMS count: ","تعداد پیامک‌های فارسی / انگلیسی: ")+bidi.unicodeWrap(r.estimate.persianSegments+" / "+r.estimate.englishSegments,ltr);
    }
    private void finishWork(){busy=false;action.setEnabled(true);input.setEnabled(true);enc.setEnabled(true);dec.setEnabled(true);refreshSend();}
    private String readClipboard(){ClipboardManager cm=(ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);if(!cm.hasPrimaryClip())return null;ClipData data=cm.getPrimaryClip();if(data==null||data.getItemCount()==0)return null;CharSequence s=data.getItemAt(0).getText();return s==null?null:s.toString();}
    private void copyText(String s){ClipData c=ClipData.newPlainText("MsgFold",s);PersistableBundle meta=new PersistableBundle();meta.putBoolean("android.content.extra.IS_SENSITIVE",true);c.getDescription().setExtras(meta);((ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(c);if(android.os.Build.VERSION.SDK_INT<33)toast(tr("Copied.","کپی شد."));}
    private int smsCount(String s){return s.isEmpty()?0:android.telephony.SmsMessage.calculateLength(s,false)[0];}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private LinearLayout mainRow(){LinearLayout l=row();l.setBaselineAligned(false);return l;}
    private LinearLayout panel(){LinearLayout l=column();l.setBackground(round(CARD,16,STROKE));l.setPadding(dp(8),dp(5),dp(8),dp(5));return l;}
    // Both panels measure their real controls at WRAP_CONTENT. The text areas alone
    // start at the same minimum height and absorb equal shares of remaining viewport
    // space through weights. ScrollView retains a safe fallback for short windows.
    private int editorMinimum(){return dp(72*Math.max(1f,getResources().getConfiguration().fontScale));}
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
    private Button button(String text,boolean primary){Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setTextSize(12);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setMinHeight(dp(42));b.setMinimumHeight(dp(42));b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(dp(6),dp(6),dp(6),dp(6));style(b,primary);return b;}
    private void setIcon(Button b,int resource){setCenteredIcon(b,resource,false,false,"compact-quiet".equals(b.getTag())?14:16);}
    private void setCenteredIcon(Button b,int resource,boolean end,boolean absolute,int iconDp){
        android.graphics.drawable.Drawable icon=getDrawable(resource).mutate();
        icon.setTintList(b.getTextColors());icon.setBounds(0,0,dp(iconDp),dp(iconDp));
        android.graphics.drawable.Drawable spacer=new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT);
        spacer.setBounds(0,0,dp(iconDp),dp(iconDp));
        // Both horizontal compound insets are equal. The label is centered in the whole button.
        if(absolute)b.setCompoundDrawables(end?spacer:icon,null,end?icon:spacer,null);
        else b.setCompoundDrawablesRelative(end?spacer:icon,null,end?icon:spacer,null);
        b.setCompoundDrawablePadding(dp(3));b.setGravity(Gravity.CENTER);b.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
    }
    private void addTool(LinearLayout row,Button b){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMarginEnd(dp(3));row.addView(b,lp);}
    private void styleProtection(){
        protection.setTextColor(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{MUTED,encrypted?MINT:INK}));
        controlSurface(protection,CARD,encrypted?MINT:STROKE,false);
        setIcon(protection,R.drawable.ic_lock);
    }
    private Button compactButton(String text,boolean primary){
        Button b=button(text,primary);b.setTextSize(13);b.setGravity(Gravity.CENTER);b.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);b.setTag("compact-main");b.setMinimumHeight(dp(48));b.setMinHeight(dp(48));b.setMinimumWidth(dp(48));b.setMinWidth(dp(48));b.setStateListAnimator(null);b.setElevation(0);style(b,primary);return b;
    }
    private Button quietButton(String text,boolean primary){
        Button b=compactButton(text,primary);b.setTextSize(12);b.setTag("compact-quiet");style(b,primary);return b;
    }
    private void controlSurface(Button b,int fill,int border,boolean primary){
        boolean quiet="compact-quiet".equals(b.getTag());boolean goal="compact-goal".equals(b.getTag());boolean compact=quiet||goal||"compact-main".equals(b.getTag());
        if(quiet&&!primary){border=0;fill=BG;}
        android.graphics.drawable.Drawable surface=new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x3379e0c3),round(fill,compact?10:12,border),null);
        if(compact){
            int inset=dp(primary?4:goal?8:6);surface=new android.graphics.drawable.InsetDrawable(surface,0,inset,0,inset);
            b.setBackground(surface);b.setPadding(dp(5),inset+dp(1),dp(5),inset+dp(1));
        }else b.setBackground(surface);
    }
    private void style(Button b,boolean selected){b.setTextColor(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{MUTED,selected?DARK:INK}));controlSurface(b,selected?MINT:CARD,selected?0:STROKE,selected);}
    private final class StatStrip extends LinearLayout {
        final TextView[] columns=new TextView[3];
        StatStrip(int color){
            super(MainActivity.this);setOrientation(HORIZONTAL);setGravity(Gravity.CENTER_VERTICAL);setBackground(round(BG,8,0));setPadding(0,dp(4),0,dp(4));
            String[] titles={tr("Characters","تعداد کاراکترها"),tr("SMS count","تعداد پیامک‌ها"),tr("Est. cost (IRR)","هزینه تخمینی (ریال)")};
            for(int i=0;i<3;i++){
                LinearLayout cell=column();cell.setGravity(Gravity.CENTER);cell.setPadding(dp(3),dp(2),dp(3),dp(2));
                TextView title=label(titles[i],9,MUTED,false);title.setGravity(Gravity.CENTER);title.setSingleLine(false);title.setMaxLines(2);title.setEllipsize(android.text.TextUtils.TruncateAt.END);cell.addView(title);
                TextView value=label("–",11,color,true);value.setGravity(Gravity.CENTER);value.setFontFeatureSettings("tnum");value.setSingleLine(true);value.setIncludeFontPadding(true);value.setTextDirection(View.TEXT_DIRECTION_LTR);cell.addView(value);
                addView(cell,new LinearLayout.LayoutParams(0,-2,1));columns[i]=value;
                if(i!=2){View separator=new View(MainActivity.this);separator.setBackgroundColor(STROKE);LinearLayout.LayoutParams slp=new LinearLayout.LayoutParams(dp(1),dp(24));slp.gravity=Gravity.CENTER_VERTICAL;addView(separator,slp);}
            }
            setEstimate(null);
        }
        void setEstimate(SmsTariffEngine.Estimate e){columns[0].setText(e==null?"–":Integer.toString(e.codePoints));columns[1].setText(e==null?"–":Integer.toString(e.count()));columns[2].setText(e==null?"–":Long.toString(e.cost));setContentDescription(e==null?tr("No statistics","بدون آمار"):ui.count(e));}
    }
    private void refreshSend(){if(sendOriginal==null||sendOutput==null||smsTools==null)return;boolean visible=!decoding&&!typingMode;sendOriginal.setVisibility(visible?View.VISIBLE:View.GONE);sendOutput.setVisibility(visible?View.VISIBLE:View.GONE);sendOriginal.setEnabled(!busy&&input.length()>0);sendOutput.setEnabled(!busy&&copy.isEnabled()&&output.length()>0);}
    @Override protected void onActivityResult(int requestCode,int resultCode,android.content.Intent data){super.onActivityResult(requestCode,resultCode,data);if(smsTools!=null)smsTools.activityResult(requestCode,resultCode,data);}
    @Override public void onRequestPermissionsResult(int code,String[] permissions,int[] results){super.onRequestPermissionsResult(code,permissions,results);if(smsTools!=null)smsTools.permissionResult(code);}
    @Override protected void onResume(){super.onResume();if(smsTools!=null)smsTools.resume();}
    @Override protected void onStop(){if(smsTools!=null)smsTools.stop();super.onStop();}
    @Override protected void onDestroy(){
        if(settingsMenu!=null)settingsMenu.dismiss();
        if(smsTools!=null)smsTools.destroy();
        if(screenScroll!=null){
            ViewTreeObserver observer=screenScroll.getViewTreeObserver();
            if(keyboardListener!=null && observer.isAlive())observer.removeOnGlobalLayoutListener(keyboardListener);
            screenScroll.setOnApplyWindowInsetsListener(null);
        }
        ++countGeneration;counterHandler.removeCallbacksAndMessages(null);
        if(countJob!=null)countJob.cancel(true);counterWorker.shutdownNow();
        worker.shutdownNow();super.onDestroy();
    }
}
