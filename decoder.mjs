import {openProtected,isModernProtected} from './receive-crypto.mjs';
const utf8=new TextEncoder();
const text=new TextDecoder('utf-8',{fatal:true,ignoreBOM:true});
function strictString(s){
  if(typeof s!=='string')throw Error('INVALID');
  for(let i=0;i<s.length;i++){const c=s.charCodeAt(i);if(c>=0xd800&&c<=0xdbff){const d=s.charCodeAt(++i);if(!(d>=0xdc00&&d<=0xdfff))throw Error('INVALID');}else if(c>=0xdc00&&c<=0xdfff)throw Error('INVALID');}
  return s;
}
function b64(a){let s='';for(let i=0;i<a.length;i+=8192)s+=String.fromCharCode(...a.subarray(i,i+8192));return btoa(s);}
function bytes(s){return Uint8Array.from(atob(s),c=>c.charCodeAt(0));}
async function call(rpc,row,n){const result=await rpc(row);if(typeof result!=='string')throw Error('ENGINE');const a=result.split('\t');if(a[0]!=='OK'||a.length!==n+1)throw Error('INVALID');return a.slice(1);}
// Inspect the decoded wire header, not its visible prefix. No plaintext is released
// and no password derivation is performed during inspection.
async function readFrame(rpc,wire){
  if(typeof wire!=='string'||wire.length>161000||!wire.trim())throw Error('INVALID');
  const [flag,raw]=await call(rpc,'inspect\t'+b64(utf8.encode(strictString(wire))),2);
  if(flag!=='0'&&flag!=='1')throw Error('ENGINE');
  const frame=bytes(raw),legacy=flag==='1';
  if(!frame.length||frame.length>100040)throw Error('INVALID');
  return {frame,raw,legacy};
}
function classify(frame,legacy){
  const h=frame[0];
  // Old Persian Base32 0x20..0x2b headers overlap unauthenticated formats.
  // Never guess or try plaintext automatically for these messages.
  if(legacy&&h>=0x20&&h<=0x2b)return 'ambiguous';
  if(isModernProtected(h)||(legacy&&h>=0x10&&h<=0x13))return 'protected';
  if(h===0xf0||h===0x40||h===0x41||(h>=0x20&&h<=0x2f)||(h>=0x30&&h<=0x3b)||(h>=0x4c&&h<=0x4f)||(h>=0x60&&h<=0x67))return 'plain';
  throw Error('INVALID');
}
export async function inspectMessage(rpc,wire){
  const {frame,legacy}=await readFrame(rpc,wire);
  try{return {kind:classify(frame,legacy),modern:frame[0]===0xf1||frame[0]===0xf0};}
  finally{frame.fill(0);}
}
/** Caller must explicitly request authenticated mode; no auth-failure downgrade. */
export async function decodeMessage(rpc,wire,password='',mode='plain'){
  if(!['plain','protected'].includes(mode)||typeof password!=='string'||password.length>100000)throw Error('INVALID');
  if(mode==='plain'&&password.length)throw Error('MODE');
  if(mode==='protected'&&!password.length)throw Error('KEY');
  const {frame,raw,legacy}=await readFrame(rpc,wire);
  try {
    if(mode==='plain'){
      if(isModernProtected(frame[0])||(legacy&&frame[0]<0x20))throw Error('KEY');
      const [encoded]=await call(rpc,'plain\t'+raw,1);
      return {text:text.decode(bytes(encoded)),authenticated:false,ambiguous:legacy};
    }
    let payload;
    try{payload=await openProtected(frame,password,legacy);}catch{throw Error('AUTH');}
    try{
      const [encoded]=await call(rpc,`${payload.suite}\t${payload.id}\t${b64(payload.data)}`,1);
      return {text:text.decode(bytes(encoded)),authenticated:true,ambiguous:false,legacy:frame[0]!==0xf1};
    }finally{payload.data.fill(0);}
  }finally{frame.fill(0);}
}
