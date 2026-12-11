// Exact receive-only legacy suites, ported from the frozen Java Codec/LegacyCodec.
// This diagnostic module deliberately never falls back to plaintext on auth failure.
import {openF1} from './webcrypto.mjs';
const utf8=new TextEncoder();
const ascii=s=>utf8.encode(s);
function concat(a,b){const out=new Uint8Array(a.length+b.length);out.set(a);out.set(b,a.length);return out;}
function passwordBytes(s){
  if(typeof s!=='string'||!s.length)throw Error('Password required');
  // Valid Unicode passwords are interoperable with Java PBKDF2; reject malformed UTF-16.
  for(let i=0;i<s.length;i++){let c=s.charCodeAt(i);if(c>=0xd800&&c<=0xdbff){let d=s.charCodeAt(++i);if(!(d>=0xdc00&&d<=0xdfff))throw Error('Invalid Unicode');}else if(c>=0xdc00&&c<=0xdfff)throw Error('Invalid Unicode');}
  return utf8.encode(s);
}
function rawKey(s){
  // Java String.trim and URL-safe Base64 decoder (16-byte keys, optional ==).
  if(typeof s!=='string')throw Error('Legacy key required');
  s=s.replace(/^[\x00-\x20]+|[\x00-\x20]+$/g,'');
  if(!/^[A-Za-z0-9_-]{22}(?:==)?$/.test(s))throw Error('Legacy key required');
  return Uint8Array.from(atob(s.replace(/-/g,'+').replace(/_/g,'/')),c=>c.charCodeAt(0));
}
async function hmac(key,bytes){const k=await crypto.subtle.importKey('raw',key,{name:'HMAC',hash:'SHA-256'},false,['sign']);return new Uint8Array(await crypto.subtle.sign('HMAC',k,bytes));}
async function derive(key,label){const prk=await hmac(ascii('ParsPack-v2-HKDF'),key);try{return await hmac(prk,ascii(label+'\x01'));}finally{prk.fill(0);}}
async function gcm(key,frame,iv,tagLength,offset){return new Uint8Array(await crypto.subtle.decrypt({name:'AES-GCM',iv,tagLength,additionalData:frame.slice(0,1)},key,frame.slice(offset)));}
export function isModernProtected(h){return h===0xf1||(h&0xf0)===0x50||(h>=0x80&&h<0xaa);}
export async function openProtected(frame,password,legacy){
  if(!(frame instanceof Uint8Array)||frame.length<1||frame.length>100040)throw Error('Invalid frame');
  const h=frame[0];
  if(legacy){
    const key=rawKey(password);let data;
    try{
      if(h>=0x10&&h<=0x13&&frame.length>=25){
        const aes=await crypto.subtle.importKey('raw',key,'AES-GCM',false,['decrypt']);
        data=await gcm(aes,frame,frame.slice(1,13),96,13);
      }else if(h>=0x20&&h<=0x2b&&frame.length>=21){
        const body=frame.slice(0,-8),tag=frame.slice(-8),macKey=await derive(key,'authentication');let mac;
        try{mac=await hmac(macKey,body);let diff=0;for(let i=0;i<8;i++)diff|=mac[i]^tag[i];if(diff!==0)throw Error('Authentication failed');}finally{macKey.fill(0);if(mac)mac.fill(0);}
        const full=await derive(key,'encryption');
        try{const aes=await crypto.subtle.importKey('raw',full.slice(0,16),'AES-CTR',false,['decrypt']);const counter=new Uint8Array(16);counter.set(frame.slice(1,13));data=new Uint8Array(await crypto.subtle.decrypt({name:'AES-CTR',counter,length:128},aes,body.slice(13)));}finally{full.fill(0);}
      }else throw Error('Unsupported legacy format');
      if(data.length>100000)throw Error('Payload too large');
      return {suite:'legacy',id:h&15,data};
    }finally{key.fill(0);}
  }
  if(h===0xf1){
    const body=await openF1(frame,password);
    try{if(body.length<1||body.length>100001||body[0]>41)throw Error('Invalid authenticated codec');return {suite:'modern',id:body[0],data:body.slice(1)};}finally{body.fill(0);}
  }
  if(!isModernProtected(h))throw Error('Message is not authenticated');
  const compact=(h&0x80)!==0, min=compact?29:33;
  if(frame.length<min)throw Error('Truncated protected frame');
  const p=passwordBytes(password),salt=frame.slice(1,17);let data;
  try{const material=await crypto.subtle.importKey('raw',p,'PBKDF2',false,['deriveKey']);const aes=await crypto.subtle.deriveKey({name:'PBKDF2',hash:'SHA-256',salt:compact?concat(ascii('ParsPack-v2-GCM96'),salt):salt,iterations:600000},material,{name:'AES-GCM',length:256},false,['decrypt']);data=await gcm(aes,frame,frame.slice(1,13),compact?96:128,17);}finally{p.fill(0);}
  if(data.length>100000)throw Error('Payload too large');return {suite:'modern',id:compact?h-0x80:h&15,data};
}
