// Regression: identity must be verified before the shared global budget is consumed.
// Reserved usernames are refused before reaching the RPC. No network calls; dependencies are injected fakes.
import assert from 'node:assert/strict';
import {createProfileHandler} from './lib/profile-service.mjs';

const GOOD='Bearer aaaaaaaaaa.bbbbbbbbbb.cccccccccc';
const fakes=(over={})=>({
  verify:async()=>'uid-1',
  globalBudget:async()=>({status:'allowed'}),
  usernameAction:async()=>({status:'ok',username:null}),
  avatarBudget:async()=>({status:'allowed'}),putAvatar:async()=>{},getAvatar:async()=>null,deleteAvatar:async()=>{},
  ...over,
});
const req=(auth,body='{"action":"own"}')=>new Request('https://example.test/api/username',{method:'POST',headers:{authorization:auth,'content-type':'application/json'},body});

// 1. Unauthenticated (verify rejects): global budget must NOT be consumed.
{
  let budgetCalls=0;
  const h=createProfileHandler(fakes({verify:async()=>{throw new Error('bad token');},globalBudget:async()=>{budgetCalls++;return {status:'allowed'};}}));
  const r=await h(req(GOOD));
  assert.equal(r.status,401);
  assert.equal(budgetCalls,0,'anonymous request must not touch global budget');
}

// 2. Malformed bearer (not three segments): rejected before verify or budget.
{
  let verifyCalls=0,budgetCalls=0;
  const h=createProfileHandler(fakes({verify:async()=>{verifyCalls++;return 'uid';},globalBudget:async()=>{budgetCalls++;return {status:'allowed'};}}));
  const r=await h(req('Bearer aaaaaaaaaaaaaaaaaaaaaaaa'));
  assert.equal(r.status,401);
  assert.equal(verifyCalls,0);
  assert.equal(budgetCalls,0);
}

// 3. Valid identity: verify runs first, then budget, then the action proceeds.
{
  const order=[];
  const h=createProfileHandler(fakes({verify:async()=>{order.push('verify');return 'uid-1';},globalBudget:async()=>{order.push('budget');return {status:'allowed'};}}));
  const r=await h(req(GOOD));
  assert.equal(r.status,200);
  assert.deepEqual(order.slice(0,2),['verify','budget']);
}

// 4. Reserved names return 'unavailable' for claim and never reach the RPC.
{
  let actionCalls=0;
  const h=createProfileHandler(fakes({usernameAction:async()=>{actionCalls++;return {status:'claimed',username:'x'};}}));
  for(const name of ['admin','Meranoli','SUPPORT']){
    const r=await h(req(GOOD,JSON.stringify({action:'claim',username:name})));
    assert.equal(r.status,200);
    assert.deepEqual(await r.json(),{status:'unavailable'});
  }
  assert.equal(actionCalls,0,'reserved names must not reach the RPC');
}

console.log('Profile handler tests passed: ordering, malformed bearer, reserved names.');

// 5. Username length and character rule: 1-30 chars, letters/numbers/periods/underscores. Invalid names never reach the RPC.
{
  let actionCalls=0;
  const h=createProfileHandler(fakes({usernameAction:async()=>{actionCalls++;return {status:'available'};}}));
  const bad=['','a'.repeat(31),'has space','emoji\u{1F600}','dash-name','slash/name'];
  for(const name of bad){
    const r=await h(req(GOOD,JSON.stringify({action:'availability',username:name})));
    assert.equal(r.status,400,JSON.stringify(name));
  }
  const good=['a','a'.repeat(30),'Ab_c.d','user_name.1'];
  for(const name of good){
    const r=await h(req(GOOD,JSON.stringify({action:'availability',username:name})));
    assert.equal(r.status,200,name);
  }
  assert.equal(actionCalls,good.length,'only valid names reach the RPC');
}
console.log('Username 1-30 rule tests passed.');
