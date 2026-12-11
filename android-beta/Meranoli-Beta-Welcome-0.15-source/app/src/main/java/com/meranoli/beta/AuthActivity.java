package com.meranoli.beta;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.credentials.ClearCredentialStateRequest;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.ClearCredentialException;
import androidx.credentials.exceptions.GetCredentialException;
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import java.util.concurrent.Executor;

/** Private Beta sign-in and sign-up. New accounts need a neutral date-of-birth check (13 and older). Not a production-ready signup system. */
public final class AuthActivity extends Activity {
    private int BG, WHITE, MUTED;
    private final Executor mainExecutor = command -> new Handler(Looper.getMainLooper()).post(command);
    private final CancellationSignal googleCancellation = new CancellationSignal();
    private FirebaseAuth auth;
    private CredentialManager credentials;
    private TextView status;
    private EditText email, password, username;
    private android.widget.DatePicker birthday;
    private Button action, signOut, deleteAccount;
    private String mode;
    private boolean working;
    private int dp(int n){return (int)(getResources().getDisplayMetrics().density*n+.5f);}
    private TextView label(String t,int size){TextView v=new TextView(this);v.setText(t);v.setTextColor(WHITE);v.setTextSize(size);return v;}
    private GradientDrawable bg(int color,int r){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(r));return d;}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);BG=AppTheme.bg(this);WHITE=AppTheme.text(this);MUTED=AppTheme.muted(this);AppTheme.applyWindow(this,BG);
        getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        auth=FirebaseAuth.getInstance();credentials=CredentialManager.create(this);
        FirebaseUser existing=auth.getCurrentUser();
        if(existing!=null&&!existing.isEmailVerified())auth.signOut();
        mode=getIntent().getStringExtra("mode");if(!"google".equals(mode)&&!"signup".equals(mode))mode="signin";
        render();
        if(state==null&&getIntent().getBooleanExtra("resume_onboarding",false)){FirebaseUser current=auth.getCurrentUser();if(current!=null&&current.isEmailVerified())continueAfterSignIn();}
    }
    private void render(){
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(BG);
        scroll.setOnApplyWindowInsetsListener((view,insets)->{
            view.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(24),dp(25),dp(24),dp(24));scroll.addView(root);
        TextView back=label("‹  Back",17);back.setOnClickListener(v->finish());root.addView(back);space(root,28);
        TextView title=label(mode.equals("signup")?"Sign up with email":mode.equals("google")?"Continue with Google":"Sign in with email",25);title.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));root.addView(title);space(root,12);
        TextView info=label("Private Beta test. Meranoli is for people 13 and older. Your original Meranoli account is separate.",14);info.setTextColor(MUTED);root.addView(info);space(root,16);
        status=label("",14);status.setTextColor(MUTED);root.addView(status);space(root,12);
        if(!mode.equals("google")){
            if(mode.equals("signup")){username=new EditText(this);username.setHint("Username (letters, numbers, . and _)");username.setSingleLine(true);username.setTextColor(WHITE);username.setHintTextColor(MUTED);username.setInputType(InputType.TYPE_CLASS_TEXT);root.addView(username);space(root,10);}
            email=new EditText(this);email.setHint("Email");email.setSingleLine(true);email.setTextColor(WHITE);email.setHintTextColor(MUTED);email.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);root.addView(email);space(root,10);
            password=new EditText(this);password.setHint("Password");password.setSingleLine(true);password.setSaveEnabled(false);password.setTextColor(WHITE);password.setHintTextColor(MUTED);password.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);root.addView(password);space(root,8);
            if(mode.equals("signin")){
                TextView forgot=label("Forgot password?",15);forgot.setTextColor(MUTED);forgot.setPadding(0,dp(6),0,dp(6));forgot.setOnClickListener(v->resetPassword());root.addView(forgot);
            }
            space(root,16);
        }
        if(!mode.equals("signin")){
            TextView bdLabel=label("Date of birth",14);bdLabel.setTextColor(MUTED);root.addView(bdLabel);space(root,6);birthday=new android.widget.DatePicker(this);birthday.setCalendarViewShown(false);birthday.setSpinnersShown(true);birthday.setMaxDate(System.currentTimeMillis());root.addView(birthday);space(root,12);
        }
        if(mode.equals("signin")&&"email".equals(lastMethod()))root.addView(lastUsedTag());
        action=new Button(this);action.setText(mode.equals("signup")?"Create Beta account":mode.equals("google")?"Continue with Google":"Sign in");action.setTextColor(0xff181613);action.setAllCaps(false);action.setBackground(bg(0xffcdb49e,24));root.addView(action,new LinearLayout.LayoutParams(-1,dp(52)));space(root,12);
        if(mode.equals("signin")){
            if("google".equals(lastMethod()))root.addView(lastUsedTag());
            Button googleEntry=new Button(this);googleEntry.setText("Continue with Google");googleEntry.setTextColor(0xfff2f1ea);googleEntry.setAllCaps(false);googleEntry.setBackground(bg(0xff272421,24));
            root.addView(googleEntry,new LinearLayout.LayoutParams(-1,dp(52)));space(root,12);
            googleEntry.setOnClickListener(v->{if(!working)startActivity(new Intent(this,AuthActivity.class).putExtra("mode","google"));});
        }
        FirebaseUser signedIn=auth.getCurrentUser();
        if(signedIn!=null&&signedIn.isEmailVerified()){
            Button resume=new Button(this);resume.setText("Continue with signed-in Beta account");resume.setTextColor(0xfff2f1ea);resume.setAllCaps(false);resume.setBackground(bg(0xff272421,24));root.addView(resume,new LinearLayout.LayoutParams(-1,dp(48)));space(root,12);resume.setOnClickListener(v->continueAfterSignIn());
            space(root,12);Button replay=new Button(this);replay.setText("Review onboarding from attribution");replay.setTextColor(0xfff2f1ea);replay.setAllCaps(false);replay.setBackground(bg(0xff272421,24));root.addView(replay,new LinearLayout.LayoutParams(-1,dp(48)));replay.setOnClickListener(v->startAttribution());
        }
        signOut=new Button(this);signOut.setText("Sign out of Beta");signOut.setTextColor(0xfff2f1ea);signOut.setAllCaps(false);signOut.setBackground(bg(0xff272421,24));root.addView(signOut,new LinearLayout.LayoutParams(-1,dp(48)));
        space(root,12);
        Button profileCheck=new Button(this);profileCheck.setText("Check profile service (Beta)");profileCheck.setTextColor(0xfff2f1ea);profileCheck.setAllCaps(false);profileCheck.setBackground(bg(0xff272421,24));root.addView(profileCheck,new LinearLayout.LayoutParams(-1,dp(48)));
        profileCheck.setOnClickListener(v->{
            profileCheck.setEnabled(false);status.setText("Checking profile service…");
            new FirebaseProfileClient().execute("own",null,(result,err)->{
                if(isFinishing()||isDestroyed())return;profileCheck.setEnabled(true);
                if(err!=null){status.setText(err.equals("authentication_required")?"Sign in with a verified Beta account first.":err.equals("rate_limited")?"Too many requests. Please wait and try again.":"Profile service is not available yet. No profile was changed.");return;}
                status.setText(result.username==null?"Profile service connected. No username claimed.":"Profile service connected. Your username: "+result.username);
            });
        });
        Button profile=new Button(this);profile.setText("Open Beta profile setup");profile.setTextColor(0xfff2f1ea);profile.setAllCaps(false);profile.setBackground(bg(0xff272421,24));space(root,12);root.addView(profile,new LinearLayout.LayoutParams(-1,dp(48)));profile.setOnClickListener(v->openProfile());
        deleteAccount=new Button(this);deleteAccount.setText("Delete my Beta account");deleteAccount.setTextColor(0xfff2f1ea);deleteAccount.setAllCaps(false);deleteAccount.setBackground(bg(0xff482d29,24));space(root,12);root.addView(deleteAccount,new LinearLayout.LayoutParams(-1,dp(48)));deleteAccount.setOnClickListener(v->confirmDelete(deleteAccount));
        signOut.setOnClickListener(v->signOut());
        action.setOnClickListener(v->{if(mode.equals("google"))google();else email();});
        Fonts.setContentView(this,scroll);
        FirebaseUser current=auth.getCurrentUser();status.setText(current==null?"Not signed in.":"Signed in to the Beta project.");
    }
    private void space(LinearLayout l,int n){l.addView(new View(this),new LinearLayout.LayoutParams(1,dp(n)));}
    private void busy(boolean b){working=b;action.setEnabled(!b);signOut.setEnabled(!b);}
    private boolean ageConfirmed(){
        if(birthday==null){status.setText("Enter your date of birth to continue.");return false;}
        java.util.Calendar now=java.util.Calendar.getInstance();
        int age=now.get(java.util.Calendar.YEAR)-birthday.getYear();
        int nowMonth=now.get(java.util.Calendar.MONTH), nowDay=now.get(java.util.Calendar.DAY_OF_MONTH);
        if(nowMonth<birthday.getMonth()||(nowMonth==birthday.getMonth()&&nowDay<birthday.getDayOfMonth()))age--;
        if(age<13){status.setText("Meranoli is for people 13 and older. We cannot create an account for you.");return false;}
        return true;
    }
    private String error(Exception e){
        if(e instanceof FirebaseNetworkException)return "No connection. Check your internet and try again.";
        if(e instanceof FirebaseAuthException){String code=((FirebaseAuthException)e).getErrorCode();
            if("ERROR_ADMIN_RESTRICTED_OPERATION".equals(code))return "Account creation is disabled in Beta Firebase settings.";
            if("ERROR_TOO_MANY_REQUESTS".equals(code))return "Too many attempts. Please wait and try again.";
            if("ERROR_WEAK_PASSWORD".equals(code))return "That password does not meet the Firebase password policy.";
            if("ERROR_OPERATION_NOT_ALLOWED".equals(code))return "This sign-in method is not enabled for Beta.";
        }
        return "Could not complete sign-in. Check your details and try again.";
    }
    private void email(){
        if(working)return;
        if(mode.equals("signup")&&!ageConfirmed())return;
        String address=email.getText().toString().trim();String secret=password.getText().toString();
        if(address.isEmpty()||secret.isEmpty()){status.setText("Enter your email and password.");return;}
        if(mode.equals("signup")){
            String name=username==null?"":username.getText().toString().trim();
            if(!ProfileApi.validUsername(name)){status.setText("Use a username of 1–30 letters, numbers, periods or underscores.");return;}
            if(secret.length()<10){status.setText("Use a password of at least 10 characters.");return;}
            if(secret.equalsIgnoreCase(name)||secret.equalsIgnoreCase(address)){status.setText("Your password cannot be your username or email.");return;}
        }
        busy(true);status.setText(mode.equals("signup")?"Creating your Beta account…":"Signing in…");
        if(mode.equals("signup")){
            auth.createUserWithEmailAndPassword(address,secret).addOnCompleteListener(this, task->{
                password.setText("");
                if(!task.isSuccessful()){busy(false);status.setText(error(task.getException()));return;}
                FirebaseUser user=auth.getCurrentUser();if(user==null){busy(false);status.setText("Account created, but the verification email could not be sent. Try signing in.");return;}
                getSharedPreferences("pending_username",MODE_PRIVATE).edit().putString(user.getUid(),username.getText().toString().trim()).apply();
                user.sendEmailVerification().addOnCompleteListener(this, sent->{auth.signOut();busy(false);status.setText(sent.isSuccessful()?"Account created. Check your email for the verification link, then sign in.":"Account created, but verification email failed. Sign in to request another.");});
            });
        }else{
            auth.signInWithEmailAndPassword(address,secret).addOnCompleteListener(this, task->{password.setText("");busy(false);
                if(!task.isSuccessful()){status.setText(error(task.getException()));return;}
                FirebaseUser user=auth.getCurrentUser();
                if(user!=null&&!user.isEmailVerified()){
                    status.setText("Please verify your email before using Beta.");
                    new AlertDialog.Builder(this).setTitle("Verify your email").setMessage("Open the verification link sent to your email. Need another email?")
                        .setNegativeButton("Not now",(d,w)->auth.signOut())
                        .setNeutralButton("Delete Beta account",(d,w)->confirmDelete(deleteAccount))
                        .setPositiveButton("Resend",(d,w)->{busy(true);user.sendEmailVerification().addOnCompleteListener(this, sent->{auth.signOut();busy(false);status.setText(sent.isSuccessful()?"Verification email sent. Check your inbox.":"Could not send verification. Wait and try again.");});})
                        .setOnCancelListener(d->auth.signOut()).show();return;
                }
                rememberMethod("email");status.setText("Signed in to Meranoli Beta.");continueAfterSignIn();
            });
        }
    }
    private String lastMethod(){return getSharedPreferences("auth_prefs",MODE_PRIVATE).getString("last_method","");}
    private void rememberMethod(String method){getSharedPreferences("auth_prefs",MODE_PRIVATE).edit().putString("last_method",method).apply();}
    private TextView lastUsedTag(){TextView t=label("Last used",12);t.setTextColor(MUTED);t.setPadding(dp(4),0,0,dp(4));return t;}
    private void resetPassword(){
        if(working)return;
        String address=email==null?"":email.getText().toString().trim();
        if(address.isEmpty()){status.setText("Enter your email above, then tap Forgot password again.");return;}
        busy(true);status.setText("Sending reset link…");
        auth.sendPasswordResetEmail(address).addOnCompleteListener(this,task->{
            busy(false);
            if(task.isSuccessful())status.setText("If an account exists for that email, a reset link has been sent. Check your inbox. Google-only accounts can set a password from that link.");
            else status.setText(error(task.getException()));
        });
    }
    private void google(){
        if(working||!ageConfirmed())return;
        new AlertDialog.Builder(this).setTitle("Continue with Google")
            .setMessage("Meranoli is for people 13 and older. A first Google sign-in may create a new account in the Beta Firebase project.")
            .setNegativeButton("Cancel",(d,w)->{})
            .setPositiveButton("Continue",(d,w)->launchGoogle()).show();
    }
    private void launchGoogle(){
        busy(true);status.setText("Opening Google sign-in…");
        try{
            GetSignInWithGoogleOption opt=new GetSignInWithGoogleOption.Builder(getString(R.string.default_web_client_id)).build();
            GetCredentialRequest req=new GetCredentialRequest.Builder().addCredentialOption(opt).build();
            credentials.getCredentialAsync(this,req,googleCancellation,mainExecutor,new CredentialManagerCallback<GetCredentialResponse,GetCredentialException>(){
                @Override public void onResult(GetCredentialResponse result){
                    try{
                        Credential c=result.getCredential();
                        if(!(c instanceof CustomCredential)||!GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(c.getType())){busy(false);status.setText("Google returned an unsupported credential.");return;}
                        GoogleIdTokenCredential token=GoogleIdTokenCredential.createFrom(((CustomCredential)c).getData());
                        auth.signInWithCredential(GoogleAuthProvider.getCredential(token.getIdToken(),null)).addOnCompleteListener(AuthActivity.this,task->{busy(false);if(task.isSuccessful()){FirebaseUser user=auth.getCurrentUser();if(user!=null&&user.isEmailVerified()){rememberMethod("google");status.setText("Signed in to Meranoli Beta.");continueAfterSignIn();}else status.setText("A verified email is required for the Beta profile.");}else status.setText(error(task.getException()));});
                    }catch(Exception ex){busy(false);status.setText("Google sign-in could not be completed. Please try again.");}
                }
                @Override public void onError(GetCredentialException e){busy(false);status.setText("Google sign-in was cancelled or unavailable. Please try again.");}
            });
        }catch(Exception ex){busy(false);status.setText("Google sign-in is unavailable on this device.");}
    }
    private void openProfile(){startActivity(new Intent(this,ProfileSetupActivity.class));}
    private void continueAfterSignIn(){
        FirebaseUser user=auth.getCurrentUser();if(user==null||!user.isEmailVerified())return;
        if(getSharedPreferences("onboarding",MODE_PRIVATE).getBoolean("done_"+user.getUid(),false)){
            startActivity(new Intent(this,SocialPreviewActivity.class));
        }else{
            startAttribution();
        }
    }
    private void startAttribution(){Intent intent=new Intent(this,AttributionPreviewActivity.class);intent.putExtra("onboarding",true);startActivityForResult(intent,701);}
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);if(result!=RESULT_OK)return;
        FirebaseUser user=auth.getCurrentUser();if(user==null||!user.isEmailVerified())return;
        if(request==701){Intent i=new Intent(this,QuestionnaireActivity.class);i.putExtra("onboarding",true);startActivityForResult(i,702);}
        else if(request==702){Intent i=new Intent(this,ProfileSetupActivity.class);i.putExtra("onboarding",true);startActivityForResult(i,703);}
        else if(request==703){getSharedPreferences("onboarding",MODE_PRIVATE).edit().putBoolean("done_"+user.getUid(),true).apply();startActivity(new Intent(this,SocialPreviewActivity.class));}
    }
    private void confirmDelete(Button delete){
        if(working)return;FirebaseUser user=auth.getCurrentUser();if(user==null){status.setText("Sign in to the Beta account you want to delete.");return;}
        new AlertDialog.Builder(this).setTitle("Delete your Beta account?").setMessage("This removes your Beta sign-in, username and private profile photo, but a hashed security marker remains. It does not delete your original Meranoli account. You must have signed in recently.").setNegativeButton("Cancel",null).setPositiveButton("Delete Beta account",(d,w)->{
            busy(true);delete.setEnabled(false);status.setText("Deleting Beta account…");
            new FirebaseAccountDeletion().delete(err->{if(isFinishing()||isDestroyed())return;busy(false);delete.setEnabled(true);
                if(err==null){status.setText("Your Beta account and profile data were deleted.");return;}
                if("reauthentication_required".equals(err)||"authentication_required".equals(err)){status.setText("Sign out, sign back in to this Beta account, then retry deletion.");return;}
                if("profile_deleted_reauthenticate".equals(err)){status.setText("Profile data was removed but the Beta sign-in account remains. Sign out, sign back in and retry deletion.");return;}
                if("profile_deleted_retry".equals(err)){status.setText("Profile data was removed but the Beta sign-in account may remain. Check your connection and retry deletion.");return;}
                if("rate_limited".equals(err)){status.setText("Too many requests. Wait and retry deletion.");return;}
                status.setText("Deletion is incomplete or unconfirmed. Profile data may have been removed, but your sign-in account may remain. Sign in to the same Beta account and retry.");
            });
        }).show();
    }
    private void signOut(){
        auth.signOut();if(password!=null)password.setText("");status.setText("Signed out of Meranoli Beta.");
        try{credentials.clearCredentialStateAsync(new ClearCredentialStateRequest(),null,mainExecutor,new CredentialManagerCallback<Void,ClearCredentialException>(){
            @Override public void onResult(Void unused){}
            @Override public void onError(ClearCredentialException e){status.setText("Signed out of Firebase, but the device could not clear credential-provider state.");}
        });}catch(Exception e){status.setText("Signed out of Firebase, but the device could not clear credential-provider state.");}
    }
    @Override protected void onDestroy(){googleCancellation.cancel();super.onDestroy();}
}
