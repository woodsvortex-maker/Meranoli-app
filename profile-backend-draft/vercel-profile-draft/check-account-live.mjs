// Explicit private BUILD-ONLY synthetic account deletion test. Never logs credentials.
// Operator must remove the printed synthetic UID tombstone after confirming cleanup.
import {randomBytes,createHash} from 'node:crypto';
import {readFileSync} from 'node:fs';
import jpeg from 'jpeg-js';
import {initializeApp,cert} from 'firebase-admin/app';
import {getAuth} from 'firebase-admin/auth';
import {makeRpc} from './lib/rpc-adapter.mjs';
import {makeStorageAdapter} from './lib/storage-adapter.mjs';
import {handle} from './lib/entry.mjs';
let stage='init',token,uid,apiKey,rpc,storage,key,auth;const ensure=x=>{if(!x)throw Error('check_failed')};
async function identity(action,body){const r=await fetch(`https://identitytoolkit.googleapis.com/v1/accounts:${action}?key=${encodeURIComponent(apiKey)}`,{method:'POST',headers:{'content-type':'application/json'},body:JSON.stringify(body),signal:AbortSignal.timeout(15000)});ensure(r.ok);return r.json()}
async function main(){
 let raw=process.env.MERANOLI_FIREBASE_ADMIN_JSON, url=process.env.MERANOLI_SUPABASE_URL, secret=process.env.MERANOLI_SUPABASE_SERVER_KEY;ensure(raw&&secret&&url==='https://locbdzzjirwssokdebce.supabase.co');const creds=JSON.parse(raw);ensure(creds.project_id==='meranoli-beta');auth=getAuth(initializeApp({credential:cert(creds),projectId:'meranoli-beta'},'synthetic-account-delete'));
 rpc=makeRpc({url,key:secret});storage=makeStorageAdapter({url,key:secret});const config=JSON.parse(readFileSync('../../android-beta/Meranoli-Beta-Welcome-0.15-source/app/google-services.json','utf8'));ensure(config.project_info.project_id==='meranoli-beta');apiKey=config.client[0].api_key[0].current_key;
 stage='signup';const acct=await identity('signUp',{email:'arena-delete-'+randomBytes(12).toString('hex')+'@example.com',password:'T!'+randomBytes(18).toString('hex'),returnSecureToken:true});token=acct.idToken;uid=acct.localId;ensure(token&&uid);console.log('Synthetic account deletion cleanup UID: '+uid);key=createHash('sha256').update(uid).digest('hex')+'/avatar.jpg';
 stage='synthetic_data';let claim=await rpc('beta_username_action',{p_uid:uid,p_action:'claim',p_username:'d'+randomBytes(6).toString('hex')});ensure(claim.status==='claimed');const rgba=new Uint8Array(8*8*4).fill(127);for(let i=3;i<rgba.length;i+=4)rgba[i]=255;let photo=new Uint8Array(jpeg.encode({data:rgba,width:8,height:8},80).data);await storage.putAvatar(key,photo);ensure((await storage.getAvatar(key)).length>4);
 stage='delete_profile';const req=()=>new Request('https://local.test/api/account',{method:'DELETE',headers:{authorization:'Bearer '+token}});let res=await handle(req());ensure(res.status===200&&(await res.json()).status==='profile_data_deleted');ensure(await storage.getAvatar(key)===null);
 stage='repeat_delete';res=await handle(req());ensure(res.status===200&&(await res.json()).status==='profile_data_deleted');let blocked=false;try{await rpc('beta_username_action',{p_uid:uid,p_action:'own',p_username:null})}catch{blocked=true}ensure(blocked);
 stage='delete_firebase';await identity('delete',{idToken:token});token=null;let absent=false;try{await auth.getUser(uid)}catch(e){absent=e?.code==='auth/user-not-found'}ensure(absent);stage='complete';console.log('Synthetic real-token deletion passed: real DB cleanup, private image removal, tombstone guard, idempotent retry, Firebase account deletion and confirmed Auth absence. No deployed HTTP or Android device tested.');
}
try{await main()}catch{console.error('Synthetic deletion check failed at stage: '+stage);process.exitCode=1}
finally{
 if(uid&&rpc){try{await rpc('beta_begin_account_deletion',{p_uid:uid})}catch{console.error('Synthetic database cleanup failed for printed UID');process.exitCode=1}}
 if(key&&storage){try{await storage.deleteAvatar(key)}catch{console.error('Synthetic storage cleanup failed for printed UID');process.exitCode=1}}
 if(token){try{await identity('delete',{idToken:token});console.log('Synthetic Firebase account cleanup requested.')}catch{console.error('Synthetic Firebase cleanup failed for printed UID');process.exitCode=1}}
}
