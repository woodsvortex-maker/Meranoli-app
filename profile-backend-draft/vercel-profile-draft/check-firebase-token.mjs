// Explicit BUILD-ONLY synthetic Firebase Auth test. No user data or credentials in logs.
// Uses client signup and self-deletion rather than granting the verifier account write permissions.
import {initializeApp,cert} from 'firebase-admin/app';
import {getAuth} from 'firebase-admin/auth';
import {randomBytes} from 'node:crypto';
import {readFileSync} from 'node:fs';
import {makeFirebaseAdminVerifier} from './lib/firebase-admin-verifier.mjs';
let stage='initialization',auth,currentToken,uid,apiKey;
const ensure=x=>{if(!x)throw Error('check_failed')};
async function call(method,body){
 const response=await fetch(`https://identitytoolkit.googleapis.com/v1/accounts:${method}?key=${encodeURIComponent(apiKey)}`,{method:'POST',headers:{'content-type':'application/json'},body:JSON.stringify(body),signal:AbortSignal.timeout(15000)});
 ensure(response.ok);return await response.json();
}
async function main(){
 const raw=process.env.MERANOLI_FIREBASE_ADMIN_JSON;ensure(raw);const cred=JSON.parse(raw);
 ensure(cred.project_id==='meranoli-beta'&&cred.client_email==='meranoli-beta-profile-verifier@meranoli-beta.iam.gserviceaccount.com');
 auth=getAuth(initializeApp({credential:cert(cred),projectId:'meranoli-beta'},'synthetic-token-test'));
 const config=JSON.parse(readFileSync('../../android-beta/Meranoli-Beta-Welcome-0.15-source/app/google-services.json','utf8'));
 ensure(config.project_info.project_id==='meranoli-beta');apiKey=config.client[0].api_key[0].current_key;ensure(typeof apiKey==='string');
 stage='signup';let password='T!'+randomBytes(18).toString('hex');
 const created=await call('signUp',{email:'arena-check-'+randomBytes(12).toString('hex')+'@example.com',password,returnSecureToken:true});
 currentToken=created.idToken;uid=created.localId;ensure(typeof currentToken==='string'&&typeof uid==='string');console.log('Synthetic Firebase cleanup UID: '+uid);
 stage='valid_token';const claims=await auth.verifyIdToken(currentToken,true);ensure(claims.uid===uid&&claims.email_verified===false);
 stage='unverified_rejection';let denied=false;try{await makeFirebaseAdminVerifier(auth)(currentToken)}catch{denied=true}ensure(denied);
 stage='tampered_rejection';let parts=currentToken.split('.');ensure(parts.length===3);parts[2]=(parts[2][0]==='A'?'B':'A')+parts[2].slice(1);denied=false;try{await auth.verifyIdToken(parts.join('.'),true)}catch{denied=true}ensure(denied);
 stage='revocation';const old=currentToken;await new Promise(resolve=>setTimeout(resolve,2100));password='T!'+randomBytes(18).toString('hex');
 const updated=await call('update',{idToken:currentToken,password,returnSecureToken:true});currentToken=updated.idToken;ensure(typeof currentToken==='string');
 denied=false;try{await auth.verifyIdToken(old,true)}catch(e){denied=e?.code==='auth/id-token-revoked'}ensure(denied);
 const fresh=await auth.verifyIdToken(currentToken,true);ensure(fresh.uid===uid);
 stage='complete';console.log('Synthetic Firebase check passed: genuine ID token accepted, unverified and tampered token denied, revoked token rejected, new token accepted.');
}
try{await main()}catch{console.error('Synthetic Firebase check failed at stage: '+stage);process.exitCode=1}
finally{
 if(currentToken){try{await call('delete',{idToken:currentToken});let missing=false;try{await auth.getUser(uid)}catch(e){missing=e?.code==='auth/user-not-found'}ensure(missing);console.log('Synthetic Firebase user deleted and absence confirmed.')}catch{console.error('Synthetic Firebase user cleanup failed; manual cleanup required for printed UID.');process.exitCode=1}}
}
