// PRIVATE BETA DRAFT ONLY. Never log environment variables or authentication tokens.
import {initializeApp,cert,getApps} from 'firebase-admin/app';
import {getAuth} from 'firebase-admin/auth';
import {createProfileHandler} from './profile-service.mjs';
import {makeFirebaseAdminVerifier} from './firebase-admin-verifier.mjs';
import {makeStorageAdapter} from './storage-adapter.mjs';
let handler;
function makeHandler(){
 const {MERANOLI_FIREBASE_ADMIN_JSON:raw,MERANOLI_SUPABASE_URL:url,MERANOLI_SUPABASE_SERVER_KEY:key}=process.env;
 if(!raw||!key||url!=='https://locbdzzjirwssokdebce.supabase.co')throw Error('missing config');
 const credential=JSON.parse(raw);
 if(credential.project_id!=='meranoli-beta'||credential.client_email!=='meranoli-beta-profile-verifier@meranoli-beta.iam.gserviceaccount.com')throw Error('wrong config');
 const app=getApps().find(a=>a.name==='meranoli-beta')||initializeApp({credential:cert(credential),projectId:'meranoli-beta'},'meranoli-beta');
 const verify=makeFirebaseAdminVerifier(getAuth(app));
 const headers={apikey:key,Authorization:`Bearer ${key}`};
 async function rpc(fn,body){const res=await fetch(`${url}/rest/v1/rpc/${fn}`,{method:'POST',headers:{...headers,'Content-Type':'application/json'},body:JSON.stringify(body),signal:AbortSignal.timeout(8000)});if(!res.ok)throw Error('database failure');return res.json()}
 const {putAvatar,getAvatar,deleteAvatar}=makeStorageAdapter({url,key});
 return createProfileHandler({verify,globalBudget:()=>rpc('beta_profile_consume_global_budget',{}),usernameAction:(uid,action,username)=>rpc('beta_username_action',{p_uid:uid,p_action:action,p_username:username}),avatarBudget:uid=>rpc('beta_avatar_consume_budget',{p_uid:uid}),putAvatar,getAvatar,deleteAvatar});
}
export async function handle(req){try{handler??=makeHandler();return await handler(req)}catch{return Response.json({error:'temporarily_unavailable'},{status:503,headers:{'Cache-Control':'no-store'}})}}
