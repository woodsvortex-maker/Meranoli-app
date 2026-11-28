// Firewall route diagnostic only: no auth, data, backend calls or side effects.
export default { fetch() { return Response.json({ok:true,purpose:'waf-route-diagnostic',version:2},{headers:{'Cache-Control':'no-store'}}); } };
