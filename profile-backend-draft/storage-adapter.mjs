// Server-side draft for the private Beta avatar bucket; never expose its credentials.
const BUCKET='meranoli-beta-avatars-private', MAX_BYTES=512*1024, MAX_ERROR=8192;
async function boundedBody(response,max){
 if(!response.body)throw Error('empty_storage_response');
 const reader=response.body.getReader(),chunks=[];let n=0;
 try{while(true){const {done,value}=await reader.read();if(done)break;n+=value.length;if(n>max){await reader.cancel();throw Error('oversized_storage_response')}chunks.push(value)}}finally{reader.releaseLock()}
 const out=new Uint8Array(n);let at=0;for(const chunk of chunks){out.set(chunk,at);at+=chunk.length}return out;
}
function validPath(path){return typeof path==='string'&&/^[0-9a-f]{64}\/avatar\.jpg$/.test(path)}
export function serverKeyHeaders(key){
 if(typeof key!=='string'||!key||/\s/.test(key))throw Error('invalid_server_key');
 return key.startsWith('sb_secret_')?{apikey:key}:{apikey:key,Authorization:`Bearer ${key}`};
}
export function makeStorageAdapter({url,key,fetchImpl=fetch}){
 const endpoint=new URL(url);if(endpoint.protocol!=='https:'||endpoint.pathname!=='/'||endpoint.search||endpoint.hash||!key)throw Error('invalid_storage_configuration');
 // New-format secret keys belong only in apikey; legacy service-role JWTs also
 // require a bearer header. Never log either form.
 const root=endpoint.origin,headers=serverKeyHeaders(key);
 function assertPath(path){if(!validPath(path))throw Error('invalid_storage_path')}
 async function getAvatar(path){
  assertPath(path);
  const r=await fetchImpl(`${root}/storage/v1/object/authenticated/${BUCKET}/${path}`,{headers,redirect:'error',signal:AbortSignal.timeout(15000)});
  if(!r.ok){
   // Beta Storage currently returns HTTP 400 with this exact JSON body for a
   // missing object. Do not confuse an absent bucket/permission failure with
   // an absent avatar. Other errors fail closed.
   if((r.status===400||r.status===404)&&/application\/json/i.test(r.headers.get('content-type')||'')){
    try{const body=JSON.parse(new TextDecoder('utf-8',{fatal:true}).decode(await boundedBody(r,MAX_ERROR)));
     if(String(body?.statusCode)==='404'&&body?.error==='not_found'&&body?.message==='Object not found')return null;
    }catch{/* fail closed */}
   }
   throw Error('storage_failure');
  }
  if(!/^image\/jpeg(?:\s*;|$)/i.test(r.headers.get('content-type')||''))throw Error('invalid_storage_content_type');
  const data=await boundedBody(r,MAX_BYTES);if(!data.length)throw Error('empty_storage_response');return data;
 }
 async function putAvatar(path,bytes){
  assertPath(path);if(!(bytes instanceof Uint8Array)||!bytes.length||bytes.length>MAX_BYTES)throw Error('invalid_storage_body');
  const r=await fetchImpl(`${root}/storage/v1/object/${BUCKET}/${path}`,{method:'POST',redirect:'error',headers:{...headers,'Content-Type':'image/jpeg','x-upsert':'true'},body:bytes,signal:AbortSignal.timeout(15000)});if(!r.ok)throw Error('storage_failure');
 }
 async function deleteAvatar(path){
  assertPath(path);const r=await fetchImpl(`${root}/storage/v1/object/${BUCKET}`,{method:'DELETE',redirect:'error',headers:{...headers,'Content-Type':'application/json'},body:JSON.stringify({prefixes:[path]}),signal:AbortSignal.timeout(15000)});if(!r.ok)throw Error('storage_failure');
 }
 return {getAvatar,putAvatar,deleteAvatar};
}
