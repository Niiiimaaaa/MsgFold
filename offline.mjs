const label = document.getElementById('offlineStatus');
const hint = document.getElementById('installHint');
const button = document.getElementById('offlineCheck');
const install = document.getElementById('install');
const words = {
 en: {pending:'Preparing offline files…', ready:'Offline files verified on this device', failed:'Offline files not ready. Connect to the Internet and reopen. If this persists, clear only MsgFold site data and reinstall.', unsupported:'Offline installation unavailable in this browser.', check:'Check offline readiness', install:'Install MsgFold', hint:'iPhone/iPad: in Safari, Share → Add to Home Screen (Open as Web App if offered). Open the installed icon while online and verify readiness again. Test in airplane mode before relying on it. Browser storage may be removed.'},
 fa: {pending:'در حال آماده‌سازی فایل‌های آفلاین…',ready:'فایل‌های آفلاین روی این دستگاه تأیید شدند',failed:'فایل‌های آفلاین آماده نیستند. با اینترنت دوباره برنامه را باز کنید. اگر مشکل باقی ماند، فقط داده‌های سایت MsgFold را پاک و دوباره نصب کنید.',unsupported:'نصب آفلاین در این مرورگر در دسترس نیست.',check:'بررسی آمادگی آفلاین',install:'نصب MsgFold',hint:'در Safari آیفون یا آیپد: اشتراک‌گذاری ← Add to Home Screen (در صورت وجود Open as Web App). برنامه نصب‌شده را با اینترنت باز کنید و دوباره آمادگی را بررسی کنید. پیش از اتکا، در حالت پرواز امتحان کنید. مرورگر ممکن است داده‌های ذخیره‌شده را حذف کند.'}
};
let state='pending', promptEvent=null, sequence=0;
function render(){const t=words[document.documentElement.lang==='fa'?'fa':'en'];label.textContent=t[state];label.dataset.state=state;hint.textContent=t.hint;button.textContent=t.check;install.textContent=t.install;install.hidden=!promptEvent;}
function show(s){state=s;render();}
async function check(){
 const seq=++sequence;show('pending');
 if(!isSecureContext||!('serviceWorker' in navigator)){show('unsupported');return;}
 try{
  const controller=navigator.serviceWorker.controller;
  if(!controller)throw Error('not controlled');
  const verified=await new Promise((resolve,reject)=>{
   const channel=new MessageChannel();const timer=setTimeout(()=>{channel.port1.close();reject(Error('timeout'));},15000);
   channel.port1.onmessage=e=>{clearTimeout(timer);channel.port1.close();resolve(e.data?.ok===true);};
   controller.postMessage({type:'CHECK_OFFLINE'},[channel.port2]);
  });
  if(seq===sequence)show(verified&&navigator.serviceWorker.controller===controller?'ready':'failed');
 }catch{if(seq===sequence)show('failed');}
}
async function start(){
 if(!isSecureContext||!('serviceWorker' in navigator)){show('unsupported');return;}
 navigator.serviceWorker.addEventListener('controllerchange',check);
 try{
  if(navigator.serviceWorker.controller)await check();
  await navigator.serviceWorker.register('./sw.js',{scope:'./',updateViaCache:'none'});
  if(navigator.serviceWorker.controller)await check();
  else {
   const timeout=setTimeout(()=>{if(!navigator.serviceWorker.controller)show('failed');},30000);
   navigator.serviceWorker.ready.then(()=>{clearTimeout(timeout);if(navigator.serviceWorker.controller)check();});
  }
 }catch{if(navigator.serviceWorker.controller)await check();else show('failed');}
}
button.addEventListener('click',check);
window.addEventListener('beforeinstallprompt',event=>{event.preventDefault();promptEvent=event;render();});
install.addEventListener('click',async()=>{const p=promptEvent;promptEvent=null;render();if(p)try{await p.prompt();}catch{}});
window.addEventListener('pageshow',()=>{if(navigator.serviceWorker?.controller)check();});
window.addEventListener('offline',()=>{if(navigator.serviceWorker?.controller)check();});
document.addEventListener('visibilitychange',()=>{if(!document.hidden&&navigator.serviceWorker?.controller)check();});
document.getElementById('language').addEventListener('click',()=>queueMicrotask(render));
render();start();
