package com.meranoli.beta;

import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Beta-only username client. Never put service credentials in this app. */
final class ProfileApi {
    private static final String ENDPOINT="https://meranoli-beta-profile-api.vercel.app/api/username";
    private static final int MAX_RESPONSE=8192;
    interface Transport { WireResult send(String token, String payload) throws Exception; }
    static final class WireResult { final int code; final String contentType, body; WireResult(int c,String t,String b){code=c;contentType=t;body=b;} }
    static final class Result { final String status, username; final int retrySeconds; Result(String s,String u,int r){status=s;username=u;retrySeconds=r;} }
    static final class Failure extends Exception { final String code; Failure(String c){super(c);code=c;} }
    private final Transport transport;
    ProfileApi(){this(ProfileApi::sendHttps);}
    ProfileApi(Transport transport){this.transport=transport;}
    static boolean validUsername(String name){return name!=null&&name.matches("[A-Za-z0-9_.]{1,30}");}
    Result execute(String token,String action,String username) throws Failure {
        if(token==null||!token.matches("[A-Za-z0-9_.-]{10,8192}"))throw new Failure("authentication_required");
        if(!Arrays.asList("own","availability","claim").contains(action))throw new Failure("invalid_request");
        if(!action.equals("own")&&!validUsername(username))throw new Failure("invalid_username");
        try {
            JSONObject request=new JSONObject().put("action",action);
            if(!action.equals("own"))request.put("username",username);
            WireResult response=transport.send(token,request.toString());
            if(response==null)throw new Failure("temporarily_unavailable");
            if(response.code==401)throw new Failure("authentication_required");
            if(response.code==429)throw new Failure("rate_limited");
            if(response.code!=200||response.body==null||response.body.getBytes(StandardCharsets.UTF_8).length>MAX_RESPONSE||response.contentType==null||!response.contentType.toLowerCase(java.util.Locale.ROOT).matches("application/json(?:\\s*;.*)?"))throw new Failure("temporarily_unavailable");
            JSONObject data=new JSONObject(response.body);Object statusObject=data.opt("status");
            if(!(statusObject instanceof String))throw new Failure("temporarily_unavailable");
            String status=(String)statusObject;
            Set<String> expected=new HashSet<>(Arrays.asList(action.equals("own")?new String[]{"ok"}:action.equals("availability")?new String[]{"available","unavailable","owned"}:new String[]{"claimed","already_set","unavailable"}));
            if(!expected.contains(status))throw new Failure("temporarily_unavailable");
            String resultName=null;
            if(status.equals("ok")){
                if(!data.has("username"))throw new Failure("temporarily_unavailable");
                if(!data.isNull("username")){Object n=data.opt("username");if(!(n instanceof String)||!validUsername((String)n))throw new Failure("temporarily_unavailable");resultName=(String)n;}
            }else if(status.equals("claimed")||status.equals("already_set")){
                Object n=data.opt("username");if(!(n instanceof String)||!validUsername((String)n))throw new Failure("temporarily_unavailable");resultName=(String)n;
                if(status.equals("claimed")&&!username.equals(resultName))throw new Failure("temporarily_unavailable");
            }
            return new Result(status,resultName,0);
        }catch(Failure e){throw e;}catch(Exception e){throw new Failure("temporarily_unavailable");}
    }
    private static WireResult sendHttps(String token,String payload) throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(ENDPOINT).openConnection();
        try{
            c.setInstanceFollowRedirects(false);c.setConnectTimeout(8000);c.setReadTimeout(10000);c.setUseCaches(false);
            c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Authorization","Bearer "+token);c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("Accept","application/json");
            byte[] data=payload.getBytes(StandardCharsets.UTF_8);c.setFixedLengthStreamingMode(data.length);
            try(OutputStream out=c.getOutputStream()){out.write(data);}
            int code=c.getResponseCode();if(code!=200)return new WireResult(code,c.getContentType(),null);
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();try(InputStream in=c.getInputStream()){
                byte[] chunk=new byte[1024];int n;while((n=in.read(chunk))!=-1){if(bytes.size()+n>MAX_RESPONSE)throw new java.io.IOException("response_too_large");bytes.write(chunk,0,n);}
            }
            return new WireResult(code,c.getContentType(),bytes.toString("UTF-8"));
        }finally{c.disconnect();}
    }
}
