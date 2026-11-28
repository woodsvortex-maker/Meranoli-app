package com.meranoli.beta;

import android.os.Handler;
import android.os.Looper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Experimental own-avatar client. Callbacks use the main thread; caller must check lifecycle. */
final class FirebaseAvatarClient {
 interface Callback {void complete(AvatarApi.Result result,String error);}
 private static final ExecutorService IO=Executors.newSingleThreadExecutor();
 private static final Handler MAIN=new Handler(Looper.getMainLooper());
 private final FirebaseAuth auth=FirebaseAuth.getInstance();
 private final AvatarApi api=new AvatarApi();
 void execute(String method,byte[] jpeg,Callback callback){
  FirebaseUser user=auth.getCurrentUser();
  if(user==null||!user.isEmailVerified()){callback.complete(null,"authentication_required");return;}
  if(jpeg!=null&&jpeg.length>AvatarApi.MAX_BYTES){callback.complete(null,"invalid_image");return;}
  final byte[] image=jpeg==null?null:jpeg.clone();final String uid=user.getUid();
  user.getIdToken(false).addOnCompleteListener(task->{
   FirebaseUser current=auth.getCurrentUser();
   if(current==null||!uid.equals(current.getUid())||!task.isSuccessful()||task.getResult()==null||task.getResult().getToken()==null){callback.complete(null,"authentication_required");return;}
   final String token=task.getResult().getToken();
   IO.execute(()->{
    AvatarApi.Result result=null;String error=null;
    try{result=api.execute(token,method,image);}catch(AvatarApi.Failure e){error=e.code;}
    final AvatarApi.Result done=result;final String reason=error;
    MAIN.post(()->{FirebaseUser now=auth.getCurrentUser();if(now==null||!uid.equals(now.getUid()))callback.complete(null,"authentication_required");else callback.complete(done,reason);});
   });
  });
 }
}
