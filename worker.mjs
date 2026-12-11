import {rpc} from './engine.js';
import {decodeMessage,inspectMessage} from './decoder.mjs';
import {encodeMessage,estimate,b64,bytes} from './encoder.mjs';
import {deflateRaw} from './pako.mjs';
// TeaVM Java calls this only in the worker. No network or browser storage.
globalThis.msgfoldDeflateRaw=(raw,dict)=>b64(deflateRaw(bytes(raw),{level:9,...(dict?{dictionary:bytes(dict)}:{})}));
let busy=false;
self.onmessage=async({data})=>{
  if(!data||!Number.isSafeInteger(data.id)||busy)return;
  busy=true;
  try{
    const result=data.action==='inspect'?await inspectMessage(rpc,data.wire):data.action==='encode'?await encodeMessage(rpc,data.source,data.password,data.secure,data.config):data.action==='stats'?await estimate(rpc,data.source,data.config):await decodeMessage(rpc,data.wire,data.password,data.mode);
    let stats;
    if(data.config&&['inspect','decode',undefined].includes(data.action)&&typeof data.wire==='string'){try{stats={before:await estimate(rpc,data.wire,data.config)};if(data.action!=='inspect')stats.after=await estimate(rpc,result.text,data.config);}catch{/* statistics do not override a successful decode */}}
    self.postMessage({id:data.id,ok:true,result,stats});
  }catch(e){const code=['INVALID','KEY','AUTH','MODE','ENGINE','CONFIG'].includes(e?.message)?e.message:'INVALID';self.postMessage({id:data.id,ok:false,code});}
  finally{busy=false;}
};
self.postMessage({ready:true});
