import assert from 'node:assert/strict';
import {handle} from './lib/entry.mjs';
delete process.env.MERANOLI_FIREBASE_ADMIN_JSON;
const result=await handle(new Request('https://example.test/api/username',{method:'POST'}));
assert.equal(result.status,503);assert.deepEqual(await result.json(),{error:'temporarily_unavailable'});
console.log('Missing-configuration fail-closed test passed. No Vercel deployment or live token tested by this adapter.');
