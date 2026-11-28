// PRIVATE BUILD-TIME CHECK ONLY. No secrets, user data or upstream error bodies are printed.
// Uses a random nonexistent UID/object; consumes one global-budget slot and makes no profile/object writes.
import {initializeApp,cert} from 'firebase-admin/app';
import {getAuth} from 'firebase-admin/auth';
import {randomBytes,createHash} from 'node:crypto';
import {makeRpc} from './lib/rpc-adapter.mjs';
import {makeStorageAdapter} from './lib/storage-adapter.mjs';
async function run(){
 const {MERANOLI_FIREBASE_ADMIN_JSON:raw,MERANOLI_SUPABASE_URL:url,MERANOLI_SUPABASE_SERVER_KEY:key}=process.env;
 if(!raw||!key||url!=='https://locbdzzjirwssokdebce.supabase.co') throw Error('config');
 const cred=JSON.parse(raw);
 if(cred.project_id!=='meranoli-beta'||cred.client_email!=='meranoli-beta-profile-verifier@meranoli-beta.iam.gserviceaccount.com')throw Error('identity');
 const auth=getAuth(initializeApp({credential:cert(cred),projectId:'meranoli-beta'},'meranoli-build-check'));
 const uid='buildcheck-'+randomBytes(16).toString('hex');
 let missing=false;
 try{await auth.getUser(uid)}catch(e){if(e?.code==='auth/user-not-found')missing=true;}
 if(!missing)throw Error('firebase');
 const rpc=makeRpc({url,key});
 const budget=await rpc('beta_profile_consume_global_budget',{});
 if(budget?.status!=='allowed')throw Error('rpc');
 const storage=makeStorageAdapter({url,key});
 const path=createHash('sha256').update(uid).digest('hex')+'/avatar.jpg';
 if((await storage.getAvatar(path))!==null)throw Error('storage');
 console.log('Private configuration check passed: Firebase Admin user lookup, Supabase server RPC and private Storage missing-object access.');
}
run().catch(()=>{console.error('Private configuration check failed; no credential or upstream details logged.');process.exitCode=1});
