import assert from 'node:assert/strict';
import {makeFirebaseAdminVerifier} from './firebase-admin-verifier.mjs';
const P='example-project';
const valid={uid:'user1',sub:'user1',aud:P,iss:`https://securetoken.google.com/${P}`,email_verified:true};
let call;
const verify=makeFirebaseAdminVerifier({verifyIdToken:async(...args)=>{call=args;return valid}},P);
assert.equal(await verify('exampletoken123'),'user1');assert.deepEqual(call,['exampletoken123',true]);
for(const changes of [{email_verified:false},{aud:'another-project'},{sub:'other'}, {uid:''}]) {
 const check=makeFirebaseAdminVerifier({verifyIdToken:async()=>({...valid,...changes})},P);await assert.rejects(()=>check('exampletoken123'));
}
for(const error of ['revoked','disabled','deleted','network error']){
 const check=makeFirebaseAdminVerifier({verifyIdToken:async()=>{throw new Error(error)}},P);await assert.rejects(()=>check('exampletoken123'));
}
assert.throws(()=>makeFirebaseAdminVerifier({verifyIdToken:async()=>valid}),/not configured/);
console.log('Passed Firebase Admin adapter tests with mock SDK: revocation flag, fail-closed conditions, project, verified email and UID. No live Firebase call.');
