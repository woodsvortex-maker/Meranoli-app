// Private, self-only Beta avatar adapter. Caller supplies a server-verified UID;
// stored bytes and the account tombstone are serialized in the same database.
import {createHash} from 'node:crypto';
const LIMIT=256*1024;
export function makePrivateAvatarDb(rpc){
 function check(key,uid){if(typeof uid!=='string'||uid.length<1||uid.length>128||key!==createHash('sha256').update(uid).digest('hex')+'/avatar.jpg')throw Error('invalid_avatar_identity')}
 async function putAvatar(key,bytes,uid){
  check(key,uid);if(!(bytes instanceof Uint8Array)||bytes.length<4||bytes.length>LIMIT)throw Error('invalid_avatar');
  const r=await rpc('beta_avatar_write',{p_uid:uid,p_jpeg_base64:Buffer.from(bytes).toString('base64')});if(r.status!=='uploaded')throw Error('avatar_write_failed');
 }
 async function getAvatar(key,uid){
  check(key,uid);const r=await rpc('beta_avatar_read',{p_uid:uid});if(r.status==='not_found')return null;
  if(r.status!=='ok'||typeof r.jpeg_base64!=='string'||r.jpeg_base64.length>355000||!/^[A-Za-z0-9+/=\r\n]+$/.test(r.jpeg_base64))throw Error('invalid_avatar_response');
  const bytes=Buffer.from(r.jpeg_base64,'base64');if(bytes.length<4||bytes.length>LIMIT||bytes[0]!==255||bytes[1]!==216)throw Error('invalid_avatar_response');return new Uint8Array(bytes);
 }
 async function deleteAvatar(key,uid){check(key,uid);const r=await rpc('beta_avatar_delete',{p_uid:uid});if(r.status!=='deleted')throw Error('avatar_delete_failed')}
 return {putAvatar,getAvatar,deleteAvatar};
}
