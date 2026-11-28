// Explicit BUILD-ONLY real Beta database test; identities are simulated.
// Operator must remove printed synthetic UID tombstones after cleanup.
import {randomBytes} from 'node:crypto';
import jpeg from 'jpeg-js';
import {createProfileHandler} from './lib/profile-service.mjs';
import {makeRpc} from './lib/rpc-adapter.mjs';
import {makePrivateAvatarDb} from './lib/private-avatar-db.mjs';
const nonce=randomBytes(7).toString('hex'),uids=Array.from({length:7},(_,i)=>`arena_photo_${i}_${nonce}`),tokens=uids.map((_,i)=>`simulated_token_${i}`);let rpc,stage='init';const ensure=x=>{if(!x)throw Error('check_failed')};
const req=(token,path,method,body,ct)=>new Request(`https://local.test/api/${path}`,{method,headers:{authorization:'Bearer '+token,...(ct?{'content-type':ct}:{})},...(body?{body}:{})});
async function main(){
 console.log('Synthetic photo cleanup UIDs: '+uids.join(' '));const url=process.env.MERANOLI_SUPABASE_URL,key=process.env.MERANOLI_SUPABASE_SERVER_KEY;ensure(url==='https://locbdzzjirwssokdebce.supabase.co'&&key);rpc=makeRpc({url,key});
 const avatars=makePrivateAvatarDb(rpc);const service=createProfileHandler({verify:async token=>{let n=tokens.indexOf(token);if(n<0)throw Error();return uids[n]},globalBudget:()=>rpc('beta_profile_consume_global_budget',{}),usernameAction:(uid,action,name)=>rpc('beta_username_action',{p_uid:uid,p_action:action,p_username:name}),avatarBudget:uid=>rpc('beta_avatar_consume_budget',{p_uid:uid}),...avatars,allowAvatarUploads:true});
 for(let i=0;i<uids.length;i++){let result=await rpc('beta_username_action',{p_uid:uids[i],p_action:'claim',p_username:'p'+i+nonce.slice(0,11)});ensure(result.status==='claimed')}
 const rgba=new Uint8Array(12*12*4).fill(130);for(let i=3;i<rgba.length;i+=4)rgba[i]=255;const image=new Uint8Array(jpeg.encode({data:rgba,width:12,height:12},80).data);
 stage='upload_read_isolation';let r=await service(req(tokens[0],'avatar','POST',image,'image/jpeg'));ensure(r.status===200&&(await r.json()).status==='uploaded');r=await service(req(tokens[0],'avatar','GET'));ensure(r.status===200&&new Uint8Array(await r.arrayBuffer()).length>4);r=await service(req(tokens[1],'avatar','GET'));ensure(r.status===404);
 stage='delete_photo';r=await service(req(tokens[0],'avatar','DELETE'));ensure(r.status===200);r=await service(req(tokens[0],'avatar','GET'));ensure(r.status===404);
 stage='concurrent_delete_vs_write';for(let i=2;i<uids.length;i++){
  let [w,d]=await Promise.all([rpc('beta_avatar_write',{p_uid:uids[i],p_jpeg_base64:Buffer.from(image).toString('base64')}),rpc('beta_begin_account_deletion',{p_uid:uids[i]})]);ensure(['uploaded','account_deleting'].includes(w.status)&&d.status==='deletion_started');let a=await rpc('beta_avatar_read',{p_uid:uids[i]});ensure(a.status==='account_deleting');let again=await rpc('beta_avatar_write',{p_uid:uids[i],p_jpeg_base64:Buffer.from(image).toString('base64')});ensure(again.status==='account_deleting');
 }
 stage='complete';console.log('Real transactional Beta database photo test passed with simulated identities: synthetic JPEG upload/read/delete, two-account separation, five concurrent write-vs-account-delete races and blocked post-deletion writes. No deployed HTTP, real Firebase identity, moderation or device test.');
}
try{await main()}catch{console.error('Transactional avatar check failed at stage: '+stage);process.exitCode=1}
finally{if(rpc)for(const uid of uids){try{await rpc('beta_begin_account_deletion',{p_uid:uid})}catch{console.error('Cleanup failed for a printed UID');process.exitCode=1}}}
