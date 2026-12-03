// Fail-closed configuration tests. No network calls, no Firebase or Supabase access.
import assert from 'node:assert/strict';
import {handle} from './lib/entry.mjs';

const KEYS=['MERANOLI_FIREBASE_ADMIN_JSON','MERANOLI_SUPABASE_URL','MERANOLI_SUPABASE_SERVER_KEY','MERANOLI_FIREBASE_PROJECT_ID','MERANOLI_FIREBASE_VERIFIER_EMAIL'];
const good={
  MERANOLI_FIREBASE_ADMIN_JSON:JSON.stringify({project_id:'example-project',client_email:'verifier@example-project.iam.gserviceaccount.com'}),
  MERANOLI_SUPABASE_URL:'https://example-ref.supabase.co',
  MERANOLI_SUPABASE_SERVER_KEY:'test-only-not-a-key',
  MERANOLI_FIREBASE_PROJECT_ID:'example-project',
  MERANOLI_FIREBASE_VERIFIER_EMAIL:'verifier@example-project.iam.gserviceaccount.com',
};
async function expect503(label){
  const result=await handle(new Request('https://example.test/api/username',{method:'POST'}));
  assert.equal(result.status,503,label);
  assert.deepEqual(await result.json(),{error:'temporarily_unavailable'},label);
}
function setEnv(overrides){
  for(const k of KEYS)delete process.env[k];
  for(const [k,v] of Object.entries({...good,...overrides}))if(v!==undefined)process.env[k]=v;
}

// 1. No configuration at all.
setEnv({});
await expect503('no config');

// 2. Each required variable missing in turn.
for(const k of KEYS){setEnv({[k]:undefined});await expect503(`missing ${k}`);}

// 3. Unsafe Supabase URLs.
for(const bad of ['http://example-ref.supabase.co','https://example.com','https://example-ref.supabase.co/rest/v1','https://user:pw@example-ref.supabase.co','https://example-ref.supabase.co?x=1','not a url']){
  setEnv({MERANOLI_SUPABASE_URL:bad});await expect503(`bad url ${bad}`);
}

// 4. Firebase identity mismatch.
setEnv({MERANOLI_FIREBASE_VERIFIER_EMAIL:'someone-else@example-project.iam.gserviceaccount.com'});
await expect503('email mismatch');
setEnv({MERANOLI_FIREBASE_PROJECT_ID:'other-project'});
await expect503('project mismatch');

for(const k of KEYS)delete process.env[k];
console.log('Fail-closed configuration tests passed (no network access, no live Supabase or Firebase).');
