// DRAFT ONLY: Not deployed, not production-ready.
// Requires the actual Supabase/Deno runtime bundle and a non-bypassable abuse-control perimeter.
import { initializeApp, cert } from 'npm:firebase-admin@14.5.1/app';
import { getAuth } from 'npm:firebase-admin@14.5.1/auth';
import { makeFirebaseAdminVerifier } from './firebase-admin-verifier.mjs';
import { createProfileHandler } from './profile-service.mjs';

const raw=Deno.env.get('MERANOLI_FIREBASE_ADMIN_JSON');
const projectId=Deno.env.get('MERANOLI_FIREBASE_PROJECT_ID');
const verifierEmail=Deno.env.get('MERANOLI_FIREBASE_VERIFIER_EMAIL');
const rawSupabaseUrl=Deno.env.get('SUPABASE_URL');
const serviceRole=Deno.env.get('SUPABASE_SERVICE_ROLE_KEY');
if(!raw||!projectId||!verifierEmail||!rawSupabaseUrl||!serviceRole)throw Error('Missing server configuration');
const parsedUrl=new URL(rawSupabaseUrl);
if(parsedUrl.protocol!=='https:'||!parsedUrl.hostname.endsWith('.supabase.co')||parsedUrl.username||parsedUrl.password||parsedUrl.search||parsedUrl.hash||(parsedUrl.pathname!=='/'&&parsedUrl.pathname!==''))throw Error('Invalid Supabase URL');
const supabaseUrl=parsedUrl.origin;
const secret=JSON.parse(raw);
if(secret.project_id!==projectId||secret.client_email!==verifierEmail)throw Error('Wrong Firebase project or service identity');
const app=initializeApp({credential:cert(secret),projectId});
const verify=makeFirebaseAdminVerifier(getAuth(app),projectId);
const headers={'apikey':serviceRole,'Authorization':`Bearer ${serviceRole}`};
async function rpc(fn:string,body:unknown){
 const res=await fetch(`${supabaseUrl}/rest/v1/rpc/${fn}`,{method:'POST',headers:{...headers,'Content-Type':'application/json'},body:JSON.stringify(body),signal:AbortSignal.timeout(8000)});
 if(!res.ok)throw Error('database failure');return await res.json();
}
const usernameAction=(uid:string,action:string,username:string|null)=>rpc('beta_username_action',{p_uid:uid,p_action:action,p_username:username});
const avatarBudget=(uid:string)=>rpc('beta_avatar_consume_budget',{p_uid:uid});
const globalBudget=()=>rpc('beta_profile_consume_global_budget',{});
const putAvatar=async(path:string,bytes:Uint8Array)=>{
 const response=await fetch(`${supabaseUrl}/storage/v1/object/meranoli-beta-avatars-private/${path}`,{method:'POST',headers:{...headers,'Content-Type':'image/jpeg','x-upsert':'true'},body:bytes,signal:AbortSignal.timeout(15000)});
 if(!response.ok)throw Error('storage failure');
};
// Draft own-avatar adapters, not live-tested. Only accept keys derived by the handler.
const bucket='meranoli-beta-avatars-private';
const getAvatar=async(path:string):Promise<Uint8Array|null>=>{
 const response=await fetch(`${supabaseUrl}/storage/v1/object/authenticated/${bucket}/${path}`,{headers,signal:AbortSignal.timeout(15000)});
 if(response.status===404)return null;
 if(!response.ok||!(response.headers.get('content-type')||'').toLowerCase().startsWith('image/jpeg'))throw Error('storage failure');
 if(!response.body)throw Error('empty storage response');
 const reader=response.body.getReader();const chunks:Uint8Array[]=[];let size=0;
 try{while(true){const {done,value}=await reader.read();if(done)break;size+=value.length;if(size>524288){await reader.cancel();throw Error('oversized storage response');}chunks.push(value)}}finally{reader.releaseLock()}
 const out=new Uint8Array(size);let offset=0;for(const chunk of chunks){out.set(chunk,offset);offset+=chunk.length}return out;
};
const deleteAvatar=async(path:string)=>{
 const response=await fetch(`${supabaseUrl}/storage/v1/object/${bucket}`,{method:'DELETE',headers:{...headers,'content-type':'application/json'},body:JSON.stringify({prefixes:[path]}),signal:AbortSignal.timeout(15000)});
 if(!response.ok)throw Error('storage failure');
};
Deno.serve(createProfileHandler({verify,globalBudget,usernameAction,avatarBudget,putAvatar,getAvatar,deleteAvatar}));
