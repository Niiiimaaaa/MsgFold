#!/usr/bin/env python3
"""Source-level regression guards; actual Android layout still needs device testing."""
from pathlib import Path
import re
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parents[1]
source = (root / 'app/src/main/java/ir/parspack/sms/MainActivity.java').read_text(encoding='utf-8')

def section(start, end):
    return source.split(start, 1)[1].split(end, 1)[0]

def check(name, passed):
    if not passed:
        raise AssertionError(name)
    print('PASS:', name)

check('direct objective selector', 'goalButton.setOnClickListener(v->showGoalMenu())' in source and 'new android.widget.ListPopupWindow(this)' in source)
menu = section('private void showGoalMenu(){', 'private void clearOutput(){')
check('objective persistence and output invalidation', 'objective=next;saveTariffSettings();refreshAlphabet();clearOutput();' in menu)
check('single-line goal label content', 'private void refreshAlphabet(){goalButton.setText(tr("Goal: ","هدف: ")+ui.goal(objective));}' in source)
key = section('private void refreshKey(){', 'private void passwordDialog(')
check('only saved-key check mark gets theme accent', 'ForegroundColorSpan(MINT),text.length()-1,text.length()' in key)
check('both adaptive editors share the same base height and weight', 'first.addView(input,new LinearLayout.LayoutParams(-1,editorMinimum(),1))' in source and 'second.addView(outputScroll,new LinearLayout.LayoutParams(-1,editorMinimum(),1))' in source)
check('adaptive tool placement keeps icon drawables', 'setCompoundDrawables' not in section('private void updateInputTools(){', 'private void updatePrimaryLayout(){') and all('setIcon('+v+',R.drawable.ic_'+i+')' in source for v,i in [('paste','paste'),('copyInput','copy'),('clear','clear'),('copy','copy')]))
check('output copy/send remain in shared row', 'outActions.addView(copy,copyLp);outActions.addView(sendOutput' in source)
center = section('private void setCenteredIcon(', 'private void addTool(')
check('equal compound inset widths and centered text', 'spacer.setBounds(0,0,dp(iconDp),dp(iconDp))' in center and 'icon.setBounds(0,0,dp(iconDp),dp(iconDp))' in center and 'setTextAlignment(View.TEXT_ALIGNMENT_CENTER)' in center and 'setCompoundDrawablesRelative(end?spacer:icon,null,end?icon:spacer,null)' in center)
check('send icons fixed to visual right', all('setCenteredIcon('+v+',R.drawable.ic_send,true,true,16)' in source for v in ['sendOriginal','sendOutput']) and 'setCompoundDrawables(end?spacer:icon,null,end?icon:spacer,null)' in center)
direction = section('private void updateMessageDirection(', 'private void refreshAction(){')
check('empty hints follow chosen UI language; wire payload direction remains LTR', 'boolean empty=field.length()==0' in direction and 'empty?(ui.fa?View.TEXT_DIRECTION_RTL:View.TEXT_DIRECTION_LTR):wire?View.TEXT_DIRECTION_LTR:View.TEXT_DIRECTION_FIRST_STRONG' in direction and 'empty?(ui.fa?Gravity.RIGHT:Gravity.LEFT)' in direction)
check('direction refresh on mode and text changes', 'updateMessageDirection(input,decode);updateMessageDirection(output,!decode)' in source and 'updateMessageDirection(input,decoding);updateInputCount(s)' in source and 'onTextChanged(CharSequence s,int a,int b,int c){updateMessageDirection(output,!decoding);}' in source)
check('three distinct action icons synchronized with mode and encryption', 'setIcon(action,decoding?R.drawable.ic_restore:encrypted?R.drawable.ic_compress_lock:R.drawable.ic_compress)' in source and 'styleProtection();refreshAction();clearOutput();' in source and 'setIcon(enc,R.drawable.ic_compress);setIcon(dec,R.drawable.ic_restore)' in source)
check('48dp main control touch targets', 'b.setMinimumHeight(dp(48));b.setMinHeight(dp(48));b.setMinimumWidth(dp(48));b.setMinWidth(dp(48))' in source)
check('RC8 statistics natural-height measurement', 'addView(cell,new LinearLayout.LayoutParams(0,-2,1))' in section('private final class StatStrip', 'private void refreshSend'))
for icon in ('compress', 'restore', 'compress_lock', 'expand_more', 'send', 'paste', 'copy', 'clear'):
    ET.parse(root / f'app/src/main/res/drawable/ic_{icon}.xml')
print('PASS: icon resource XML parses (not Android resource compilation)')
release = re.search(r'RELEASE_LABEL="(5\.1\.0(?:-RC\d+)?)"', source).group(1)
check('version label and artifact names match', all(release in (root / f'.github/workflows/{name}.yml').read_text() for name in ('build','release')) and (f'-RC{release.split("RC")[1]}.apk' if "RC" in release else '${VERSION}.apk') in (root / '.github/workflows/release.yml').read_text())
check('family selector persisted independently of goal', 'putString("family51",outputFamily.name())' in source and 'Optimizer5.Family.values()[family.getSelectedItemPosition()]' in source and 'compatibilityTarget,outputFamily)' in menu)
check('shared dropdown style and direct goal popup', 'setPopupBackgroundDrawable(round(CARD,12,STROKE))' in source and 'popup.setAnchorView(goalButton)' in menu and 'choiceRow(getItem(pos),true' in menu)
check('bordered multi-select menus', 'chooseMask(' in source and 'setMultiChoiceItems' not in source)
print('Source regression checks complete. Device rendering not tested.')

sms = (root / 'app/src/main/java/ir/parspack/sms/SmsTools.java').read_text(encoding='utf-8')
check('selected row reads actual spinner position', 'selectedIndex.getAsInt()==pos' in source and 'choiceAdapter(items,s::getSelectedItemPosition)' in source and 'sim::getSelectedItemPosition' in sms)
check('legacy retry state survives IME layout', 'child==legacyRetry && !legacyRetryVisible' in source and 'legacyRetryVisible=possible' in source and 'clearOutput(){legacyRetryVisible=false;' in source)
check('related output settings editable together', 'compatCard=category==2?compression:advanced' in source and 'category==7&&cats[i]==2' in source)
check('goal popup width guard', 'width>0?width:android.widget.ListPopupWindow.WRAP_CONTENT' in source)
check('statistics title may wrap', 'title.setMaxLines(2)' in source)
check('SMS lifecycle and marker guards', 'compose.dismiss()' in sms.split('void destroy(){',1)[1] and 'statusDialog.dismiss()' in sms.split('void destroy(){',1)[1] and 'safeToClearPendingMarker()' in sms and 'PhoneNumberUtils.isEmergencyNumber(number)' in sms)
