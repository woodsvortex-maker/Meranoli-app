package com.meranoli.beta;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Onboarding attribution screen; answers are stored locally per Beta account. */
public final class AttributionPreviewActivity extends Activity {
 private static final int INK=0xff171715, CARD=0xfff6f3ee, MUTED=0xff797570;
 private int selected=-1;
 private RadioButton[] radios;
 private Button next;
 private LinearLayout[] rows;
 private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private GradientDrawable rounded(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 private TextView text(String s,int sp,int color){TextView v=new TextView(this);v.setText(s);v.setTextSize(sp);v.setTextColor(color);return v;}
 private void gap(LinearLayout root,int height){root.addView(new View(this),new LinearLayout.LayoutParams(1,dp(height)));}
 @Override public void onCreate(Bundle saved){
  super.onCreate(saved);getWindow().setStatusBarColor(Color.BLACK);getWindow().setNavigationBarColor(Color.BLACK);
  if(saved!=null){int choice=saved.getInt("choice",-1);if(AttributionChoice.isValid(choice))selected=choice;}
  FrameLayout root=new FrameLayout(this);
  root.setBackgroundColor(0xff090908);
  try(java.io.InputStream in=getAssets().open("questionnaire_warm_bg.jpg")){android.graphics.drawable.BitmapDrawable bg=new android.graphics.drawable.BitmapDrawable(getResources(),in);bg.setGravity(Gravity.FILL);root.setBackground(bg);}catch(Exception ignored){}
  int vertical=Math.max(dp(24),Math.min(dp(80),Math.round(getResources().getDisplayMetrics().heightPixels*0.065f)));
  FrameLayout back=new FrameLayout(this);back.setBackground(rounded(0xffe1d9d0,28));FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams(-1,-1);bp.setMargins(dp(9),vertical+dp(3),dp(9),vertical-dp(3));root.addView(back,bp);
  FrameLayout sheet=new FrameLayout(this);sheet.setBackground(rounded(CARD,28));FrameLayout.LayoutParams sp=new FrameLayout.LayoutParams(-1,-1);sp.setMargins(dp(14),vertical,dp(14),vertical);root.addView(sheet,sp);
  LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(24),dp(22),dp(24),dp(24));sheet.addView(body,new FrameLayout.LayoutParams(-1,-1));
  LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);body.addView(top,new LinearLayout.LayoutParams(-1,dp(48)));
  LinearLayout progress=new LinearLayout(this);progress.setGravity(Gravity.CENTER_VERTICAL);top.addView(progress,new LinearLayout.LayoutParams(0,dp(48),1));
  for(int i=0;i<6;i++){View bar=new View(this);bar.setBackground(rounded(i==0?INK:0xffd4cfca,4));LinearLayout.LayoutParams b=new LinearLayout.LayoutParams(dp(22),dp(4));b.rightMargin=dp(8);progress.addView(bar,b);}
  Button close=new Button(this);close.setText("×");close.setTextSize(20);close.setTextColor(Color.WHITE);close.setAllCaps(false);close.setPadding(0,0,0,0);close.setBackground(new android.graphics.drawable.InsetDrawable(rounded(INK,100),dp(13)));close.setContentDescription("Close attribution");close.setOnClickListener(v->finish());top.addView(close,new LinearLayout.LayoutParams(dp(48),dp(48)));
  gap(body,14);TextView step=text("QUESTION 01",13,INK);step.setTypeface(Typeface.DEFAULT,Typeface.BOLD);body.addView(step);gap(body,16);
  TextView title=text("Where did you hear\nabout Meranoli?",24,INK);title.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));body.addView(title);gap(body,18);
  TextView helper=text("Select one",15,MUTED);body.addView(helper);gap(body,8);
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.setScrollbarFadingEnabled(false);body.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout choices=new LinearLayout(this);choices.setOrientation(LinearLayout.VERTICAL);scroll.addView(choices);
  int[] icons={R.drawable.attribution_color_instagram,R.drawable.attribution_color_facebook,R.drawable.attribution_color_x,R.drawable.attribution_color_reddit,R.drawable.attribution_color_tiktok,R.drawable.attribution_color_youtube,R.drawable.attribution_color_google,R.drawable.survey_openai,R.drawable.survey_claude,R.drawable.survey_googlegemini,0,0,0};
  radios=new RadioButton[AttributionChoice.count()];rows=new LinearLayout[radios.length];
  for(int i=0;i<radios.length;i++){
   final int index=i;LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setMinimumHeight(dp(48));row.setOnClickListener(v->select(index));choices.addView(row,new LinearLayout.LayoutParams(-1,dp(52)));
   rows[i]=row;RadioButton radio=new RadioButton(this);radio.setButtonTintList(android.content.res.ColorStateList.valueOf(INK));radio.setClickable(false);radio.setFocusable(false);radio.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);radios[i]=radio;row.addView(radio,new LinearLayout.LayoutParams(dp(34),dp(48)));
   if(icons[i]!=0){ImageView icon=new ImageView(this);icon.setImageResource(icons[i]);icon.setContentDescription(null);LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(23),dp(23));ip.rightMargin=dp(12);row.addView(icon,ip);}else{View spacer=new View(this);row.addView(spacer,new LinearLayout.LayoutParams(dp(35),1));}
   TextView label=text(AttributionChoice.label(i),16,INK);row.addView(label);row.setContentDescription(AttributionChoice.label(i));row.setFocusable(true);
  }
  if(selected>=0)select(selected);
  gap(body,12);LinearLayout bottom=new LinearLayout(this);bottom.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);body.addView(bottom,new LinearLayout.LayoutParams(-1,dp(50)));
  Button skip=new Button(this);skip.setText("Skip");skip.setTextSize(14);skip.setTextColor(MUTED);skip.setAllCaps(false);skip.setBackgroundColor(Color.TRANSPARENT);skip.setOnClickListener(v->{selected=-1;finishPreview();});bottom.addView(skip,new LinearLayout.LayoutParams(dp(72),dp(48)));
  next=new Button(this);next.setText("Next");next.setTextSize(15);next.setTextColor(0xff594434);next.setAllCaps(false);GradientDrawable button=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xffdfc5b0,0xffc6a58e});button.setCornerRadius(dp(12));next.setBackground(button);next.setOnClickListener(v->{if(selected<0){Toast.makeText(this,"Select one option or skip.",Toast.LENGTH_SHORT).show();return;}finishPreview();});bottom.addView(next,new LinearLayout.LayoutParams(dp(94),dp(48)));
  updateNext();setContentView(root);
 }
 private void select(int index){if(!AttributionChoice.isValid(index))return;selected=index;for(int i=0;i<radios.length;i++){boolean checked=i==selected;radios[i].setChecked(checked);rows[i].setSelected(checked);rows[i].setContentDescription(AttributionChoice.label(i)+(checked?", selected":", not selected"));}updateNext();}
 private void updateNext(){if(next==null)return;boolean enabled=selected>=0;next.setEnabled(enabled);next.setAlpha(enabled?1f:.55f);}
 private void finishPreview(){
  if(getIntent().getBooleanExtra("onboarding",false)){
   com.google.firebase.auth.FirebaseUser user=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();if(user==null){finish();return;}
   android.content.SharedPreferences.Editor e=getSharedPreferences("questionnaire_answers_"+user.getUid(),MODE_PRIVATE).edit();
   java.util.Set<String> answer=new java.util.HashSet<>();if(selected>=0)answer.add(AttributionChoice.label(selected));e.putStringSet("q0",answer).apply();setResult(RESULT_OK);
  }else Toast.makeText(this,"Preview only — your answer was not saved.",Toast.LENGTH_SHORT).show();
  finish();
 }
 @Override protected void onSaveInstanceState(Bundle out){out.putInt("choice",selected);super.onSaveInstanceState(out);}
}
