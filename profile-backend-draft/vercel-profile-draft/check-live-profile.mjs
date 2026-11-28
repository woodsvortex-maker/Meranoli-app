// Temporary, explicit BUILD-ONLY test. Not an API endpoint. Synthetic accounts and objects only.
// Database rate/profile rows must be deleted by an operator using the printed synthetic UIDs.
// Never print credentials, ID tokens, upstream bodies, or exception messages.
import {initializeApp,cert} from 'firebase-admin/app';
import {getAuth} from 'firebase-admin/auth';
import {readFileSync} from 'node:fs';
import {randomBytes,createHash} from 'node:crypto';
import jpeg from 'jpeg-js';
import {handle} from './lib/entry.mjs';
import {makeStorageAdapter} from './lib/storage-adapter.mjs';
let stage='initialization', auth,storage,cleanupFailed=false;
const nonce=randomBytes(8).toString('hex');
const uids=['arena_check_a_'+nonce,'arena_check_b_'+nonce,'arena_check_c_'+nonce];
const created=[];const objects=[];
const path=uid=>createHash('sha256').update(uid).digest('hex')+'/avatar.jpg';
const ensure=condition=>{if(!condition)throw Error('check_failed')};
const post=(token,body)=>new Request('https://example.invalid/api/username',{method:'POST',headers:{authorization:`Bearer ${token}`,'content-type':'application/json'},body:JSON.stringify(body)});
const avatar=(token,method,bytes)=>new Request('https://example.invalid/api/avatar',{method,headers:{authorization:`Bearer ${token}`,...(bytes?{'content-type':'image/jpeg'}:{})},...(bytes?{body:bytes}:{})});
async function token(uid,apiKey){
 const customToken=await auth.createCustomToken(uid);
 const resp=await fetch('https://identitytoolkit.googleapis.com/v1/accounts:signInWithCustomToken?key='+encodeURIComponent(apiKey),{method:'POST',headers:{'content-type':'application/json'},body:JSON.stringify({token:customToken,returnSecureToken:true}),signal:AbortSignal.timeout(15000)});
 ensure(resp.ok);const body=await resp.json();ensure(typeof body.idToken==='string');return body.idToken;
}
async function main(){
 console.log('Synthetic database cleanup UIDs: '+uids.join(' '));
 const raw=process.env.MERANOLI_FIREBASE_ADMIN_JSON,url=process.env.MERANOLI_SUPABASE_URL,key=process.env.MERANOLI_SUPABASE_SERVER_KEY;
 ensure(raw&&key&&url==='https://locbdzzjirwssokdebce.supabase.co');const cred=JSON.parse(raw);
 ensure(cred.project_id==='meranoli-beta'&&cred.client_email==='meranoli-beta-profile-verifier@meranoli-beta.iam.gserviceaccount.com');
 auth=getAuth(initializeApp({credential:cert(cred),projectId:'meranoli-beta'},'synthetic-check'));
 storage=makeStorageAdapter({url,key});
 const config=JSON.parse(readFileSync('../../android-beta/Meranoli-Beta-Welcome-0.15-source/app/google-services.json','utf8'));
 ensure(config.project_info.project_id==='meranoli-beta');const apiKey=config.client[0].api_key[0].current_key;ensure(typeof apiKey==='string');
 stage='synthetic_accounts';
 for(let i=0;i<uids.length;i++){await auth.createUser({uid:uids[i],email:`${uids[i]}@example.invalid`,emailVerified:i!==2});created.push(uids[i]);}
 stage='firebase_tokens'; const [a,b,c]=await Promise.all(uids.map(uid=>token(uid,apiKey)));
 stage='email_verification';let r=await handle(post(c,{action:'own'}));ensure(r.status===401);
 stage='identity_injection';r=await handle(post(a,{action:'own',uid:uids[1]}));ensure(r.status===400);
 stage='concurrent_uniqueness';const username='t'+nonce.slice(0,12);
 const pair=await Promise.all([handle(post(a,{action:'claim',username})),handle(post(b,{action:'claim',username:username.toUpperCase()}))]);
 const result=await Promise.all(pair.map(x=>x.json()));ensure(pair.every(x=>x.status===200));
 ensure(result.filter(x=>x.status==='claimed').length===1&&result.filter(x=>x.status==='unavailable').length===1);
 const winner=result[0].status==='claimed'?0:1,loser=1-winner,tokens=[a,b];
 stage='separate_profiles';r=await handle(post(tokens[loser],{action:'claim',username:'u'+nonce.slice(0,12)}));ensure((await r.json()).status==='claimed');
 r=await handle(post(tokens[winner],{action:'own'}));const own=await r.json();ensure(r.status===200&&own.status==='ok'&&own.username.toLowerCase()===username);
 stage='tampered_token';const parts=a.split('.');ensure(parts.length===3);parts[2]=(parts[2][0]==='A'?'B':'A')+parts[2].slice(1);r=await handle(post(parts.join('.'),{action:'own'}));ensure(r.status===401);
 stage='private_storage_isolation';
 const pixels=new Uint8Array(8*8*4).fill(127);for(let i=3;i<pixels.length;i+=4)pixels[i]=255;
 const image=new Uint8Array(jpeg.encode({data:pixels,width:8,height:8},80).data);
 const obj=path(uids[winner]);objects.push(obj);await storage.putAvatar(obj,image);
 r=await handle(avatar(tokens[winner],'GET'));ensure(r.status===200&&r.headers.get('content-type')==='image/jpeg');
 r=await handle(avatar(tokens[loser],'GET'));ensure(r.status===404);
 r=await handle(avatar(tokens[loser],'DELETE'));ensure(r.status===200);
 r=await handle(avatar(tokens[winner],'GET'));ensure(r.status===200);
 stage='upload_default_off';r=await handle(avatar(tokens[winner],'POST',image));ensure(r.status===503&&(await r.json()).error==='uploads_unavailable');
 stage='complete';console.log('Synthetic live profile check passed: real Firebase verification, unverified/tampered denial, concurrent case-insensitive collision, UID-injection rejection, private avatar isolation, and upload default-off.');
}
try{await main()}catch{console.error('Synthetic live profile check failed at stage: '+stage);process.exitCode=1}
finally{
 if(storage)for(const obj of objects){try{await storage.deleteAvatar(obj)}catch{cleanupFailed=true}}
 if(auth)for(const uid of created){try{await auth.deleteUser(uid)}catch{cleanupFailed=true}}
 if(cleanupFailed){console.error('Synthetic Firebase or object cleanup failed; manual cleanup required for printed UIDs.');process.exitCode=1}else console.log('Synthetic Firebase accounts and Storage objects cleaned up. Database cleanup remains required for printed UIDs.');
}
