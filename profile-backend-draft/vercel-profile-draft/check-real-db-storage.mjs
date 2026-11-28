// Explicit build-only integration check with real Beta database and private storage.
// Identity is SIMULATED; this is not a Firebase ID-token or deployed HTTP test.
// Synthetic database rows must be deleted by an operator using the printed synthetic UIDs.
import {randomBytes,createHash} from 'node:crypto';
import jpeg from 'jpeg-js';
import {createProfileHandler} from './lib/profile-service.mjs';
import {makeRpc} from './lib/rpc-adapter.mjs';
import {makeStorageAdapter} from './lib/storage-adapter.mjs';
const nonce=randomBytes(8).toString('hex');
const uids=['arena_check_a_'+nonce,'arena_check_b_'+nonce];
const tokens=['simulated_identity_A','simulated_identity_B'];
let stage='initialization',storage,cleanupFailed=false;
const objects=[];
const ensure=x=>{if(!x)throw Error('check_failed')};
const keyFor=uid=>createHash('sha256').update(uid).digest('hex')+'/avatar.jpg';
const username=(token,body)=>new Request('https://example.invalid/api/username',{method:'POST',headers:{authorization:`Bearer ${token}`,'content-type':'application/json'},body:JSON.stringify(body)});
const avatar=(token,method,bytes)=>new Request('https://example.invalid/api/avatar',{method,headers:{authorization:`Bearer ${token}`,...(bytes?{'content-type':'image/jpeg'}:{})},...(bytes?{body:bytes}:{})});
async function main(){
 console.log('Synthetic database cleanup UIDs: '+uids.join(' '));
 const url=process.env.MERANOLI_SUPABASE_URL,key=process.env.MERANOLI_SUPABASE_SERVER_KEY;
 ensure(url==='https://locbdzzjirwssokdebce.supabase.co'&&key);
 storage=makeStorageAdapter({url,key});const rpc=makeRpc({url,key});
 const handler=createProfileHandler({verify:async token=>{const n=tokens.indexOf(token);if(n<0)throw Error('denied');return uids[n]},globalBudget:()=>rpc('beta_profile_consume_global_budget',{}),usernameAction:(uid,action,name)=>rpc('beta_username_action',{p_uid:uid,p_action:action,p_username:name}),avatarBudget:uid=>rpc('beta_avatar_consume_budget',{p_uid:uid}),...storage,allowAvatarUploads:true});
 stage='concurrent_uniqueness';const chosen='t'+nonce.slice(0,12);
 const responses=await Promise.all([handler(username(tokens[0],{action:'claim',username:chosen})),handler(username(tokens[1],{action:'claim',username:chosen.toUpperCase()}))]);
 const claims=await Promise.all(responses.map(x=>x.json()));ensure(responses.every(x=>x.status===200));
 ensure(claims.filter(x=>x.status==='claimed').length===1&&claims.filter(x=>x.status==='unavailable').length===1);
 const winner=claims[0].status==='claimed'?0:1,loser=1-winner;
 stage='separate_profiles';let r=await handler(username(tokens[loser],{action:'claim',username:'u'+nonce.slice(0,12)}));ensure((await r.json()).status==='claimed');
 r=await handler(username(tokens[winner],{action:'own'}));let data=await r.json();ensure(r.status===200&&data.status==='ok'&&data.username.toLowerCase()===chosen);
 stage='identity_injection';r=await handler(username(tokens[winner],{action:'own',uid:uids[loser]}));ensure(r.status===400);
 stage='photo_upload_and_isolation';const rgba=new Uint8Array(8*8*4).fill(127);for(let i=3;i<rgba.length;i+=4)rgba[i]=255;
 const image=new Uint8Array(jpeg.encode({data:rgba,width:8,height:8},80).data);
 objects.push(keyFor(uids[winner]));r=await handler(avatar(tokens[winner],'POST',image));ensure(r.status===200&&(await r.json()).status==='uploaded');
 r=await handler(avatar(tokens[winner],'GET'));ensure(r.status===200&&r.headers.get('content-type')==='image/jpeg');const bytes=new Uint8Array(await r.arrayBuffer());ensure(bytes.length>4&&bytes[0]===255&&bytes[1]===216);
 r=await handler(avatar(tokens[loser],'GET'));ensure(r.status===404);
 r=await handler(avatar(tokens[loser],'DELETE'));ensure(r.status===200);
 r=await handler(avatar(tokens[winner],'GET'));ensure(r.status===200);
 stage='photo_deletion';r=await handler(avatar(tokens[winner],'DELETE'));ensure(r.status===200);r=await handler(avatar(tokens[winner],'GET'));ensure(r.status===404);
 stage='complete';console.log('Live Beta database and Storage test passed: concurrent case-insensitive uniqueness, separate profiles, injected-UID rejection, synthetic JPEG upload/read/delete, and cross-account isolation. Identity was simulated; no Firebase or deployed endpoint tested.');
}
try{await main()}catch{console.error('Synthetic live database/Storage check failed at stage: '+stage);process.exitCode=1}
finally{
 if(storage)for(const obj of objects){try{await storage.deleteAvatar(obj)}catch{cleanupFailed=true}}
 if(cleanupFailed){console.error('Synthetic storage cleanup failed; manual object cleanup required for printed UIDs.');process.exitCode=1}else console.log('Synthetic Storage objects cleaned up. Database cleanup remains required for printed UIDs.');
}
