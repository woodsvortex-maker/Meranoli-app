package com.meranoli.beta;

import android.os.Handler;
import android.os.Looper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Callbacks occur on main thread; callers must also check their own lifecycle. */
final class FirebaseProfileClient {
 interface Callback { void complete(ProfileApi.Result result,String error); }
 private static final ExecutorService IO=Executors.newSingleThreadExecutor();
 private static final Handler MAIN=new Handler(Looper.getMainLooper());
 private final FirebaseAuth auth=FirebaseAuth.getInstance();
 private final ProfileApi api=new ProfileApi();
 void execute(String action,String username,Callback callback){
  FirebaseUser user=auth.getCurrentUser();
  if(user==null||!user.isEmailVerified()){callback.complete(null,"authentication_required");return;}
  String uid=user.getUid();
  user.getIdToken(false).addOnCompleteListener(task->{
   FirebaseUser now=auth.getCurrentUser();
   if(now==null||!uid.equals(now.getUid())||!task.isSuccessful()||task.getResult()==null||task.getResult().getToken()==null){callback.complete(null,"authentication_required");return;}
   final String token=task.getResult().getToken();
   IO.execute(()->{
    ProfileApi.Result result=null;String error=null;
    try{result=api.execute(token,action,username);}catch(ProfileApi.Failure e){error=e.code;}
    final ProfileApi.Result done=result;final String reason=error;
    MAIN.post(()->{FirebaseUser current=auth.getCurrentUser();if(current==null||!uid.equals(current.getUid()))callback.complete(null,"authentication_required");else callback.complete(done,reason);});
   });
  });
 }
}
