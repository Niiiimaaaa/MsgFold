const $=id=>document.getElementById(id);
const strings={en:{subtitle:'Web · v5.2.0 RC1.1',intro:'Compress or restore messages. All processing is local. Prepare offline files before losing connectivity.',wireLabel:'Received message',paste:'Paste',clear:'Clear',modeLabel:'Message protection',plainOpt:'Not encrypted',protectedOpt:'Encrypted (authenticate)',keyLabel:'Shared passphrase / legacy key',restore:'Restore',cancel:'Cancel',outputLabel:'Restored text',copy:'Copy',save:'Save UTF-8 text',notice:'Encrypted mode never falls back to plaintext. Ordinary messages are not authenticated. Legacy suites have weaker security than current F1. No input is intentionally persisted. A strong shared passphrase is essential. SMS metadata remains visible; offline storage and the web host are outside the encryption boundary.',START:'Starting decoder…',READY:'Ready',WORK:'Restoring…',AUTHOK:'Authenticated and restored.',LEGACYOK:'Legacy authenticated message restored.',PLAINOK:'Restored — not authenticated.',AMBIG:'Restored as plaintext; legacy encrypted format is also possible. Authenticate if expected.',INVALID:'Invalid or unsupported message.',KEY:'Enter the shared passphrase or legacy key to restore the encrypted message.',AUTH:'Authentication failed. The passphrase/key may be wrong, or the message may be damaged or unsupported. No text was restored.',MODE:'Incorrect protection mode.',ENGINE:'Decoder unavailable.',PASTE:'Paste manually into the message field.',COPIED:'Copied.',COPYFAIL:'Clipboard unavailable; save the text or copy manually.'},fa:{subtitle:'نسخه وب · ۵٫۲٫۰ RC1.1',intro:'فشرده‌سازی و بازیابی پیام‌ها در همین مرورگر. پیش از قطع اینترنت فایل‌های آفلاین را آماده کنید.',wireLabel:'پیام فشرده‌شده دریافتی',paste:'چسباندن',clear:'پاک کردن',modeLabel:'محافظت پیام',plainOpt:'بدون رمزنگاری',protectedOpt:'رمزنگاری‌شده (احراز اصالت)',keyLabel:'عبارت عبور مشترک یا کلید قدیمی',restore:'بازیابی متن اصلی',cancel:'لغو',outputLabel:'متن اصلی',copy:'کپی',save:'ذخیره متن UTF-8',notice:'حالت رمزنگاری هرگز به متن معمولی بازنمی‌گردد. پیام معمولی احراز اصالت ندارد. رمزنگاری تاریخی ضعیف‌تر از F1 فعلی است. ورودی عمداً ذخیره نمی‌شود. از عبارت عبور قوی استفاده کنید. فراداده پیامک قابل مشاهده است؛ حافظه مرورگر و میزبان وب خارج از محدوده حفاظت رمزنگاری هستند.',START:'راه‌اندازی موتور…',READY:'آماده',WORK:'در حال بازیابی…',AUTHOK:'احراز اصالت و بازیابی موفق بود.',LEGACYOK:'پیام تاریخی با احراز اصالت بازیابی شد.',PLAINOK:'بازیابی شد؛ بدون احراز اصالت.',AMBIG:'به‌صورت معمولی بازیابی شد؛ احتمال قالب رمزنگاری تاریخی نیز وجود دارد. در صورت انتظار رمزنگاری، احراز اصالت کنید.',INVALID:'پیام نامعتبر یا پشتیبانی‌نشده است.',KEY:'برای بازیابی پیام رمزنگاری‌شده، عبارت عبور یا کلید مشترک را وارد کنید.',AUTH:'احراز اصالت ناموفق بود. رمز یا کلید ممکن است اشتباه باشد یا پیام ناقص، دستکاری‌شده یا پشتیبانی‌نشده باشد. هیچ متنی بازیابی نشد.',MODE:'حالت محافظت نادرست است.',ENGINE:'موتور در دسترس نیست.',PASTE:'متن را دستی در کادر پیام بچسبانید.',COPIED:'کپی شد.',COPYFAIL:'کلیپ‌بورد در دسترس نیست؛ فایل متن را ذخیره یا دستی کپی کنید.'}};
Object.assign(strings.en,{autoOpt:'Automatic detection',DETECT:'Checking message format…',DETECTED_PLAIN:'Unencrypted format detected. No passphrase required.',DETECTED_PROTECTED:'Encrypted format detected. Enter the shared passphrase or legacy key.',DETECTED_AMBIG:'Historical format: may be encrypted or unencrypted. Choose the expected protection mode. If encryption is expected, select Encrypted.',DETECTED_INVALID:'Invalid or unsupported message format.',CHOOSE:'Choose the expected protection mode for this historical message.',decrypt:'Decrypt and restore',DETECTED_EMPTY:'Paste or enter a MsgFold message.'});
Object.assign(strings.fa,{autoOpt:'تشخیص خودکار',DETECT:'در حال تشخیص نوع پیام…',DETECTED_PLAIN:'قالب بدون رمزنگاری تشخیص داده شد؛ نیازی به رمز نیست.',DETECTED_PROTECTED:'قالب رمزنگاری‌شده تشخیص داده شد؛ عبارت عبور یا کلید مشترک را وارد کنید.',DETECTED_AMBIG:'قالب تاریخی ممکن است رمزنگاری‌شده یا معمولی باشد. حالت مورد انتظار را انتخاب کنید. اگر انتظار پیام رمزنگاری‌شده دارید، حالت رمزنگاری‌شده را انتخاب کنید.',DETECTED_INVALID:'قالب پیام نامعتبر یا پشتیبانی‌نشده است.',CHOOSE:'حالت محافظت مورد انتظار این پیام تاریخی را انتخاب کنید.',decrypt:'رمزگشایی و بازیابی',DETECTED_EMPTY:'پیام MsgFold را وارد کنید یا بچسبانید.'});
let lang=navigator.language?.startsWith('fa')?'fa':'en',status='START',worker,ready=false,busy=false,id=0,exact=null;
let kind='empty',inspectTimer=null,request=null;
try{const saved=localStorage.getItem('msgfold-web-language');if(saved==='en'||saved==='fa')lang=saved;}catch{}
const rateConfig=()=>window.msgfoldRates?.()||{fa:234,en:524};
function receiveStats(id,s){$(id).querySelectorAll('strong').forEach((el,i)=>el.textContent=s?String([s.chars,s.segments,s.cost][i]):'–');}
const labels=['subtitle','intro','wireLabel','paste','clear','modeLabel','autoOpt','plainOpt','protectedOpt','keyLabel','cancel','outputLabel','copy','save','notice'];
const detectionCodes={empty:'DETECTED_EMPTY',pending:'DETECT',plain:'DETECTED_PLAIN',protected:'DETECTED_PROTECTED',ambiguous:'DETECTED_AMBIG',invalid:'DETECTED_INVALID'};
function effectiveMode(){
  if(kind==='protected')return 'protected';
  if($('mode').value!=='auto')return $('mode').value;
  return kind==='plain'?'plain':null;
}
function show(code){
  status=code;
  const el=$('status');el.textContent=strings[lang][code]||strings[lang].INVALID;
  el.dataset.tone=['KEY','AUTH','INVALID','MODE','ENGINE','COPYFAIL','CHOOSE'].includes(code)?'error':(['AUTHOK','LEGACYOK','PLAINOK','COPIED'].includes(code)?'success':'neutral');
}
function renderDetection(){
  const el=$('detection');el.dataset.kind=kind;el.textContent=strings[lang][detectionCodes[kind]];
  $('keyArea').hidden=effectiveMode()!=='protected';$('receiveKeyOpen').hidden=$('receiveView').hidden; $('receiveKeyOpen').disabled=busy||$('keyArea').hidden;
  $('plainOpt').disabled=kind==='protected';
  $('restore').querySelector('.button-label').textContent=strings[lang][effectiveMode()==='protected'?'decrypt':'restore'];
}
function translate(){document.documentElement.lang=lang;document.documentElement.dir=lang==='fa'?'rtl':'ltr';$('language').textContent=lang==='fa'?'English':'فارسی';$('wire').placeholder=lang==='fa'?'پیام دریافتی را وارد کنید…':'Enter received message…';$('output').placeholder=lang==='fa'?'نتیجه اینجا نمایش داده می‌شود.':'Result appears here.';for(const name of labels)($(name).querySelector('.button-label')||$(name)).textContent=strings[lang][name];show(status);renderDetection();}
function controls(){
  $('restore').disabled=!ready||busy||kind==='pending'||kind==='invalid';
  $('cancel').hidden=!busy;$('copy').disabled=exact===null||busy;$('save').disabled=exact===null||busy;
  $('wire').readOnly=busy;$('password').readOnly=busy;$('mode').disabled=busy||kind==='pending'||kind==='empty'||kind==='invalid'||!ready;$('paste').disabled=busy;
  renderDetection();
}
function clearResult(){receiveStats('receiveAfter',null);exact=null;$('output').value='';controls();}
function cancelInspection(){clearTimeout(inspectTimer);inspectTimer=null;request=null;id++;}
function inspectWire(){
  cancelInspection();$('password').value='';$('password').type='password';$('mode').value='auto';
  const wire=$('wire').value;
  kind=wire.trim()?'pending':'empty';receiveStats('receiveBefore',null);clearResult();show(kind==='pending'?'DETECT':ready?'READY':'START');controls();
  if(!ready||kind==='empty')return;
  inspectTimer=setTimeout(()=>{
    const n=++id;request={id:n,action:'inspect'};
    try{worker.postMessage({id:n,action:'inspect',wire,config:rateConfig()});}
    catch{kind='invalid';show('ENGINE');controls();}
  },120);
}
function start(){
  cancelInspection();if(worker)worker.terminate();ready=false;busy=false;kind=$('wire').value.trim()?'pending':'empty';show('START');controls();
  if(!globalThis.isSecureContext||!globalThis.crypto?.subtle||!globalThis.Worker){kind='invalid';show('ENGINE');controls();return;}
  try{
    const w=new Worker('./worker.mjs',{type:'module'});worker=w;
    w.onmessage=({data})=>{
      if(worker!==w)return;
      if(data.ready){ready=true;inspectWire();return;}
      if(data.id!==id||!request||request.id!==id)return;
      const action=request.action;request=null;
      if(action==='inspect'){
        receiveStats('receiveBefore',data.stats?.before);
        kind=data.ok&&['plain','protected','ambiguous'].includes(data.result?.kind)?data.result.kind:'invalid';
        show(kind==='invalid'?(data.code==='ENGINE'?'ENGINE':'INVALID'):'READY');controls();return;
      }
      busy=false;$('password').value='';$('password').type='password';
      if(data.ok){receiveStats('receiveBefore',data.stats?.before);receiveStats('receiveAfter',data.stats?.after);exact=data.result.text;$('output').value=exact;show(data.result.authenticated?(data.result.legacy?'LEGACYOK':'AUTHOK'):(data.result.ambiguous?'AMBIG':'PLAINOK'));}
      else{clearResult();show(data.code);}
      controls();
    };
    w.onerror=()=>{if(worker!==w)return;cancelInspection();busy=false;ready=false;kind='invalid';clearResult();$('password').value='';show('ENGINE');controls();};
  }catch{kind='invalid';show('ENGINE');controls();}
}
$('language').onclick=()=>{lang=lang==='fa'?'en':'fa';try{localStorage.setItem('msgfold-web-language',lang);}catch{}translate();};
$('mode').onchange=()=>{
  if(kind==='protected'&&$('mode').value==='plain')$('mode').value='auto';
  $('password').value='';clearResult();show(ready?'READY':'START');controls();
};
$('wire').oninput=inspectWire;
$('receiveShowKey').onclick=()=>$('password').type=$('password').type==='password'?'text':'password';
$('wireCopy').onclick=async()=>{try{await navigator.clipboard.writeText($('wire').value);show('COPIED');}catch{show('COPYFAIL');}};
window.addEventListener('msgfold-settings',()=>{if(!$('receiveView').hidden&&!busy)inspectWire();});
$('password').oninput=()=>{clearResult();show(ready?'READY':'START');};
$('paste').onclick=async()=>{
  const prior=id;
  try{const s=await navigator.clipboard.readText();if(busy||id!==prior)return;if(s.length>161000){show('INVALID');return;}$('wire').value=s;inspectWire();}catch{show('PASTE');}
};
$('restore').onclick=()=>{
  if(!ready||busy||kind==='pending'||kind==='invalid')return;
  clearResult();
  if(kind==='empty'){show('INVALID');return;}
  const mode=effectiveMode(),password=$('password').value;
  if(!mode){show('CHOOSE');return;}
  if(mode==='protected'&&!password){show('KEY');$('receiveKeyDialog').showModal();$('password').focus();return;}
  busy=true;show('WORK');controls();
  const n=++id;request={id:n,action:'decode'};
  try{worker.postMessage({id:n,wire:$('wire').value,password:mode==='protected'?password:'',mode,config:rateConfig()});}
  catch{busy=false;request=null;$('password').value='';show('ENGINE');controls();}
};
$('cancel').onclick=()=>{$('password').value='';clearResult();start();};
$('clear').onclick=()=>{$('wire').value='';$('password').value='';clearResult();if(busy||request||!ready)start();else inspectWire();};
$('copy').onclick=async()=>{if(exact===null)return;try{await navigator.clipboard.writeText(exact);show('COPIED');}catch{show('COPYFAIL');}};
$('save').onclick=()=>{if(exact===null)return;const url=URL.createObjectURL(new Blob([exact],{type:'text/plain;charset=utf-8'}));const a=document.createElement('a');a.href=url;a.download='MsgFold-restored.txt';a.click();setTimeout(()=>URL.revokeObjectURL(url),2000);};
window.addEventListener('msgfold-mode',e=>{if(e.detail==='compress'){cancelInspection();if(worker)worker.terminate();worker=null;ready=false;busy=false;$('password').value='';$('wire').value='';receiveStats('receiveBefore',null);clearResult();}else start();});
window.addEventListener('pagehide',()=>{cancelInspection();if(worker)worker.terminate();worker=null;busy=false;ready=false;kind='empty';$('wire').value='';$('password').value='';$('password').type='password';$('mode').value='auto';receiveStats('receiveBefore',null);clearResult();});
window.addEventListener('pageshow',e=>{if(e.persisted&&!$('receiveView').hidden)start();});translate();start();

// Shared viewport layout; keep the original textareas mounted during typing.
for(const [open,dialog,close] of [['offlineOpen','aboutDialog','aboutClose'],['samplesOpen','samplesDialog','samplesClose'],['sendKeyOpen','sendKeyDialog','sendKeyDone'],['receiveKeyOpen','receiveKeyDialog','receiveKeyDone'],['technicalOpen','technicalDialog','technicalClose']]){
 $(open).addEventListener('click',()=>{$(dialog).showModal();});$(close).addEventListener('click',()=>$(dialog).close());
}
const brand=document.querySelector('.brand');brand.addEventListener('click',()=>$('aboutDialog').showModal());brand.addEventListener('keydown',e=>{if(e.key==='Enter'||e.key===' '){e.preventDefault();$('aboutDialog').showModal();}});
const root=document.querySelector('main'),vv=window.visualViewport;
let fullHeight=0,baseWidth=0;
function layoutViewport(){
 const active=document.activeElement,editing=active===$('wire')||active===$('source');
 const h=vv?.height||window.innerHeight,w=vv?.width||window.innerWidth,zoom=vv?.scale||1;
 if(!editing||Math.abs(w-baseWidth)>70){fullHeight=h;baseWidth=w;}
 const typing=editing&&(navigator.maxTouchPoints>0||matchMedia('(pointer:coarse)').matches)&&Math.abs(zoom-1)<0.05&&fullHeight-h>100;
 const inline=!typing&&(w>=620||(w>=350&&h<=720));
 for(const panel of document.querySelectorAll('.input-panel')){const tools=panel.querySelector('.edit-tools'),heading=panel.querySelector('.editor-heading');if(inline&&tools.parentElement!==heading)heading.append(tools);else if(!inline&&tools.parentElement===heading)panel.insertBefore(tools,panel.querySelector('.stats'));}
 root.dataset.typing=String(typing);if(Math.abs(zoom-1)<0.05)root.style.setProperty('--visible-height',Math.floor(h)+'px');else root.style.removeProperty('--visible-height');
 if(typing)root.scrollTop=0;
}
for(const name of ['focusin','focusout'])document.addEventListener(name,()=>requestAnimationFrame(layoutViewport));
window.addEventListener('resize',layoutViewport);vv?.addEventListener('resize',layoutViewport);window.addEventListener('msgfold-mode',e=>{document.querySelector((e.detail==='compress'?'#sendView':'#receiveView')+' .result-footer').append($('offlineOpen'));layoutViewport();});
for(const [done,field] of [['doneSource','source'],['doneWire','wire']])$(done).addEventListener('click',()=>{$(field).blur();layoutViewport();});
layoutViewport();
