import assert from 'node:assert/strict';import jpeg from 'jpeg-js';import {createProfileHandler} from './profile-service.mjs';
const px=new Uint8Array(10*10*4).fill(120),jpg=jpeg.encode({data:px,width:10,height:10},80).data;
let calls=[];const h=createProfileHandler({allowAvatarUploads:true,globalBudget:async()=>({status:'allowed'}),verify:async(t)=>{if(t!=='valid.token.test')throw Error('bad');return 'user-A'}, usernameAction:async(...a)=>{calls.push(['username',...a]);return a[1]==='own'?{status:'ok',username:'Alice'}:{status:'available'}},avatarBudget:async(u)=>{calls.push(['budget',u]);return {status:'allowed'}},putAvatar:async(...a)=>{calls.push(['put',...a])}});
function req(path,data,type='application/json',token='valid.token.test'){return new Request(`https://example.test/${path}`,{method:'POST',headers:{'Content-Type':type,'Authorization':`Bearer ${token}`},body:data});}
let r=await h(req('username',JSON.stringify({action:'availability',username:'Alice'})));assert.equal(r.status,200);assert.deepEqual(calls[0],['username','user-A','availability','Alice']);
r=await h(req('username',JSON.stringify({action:'claim',username:'Bob',uid:'user-B'})));assert.equal(r.status,400);assert.equal(calls.length,1);
r=await h(req('avatar',jpg,'image/jpeg','fake.token.bad'));assert.equal(r.status,401);assert.equal(calls.length,1);
r=await h(req('avatar',jpg,'image/jpeg'));assert.equal(r.status,200);assert.equal(calls[1][0],'username');assert.deepEqual(calls[2],['budget','user-A']);assert.equal(calls[3][0],'put');assert.match(calls[3][1],/^[a-f0-9]{64}\/avatar\.jpg$/);assert.equal(jpeg.decode(calls[3][2]).width,10);
let upload=false;const denied=createProfileHandler({allowAvatarUploads:true,globalBudget:async()=>({status:'allowed'}),verify:async()=> 'user-A',usernameAction:async()=>({status:'ok',username:'A'}),avatarBudget:async()=>({status:'rate_limited',retry_after_seconds:60}),putAvatar:async()=>{upload=true}});
r=await denied(req('avatar',jpg,'image/jpeg'));assert.equal(r.status,429);assert.equal(upload,false);
const fail=createProfileHandler({allowAvatarUploads:true,globalBudget:async()=>({status:'allowed'}),verify:async()=> 'user-A',usernameAction:async()=>({status:'ok',username:'A'}),avatarBudget:async()=>{throw Error('offline')},putAvatar:async()=>{upload=true}});r=await fail(req('avatar',jpg,'image/jpeg'));assert.equal(r.status,503);assert.equal(upload,false);
r=await h(req('avatar',new Uint8Array(512*1024+1),'image/jpeg'));assert.equal(r.status,400);
console.log('Passed mock profile service tests: verified UID only, injected-UID rejection, private hashed path, upload budgets, fail-closed quota and bounded images. Not deployed.');

let verified=false;const globalLimited=createProfileHandler({allowAvatarUploads:true,globalBudget:async()=>({status:'rate_limited',retry_after_seconds:10}),verify:async()=>{verified=true;return 'user-A'}});r=await globalLimited(req('username',JSON.stringify({action:'own'})));assert.equal(r.status,429);assert.equal(verified,false);
const globalFailed=createProfileHandler({allowAvatarUploads:true,globalBudget:async()=>{throw Error('offline')},verify:async()=>{verified=true;return 'user-A'}});r=await globalFailed(req('username',JSON.stringify({action:'own'})));assert.equal(r.status,503);assert.equal(verified,false);console.log('Global budget fail-closed and before Firebase verification checks passed.');

// Local-only ownership tests. No ID supplied in a request is used as a path.
const objects=new Map(), keys=[];
const isolated=createProfileHandler({allowAvatarUploads:true,globalBudget:async()=>({status:'allowed'}),verify:async t=>{if(t==='valid.token.A')return 'A';if(t==='valid.token.B')return 'B';throw Error('bad');},usernameAction:async()=>({status:'ok',username:'Test'}),avatarBudget:async()=>({status:'allowed'}),putAvatar:async(k,b)=>{keys.push(k);objects.set(k,b)},getAvatar:async k=>objects.get(k)??null,deleteAvatar:async k=>{objects.delete(k)}});
const q=(method,token,body,query='')=>new Request('https://example.test/avatar'+query,{method,headers:{Authorization:'Bearer '+token,...(body?{'Content-Type':'image/jpeg'}:{})},...(body?{body}:{})});
r=await isolated(q('POST','valid.token.A',jpg));assert.equal(r.status,200);
r=await isolated(q('GET','valid.token.B',null,'?uid=A'));assert.equal(r.status,404);
r=await isolated(q('DELETE','valid.token.B',null,'?uid=A'));assert.equal(r.status,200);
r=await isolated(q('GET','valid.token.A'));assert.equal(r.status,200);assert.equal(r.headers.get('cache-control'),'private, no-store');assert.equal(r.headers.get('x-content-type-options'),'nosniff');assert.ok((await r.arrayBuffer()).byteLength>0);
r=await isolated(q('DELETE','valid.token.A'));assert.equal(r.status,200);
r=await isolated(q('GET','valid.token.A'));assert.equal(r.status,404);
r=await isolated(q('GET','bad.token.fake'));assert.equal(r.status,401);
console.log('Passed local own-avatar read/delete and cross-account isolation mock tests. Not deployed; no moderation.');

let processed=false;const gated=createProfileHandler({globalBudget:async()=>({status:'allowed'}),verify:async()=> 'user-A',usernameAction:async()=>{processed=true;return {status:'ok',username:'Test'}},avatarBudget:async()=>{processed=true;return {status:'allowed'}},putAvatar:async()=>{processed=true}});
r=await gated(req('avatar',jpg,'image/jpeg'));assert.equal(r.status,503);assert.equal((await r.json()).error,'uploads_unavailable');assert.equal(processed,false);
console.log('Photo uploads are off by default; no profile, image processing or storage invoked.');
