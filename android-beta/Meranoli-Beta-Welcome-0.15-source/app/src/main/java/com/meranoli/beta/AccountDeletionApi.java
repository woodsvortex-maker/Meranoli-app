package com.meranoli.beta;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import org.json.JSONObject;

/** DRAFT: server removes profile data only. Firebase account deletion is a separate step. */
final class AccountDeletionApi {
 private static final String ENDPOINT="https://meranoli-beta-profile-api.vercel.app/api/account";
 interface Transport {WireResult send(String token) throws Exception;}
 static final class WireResult {final int status;final String type,body;WireResult(int s,String t,String b){status=s;type=t;body=b;}}
 static final class Failure extends Exception {final String code;Failure(String c){code=c;}}
 private final Transport transport;
 AccountDeletionApi(){this(AccountDeletionApi::send);} AccountDeletionApi(Transport t){transport=t;}
 void begin(String token) throws Failure {
  if(token==null||!token.matches("[A-Za-z0-9_.-]{10,8192}"))throw new Failure("authentication_required");
  try{WireResult r=transport.send(token);if(r==null)throw new Failure("incomplete_retry");
   if(r.status==401)throw new Failure("authentication_required");if(r.status==403)throw new Failure("reauthentication_required");if(r.status==429)throw new Failure("rate_limited");
   if(r.status!=200||r.type==null||!r.type.toLowerCase(Locale.ROOT).matches("application/json(?:\\s*;.*)?")||r.body==null||r.body.length()>8192||!"profile_data_deleted".equals(new JSONObject(r.body).opt("status")))throw new Failure("incomplete_retry");
  }catch(Failure e){throw e;}catch(Exception e){throw new Failure("incomplete_retry");}
 }
 private static WireResult send(String token) throws Exception{
  HttpURLConnection c=(HttpURLConnection)new URL(ENDPOINT).openConnection();
  try{c.setInstanceFollowRedirects(false);c.setConnectTimeout(8000);c.setReadTimeout(20000);c.setUseCaches(false);c.setRequestMethod("DELETE");c.setRequestProperty("Authorization","Bearer "+token);c.setRequestProperty("Accept","application/json");int status=c.getResponseCode();if(status!=200)return new WireResult(status,c.getContentType(),null);ByteArrayOutputStream out=new ByteArrayOutputStream();try(InputStream in=c.getInputStream()){byte[] b=new byte[1024];int n;while((n=in.read(b))!=-1){if(out.size()+n>8192)throw new java.io.IOException("too_large");out.write(b,0,n);}}return new WireResult(status,c.getContentType(),out.toString("UTF-8"));}finally{c.disconnect();}
 }
}
