// Simulates the Vercel Node runtime calling the default export as (req, res).
import assert from 'node:assert/strict';
import {Readable} from 'node:stream';
import username from './api/username.js';
import avatar from './api/avatar.js';

function fakeReq(method,url,headers={},body){
  const r=Readable.from(body?[Buffer.from(body)]:[]);
  Object.assign(r,{method,url,headers:{host:'meranoli-beta-profile-api.vercel.app',...headers}});
  return r;
}
function fakeRes(){
  const res={statusCode:200,headers:{},body:[],setHeader(k,v){this.headers[k.toLowerCase()]=v},
    end(b){this.body.push(b);this.done=true;}};
  return res;
}
async function call(fn,req){const res=fakeRes();await fn(req,res);return {status:res.statusCode,text:Buffer.concat(res.body.map(b=>Buffer.from(b))).toString(),headers:res.headers};}

// No config: the handler must fail closed with 503 and never throw.
for(const k of Object.keys(process.env))if(k.startsWith('MERANOLI_'))delete process.env[k];
let r=await call(username,fakeReq('POST','/api/username',{'content-type':'application/json'},'{}'));
assert.equal(r.status,503);
assert.deepEqual(JSON.parse(r.text),{error:'temporarily_unavailable'});
r=await call(avatar,fakeReq('POST','/api/avatar',{'content-type':'image/jpeg'},'x'));
assert.equal(r.status,503);
assert.equal(typeof username,'function');
console.log('node adapter: OK (fail-closed 503 with no config; default export callable)');
