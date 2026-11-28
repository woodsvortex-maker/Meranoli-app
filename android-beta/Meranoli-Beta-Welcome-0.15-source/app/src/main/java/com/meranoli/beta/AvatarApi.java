package com.meranoli.beta;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.json.JSONObject;

/** Private Beta avatar transport. No service credentials belong in the app. */
final class AvatarApi {
 private static final String ENDPOINT="https://meranoli-beta-profile-api.vercel.app/api/avatar";
 static final int MAX_BYTES=512*1024;
 interface Transport { WireResult send(String token,String method,byte[] body) throws Exception; }
 static final class WireResult {final int code;final String type;final byte[] body;WireResult(int c,String t,byte[] b){code=c;type=t;body=b;}}
 static final class Result {final String status;final byte[] jpeg;Result(String s,byte[] b){status=s;jpeg=b;}}
 static final class Failure extends Exception {final String code;Failure(String c){super(c);code=c;}}
 private final Transport transport;
 AvatarApi(){this(AvatarApi::sendHttps);} AvatarApi(Transport transport){this.transport=transport;}
 Result execute(String token,String method,byte[] jpeg) throws Failure {
  if(token==null||!token.matches("[A-Za-z0-9_.-]{10,8192}"))throw new Failure("authentication_required");
  if(!"GET".equals(method)&&!"POST".equals(method)&&!"DELETE".equals(method))throw new Failure("invalid_request");
  if(method.equals("POST")&&(jpeg==null||jpeg.length<4||jpeg.length>MAX_BYTES||(jpeg[0]&255)!=255||(jpeg[1]&255)!=216))throw new Failure("invalid_image");
  if(!method.equals("POST")&&jpeg!=null)throw new Failure("invalid_request");
  try{
   WireResult r=transport.send(token,method,jpeg);
   if(r==null)throw new Failure("temporarily_unavailable");
   if(r.code==401)throw new Failure("authentication_required");
   if(r.code==429)throw new Failure("rate_limited");
   if(r.code==404&&method.equals("GET")){
    if(r.type==null||!r.type.toLowerCase(Locale.ROOT).matches("application/json(?:\\s*;.*)?")||r.body==null||r.body.length>8192||!"not_found".equals(new JSONObject(new String(r.body,StandardCharsets.UTF_8)).opt("error")))throw new Failure("temporarily_unavailable");
    return new Result("not_found",null);
   }
   if(r.code==409)throw new Failure("username_required");
   if(r.code!=200||r.body==null||r.type==null)throw new Failure("temporarily_unavailable");
   String type=r.type.toLowerCase(Locale.ROOT);
   if(method.equals("GET")){
    if(!type.matches("image/jpeg(?:\\s*;.*)?")||r.body.length<4||r.body.length>MAX_BYTES||(r.body[0]&255)!=255||(r.body[1]&255)!=216)throw new Failure("temporarily_unavailable");
    return new Result("ok",r.body.clone());
   }
   if(!type.matches("application/json(?:\\s*;.*)?")||r.body.length>8192)throw new Failure("temporarily_unavailable");
   Object s=new JSONObject(new String(r.body,StandardCharsets.UTF_8)).opt("status");
   String expected=method.equals("POST")?"uploaded":"deleted";
   if(!(s instanceof String)||!expected.equals(s))throw new Failure("temporarily_unavailable");
   return new Result(expected,null);
  }catch(Failure e){throw e;}catch(Exception e){throw new Failure("temporarily_unavailable");}
 }
 private static WireResult sendHttps(String token,String method,byte[] body) throws Exception {
  HttpURLConnection c=(HttpURLConnection)new URL(ENDPOINT).openConnection();
  try{
   c.setInstanceFollowRedirects(false);c.setConnectTimeout(8000);c.setReadTimeout(15000);c.setUseCaches(false);
   c.setRequestMethod(method);c.setRequestProperty("Authorization","Bearer "+token);c.setRequestProperty("Accept",method.equals("GET")?"image/jpeg, application/json":"application/json");
   if(body!=null){c.setDoOutput(true);c.setRequestProperty("Content-Type","image/jpeg");c.setFixedLengthStreamingMode(body.length);try(OutputStream out=c.getOutputStream()){out.write(body);}}
   int code=c.getResponseCode();if(code!=200&&!(code==404&&method.equals("GET")))return new WireResult(code,c.getContentType(),null);
   int max=code==200&&method.equals("GET")?MAX_BYTES:8192;ByteArrayOutputStream out=new ByteArrayOutputStream();
   try(InputStream in=code==200?c.getInputStream():c.getErrorStream()){if(in==null)throw new java.io.IOException("empty_response");byte[] chunk=new byte[4096];int n;while((n=in.read(chunk))!=-1){if(out.size()+n>max)throw new java.io.IOException("response_too_large");out.write(chunk,0,n);}}
   return new WireResult(code,c.getContentType(),out.toByteArray());
  }finally{c.disconnect();}
 }
}
