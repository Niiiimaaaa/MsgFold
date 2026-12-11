import {sealF1} from './webcrypto.mjs';
import {decodeMessage} from './decoder.mjs';
const utf8=new TextEncoder(), text=new TextDecoder('utf-8',{fatal:true,ignoreBOM:true});
export const b64=a=>{let s='';for(let i=0;i<a.length;i+=8192)s+=String.fromCharCode(...a.subarray(i,i+8192));return btoa(s);};
export const bytes=s=>Uint8Array.from(atob(s),c=>c.charCodeAt(0));
function strict(s,max){if(typeof s!=='string'||s.length>max)throw Error('INVALID');const b=utf8.encode(s);if(b.length>max||text.decode(b)!==s)throw Error('INVALID');return b;}
async function call(rpc,row,n){const r=await rpc(row);if(typeof r!=='string')throw Error('ENGINE');const a=r.split('\t');if(a[0]!=='OK'||a.length!==n+1)throw Error('CONFIG');return a.slice(1);}
const rates=c=>{if(!Number.isSafeInteger(c.fa)||!Number.isSafeInteger(c.en)||c.fa<0||c.en<0||c.fa>1e9||c.en>1e9)throw Error('CONFIG');return [c.fa,c.en];};
const numeric=a=>{const n=Number(a);if(!Number.isSafeInteger(n)||n<0)throw Error('ENGINE');return n;};
const stat=a=>{if(a.length!==8)throw Error('ENGINE');const [chars,segments,cost,fa,en,units,gsm,uncertain]=a.map(numeric);return {chars,segments,cost,fa,en,units,gsm:!!gsm,uncertain:!!uncertain};};
export const defaults=()=>({mode:'FULL_AUTO',goal:'COST',methods:4398046511103,wires:31,target:50,family:'AUTO',fa:234,en:524});
export async function estimate(rpc,s,c){return stat(await call(rpc,['stats',b64(strict(s,161000*3)),...rates(c)].join('\t'),8));}
function config(c){
 if(!['FULL_AUTO','CUSTOM_AUTO','FULL_MANUAL'].includes(c.mode)||!['COST','SEGMENTS','CHARACTERS','PAYLOAD_BYTES'].includes(c.goal)||!['AUTO','PERSIAN','ENGLISH','UNICODE'].includes(c.family)||![50,43,42,40,32,24].includes(c.target)||!Number.isSafeInteger(c.methods)||c.methods<1||c.methods>4398046511103||!Number.isInteger(c.wires)||c.wires<1||c.wires>31)throw Error('CONFIG');return c;
}
async function sealOld(id,payload,password){
 const pass=strict(password,100000);if(!pass.length)throw Error('KEY');
 const salt=crypto.getRandomValues(new Uint8Array(16)),h=0x80|id,domain=utf8.encode('ParsPack-v2-GCM96'),kdf=new Uint8Array(domain.length+16);kdf.set(domain);kdf.set(salt,domain.length);
 try{const material=await crypto.subtle.importKey('raw',pass,'PBKDF2',false,['deriveKey']);const key=await crypto.subtle.deriveKey({name:'PBKDF2',hash:'SHA-256',salt:kdf,iterations:600000},material,{name:'AES-GCM',length:256},false,['encrypt']);const ct=new Uint8Array(await crypto.subtle.encrypt({name:'AES-GCM',iv:salt.slice(0,12),additionalData:Uint8Array.of(h),tagLength:96},key,payload));const frame=new Uint8Array(17+ct.length);frame[0]=h;frame.set(salt,1);frame.set(ct,17);return frame;}finally{pass.fill(0);}
}
export async function encodeMessage(rpc,source,password,secure,options){
 const c=config(options),raw=strict(source,100000);if(typeof secure!=='boolean'||typeof password!=='string')throw Error('INVALID');if(secure&&!password)throw Error('KEY');if(secure)strict(password,100000);else if(password)throw Error('MODE');
 const start=performance.now();
 const p=await call(rpc,['plan',b64(raw),secure?'1':'0',c.mode,c.goal,c.methods,c.wires,c.target,c.family,...rates(c)].join('\t'),18);
 const [id,wire,payloadBytes,frameBytes,chars,segments,cost,inputBytes]=[numeric(p[0]),p[1],...p.slice(2,8).map(numeric)];
 const payload=bytes(p[8]);if(id>41||payload.length!==payloadBytes||inputBytes!==raw.length)throw Error('ENGINE');const before=stat(p.slice(10));let frame=new Uint8Array(),body;
 try{
  if(secure){if(c.target===50){body=new Uint8Array(payload.length+1);body[0]=id;body.set(payload,1);frame=await sealF1(body,password);}else frame=await sealOld(id,payload,password);}
  const w=await call(rpc,['wrap',id,wire,c.target,secure?'1':'0',p[8],b64(frame),...rates(c)].join('\t'),9);
  const out=text.decode(bytes(w[0])),after=stat(w.slice(1));if(after.chars!==chars||after.segments!==segments||after.cost!==cost)throw Error('ENGINE');
  const recovered=await decodeMessage(rpc,out,secure?password:'',secure?'protected':'plain');if(recovered.text!==source||recovered.authenticated!==secure)throw Error('ENGINE');
  return {text:out,method:id,methodName:p[9],wire,inputBytes,payloadBytes,frameBytes,before,after,secure,target:c.target,elapsed:Math.round(performance.now()-start)};
 }finally{raw.fill(0);payload.fill(0);frame.fill(0);if(body)body.fill(0);}
}
