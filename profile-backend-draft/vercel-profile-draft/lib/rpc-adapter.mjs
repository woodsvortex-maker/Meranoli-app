// Privileged server RPC adapter: strict endpoint, allowlist, no redirects, bounded result.
import {serverKeyHeaders} from './storage-adapter.mjs';
const allowed=new Set(['beta_profile_consume_global_budget','beta_username_action','beta_avatar_consume_budget','beta_begin_account_deletion','beta_avatar_read','beta_avatar_write','beta_avatar_delete']);
async function smallBody(response,max=8192){
 if(!response.body)throw Error('empty_rpc_response');
 const reader=response.body.getReader(), chunks=[];let n=0;
 try{while(true){const {done,value}=await reader.read();if(done)break;n+=value.length;if(n>max){await reader.cancel();throw Error('oversized_rpc_response');}chunks.push(value);}}finally{reader.releaseLock();}
 const bytes=new Uint8Array(n);let at=0;for(const chunk of chunks){bytes.set(chunk,at);at+=chunk.length;}
 return JSON.parse(new TextDecoder('utf-8',{fatal:true}).decode(bytes));
}
export function makeRpc({url,key,fetchImpl=fetch}){
 if(url!=='https://locbdzzjirwssokdebce.supabase.co')throw Error('invalid_rpc_configuration');
 const headers=serverKeyHeaders(key);
 return async function rpc(fn,body){
  if(!allowed.has(fn)||!body||typeof body!=='object'||Array.isArray(body))throw Error('invalid_rpc_request');
  const res=await fetchImpl(`${url}/rest/v1/rpc/${fn}`,{method:'POST',redirect:'error',headers:{...headers,'Content-Type':'application/json'},body:JSON.stringify(body),signal:AbortSignal.timeout(8000)});
  if(!res.ok||!/^application\/json(?:\s*;|$)/i.test(res.headers.get('content-type')||''))throw Error('database_failure');
  const result=await smallBody(res,fn==='beta_avatar_read'?360000:8192);if(!result||typeof result!=='object'||Array.isArray(result))throw Error('invalid_rpc_response');return result;
 };
}
