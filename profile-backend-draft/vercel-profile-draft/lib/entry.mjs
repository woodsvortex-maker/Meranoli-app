// PRIVATE BETA DRAFT ONLY. Never log environment variables or authentication tokens.
import {initializeApp,cert,getApps} from 'firebase-admin/app';
import {getAuth} from 'firebase-admin/auth';
import {createProfileHandler} from './profile-service.mjs';
import {createAccountDeletionHandler} from './account-deletion.mjs';
import {makeFirebaseAdminVerifier} from './firebase-admin-verifier.mjs';
import {makeStorageAdapter} from './storage-adapter.mjs';
import {makePrivateAvatarDb} from './private-avatar-db.mjs';
import {makeRpc} from './rpc-adapter.mjs';
let handler;
function makeHandler(){
 const {MERANOLI_FIREBASE_ADMIN_JSON:raw,MERANOLI_SUPABASE_URL:url,MERANOLI_SUPABASE_SERVER_KEY:key}=process.env;
 if(!raw||!key||url!=='https://locbdzzjirwssokdebce.supabase.co')throw Error('missing config');
 const credential=JSON.parse(raw);
 if(credential.project_id!=='meranoli-beta'||credential.client_email!=='meranoli-beta-profile-verifier@meranoli-beta.iam.gserviceaccount.com')throw Error('wrong config');
 const app=getApps().find(a=>a.name==='meranoli-beta')||initializeApp({credential:cert(credential),projectId:'meranoli-beta'},'meranoli-beta');
 const verify=makeFirebaseAdminVerifier(getAuth(app));
 const rpc=makeRpc({url,key});
 const legacyStorage=makeStorageAdapter({url,key});
 const avatarDb=makePrivateAvatarDb(rpc);
 const globalBudget=()=>rpc('beta_profile_consume_global_budget',{});
 const profiles=createProfileHandler({verify,globalBudget,usernameAction:(uid,action,username)=>rpc('beta_username_action',{p_uid:uid,p_action:action,p_username:username}),avatarBudget:uid=>rpc('beta_avatar_consume_budget',{p_uid:uid}),...avatarDb,allowAvatarUploads:process.env.MERANOLI_PRIVATE_PHOTOS==='enabled'});
 const account=createAccountDeletionHandler({verifyRecent:makeFirebaseAdminVerifier(getAuth(app),'meranoli-beta',300,()=>Date.now(),false),globalBudget,beginDeletion:uid=>rpc('beta_begin_account_deletion',{p_uid:uid}),deleteAvatar:legacyStorage.deleteAvatar});
 return req=>new URL(req.url).pathname==='/api/account'?account(req):profiles(req);
}
export async function handle(req){try{handler??=makeHandler();return await handler(req)}catch{return Response.json({error:'temporarily_unavailable'},{status:503,headers:{'Cache-Control':'no-store'}})}}
