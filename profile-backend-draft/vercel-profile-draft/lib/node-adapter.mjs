// Vercel Node runtime adapter. Converts (req, res) to a Web Request and back.
// The handler behind it is unchanged; its fail-closed rules still apply.
const DROP=new Set(['content-length','connection','transfer-encoding','host']);
export function nodeAdapter(handle){
  return async function(req,res){
    try{
      const chunks=[];
      if(req.method!=='GET'&&req.method!=='HEAD'){for await(const c of req)chunks.push(typeof c==='string'?Buffer.from(c):c);}
      const headers=new Headers();
      for(const [k,v] of Object.entries(req.headers))if(v!==undefined&&!DROP.has(k))headers.set(k,Array.isArray(v)?v.join(', '):v);
      const host=req.headers.host||'localhost';
      const body=chunks.length?Buffer.concat(chunks):undefined;
      const r=await handle(new Request(`https://${host}${req.url}`,{method:req.method,headers,body}));
      res.statusCode=r.status;
      r.headers.forEach((v,k)=>res.setHeader(k,v));
      res.end(Buffer.from(await r.arrayBuffer()));
    }catch{
      res.statusCode=503;res.setHeader('Content-Type','application/json');res.setHeader('Cache-Control','no-store');
      res.end(JSON.stringify({error:'temporarily_unavailable'}));
    }
  };
}
