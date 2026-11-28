package com.meranoli.beta;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/** Four optional locally stored questions. Not a recommendation engine. */
public final class QuestionnaireActivity extends Activity {
  private static final int INK=0xff1c1b19, PAPER=0xfff8f5ef, MUTED=0xff6a655e, BEIGE=0xffad7d56;
  private static final String[] TITLES={"Where did you hear about Meranoli?", "What are you interested in?", "What would you like to see?", "Who would you like to discover?"};
  private static final String[][] OPTIONS={
    {"Instagram","Facebook","X","Reddit","TikTok","YouTube","Google","ChatGPT","Claude","Gemini","A friend or family member","Other","I don’t remember"},
    {"Technology","AI","Gaming","Music","Sports","Fashion","Travel","Food","Photography","Art & Design","Movies & TV","Business","Science","Fitness","Nature","Other"},
    {"Photos","Short videos","Discussions","News and updates","Creative work","Tips and tutorials"},
    {"Creators","Friends and people I know","People with shared interests","Brands and businesses","Communities","I’m open to everyone"}
  };
  private static final String[] ICONS={"instagram","facebook","x","reddit","tiktok","youtube","google","openai","claude","googlegemini","","",""};
  private final ArrayList<CompoundButton> controls=new ArrayList<>();
  private final ArrayList<Set<String>> answers=new ArrayList<>();
  private boolean updating;
  private int step;
  private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
  @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xff060706);getWindow().setNavigationBarColor(0xff060706);
    if(getIntent().getBooleanExtra("onboarding",false))step=1;
    for(int i=0;i<4;i++){Set<String> s=getPreferencesForSurvey(i);answers.add(s);}
    if(b!=null){step=Math.max(0,Math.min(3,b.getInt("step",0)));for(int i=0;i<4;i++){ArrayList<String> v=b.getStringArrayList("a"+i);if(v!=null)answers.set(i,new HashSet<>(v));}}
    render();
  }
  private android.content.SharedPreferences surveyPrefs(){com.google.firebase.auth.FirebaseUser u=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();String name=getIntent().getBooleanExtra("onboarding",false)&&u!=null?"questionnaire_answers_"+u.getUid():"questionnaire_answers";return getSharedPreferences(name,MODE_PRIVATE);}
  private Set<String> getPreferencesForSurvey(int i){return new HashSet<>(surveyPrefs().getStringSet("q"+i,new HashSet<>()));}
  private void persist(){android.content.SharedPreferences.Editor e=surveyPrefs().edit();for(int i=0;i<4;i++)e.putStringSet("q"+i,new HashSet<>(answers.get(i)));e.apply();}
  @Override protected void onSaveInstanceState(Bundle b){b.putInt("step",step);for(int i=0;i<4;i++)b.putStringArrayList("a"+i,new ArrayList<>(answers.get(i)));super.onSaveInstanceState(b);}
  private GradientDrawable round(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
  private TextView text(String value,int size,int color){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);t.setIncludeFontPadding(true);return t;}
  private Button action(String label,boolean filled){Button b=new Button(this);b.setText(label);b.setTextSize(14);b.setAllCaps(false);b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));b.setTextColor(INK);b.setElevation(0);b.setBackground(filled?round(0xffe2d4c4,14):round(Color.TRANSPARENT,14));return b;}
  private void render(){
    controls.clear();FrameLayout root=new FrameLayout(this);root.setBackgroundColor(0xff060706);
    try(InputStream in=getAssets().open("questionnaire_warm_bg.jpg")){BitmapDrawable bg=new BitmapDrawable(getResources(),in);bg.setGravity(Gravity.FILL);root.setBackground(bg);}catch(Exception ignored){}
    // Card inset is small and constant; the content scrolls, not the system bars.
    View sheet=new View(this);sheet.setBackground(round(0xffe5d7c8,22));sheet.setRotation(1.1f);
    FrameLayout.LayoutParams sheetLp=new FrameLayout.LayoutParams(-1,-1);sheetLp.setMargins(dp(13),dp(20),dp(14),dp(20));root.addView(sheet,sheetLp);
    LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(dp(22),dp(18),dp(22),dp(16));card.setBackground(round(PAPER,22));card.setElevation(dp(4));
    FrameLayout.LayoutParams cardLp=new FrameLayout.LayoutParams(-1,-1);cardLp.setMargins(dp(16),dp(22),dp(16),dp(22));root.addView(card,cardLp);
    LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.setOrientation(LinearLayout.HORIZONTAL);
    LinearLayout progress=new LinearLayout(this);progress.setGravity(Gravity.CENTER_VERTICAL);progress.setOrientation(LinearLayout.HORIZONTAL);
    for(int i=0;i<4;i++){View bar=new View(this);bar.setBackground(round(i<=step?INK:0xffd8d2c9,3));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(26),dp(3));p.rightMargin=dp(7);progress.addView(bar,p);}
    header.addView(progress,new LinearLayout.LayoutParams(0,dp(48),1));Button close=action("×",false);close.setTextSize(25);close.setContentDescription("Close questionnaire");close.setOnClickListener(v->{if(getIntent().getBooleanExtra("onboarding",false))finish();else finishSurvey();});header.addView(close,new LinearLayout.LayoutParams(dp(48),dp(48)));card.addView(header);
    ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.setClipToPadding(false);scroll.setVerticalScrollBarEnabled(true);
    LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(0,dp(12),0,dp(12));
    TextView number=text(String.format(java.util.Locale.ROOT,"QUESTION %02d",step+1),12,INK);number.setTypeface(Typeface.DEFAULT,Typeface.BOLD);body.addView(number);
    TextView title=text(TITLES[step],24,INK);title.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));LinearLayout.LayoutParams titlep=new LinearLayout.LayoutParams(-1,-2);titlep.topMargin=dp(14);body.addView(title,titlep);
    TextView helper=text(step==0?"Select one":"Select as many as you like",14,MUTED);LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.topMargin=dp(20);hp.bottomMargin=dp(8);body.addView(helper,hp);
    for(int i=0;i<OPTIONS[step].length;i++){
      final String value=OPTIONS[step][i];CompoundButton option=step==0?new RadioButton(this):new CheckBox(this);
      option.setText(value);option.setTextSize(16);option.setTextColor(INK);option.setMinHeight(dp(48));option.setMinimumHeight(dp(48));option.setGravity(Gravity.CENTER_VERTICAL);option.setPadding(0,dp(4),0,dp(4));option.setButtonDrawable(circleSelector());option.setCompoundDrawablePadding(dp(9));
      if(step==0&&!ICONS[i].isEmpty()){
        int id=getResources().getIdentifier("survey_"+ICONS[i],"drawable",getPackageName());
        if(id!=0){Drawable icon=getDrawable(id).mutate();icon.setBounds(0,0,dp(20),dp(20));option.setCompoundDrawables(icon,null,null,null);}
      }
      option.setChecked(answers.get(step).contains(value));controls.add(option);body.addView(option,new LinearLayout.LayoutParams(-1,-2));
      option.setOnCheckedChangeListener((button,checked)->{if(updating)return;Set<String> set=answers.get(step);
        QuestionnaireAnswers.update(step,set,value,checked);
        updating=true;for(CompoundButton c:controls)c.setChecked(set.contains(c.getText().toString()));updating=false;persist();
      });
    }
    scroll.addView(body);card.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
    LinearLayout footer=new LinearLayout(this);footer.setGravity(Gravity.CENTER_VERTICAL);footer.setOrientation(LinearLayout.HORIZONTAL);
    Button back=action("Back",false);back.setOnClickListener(v->goBack());footer.addView(back,new LinearLayout.LayoutParams(dp(64),dp(48)));
    Button skip=action("Skip",false);skip.setOnClickListener(v->{answers.get(step).clear();persist();next();});footer.addView(skip,new LinearLayout.LayoutParams(dp(58),dp(48)));
    View space=new View(this);footer.addView(space,new LinearLayout.LayoutParams(0,1,1));
    Button next=action(step==3?"Done":"Next",true);next.setOnClickListener(v->next());footer.addView(next,new LinearLayout.LayoutParams(dp(84),dp(48)));card.addView(footer);
    setContentView(root);
  }
  private StateListDrawable circleSelector(){StateListDrawable s=new StateListDrawable();s.addState(new int[]{android.R.attr.state_checked},new Circle(true));s.addState(new int[]{},new Circle(false));return s;}
  private final class Circle extends Drawable {final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);final boolean checked;Circle(boolean c){checked=c;}@Override public int getIntrinsicWidth(){return dp(28);}@Override public int getIntrinsicHeight(){return dp(28);}@Override public void draw(Canvas c){float x=getBounds().centerX(),y=getBounds().centerY(),r=dp(8);p.setColor(INK);p.setStrokeWidth(dp(1.4f));p.setStyle(Paint.Style.STROKE);c.drawCircle(x,y,r,p);if(checked){p.setStyle(Paint.Style.FILL);c.drawCircle(x,y,dp(4.5f),p);}}@Override public void setAlpha(int alpha){p.setAlpha(alpha);}@Override public void setColorFilter(android.graphics.ColorFilter f){p.setColorFilter(f);}@Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}}
  private void next(){persist();if(step==3)finishSurvey();else{step++;render();}}
  private void goBack(){persist();int first=getIntent().getBooleanExtra("onboarding",false)?1:0;if(step>first){step--;render();}else if(first==1)finish();else finishSurvey();}
  private void finishSurvey(){persist();setResult(RESULT_OK);finish();}
  @Override public void onBackPressed(){goBack();}
}
