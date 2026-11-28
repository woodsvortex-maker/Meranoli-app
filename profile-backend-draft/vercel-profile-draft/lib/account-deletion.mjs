// DRAFT ONLY. Removes the Beta profile and own private avatar, not Firebase Auth.
// The client must delete its Firebase user only after this endpoint succeeds. A
// retry is required after a partial failure. Do not enable photos until the
// in-flight upload/deletion race and durable reconciliation have been solved.
const reply=(body,status)=>Response.json(body,{status,headers:{'Cache-Control':'no-store'}});
async function hasBody(req){
 if(!req.body)return false;
 const r=req.body.getReader();try{while(true){const {done,value}=await r.read();if(done)return false;if(value?.length){try{await r.cancel()}catch{}return true}}}finally{r.releaseLock()}
}
export function createAccountDeletionHandler({verifyRecent,globalBudget,beginDeletion,deleteAvatar}){
 return async function(req){
  if(new URL(req.url).pathname!=='/api/account')return reply({error:'not_found'},404);
  if(req.method!=='DELETE')return reply({error:'method_not_allowed'},405);
  const authorization=req.headers.get('authorization')||'';
  if(!/^Bearer [A-Za-z0-9_.-]{10,8192}$/.test(authorization))return reply({error:'unauthorized'},401);
  try{if(await hasBody(req))return reply({error:'invalid_request'},400)}catch{return reply({error:'invalid_request'},400)}
  let global;try{global=await globalBudget()}catch{return reply({error:'temporarily_unavailable'},503)}
  if(global?.status==='rate_limited')return reply({error:'rate_limited'},429);
  if(global?.status!=='allowed')return reply({error:'temporarily_unavailable'},503);
  let uid;try{uid=await verifyRecent(authorization.slice(7));}catch(e){return e?.message==='reauthentication_required'?reply({error:'reauthentication_required'},403):reply({error:'unauthorized'},401)}
  try{
   const r=await beginDeletion(uid);if(r?.status!=='deletion_started')throw Error('database_failure');
   const digest=await crypto.subtle.digest('SHA-256',new TextEncoder().encode(uid));
   const key=Array.from(new Uint8Array(digest),b=>b.toString(16).padStart(2,'0')).join('')+'/avatar.jpg';
   await deleteAvatar(key);
   return reply({status:'profile_data_deleted'},200);
  }catch{return reply({error:'deletion_incomplete_retry'},503)}
 }
}
