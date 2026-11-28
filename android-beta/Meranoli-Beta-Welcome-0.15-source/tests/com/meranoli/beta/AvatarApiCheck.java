package com.meranoli.beta;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class AvatarApiCheck {
 private static byte[] bytes(String s){return s.getBytes(StandardCharsets.UTF_8);}
 private static void ok(boolean x){if(!x)throw new AssertionError();}
 private static void fails(AvatarApi api,String method,byte[] data,String expected) throws Exception {try{api.execute("example_token_valid",method,data);throw new AssertionError("expected failure");}catch(AvatarApi.Failure e){ok(expected.equals(e.code));}}
 public static void main(String[] args) throws Exception {
  byte[] jpg={(byte)255,(byte)216,(byte)255,(byte)217};
  AvatarApi up=new AvatarApi((token,method,body)->{ok("POST".equals(method));ok(Arrays.equals(jpg,body));return new AvatarApi.WireResult(200,"application/json; charset=utf-8",bytes("{\"status\":\"uploaded\"}"));});
  ok("uploaded".equals(up.execute("example_token_valid","POST",jpg).status));
  AvatarApi get=new AvatarApi((token,method,body)->new AvatarApi.WireResult(200,"image/jpeg",jpg));
  AvatarApi.Result result=get.execute("example_token_valid","GET",null);ok("ok".equals(result.status));ok(Arrays.equals(result.jpeg,jpg));result.jpeg[0]=0;ok((jpg[0]&255)==255);
  AvatarApi absent=new AvatarApi((t,m,b)->new AvatarApi.WireResult(404,"application/json",bytes("{\"error\":\"not_found\"}")));
  ok("not_found".equals(absent.execute("example_token_valid","GET",null).status));
  AvatarApi diagnostic=new AvatarApi((t,m,b)->new AvatarApi.WireResult(200,"application/json",bytes("{\"status\":\"ok\"}")));
  fails(diagnostic,"GET",null,"temporarily_unavailable");fails(diagnostic,"DELETE",null,"temporarily_unavailable");
  fails(new AvatarApi((t,m,b)->new AvatarApi.WireResult(404,"text/html",bytes("not found"))),"GET",null,"temporarily_unavailable");
  fails(new AvatarApi((t,m,b)->new AvatarApi.WireResult(302,"image/jpeg",jpg)),"GET",null,"temporarily_unavailable");
  fails(new AvatarApi((t,m,b)->new AvatarApi.WireResult(429,"application/json",null)),"GET",null,"rate_limited");
  fails(up,"POST",new byte[AvatarApi.MAX_BYTES+1],"invalid_image");fails(up,"POST",bytes("not jpeg"),"invalid_image");
  fails(get,"GET",jpg,"invalid_request");fails(get,null,null,"invalid_request");
  System.out.println("Avatar client mock tests passed: bounded input/output, protocol validation, private 404, rate limit, and redirect failure. No live service or Android test.");
 }
}
