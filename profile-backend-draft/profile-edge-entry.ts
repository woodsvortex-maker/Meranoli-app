// DRAFT ONLY: Not deployed, not production-ready.
// Requires the actual Supabase/Deno runtime bundle and a non-bypassable abuse-control perimeter.
import { initializeApp, cert } from 'npm:firebase-admin@13.5.0/app';
import { getAuth } from 'npm:firebase-admin@13.5.0/auth';
import { makeFirebaseAdminVerifier } from './firebase-admin-verifier.mjs';
import { createProfileHandler } from './profile-service.mjs';
import { makeStorageAdapter } from './storage-adapter.mjs';

const raw=Deno.env.get('MERANOLI_FIREBASE_ADMIN_JSON');
const supabaseUrl=Deno.env.get('SUPABASE_URL');
const serviceRole=Deno.env.get('SUPABASE_SERVICE_ROLE_KEY');
if(!raw||!supabaseUrl||!serviceRole)throw Error('Missing server configuration');
const secret=JSON.parse(raw);
if(secret.project_id!=='meranoli-beta'||secret.client_email!=='meranoli-beta-profile-verifier@meranoli-beta.iam.gserviceaccount.com')throw Error('Wrong Firebase project or service identity');
const app=initializeApp({credential:cert(secret),projectId:'meranoli-beta'});
const verify=makeFirebaseAdminVerifier(getAuth(app));
const headers={'apikey':serviceRole,'Authorization':`Bearer ${serviceRole}`};
async function rpc(fn:string,body:unknown){
 const res=await fetch(`${supabaseUrl}/rest/v1/rpc/${fn}`,{method:'POST',redirect:'error',headers:{...headers,'Content-Type':'application/json'},body:JSON.stringify(body),signal:AbortSignal.timeout(8000)});
 if(!res.ok)throw Error('database failure');return await res.json();
}
const usernameAction=(uid:string,action:string,username:string|null)=>rpc('beta_username_action',{p_uid:uid,p_action:action,p_username:username});
const avatarBudget=(uid:string)=>rpc('beta_avatar_consume_budget',{p_uid:uid});
const globalBudget=()=>rpc('beta_profile_consume_global_budget',{});
const {putAvatar,getAvatar,deleteAvatar}=makeStorageAdapter({url:supabaseUrl,key:serviceRole});
Deno.serve(createProfileHandler({verify,globalBudget,usernameAction,avatarBudget,putAvatar,getAvatar,deleteAvatar}));
