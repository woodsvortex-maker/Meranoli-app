package com.meranoli.beta;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Private beta profile. This is not a production account-management screen. */
public final class ProfileSetupActivity extends Activity {
 private static final int PICK=7331, INK=0xff272421, BACK=0xfff6f3ee, MUTED=0xff797570, PEACH=0xff060706;
 private static final ExecutorService IMAGES=Executors.newSingleThreadExecutor();
 private final FirebaseProfileClient profiles=new FirebaseProfileClient();
 private final FirebaseAvatarClient avatars=new FirebaseAvatarClient();
 private EditText username; private TextView status; private Button next,photo,remove; private ImageView picture;
 private byte[] pending; private String claimed; private boolean busy;
 private boolean reduceMotion(){return android.provider.Settings.Global.getFloat(getContentResolver(),android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,1f)==0f;}
 /** Fields rise in one after another; the avatar gives one soft pulse. Reduced-motion: no movement. */
 private void playEntry(LinearLayout root){
  if(reduceMotion())return;
  for(int i=0;i<root.getChildCount();i++){View c=root.getChildAt(i);c.setAlpha(0f);c.setTranslationY(dp(12));c.animate().alpha(1f).translationY(0).setStartDelay(i*50L).setDuration(300).start();}
  if(picture!=null)picture.animate().scaleX(1.06f).scaleY(1.06f).setStartDelay(200).setDuration(220).withEndAction(()->picture.animate().scaleX(1f).scaleY(1f).setDuration(220).start()).start();
 }
 /** Buttons shrink slightly while pressed, then spring back. */
 private void pressFeedback(View v){
  v.setOnTouchListener((w,e)->{int a=e.getActionMasked();if(a==android.view.MotionEvent.ACTION_DOWN)w.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80).start();else if(a==android.view.MotionEvent.ACTION_UP||a==android.view.MotionEvent.ACTION_CANCEL)w.animate().scaleX(1f).scaleY(1f).setDuration(120).start();return false;});
 }
 private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 private TextView text(String value,int size,int color){TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(color);return v;}
 private void space(LinearLayout p,int n){p.addView(new View(this),new LinearLayout.LayoutParams(1,dp(n)));}
 private Button button(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(INK);b.setTextSize(15);b.setBackground(shape(0xffeae5df,16));return b;}
 @Override public void onCreate(Bundle state){
  super.onCreate(state);getWindow().setStatusBarColor(BACK);getWindow().setNavigationBarColor(BACK);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
  FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();if(u==null||!u.isEmailVerified()){new AlertDialog.Builder(this).setMessage("Sign in with a verified Beta account to set up a profile.").setPositiveButton("OK",(d,w)->finish()).setOnCancelListener(d->finish()).show();return;}
  ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(BACK);scroll.setFillViewport(true);
  scroll.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i.consumeSystemWindowInsets();});
  LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(28),dp(22),dp(28),dp(28));scroll.addView(root);Fonts.setContentView(this,scroll);scroll.post(()->{playEntry(root);if(next!=null)pressFeedback(next);});
  TextView close=text("✕  Close",16,INK);close.setGravity(Gravity.END);close.setOnClickListener(v->finish());root.addView(close);space(root,14);
  TextView step=text("PROFILE SETUP",14,INK);step.setTypeface(null,Typeface.BOLD);root.addView(step);space(root,16);
  TextView title=text("Make it yours",30,INK);root.addView(title);space(root,24);
  picture=new ImageView(this);picture.setImageResource(R.drawable.ic_avatar_silhouette);picture.setColorFilter(0xff53463c);picture.setBackground(shape(0xffeae5df,100));picture.setClipToOutline(true);picture.setPadding(dp(22),dp(22),dp(22),dp(22));picture.setScaleType(ImageView.ScaleType.CENTER_CROP);
  LinearLayout.LayoutParams pic=new LinearLayout.LayoutParams(dp(112),dp(112));pic.gravity=Gravity.CENTER;root.addView(picture,pic);space(root,10);
  photo=button("Photo uploads paused");root.addView(photo,new LinearLayout.LayoutParams(-1,dp(48)));space(root,6);
  remove=button("Remove saved photo");root.addView(remove,new LinearLayout.LayoutParams(-1,dp(44)));space(root,24);
  root.addView(text("Username",17,INK));space(root,8);username=new EditText(this);username.setSingleLine(true);username.setHint("Choose your username");username.setTextColor(INK);username.setHintTextColor(0xff908b87);username.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);username.setFilters(new InputFilter[]{new InputFilter.LengthFilter(30)});username.setBackground(shape(0xffeae5df,10));username.setPadding(dp(14),0,dp(14),0);root.addView(username,new LinearLayout.LayoutParams(-1,dp(54)));space(root,8);
  root.addView(text("Up to 30 characters. Letters, numbers, periods and underscores. Your first username is permanent in this Beta.",13,MUTED));space(root,12);
  root.addView(text("Photo uploads are paused while safety checks are added. You can remove a previously saved photo.",13,MUTED));space(root,14);
  status=text("Connecting to your profile…",14,MUTED);root.addView(status);space(root,16);
  next=button("Continue");next.setTextColor(0xfff2f1ea);next.setBackground(shape(PEACH,16));root.addView(next,new LinearLayout.LayoutParams(-1,dp(52)));
  picture.setContentDescription("Photo uploads are paused");picture.setOnClickListener(v->status.setText("Photo uploads are paused while safety checks are added."));photo.setOnClickListener(v->status.setText("Photo uploads are paused while safety checks are added."));remove.setOnClickListener(v->confirmRemove());next.setOnClickListener(v->save());setBusy(true);load();
 }
 private boolean alive(){return !isFinishing()&&!isDestroyed();}
 private void setBusy(boolean value){busy=value;if(next!=null){next.setEnabled(!value);photo.setEnabled(false);remove.setEnabled(!value);username.setEnabled(!value&&claimed==null);}}
 private String message(String error){if("authentication_required".equals(error))return "Please sign in again with a verified Beta account.";if("rate_limited".equals(error))return "Too many requests. Wait and try again.";if("username_required".equals(error))return "Choose a username before managing your photo.";return "Profile service is unavailable. Check your connection and try again.";}
 private void load(){profiles.execute("own",null,(result,error)->{if(!alive())return;if(error!=null){status.setText(message(error));setBusy(false);return;}claimed=result.username;if(claimed!=null){username.setText(claimed);status.setText("Username saved: "+claimed);loadPhoto();}else{FirebaseUser signedIn=FirebaseAuth.getInstance().getCurrentUser();String pendingName=signedIn==null?"":getSharedPreferences("pending_username",MODE_PRIVATE).getString(signedIn.getUid(),"");if(!pendingName.isEmpty())username.setText(pendingName);status.setText("Choose a username to continue.");setBusy(false);}});}
 private void loadPhoto(){avatars.execute("GET",null,(result,error)->{if(!alive())return;if(error==null&&"ok".equals(result.status)){Bitmap b=BitmapFactory.decodeByteArray(result.jpeg,0,result.jpeg.length);if(b!=null){picture.clearColorFilter();picture.setPadding(0,0,0,0);picture.setImageBitmap(b);photo.setText("Photo uploads paused");}}else if(error!=null)status.setText("Username saved. Photo could not be loaded; try again later.");setBusy(false);});}
 private void save(){if(busy)return;if(claimed!=null){uploadOrFinish();return;}String name=username.getText().toString();if(!ProfileApi.validUsername(name)){status.setText("Use 1–30 letters, numbers, periods or underscores.");return;}
  new AlertDialog.Builder(this).setTitle("Confirm username").setMessage("Claim "+name+"? Your first username cannot be changed in this Beta.").setNegativeButton("Cancel",null).setPositiveButton("Claim",(d,w)->{setBusy(true);status.setText("Claiming username…");profiles.execute("claim",name,(result,error)->{if(!alive())return;if(error!=null){status.setText(message(error));setBusy(false);return;}if("unavailable".equals(result.status)){status.setText("That username is already taken. Try another.");setBusy(false);return;}claimed=result.username;username.setText(claimed);setBusy(false);uploadOrFinish();});}).show();
 }
 private void uploadOrFinish(){if(pending==null){status.setText("Profile saved: "+claimed);new AlertDialog.Builder(this).setMessage("Your Beta username is saved.").setPositiveButton("Done",(d,w)->finishSaved()).show();return;}setBusy(true);status.setText("Saving photo…");avatars.execute("POST",pending,(result,error)->{if(!alive())return;setBusy(false);if(error!=null){status.setText("Username saved, but the photo was not uploaded.");new AlertDialog.Builder(this).setMessage("The photo could not be saved. Continue without it or stay and try again?").setNegativeButton("Stay",null).setPositiveButton("Continue without photo",(d,w)->{pending=null;finishSaved();}).show();return;}pending=null;status.setText("Profile and private photo saved.");new AlertDialog.Builder(this).setMessage("Your Beta profile is saved.").setPositiveButton("Done",(d,w)->finishSaved()).show();});}
 private void finishSaved(){setResult(RESULT_OK);finish();}
 private void pick(){if(busy)return;try{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("image/*");startActivityForResult(i,PICK);}catch(Exception e){status.setText("No photo picker is available on this device.");}}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request!=PICK||result!=RESULT_OK||data==null||data.getData()==null)return;Uri uri=data.getData();setBusy(true);status.setText("Preparing selected photo…");IMAGES.execute(()->{byte[] output=null;try{output=prepare(uri);}catch(Exception|OutOfMemoryError ignored){}final byte[] bytes=output;runOnUiThread(()->{if(!alive())return;setBusy(false);if(bytes==null){status.setText("Could not use that photo. Select a smaller image.");return;}pending=bytes;Bitmap b=BitmapFactory.decodeByteArray(bytes,0,bytes.length);picture.clearColorFilter();picture.setPadding(0,0,0,0);picture.setImageBitmap(b);photo.setText("Change selected photo");status.setText("Photo selected. It will only be uploaded when you continue.");});});}
 private byte[] prepare(Uri uri)throws Exception{
  ByteArrayOutputStream buf=new ByteArrayOutputStream();try(InputStream in=getContentResolver().openInputStream(uri)){if(in==null)throw new Exception();byte[] part=new byte[8192];int n;while((n=in.read(part))!=-1){if(buf.size()+n>10*1024*1024)throw new Exception();buf.write(part,0,n);}}byte[] raw=buf.toByteArray();
  BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(raw,0,raw.length,bounds);if(bounds.outWidth<1||bounds.outHeight<1||bounds.outWidth>40000||bounds.outHeight>40000)throw new Exception();
  BitmapFactory.Options options=new BitmapFactory.Options();options.inSampleSize=1;while(bounds.outWidth/options.inSampleSize>2048||bounds.outHeight/options.inSampleSize>2048)options.inSampleSize*=2;
  Bitmap source=BitmapFactory.decodeByteArray(raw,0,raw.length,options);if(source==null)throw new Exception();int orientation=ExifInterface.ORIENTATION_NORMAL;try{orientation=new ExifInterface(new ByteArrayInputStream(raw)).getAttributeInt(ExifInterface.TAG_ORIENTATION,ExifInterface.ORIENTATION_NORMAL);}catch(Exception ignored){}
  Matrix m=new Matrix();switch(orientation){case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:m.setScale(-1,1);break;case ExifInterface.ORIENTATION_ROTATE_180:m.setRotate(180);break;case ExifInterface.ORIENTATION_FLIP_VERTICAL:m.setScale(1,-1);break;case ExifInterface.ORIENTATION_TRANSPOSE:m.setRotate(90);m.postScale(-1,1);break;case ExifInterface.ORIENTATION_ROTATE_90:m.setRotate(90);break;case ExifInterface.ORIENTATION_TRANSVERSE:m.setRotate(-90);m.postScale(-1,1);break;case ExifInterface.ORIENTATION_ROTATE_270:m.setRotate(-90);break;default:break;}
  Bitmap oriented=Bitmap.createBitmap(source,0,0,source.getWidth(),source.getHeight(),m,true);int side=Math.min(oriented.getWidth(),oriented.getHeight());Bitmap crop=Bitmap.createBitmap(oriented,(oriented.getWidth()-side)/2,(oriented.getHeight()-side)/2,side,side);int size=Math.min(512,side);Bitmap scaled=Bitmap.createScaledBitmap(crop,size,size,true);ByteArrayOutputStream out=new ByteArrayOutputStream();if(!scaled.compress(Bitmap.CompressFormat.JPEG,85,out)||out.size()>AvatarApi.MAX_BYTES)throw new Exception();return out.toByteArray();
 }
 private void confirmRemove(){if(pending!=null){pending=null;picture.setImageResource(R.drawable.ic_avatar_silhouette);picture.setColorFilter(0xff53463c);picture.setPadding(dp(22),dp(22),dp(22),dp(22));photo.setText("Photo uploads paused");status.setText("Selected photo removed. Your saved photo is unchanged.");return;}if(claimed==null){status.setText("No saved photo to remove.");return;}new AlertDialog.Builder(this).setTitle("Remove saved photo?").setMessage("This removes your private Beta profile photo.").setNegativeButton("Cancel",null).setPositiveButton("Remove",(d,w)->{setBusy(true);avatars.execute("DELETE",null,(result,error)->{if(!alive())return;setBusy(false);if(error!=null){status.setText(message(error));return;}picture.setImageResource(R.drawable.ic_avatar_silhouette);picture.setColorFilter(0xff53463c);picture.setPadding(dp(22),dp(22),dp(22),dp(22));photo.setText("Photo uploads paused");status.setText("Saved photo removed.");});}).show();}
}
