// PRIVATE BETA DRAFT ONLY. Never log environment variables or authentication tokens.
import {initializeApp,cert,getApps} from 'firebase-admin/app';
import {getAuth} from 'firebase-admin/auth';
import {createProfileHandler} from './profile-service.mjs';
import {makeFirebaseAdminVerifier} from './firebase-admin-verifier.mjs';
let handler;
function requireEnv(name){const v=process.env[name];if(!v)throw Error('missing config');return v}
function supabaseOrigin(value){
 const u=new URL(value);
 if(u.protocol!=='https:'||!u.hostname.endsWith('.supabase.co')||u.username||u.password||u.search||u.hash||(u.pathname!=='/'&&u.pathname!==''))throw Error('bad supabase url');
 return u.origin;
}
function makeHandler(){
 const raw=requireEnv('MERANOLI_FIREBASE_ADMIN_JSON');
 const url=supabaseOrigin(requireEnv('MERANOLI_SUPABASE_URL'));
 const key=requireEnv('MERANOLI_SUPABASE_SERVER_KEY');
 const projectId=requireEnv('MERANOLI_FIREBASE_PROJECT_ID');
 const verifierEmail=requireEnv('MERANOLI_FIREBASE_VERIFIER_EMAIL');
 const credential=JSON.parse(raw);
 if(credential.project_id!==projectId||credential.client_email!==verifierEmail)throw Error('wrong config');
 const app=getApps().find(a=>a.name==='meranoli-beta')||initializeApp({credential:cert(credential),projectId},'meranoli-beta');
 const verify=makeFirebaseAdminVerifier(getAuth(app),projectId);
 const headers={apikey:key,Authorization:`Bearer ${key}`};
 async function rpc(fn,body){const res=await fetch(`${url}/rest/v1/rpc/${fn}`,{method:'POST',headers:{...headers,'Content-Type':'application/json'},body:JSON.stringify(body),signal:AbortSignal.timeout(8000)});if(!res.ok)throw Error('database failure');return res.json()}
 const bucket='meranoli-beta-avatars-private';
 const putAvatar=async(path,bytes)=>{const r=await fetch(`${url}/storage/v1/object/${bucket}/${path}`,{method:'POST',headers:{...headers,'Content-Type':'image/jpeg','x-upsert':'true'},body:bytes,signal:AbortSignal.timeout(15000)});if(!r.ok)throw Error('storage failure')};
 const getAvatar=async(path)=>{
  const r=await fetch(`${url}/storage/v1/object/authenticated/${bucket}/${path}`,{headers,signal:AbortSignal.timeout(15000)});
  if(r.status===404)return null;if(!r.ok||!(r.headers.get('content-type')||'').toLowerCase().startsWith('image/jpeg')||!r.body)throw Error('storage failure');
  const reader=r.body.getReader(),chunks=[];let n=0;
  try{while(true){const {done,value}=await reader.read();if(done)break;n+=value.length;if(n>524288){await reader.cancel();throw Error('oversized')}chunks.push(value)}}finally{reader.releaseLock()}
  const out=new Uint8Array(n);let at=0;for(const chunk of chunks){out.set(chunk,at);at+=chunk.length}return out;
 };
 const deleteAvatar=async(path)=>{const r=await fetch(`${url}/storage/v1/object/${bucket}`,{method:'DELETE',headers:{...headers,'Content-Type':'application/json'},body:JSON.stringify({prefixes:[path]}),signal:AbortSignal.timeout(15000)});if(!r.ok)throw Error('storage failure')};
 return createProfileHandler({verify,globalBudget:()=>rpc('beta_profile_consume_global_budget',{}),usernameAction:(uid,action,username)=>rpc('beta_username_action',{p_uid:uid,p_action:action,p_username:username}),avatarBudget:uid=>rpc('beta_avatar_consume_budget',{p_uid:uid}),putAvatar,getAvatar,deleteAvatar});
}
export async function handle(req){try{handler??=makeHandler();return await handler(req)}catch{return Response.json({error:'temporarily_unavailable'},{status:503,headers:{'Cache-Control':'no-store'}})}}
