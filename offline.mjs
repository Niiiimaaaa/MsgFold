const label = document.getElementById('offlineStatus');
const hint = document.getElementById('installHint');
const button = document.getElementById('offlineCheck');
const install = document.getElementById('install');
const words = {
 en: {pending:'Preparing offline files…', ready:'Offline files verified on this device', failed:'Offline files not ready. Connect to the Internet and reopen. If this persists, clear only MsgFold site data and reinstall.', unsupported:'Offline installation unavailable in this browser.', check:'Check offline readiness', install:'Install MsgFold', hint:'iPhone/iPad: in Safari, Share → Add to Home Screen (Open as Web App if offered). Open the installed icon while online and verify readiness again. Test in airplane mode before relying on it. Browser storage may be removed.'},
 fa: {pending:'در حال آماده‌سازی فایل‌های آفلاین…',ready:'فایل‌های آفلاین روی این دستگاه تأیید شدند',failed:'فایل‌های آفلاین آماده نیستند. با اینترنت دوباره برنامه را باز کنید. اگر مشکل باقی ماند، فقط داده‌های سایت MsgFold را پاک و دوباره نصب کنید.',unsupported:'نصب آفلاین در این مرورگر در دسترس نیست.',check:'بررسی آمادگی آفلاین',install:'نصب MsgFold',hint:'در Safari آیفون یا آیپد: اشتراک‌گذاری ← Add to Home Screen (در صورت وجود Open as Web App). برنامه نصب‌شده را با اینترنت باز کنید و دوباره آمادگی را بررسی کنید. پیش از اتکا، در حالت پرواز امتحان کنید. مرورگر ممکن است داده‌های ذخیره‌شده را حذف کند.'}
};
Object.assign(words.en,{unsupported:'Offline storage is unavailable in this browser. Open in a supported browser.',installed:'App mode detected. Verify offline readiness before disconnecting.',ios:'On iPhone/iPad, open this page in Safari, tap Share → Add to Home Screen; enable Open as Web App if offered. No automatic install prompt is required.',embedded:'Open this link in Safari or your regular browser (not the in-app browser) to install and prepare offline files.',generic:'Use your browser’s Install app / Add to Home Screen menu if offered. Installation and offline readiness are separate.',prompt:'Installation is available. Use Install MsgFold.',copy:'Copy app link',copied:'App link copied.',copyfail:'Copy the address from your browser.',update:'Update available. Close all MsgFold windows and reopen while online.'});
Object.assign(words.fa,{unsupported:'ذخیره آفلاین در این مرورگر در دسترس نیست؛ در مرورگر سازگار باز کنید.',installed:'حالت برنامه نصب‌شده تشخیص داده شد. قبل از قطع اینترنت آمادگی آفلاین را بررسی کنید.',ios:'در آیفون یا آیپد صفحه را در Safari باز کنید؛ اشتراک‌گذاری ← Add to Home Screen و در صورت وجود Open as Web App را فعال کنید. نمایش خودکار پنجره نصب ضروری نیست.',embedded:'برای نصب و آماده‌سازی آفلاین، لینک را در Safari یا مرورگر اصلی دستگاه باز کنید، نه مرورگر داخلی برنامه‌ها.',generic:'در صورت وجود از منوی نصب برنامه یا افزودن به صفحه اصلی مرورگر استفاده کنید. نصب و آمادگی آفلاین دو وضعیت مستقل هستند.',prompt:'امکان نصب وجود دارد؛ دکمه نصب MsgFold را بزنید.',copy:'کپی آدرس برنامه',copied:'آدرس برنامه کپی شد.',copyfail:'آدرس را از مرورگر کپی کنید.',update:'به‌روزرسانی آماده است؛ همه پنجره‌های MsgFold را ببندید و با اینترنت دوباره باز کنید.'});
let state='pending', promptEvent=null, sequence=0,lastCheck=0,checking=false,registration=null,installFeedback='';
const installedQuery=matchMedia('(display-mode: standalone)');
const installed=()=>installedQuery.matches||navigator.standalone===true;
const ios=()=>/iPad|iPhone|iPod/i.test(navigator.userAgent)||(navigator.platform==='MacIntel'&&navigator.maxTouchPoints>1);
const embedded=()=>/Telegram|FBAN|FBAV|Instagram|; wv\)/i.test(navigator.userAgent)||state==='unsupported';
function render(){const t=words[document.documentElement.lang==='fa'?'fa':'en'];label.textContent=t[state];label.dataset.state=state;const compact=document.getElementById('offlineOpen');compact.dataset.state=state;compact.textContent=({en:{ready:'Offline ready · Install help',pending:'Preparing offline…',failed:'Offline not ready · Help',unsupported:'Offline unavailable · Help'},fa:{ready:'آفلاین آماده · راهنمای نصب',pending:'آماده‌سازی آفلاین…',failed:'آفلاین آماده نیست · راهنما',unsupported:'آفلاین در دسترس نیست · راهنما'}}[document.documentElement.lang==='fa'?'fa':'en'])[state];compact.title=t[state];compact.setAttribute('aria-label',compact.textContent+' — '+t[state]);hint.textContent=t[installed()?'installed':embedded()?'embedded':ios()?'ios':promptEvent?'prompt':'generic']+' '+(document.documentElement.lang==='fa'?'پس از نصب با اینترنت باز کنید و در حالت پرواز امتحان کنید؛ مرورگر ممکن است داده‌های آفلاین را پاک کند.':'After installation, open online and test in airplane mode. Browser storage may be removed.');button.textContent=t.check;install.textContent=t.install;install.hidden=!promptEvent||installed();document.getElementById('copyAppLink').textContent=t.copy;document.getElementById('installStatus').textContent=registration?.waiting?t.update:(t[installFeedback]||'');if(!installed()&&(ios()||embedded()||promptEvent))hint.closest('details').open=true;}
function show(s){state=s;render();}
async function check(repair=false){
 const seq=++sequence;checking=true;lastCheck=Date.now();show('pending');
 if(!isSecureContext||!('serviceWorker' in navigator)){show('unsupported');checking=false;return;}
 try{
  const controller=navigator.serviceWorker.controller;
  if(!controller)throw Error('not controlled');
  const verified=await new Promise((resolve,reject)=>{
   const channel=new MessageChannel();const timer=setTimeout(()=>{channel.port1.close();reject(Error('timeout'));},15000);
   channel.port1.onmessage=e=>{clearTimeout(timer);channel.port1.close();resolve(e.data?.ok===true);};
   controller.postMessage({type:'CHECK_OFFLINE',repair:repair===true},[channel.port2]);
  });
  if(seq===sequence)show(verified&&navigator.serviceWorker.controller===controller?'ready':'failed');
 }catch{if(seq===sequence)show('failed');}finally{if(seq===sequence)checking=false;}
}
async function start(){
 if(!isSecureContext||!('serviceWorker' in navigator)){show('unsupported');return;}
 navigator.serviceWorker.addEventListener('controllerchange',()=>check());
 try{
  if(navigator.serviceWorker.controller)await check();
  registration=await navigator.serviceWorker.register('./sw.js',{scope:'./',updateViaCache:'none'});registration.addEventListener('updatefound',()=>{registration.installing?.addEventListener('statechange',render);});render();
  if(navigator.serviceWorker.controller)await check();
  else {
   const timeout=setTimeout(()=>{if(!navigator.serviceWorker.controller)show('failed');},30000);
   navigator.serviceWorker.ready.then(()=>{clearTimeout(timeout);if(navigator.serviceWorker.controller)check();});
  }
 }catch{if(navigator.serviceWorker.controller)await check();else show('failed');}
}
button.addEventListener('click',()=>check(true));
document.getElementById('copyAppLink').onclick=async()=>{try{await navigator.clipboard.writeText(new URL('./',location.href).href);installFeedback='copied';}catch{installFeedback='copyfail';}render();};
window.addEventListener('appinstalled',()=>{promptEvent=null;render();});installedQuery.addEventListener('change',render);
window.addEventListener('beforeinstallprompt',event=>{event.preventDefault();promptEvent=event;render();});
install.addEventListener('click',async()=>{const p=promptEvent;promptEvent=null;render();if(p)try{await p.prompt();}catch{}});
window.addEventListener('pageshow',()=>{if(navigator.serviceWorker?.controller)check();});
window.addEventListener('offline',()=>{if(navigator.serviceWorker?.controller)check();});
document.addEventListener('visibilitychange',()=>{if(!document.hidden&&navigator.serviceWorker?.controller&&!checking&&Date.now()-lastCheck>180000)check();});
document.getElementById('language').addEventListener('click',()=>queueMicrotask(render));
render();start();
