package com.meranoli.beta;
public final class ProfileApiCheck {
 static void ok(boolean value){if(!value)throw new AssertionError();}
 static ProfileApi api(int code,String type,String body){return new ProfileApi((t,p)->new ProfileApi.WireResult(code,type,body));}
 static void fails(ProfileApi api,String action,String name,String expected) throws Exception {try{api.execute("valid.test.token",action,name);throw new AssertionError("unexpected success");}catch(ProfileApi.Failure e){ok(e.code.equals(expected));}}
 public static void main(String[] args)throws Exception{
  ok(ProfileApi.validUsername("_")&&ProfileApi.validUsername("a.b_123")&&ProfileApi.validUsername("123456789012345")&&ProfileApi.validUsername("123456789012345678901234567890"));ok(!ProfileApi.validUsername("")&&!ProfileApi.validUsername("é")&&!ProfileApi.validUsername("a-b")&&!ProfileApi.validUsername("a b")&&!ProfileApi.validUsername("1234567890123456789012345678901"));
  ok(api(200,"application/json","{\"status\":\"claimed\",\"username\":\"example.name_123\"}").execute("valid.test.token","claim","example.name_123").username.equals("example.name_123"));
  ok(api(200,"application/json","{\"status\":\"ok\",\"username\":null}").execute("valid.test.token","own",null).username==null);
  ok(api(200,"application/json","{\"status\":\"available\"}").execute("valid.test.token","availability","Alice").status.equals("available"));
  ok(api(200,"application/json; charset=utf-8","{\"status\":\"claimed\",\"username\":\"Alice\"}").execute("valid.test.token","claim","Alice").username.equals("Alice"));
  fails(api(200,"application/json","{\"ok\":true,\"purpose\":\"waf-route-diagnostic\"}"),"own",null,"temporarily_unavailable");
  fails(api(200,"application/json","{\"status\":\"claimed\",\"username\":\"Bob\"}"),"claim","Alice","temporarily_unavailable");
  fails(api(200,"application/json","{\"status\":\"ok\"}"),"own",null,"temporarily_unavailable");
  fails(api(302,"text/html",null),"own",null,"temporarily_unavailable");fails(api(429,"text/plain",null),"own",null,"rate_limited");fails(api(401,"text/plain",null),"own",null,"authentication_required");
  fails(api(200,"text/plain","{\"status\":\"available\"}"),"availability","Alice","temporarily_unavailable");
  fails(api(200,"application/json","{\"status\":\"available\"}"),"availability","a-b","invalid_username");
  System.out.println("Profile API protocol tests passed (mock transport; no device or live service).");
 }
}
