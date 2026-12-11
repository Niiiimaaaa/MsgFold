// Phase 1: exact v5 F1 authenticated binary frame bridge, not a complete MsgFold decoder.
const domain = new TextEncoder().encode('MsgFold-v5-PBKDF2-GCM128');
const join = (...arrays) => { const out = new Uint8Array(arrays.reduce((n,a)=>n+a.length,0)); let i=0; for(const a of arrays){out.set(a,i);i+=a.length;} return out; };
function strictPassword(password) {
  if(typeof password !== 'string' || password.length===0) throw new Error('Password required');
  for(let i=0;i<password.length;i++) { const c=password.charCodeAt(i); if(c>=0xd800&&c<=0xdbff) { const d=password.charCodeAt(++i); if(!(d>=0xdc00&&d<=0xdfff))throw new Error('Invalid Unicode'); } else if(c>=0xdc00&&c<=0xdfff)throw new Error('Invalid Unicode'); }
  const bytes=new TextEncoder().encode(password); let binary=''; for(const b of bytes)binary+=String.fromCharCode(b); return new TextEncoder().encode(btoa(binary));
}
async function keyFor(password,salt,usage) {
  const ascii=strictPassword(password);
  try { const material=await crypto.subtle.importKey('raw',ascii,'PBKDF2',false,['deriveKey']); return await crypto.subtle.deriveKey({name:'PBKDF2',hash:'SHA-256',salt:join(domain,salt),iterations:600000},material,{name:'AES-GCM',length:256},false,[usage]); } finally {ascii.fill(0);}
}
const params=salt=>({name:'AES-GCM',iv:salt.slice(0,12),additionalData:Uint8Array.of(0xf1),tagLength:128});
export async function openF1(frame,password) {
  if(!(frame instanceof Uint8Array)||frame[0]!==0xf1||frame.length<34||frame.length>100040)throw new Error('Invalid v5 encrypted frame');
  const salt=frame.slice(1,17),key=await keyFor(password,salt,'decrypt');
  return new Uint8Array(await crypto.subtle.decrypt(params(salt),key,frame.slice(17)));
}
// Used only for interoperability tests: body is supplied by the existing Java core.
export async function sealF1(body,password) {
  if(!(body instanceof Uint8Array)||body.length<1||body.length>100001||body[0]>41)throw new Error('Invalid body');
  const salt=crypto.getRandomValues(new Uint8Array(16)),key=await keyFor(password,salt,'encrypt');
  return join(Uint8Array.of(0xf1),salt,new Uint8Array(await crypto.subtle.encrypt(params(salt),key,body)));
}
