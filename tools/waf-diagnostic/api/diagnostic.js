// Harmless temporary endpoint: no user data, no credentials and no mutations.
export default { fetch() { return Response.json({ok:true, purpose:'waf-diagnostic',version:1}, {headers:{'Cache-Control':'no-store'}}); } };
