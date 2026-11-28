// Draft only: inject a Firebase Admin Auth client configured for meranoli-beta.
// Never disable the revocation check or trust caller-supplied user identifiers.
export function makeFirebaseAdminVerifier(auth, expectedProject='meranoli-beta') {
 if(!auth || typeof auth.verifyIdToken!=='function')throw new Error('Firebase Admin unavailable');
 return async function verify(token) {
  if(typeof token!=='string'||token.length<10||token.length>8192)throw new Error('unauthorized');
  const claims=await auth.verifyIdToken(token,true);
  const uid=claims?.uid;
  if(typeof uid!=='string'||uid.length<1||uid.length>128||claims.sub!==uid||
     claims.aud!==expectedProject||claims.iss!==`https://securetoken.google.com/${expectedProject}`||
     claims.email_verified!==true)throw new Error('unauthorized');
  return uid;
 };
}
