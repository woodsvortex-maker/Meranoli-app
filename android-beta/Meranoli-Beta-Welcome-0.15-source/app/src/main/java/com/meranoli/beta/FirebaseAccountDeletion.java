package com.meranoli.beta;

import android.os.Handler;
import android.os.Looper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException;
import com.google.firebase.auth.FirebaseUser;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Two-step Beta deletion draft. Server data is removed before Firebase Auth. */
final class FirebaseAccountDeletion {
 interface Callback {void complete(String error);}
 private static final ExecutorService IO=Executors.newSingleThreadExecutor();
 private static final Handler MAIN=new Handler(Looper.getMainLooper());
 private final FirebaseAuth auth=FirebaseAuth.getInstance();
 void delete(Callback callback){
  FirebaseUser original=auth.getCurrentUser();if(original==null){callback.complete("authentication_required");return;}
  String uid=original.getUid();original.getIdToken(true).addOnCompleteListener(task->{
   FirebaseUser current=auth.getCurrentUser();if(!task.isSuccessful()||task.getResult()==null||task.getResult().getToken()==null||current==null||!uid.equals(current.getUid())){callback.complete("authentication_required");return;}
   String token=task.getResult().getToken();IO.execute(()->{String error=null;try{new AccountDeletionApi().begin(token);}catch(AccountDeletionApi.Failure e){error=e.code;}final String result=error;
    MAIN.post(()->{FirebaseUser now=auth.getCurrentUser();if(now==null||!uid.equals(now.getUid())){callback.complete("account_switched_retry");return;}if(result!=null){callback.complete(result);return;}
     now.delete().addOnCompleteListener(deleted->{if(deleted.isSuccessful())callback.complete(null);else if(deleted.getException() instanceof FirebaseAuthRecentLoginRequiredException)callback.complete("profile_deleted_reauthenticate");else callback.complete("profile_deleted_retry");});
    });
   });
  });
 }
}
