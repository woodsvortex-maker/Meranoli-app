import assert from 'node:assert/strict';
import {makeFirebaseAdminVerifier} from './firebase-admin-verifier.mjs';
const valid={uid:'user1',sub:'user1',aud:'meranoli-beta',iss:'https://securetoken.google.com/meranoli-beta',email_verified:true};
let call;
const verify=makeFirebaseAdminVerifier({verifyIdToken:async(...args)=>{call=args;return valid}});
assert.equal(await verify('exampletoken123'),'user1');assert.deepEqual(call,['exampletoken123',true]);
for(const changes of [{email_verified:false},{aud:'another-project'},{sub:'other'}, {uid:''}]) {
 const check=makeFirebaseAdminVerifier({verifyIdToken:async()=>({...valid,...changes})});await assert.rejects(()=>check('exampletoken123'));
}
for(const error of ['revoked','disabled','deleted','network error']){
 const check=makeFirebaseAdminVerifier({verifyIdToken:async()=>{throw new Error(error)}});await assert.rejects(()=>check('exampletoken123'));
}
console.log('Passed Firebase Admin adapter tests with mock SDK: revocation flag, fail-closed conditions, project, verified email and UID. No live Firebase call.');
