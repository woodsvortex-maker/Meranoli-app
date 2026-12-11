package com.meranoli.beta;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Movie;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import java.io.InputStream;

/** Image-faithful onboarding preview and the existing private Beta auth. */
public final class MainActivity extends Activity {
  private String page="splash";
  private Preview preview;
  private Button[] welcomeTargets;
  private Button introButton;
  private long splashStarted,loadingStarted;
  private boolean reduceMotion;
  private int selected=-1;
  private final Handler handler=new Handler(Looper.getMainLooper());
  private static final int OBS=0xff060706;
  @Override public void onCreate(Bundle state){
    super.onCreate(state);
    getWindow().getDecorView().setSystemUiVisibility(0);
    getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
    getWindow().setStatusBarColor(OBS);getWindow().setNavigationBarColor(OBS);
    splashStarted=SystemClock.uptimeMillis();
    try{reduceMotion=Settings.Global.getFloat(getContentResolver(),Settings.Global.ANIMATOR_DURATION_SCALE,1f)==0f;}catch(Exception ignored){}
    preview=new Preview();
    preview.setOnApplyWindowInsetsListener((view,insets)->{
      view.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());return insets.consumeSystemWindowInsets();
    });
    FrameLayout container=new FrameLayout(this);
    container.addView(preview,new FrameLayout.LayoutParams(-1,-1));
    welcomeTargets=new Button[4];
    String[] labels={"Continue with Google","Sign up with email","Sign in","Meranoli Beta previews and settings"};
    for(int j=0;j<welcomeTargets.length;j++){
      Button button=new Button(this);button.setText("");button.setContentDescription(labels[j]);
      button.setBackgroundColor(Color.TRANSPARENT);button.setElevation(0);button.setMinHeight(0);button.setMinimumHeight(0);
      button.setMinWidth(0);button.setMinimumWidth(0);button.setPadding(0,0,0,0);button.setVisibility(View.GONE);
      welcomeTargets[j]=button;container.addView(button,new FrameLayout.LayoutParams(1,1));
    }
    welcomeTargets[0].setOnClickListener(v->auth("google"));
    welcomeTargets[1].setOnClickListener(v->auth("signup"));
    welcomeTargets[2].setOnClickListener(v->auth("signin"));
    welcomeTargets[3].setOnClickListener(v->showBetaMenu());
    welcomeTargets[3].setOnLongClickListener(v->{showBetaMenu();return true;});
    introButton=new Button(this);introButton.setText("");introButton.setContentDescription("Get started");
    introButton.setBackgroundColor(Color.TRANSPARENT);introButton.setElevation(0);introButton.setMinHeight(0);introButton.setMinimumHeight(0);
    introButton.setMinWidth(0);introButton.setMinimumWidth(0);introButton.setPadding(0,0,0,0);introButton.setVisibility(View.GONE);
    introButton.setOnClickListener(v->startFirstRunSurvey());container.addView(introButton,new FrameLayout.LayoutParams(1,1));
    Fonts.setContentView(this,container);
    if(state!=null){String s=state.getString("page");selected=state.getInt("selected",-1);if("welcome".equals(s)||"introduction".equals(s)||"settings".equals(s)||"question".equals(s)){show(s);return;}if("question_external".equals(s)){show("welcome");return;}if("loading".equals(s)){startLoading();return;}}
  }
  @Override protected void onSaveInstanceState(Bundle out){out.putString("page",page);out.putInt("selected",selected);super.onSaveInstanceState(out);}
  @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);super.onDestroy();}
  private void setWelcomeTargets(boolean visible){for(Button b:welcomeTargets)b.setVisibility(visible?View.VISIBLE:View.GONE);}
  private void showBetaMenu(){
    new AlertDialog.Builder(this).setTitle("Meranoli Beta previews")
      .setItems(new String[]{"Settings", "Social design preview", "Preview welcome introduction", "Replay questionnaire preview", "Preview attribution", "Beta profile setup", "Reels preview", "Feed preview"},(dialog,which)->{
        if(which==0)show("settings");
        else if(which==1)startActivity(new Intent(this,SocialPreviewActivity.class));
        else if(which==2)show("introduction");
        else if(which==3){selected=-1;show("question");}
        else if(which==4)startActivity(new Intent(this,AttributionPreviewActivity.class));
        else if(which==6)startActivity(new Intent(this,ReelsActivity.class));
        else if(which==7)startActivity(new Intent(this,FeedActivity.class));
        else startActivity(new Intent(this,ProfileSetupActivity.class));
      }).setNegativeButton("Cancel",null).show();
  }
  private void show(String p){
    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);setWelcomeTargets(false);introButton.setVisibility(View.GONE);
    if("question".equals(p)){page="question_external";startActivityForResult(new Intent(this,QuestionnaireActivity.class),501);return;}
    page=p;preview.load(p);setWelcomeTargets("welcome".equals(p));introButton.setVisibility("introduction".equals(p)?View.VISIBLE:View.GONE);
  }
  @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){super.onActivityResult(requestCode,resultCode,data);if(requestCode==501)startLoading();if(requestCode==502){show("welcome");auth("signup");}}
  /** First run: intro -> optional questions -> sign-up. Closing the questions early still goes to sign-up. */
  private void startFirstRunSurvey(){page="question_external";startActivityForResult(new Intent(this,QuestionnaireActivity.class),502);}
  private void afterSplash(){
    android.content.SharedPreferences prefs=getPreferences(MODE_PRIVATE);
    boolean signedIn=false;try{signedIn=FirebaseAuth.getInstance().getCurrentUser()!=null;}catch(Exception e){android.util.Log.w("MeranoliIntro","Could not inspect local sign-in state",e);}
    boolean seen=prefs.getBoolean("intro_seen",false),legacyDone=prefs.getBoolean("question_preview_done",false);
    if(IntroRoute.shouldShow(seen,legacyDone,signedIn)){
      if(!prefs.edit().putBoolean("intro_seen",true).commit())android.util.Log.w("MeranoliIntro","Could not persist intro state");
      show("introduction");
    }else{
      show("welcome");
      com.google.firebase.auth.FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();
      if(u!=null&&u.isEmailVerified()&&!getSharedPreferences("onboarding",MODE_PRIVATE).getBoolean("done_"+u.getUid(),false)){
        Intent i=new Intent(this,AuthActivity.class);i.putExtra("mode","signin");i.putExtra("resume_onboarding",true);startActivity(i);
      }
    }
  }
  private void finishQuestion(){getPreferences(MODE_PRIVATE).edit().putBoolean("question_preview_done",true).apply();show("welcome");}
  private void startLoading(){show("loading");loadingStarted=SystemClock.uptimeMillis();handler.postDelayed(()->{if(!isFinishing()&&page.equals("loading"))finishQuestion();},reduceMotion?300:2500);}
  private void auth(String mode){Intent i=new Intent(this,AuthActivity.class);i.putExtra("mode",mode);startActivity(i);}
  @Override public void onBackPressed(){if(page.equals("settings"))show("welcome");else if(page.equals("splash"))afterSplash();else if(page.equals("introduction"))show("welcome");else if(page.equals("question")||page.equals("loading"))finishQuestion();else super.onBackPressed();}
  final class Preview extends View {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private Bitmap image,logo,wordmark,questionCard,questionBackground;
    private Movie loading;
    private final SplashMotion splashMotion;
    private final Rect src=new Rect();
    private final RectF dest=new RectF(),questionDest=new RectF();
    private long touchDownAt;
    Preview(){
      super(MainActivity.this);setLayerType(View.LAYER_TYPE_SOFTWARE,null);
      splashMotion=new SplashMotion(MainActivity.this);
      logo=BitmapFactory.decodeResource(getResources(),R.drawable.splash_logo);
      try(InputStream in=getAssets().open("wordmark_transparent.png")){wordmark=BitmapFactory.decodeStream(in);}catch(Exception ignored){}
      try(InputStream in=getAssets().open("questionnaire_card.png")){questionCard=BitmapFactory.decodeStream(in);}catch(Exception ignored){}
      try(InputStream in=getAssets().open("questionnaire_background.png")){questionBackground=BitmapFactory.decodeStream(in);}catch(Exception ignored){}
      try(InputStream in=getAssets().open("loading_neon.gif")){loading=Movie.decodeStream(in);}catch(Exception ignored){}
    }
    void load(String p){
      if(image!=null){image.recycle();image=null;}
      setContentDescription(p.equals("introduction")?"Meranoli Beta. Meet your people. Share what matters.":null);
      if(p.equals("welcome")||p.equals("settings")||p.equals("introduction")){
        String asset=p.equals("welcome")?"welcome_cinematic_social.png":p.equals("introduction")?"onboarding_intro_approved.png":"settings.png";
        try(InputStream in=getAssets().open(asset)){image=BitmapFactory.decodeStream(in);}catch(Exception e){new AlertDialog.Builder(MainActivity.this).setMessage("The preview image could not be loaded.").setPositiveButton("OK",null).show();}
      }invalidate();
    }
    @Override protected void onDraw(Canvas c){
      super.onDraw(c);c.drawColor(OBS);
      float left=getPaddingLeft(),top=getPaddingTop(),right=getWidth()-getPaddingRight(),bottom=getHeight()-getPaddingBottom();float availW=right-left,availH=bottom-top;if(availW<=0||availH<=0)return;
      if(page.equals("splash")){
        long t=SystemClock.uptimeMillis()-splashStarted;
        if(SplashGeometry.finished(t,reduceMotion)){afterSplash();return;}
        splashMotion.draw(c,left,top,availW,availH,t,reduceMotion);
        postInvalidateOnAnimation();return;
      }
      if(page.equals("question")){
        if(questionBackground==null||questionCard==null)return;
        float bgScale=Math.max(availW/questionBackground.getWidth(),availH/questionBackground.getHeight());float bw=questionBackground.getWidth()*bgScale,bh=questionBackground.getHeight()*bgScale;
        c.drawBitmap(questionBackground,null,new RectF(left+(availW-bw)/2,top+(availH-bh)/2,left+(availW+bw)/2,top+(availH+bh)/2),paint);
        float sc=Math.min(availW*.90f/questionCard.getWidth(),availH*.87f/questionCard.getHeight());float cw=questionCard.getWidth()*sc,ch=questionCard.getHeight()*sc;
        questionDest.set(left+(availW-cw)/2,top+(availH-ch)/2,left+(availW+cw)/2,top+(availH+ch)/2);c.drawBitmap(questionCard,null,questionDest,paint);
        if(selected>=0){float[] sy={523f,565f,608f};float x=questionDest.left+(197f-119f)*sc,y=questionDest.top+(sy[selected]-194f)*sc;paint.setColor(0xff20392a);c.drawCircle(x,y,5.8f*sc,paint);paint.setColor(0xffffffff);}
        return;
      }
      if(page.equals("loading")){
        if(loading!=null&&loading.width()>0&&loading.height()>0){int d=loading.duration()>0?loading.duration():1200;loading.setTime(reduceMotion?0:(int)((SystemClock.uptimeMillis()-loadingStarted)%d));float s=Math.min(availW/loading.width(),availH/loading.height());float x=left+(availW-loading.width()*s)/2,y=top+(availH-loading.height()*s)/2;c.save();c.translate(x,y);c.scale(s,s);loading.draw(c,0,0);c.restore();if(!reduceMotion)postInvalidateOnAnimation();}
        else{paint.setColor(0xffcdb49e);paint.setTextAlign(Paint.Align.CENTER);paint.setTextSize(16*getResources().getDisplayMetrics().scaledDensity);c.drawText("Preparing your space",left+availW/2,top+availH/2,paint);paint.setTextAlign(Paint.Align.LEFT);paint.setColor(0xffffffff);}return;
      }
      if(image==null)return;
      if(page.equals("welcome")||page.equals("introduction")){
        // The approved image contains no status or navigation indicators.
        src.set(0,0,image.getWidth(),image.getHeight());
        float scale=Math.min(availW/src.width(),availH/src.height()),w=src.width()*scale,h=src.height()*scale;
        dest.set(left+(availW-w)/2,top+(availH-h)/2,left+(availW+w)/2,top+(availH+h)/2);
        c.drawBitmap(image,src,dest,paint);if(page.equals("welcome"))positionWelcomeTargets();else positionIntroButton();return;
      }
      src.set(0,Math.round(image.getHeight()*55f/1536f),image.getWidth(),image.getHeight()-Math.round(image.getHeight()*78f/1536f));float scale=Math.min(availW/src.width(),availH/src.height()),w=src.width()*scale,h=src.height()*scale;
      dest.set(left+(availW-w)/2,top+(availH-h)/2,left+(availW+w)/2,top+(availH+h)/2);c.drawBitmap(image,src,dest,paint);
    }
    private void positionWelcomeTargets(){
      float density=getResources().getDisplayMetrics().density;
      for(int i=0;i<welcomeTargets.length;i++){
        float[] b=WelcomeGeometry.bounds(i,dest.left,dest.top,dest.width(),dest.height(),density);
        int x=Math.round(b[0]),y=Math.round(b[1]),w=Math.max(1,Math.round(b[2]-b[0])),h=Math.max(1,Math.round(b[3]-b[1]));
        FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)welcomeTargets[i].getLayoutParams();
        if(lp.width!=w||lp.height!=h||lp.leftMargin!=x||lp.topMargin!=y){lp.width=w;lp.height=h;lp.leftMargin=x;lp.topMargin=y;welcomeTargets[i].setLayoutParams(lp);}
      }
    }
    private void positionIntroButton(){
      float[] b=IntroGeometry.button(dest.left,dest.top,dest.width(),dest.height(),getResources().getDisplayMetrics().density);
      int x=Math.round(b[0]),y=Math.round(b[1]),w=Math.max(1,Math.round(b[2]-b[0])),h=Math.max(1,Math.round(b[3]-b[1]));
      FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)introButton.getLayoutParams();
      if(lp.width!=w||lp.height!=h||lp.leftMargin!=x||lp.topMargin!=y){lp.width=w;lp.height=h;lp.leftMargin=x;lp.topMargin=y;introButton.setLayoutParams(lp);}
    }
    @Override public boolean onTouchEvent(MotionEvent e){
      if(e.getAction()==MotionEvent.ACTION_DOWN){touchDownAt=SystemClock.uptimeMillis();return true;}
      if(e.getAction()!=MotionEvent.ACTION_UP)return true;
      if(page.equals("question")){
        if(questionCard==null||!questionDest.contains(e.getX(),e.getY()))return true;
        float x=QuestionHitTest.imageX(e.getX(),questionDest.left,questionDest.width());float y=QuestionHitTest.imageY(e.getY(),questionDest.top,questionDest.height());
        int target=QuestionHitTest.target(x,y);
        if(target>=QuestionHitTest.FIRST&&target<=QuestionHitTest.THIRD){selected=target;invalidate();performClick();return true;}
        if(target==QuestionHitTest.NEXT){performClick();if(selected>=0)startLoading();else Toast.makeText(MainActivity.this,"Select one option or tap the X to skip.",Toast.LENGTH_SHORT).show();return true;}
        if(target==QuestionHitTest.BACK||target==QuestionHitTest.CLOSE){performClick();finishQuestion();return true;}
        performClick();return true;
      }
      if(page.equals("welcome")||page.equals("introduction"))return true; // native buttons handle these actions
      if(image==null||!dest.contains(e.getX(),e.getY()))return true;
      float x=(e.getX()-dest.left)/dest.width(),y=(src.top+(e.getY()-dest.top)/dest.height()*src.height())/image.getHeight();
      if(page.equals("settings")){
        if(y<.11f&&x<.2f){show("welcome");return true;}if(y>.41f&&y<.49f){show("welcome");return true;}if(y>.52f&&y<.98f){new AlertDialog.Builder(MainActivity.this).setTitle("Preview only").setMessage("These Settings options are not connected in this preview.").setPositiveButton("OK",null).show();return true;}
      }performClick();return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
  }
}
