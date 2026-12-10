// PRIVATE BETA DRAFT. This handler must be behind a tested abuse-control perimeter.
// Firebase Admin identity, Postgres RPC and storage adapters are injected on the server.
// Not deployed; never ship privileged credentials to clients.
import {optimizeAvatar} from './avatar-jpeg.mjs';
const MAX=512*1024;
const USERNAME_RE=/^[A-Za-z0-9_.]{1,30}$/;
const RESERVED=new Set(['admin','administrator','root','support','help','meranoli','official','moderator','mod','staff','system','security','null','undefined','api','www']);
const json=(obj,status=200,extra={})=>new Response(JSON.stringify(obj),{status,headers:{'Content-Type':'application/json','Cache-Control':'no-store',...extra}});
async function bounded(req,max){
 if(!req.body)throw Error('empty');let n=0,chunks=[];const r=req.body.getReader();
 try{while(true){const {done,value}=await r.read();if(done)break;n+=value.length;if(n>max){await r.cancel();throw Error('too_large');}chunks.push(value);}}finally{r.releaseLock();}
 const out=new Uint8Array(n);let off=0;for(const c of chunks){out.set(c,off);off+=c.length;}return out;
}
export function createProfileHandler({verify,globalBudget,usernameAction,avatarBudget,putAvatar,getAvatar,deleteAvatar,optimizer=optimizeAvatar}){
 return async function(req){
  const path=new URL(req.url).pathname.split('/').filter(Boolean).pop();
  if(!['username','avatar'].includes(path))return json({error:'not_found'},404);
  if((path==='username'&&req.method!=='POST')||(path==='avatar'&&!['POST','GET','DELETE'].includes(req.method)))return json({error:'method_not_allowed'},405);
  const authorization=req.headers.get('authorization')||'';
  // Shape check only: three base64url segments, bounded length. Unauthenticated noise must not reach the shared budget.
  if(!/^Bearer [A-Za-z0-9_-]{8,4096}\.[A-Za-z0-9_-]{8,4096}\.[A-Za-z0-9_-]{8,4096}$/.test(authorization))return json({error:'unauthorized'},401);
  // Verify identity BEFORE consuming the global budget, so anonymous requests cannot exhaust it for real users.
  let uid;try{uid=await verify(authorization.slice(7));}catch{return json({error:'unauthorized'},401);}
  let global;try{global=await globalBudget();}catch{return json({error:'temporarily_unavailable'},503);}
  if(global?.status==='rate_limited')return json({error:'rate_limited'},429,{'Retry-After':String(Math.max(1,Number(global.retry_after_seconds)||1))});
  if(global?.status!=='allowed')return json({error:'temporarily_unavailable'},503);
  if(path==='username'){
   if(!/^application\/json(?:\s*;|$)/i.test(req.headers.get('content-type')||''))return json({error:'invalid_content_type'},415);
   let body;try{body=JSON.parse(new TextDecoder('utf-8',{fatal:true}).decode(await bounded(req,2048)));}catch{return json({error:'invalid_request'},400);}
   if(!body||typeof body!=='object'||Array.isArray(body)||!['own','availability','claim'].includes(body.action)||Object.keys(body).some(k=>!['action','username'].includes(k))||
     (body.action!=='own'&&(typeof body.username!=='string'||body.username.length>128)))return json({error:'invalid_request'},400);
   // Username rule (decided 2026-11): 1-30 characters; letters, numbers, periods and underscores. Same rule as the Android client and the live database.
   if(body.action!=='own'&&!USERNAME_RE.test(body.username))return json({status:'invalid_username'},400);
   // Reserved names are reported exactly like a taken name, so nothing about the list is revealed.
   if(body.action!=='own'&&RESERVED.has(String(body.username).toLowerCase()))return json({status:'unavailable'},200);
   let result;try{result=await usernameAction(uid,body.action,body.action==='own'?null:body.username);}catch{return json({error:'temporarily_unavailable'},503);}
   if(result?.status==='rate_limited')return json(result,429,{'Retry-After':String(Math.max(1,Number(result.retry_after_seconds)||1))});
   if(!['ok','available','unavailable','owned','claimed','already_set','invalid_username'].includes(result?.status))return json({error:'temporarily_unavailable'},503);
   return json(result,result.status==='invalid_username'?400:200);
  }
  if(path==='avatar'){
   if(req.method==='POST'&&(req.headers.get('content-type')||'').toLowerCase()!=='image/jpeg')return json({error:'invalid_content_type'},415);
   let profile;try{profile=await usernameAction(uid,'own',null);}catch{return json({error:'temporarily_unavailable'},503);}
   if(profile?.status==='rate_limited')return json({error:'rate_limited'},429);
   if(profile?.status!=='ok')return json({error:'temporarily_unavailable'},503);
   if(!profile.username)return json({error:'username_required'},409);
   // Only the verified user's derived key is ever used, including for reads/deletion.
   const digest=await crypto.subtle.digest('SHA-256',new TextEncoder().encode(uid));
   const key=Array.from(new Uint8Array(digest),b=>b.toString(16).padStart(2,'0')).join('')+'/avatar.jpg';
   if(req.method==='GET'){
    try{
     const data=await getAvatar(key);
     if(data===null)return json({error:'not_found'},404);
     if(!(data instanceof Uint8Array)||data.length===0||data.length>MAX)return json({error:'temporarily_unavailable'},503);
     return new Response(data,{status:200,headers:{'Content-Type':'image/jpeg','Cache-Control':'private, no-store','X-Content-Type-Options':'nosniff'}});
    }catch{return json({error:'temporarily_unavailable'},503);}
   }
   let limit;try{limit=await avatarBudget(uid);}catch{return json({error:'temporarily_unavailable'},503);}
   if(limit?.status==='rate_limited')return json({error:'rate_limited'},429,{'Retry-After':String(Math.max(1,Number(limit.retry_after_seconds)||1))});
   if(limit?.status!=='allowed')return json({error:'temporarily_unavailable'},503);
   if(req.method==='DELETE'){try{await deleteAvatar(key);return json({status:'deleted'});}catch{return json({error:'temporarily_unavailable'},503);}}
   let bytes;try{bytes=await bounded(req,MAX);bytes=optimizer(bytes);}catch{return json({error:'invalid_image'},400);}
   try{await putAvatar(key,bytes);}catch{return json({error:'temporarily_unavailable'},503);}
   return json({status:'uploaded'});
  }
  return json({error:'not_found'},404);
 };
}
