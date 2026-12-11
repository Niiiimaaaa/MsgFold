import {rpc} from './engine.js';
import {decodeMessage,inspectMessage} from './decoder.mjs';
let busy=false;
self.onmessage=async({data})=>{
  if(!data||!Number.isSafeInteger(data.id)||busy)return;
  busy=true;
  try{const result=data.action==='inspect'?await inspectMessage(rpc,data.wire):await decodeMessage(rpc,data.wire,data.password,data.mode);self.postMessage({id:data.id,ok:true,result});}
  catch(e){const code=['INVALID','KEY','AUTH','MODE','ENGINE'].includes(e?.message)?e.message:'INVALID';self.postMessage({id:data.id,ok:false,code});}
  finally{busy=false;}
};
self.postMessage({ready:true});
