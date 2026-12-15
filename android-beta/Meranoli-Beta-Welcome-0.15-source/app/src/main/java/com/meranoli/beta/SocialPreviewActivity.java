package com.meranoli.beta;

import com.airbnb.lottie.LottieAnimationView;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.AssetManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.VideoView;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.InputStream;

/** Offline sample navigation and layout study. No social data is stored or sent. */
public final class SocialPreviewActivity extends Activity {
  private int BLACK, INK, WHITE, MUTED, BEIGE, PAPER, SURF;
  private String themeMode;
  /** Reads the theme and sets colours. Dark text colours on beige fills stay fixed. */
  private void loadPalette(){BLACK=AppTheme.bg(this);WHITE=AppTheme.text(this);MUTED=AppTheme.muted(this);SURF=AppTheme.surface(this);INK=AppTheme.ON_BEIGE;BEIGE=AppTheme.BEIGE;PAPER=BLACK;themeMode=AppTheme.mode(this);}
  @Override protected void onResume(){super.onResume();if(themeMode!=null&&!themeMode.equals(AppTheme.mode(this)))recreate();}
  private LinearLayout root,body; private String page="feed";
  private int d(float n){return (int)(getResources().getDisplayMetrics().density*n+.5f);}
  @Override public void onCreate(Bundle s){super.onCreate(s);loadPalette();AppTheme.applyWindow(this,BLACK);if(s!=null)page=s.getString("page","feed");render(page);}
  @Override protected void onSaveInstanceState(Bundle b){b.putString("page",page);super.onSaveInstanceState(b);}
  private GradientDrawable shape(int c,int r,int border){GradientDrawable b=new GradientDrawable();b.setColor(c);b.setCornerRadius(d(r));if(border!=0)b.setStroke(d(1),border);return b;}
  /** Feed story ring: 3 dp Hearth sweep gradient with a 3 dp inner black gap. Not beige. */
  private Drawable storyRing(){
    int[] hearth={0xffFFD700,0xffFF5C00,0xffFF4500,0xff800020,0xff9E4406,0xffFFD700};
    GradientDrawable sweep=new GradientDrawable();sweep.setShape(GradientDrawable.OVAL);sweep.setGradientType(GradientDrawable.SWEEP_GRADIENT);sweep.setGradientCenter(0.5f,0.5f);sweep.setColors(hearth);
    GradientDrawable gap=new GradientDrawable();gap.setShape(GradientDrawable.OVAL);gap.setColor(BLACK);
    android.graphics.drawable.LayerDrawable ld=new android.graphics.drawable.LayerDrawable(new Drawable[]{sweep,gap});
    ld.setLayerInset(1,d(3),d(3),d(3),d(3));
    return ld;
  }
  private GradientDrawable fade(){return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0x22000000,0x00000000,0x15000000,0xdd000000});}
  private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
  private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
  private TextView text(String t,int size,int color){TextView v=new TextView(this);v.setText(t);v.setTextColor(color);v.setTextSize(size);v.setGravity(Gravity.CENTER_VERTICAL);return v;}
  private TextView strong(String t,int size,int color){TextView v=text(t,size,color);v.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));return v;}
  private TextView button(String t,int color,int fill,int stroke,Runnable action){TextView v=strong(t,14,color);v.setGravity(Gravity.CENTER);v.setPadding(d(14),0,d(14),0);v.setBackground(shape(fill,24,stroke));v.setMinHeight(d(44));v.setOnClickListener(w->action.run());Motion.press(v);return v;}
  private ImageButton icon(int resource,String description,int tint,int fill,Runnable action){ImageButton v=new ImageButton(this);v.setImageResource(resource);v.setColorFilter(tint);v.setContentDescription(description);v.setScaleType(ImageView.ScaleType.CENTER_INSIDE);v.setPadding(d(12),d(12),d(12),d(12));v.setBackground(shape(fill,24,0));v.setOnClickListener(w->action.run());Motion.press(v);return v;}
  private void info(String s){new android.app.AlertDialog.Builder(this).setTitle("Design preview").setMessage(s).setPositiveButton("OK",null).show();}
  private void space(LinearLayout l,int h){l.addView(new View(this),new LinearLayout.LayoutParams(1,d(h)));}
  private ImageView image(String asset,int radius){ImageView v=new ImageView(this);try(InputStream in=getAssets().open(asset)){v.setImageDrawable(Drawable.createFromStream(in,null));}catch(Exception e){v.setBackgroundColor(SURF);}v.setScaleType(ImageView.ScaleType.CENTER_CROP);if(radius>0){v.setBackground(shape(0xff292722,radius,0));v.setClipToOutline(true);}return v;}
  /** Feed and reels action glyph: 28 dp inside a 48 dp hit area (was 24 dp). */
  private ImageButton actionIcon(int resource,String description,int tint,int fill,Runnable action){
    ImageButton v=icon(resource,description,tint,fill,action);v.setPadding(d(8),d(8),d(8),d(8));return v;
  }
  /** Save-style toggle: the icon changes colour and pops. Sample state only; nothing is saved. */
  private ImageButton toggleIcon(int res,String desc,int offTint,int onTint){
    final boolean[] on={false};
    final ImageButton[] self=new ImageButton[1];
    self[0]=actionIcon(res,desc,offTint,0x00000000,()->{on[0]=!on[0];self[0].setColorFilter(on[0]?onTint:offTint);Motion.pop(self[0]);});
    return self[0];
  }
  /** Follow toggle. Follow: dark pill with a light outline. Following: solid light pill, dark text. Always visible on the card; pops on change. Sample state only. */
  private TextView followToggle(int textColor,int bg,int stroke){
    final boolean[] on={false};
    final TextView[] self=new TextView[1];
    self[0]=chip("Follow",0xfff2f1ea,0xff060706,0x66F2F1EA,()->{
      on[0]=!on[0];
      self[0].setText(on[0]?"Following":"Follow");
      self[0].setTextColor(on[0]?0xff060706:0xfff2f1ea);
      self[0].setBackground(on[0]?shape(0xfff2f1ea,24,0):shape(0xff060706,24,0x66F2F1EA));
      Motion.pop(self[0]);
    });
    self[0].setMinWidth(d(104));self[0].setGravity(Gravity.CENTER);
    return self[0];
  }
  private void render(String p){
    page=p;root=column();root.setBackgroundColor(BLACK);
    root.setOnApplyWindowInsetsListener((v,in)->{v.setPadding(in.getSystemWindowInsetLeft(),p.equals("messages")?0:in.getSystemWindowInsetTop(),in.getSystemWindowInsetRight(),in.getSystemWindowInsetBottom());return in.consumeSystemWindowInsets();});
    body=column();root.addView(body,new LinearLayout.LayoutParams(-1,0,1));
    if(p.equals("feed"))feed();else if(p.equals("reels"))reels();else if(p.equals("profile"))profile();else if(p.equals("messages"))messages();else if(p.equals("chat"))chat();else posts();
    if(!p.equals("chat"))root.addView(nav(),new LinearLayout.LayoutParams(-1,d(64)));
    fadeInNext=false;if(!reduceMotion()){body.setAlpha(0f);body.setTranslationY(d(12));body.animate().alpha(1f).translationY(0).setDuration(260).start();}
    if(p.equals("messages")){getWindow().setStatusBarColor(0xff53463c);View dv=getWindow().getDecorView();dv.setSystemUiVisibility(dv.getSystemUiVisibility()&~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);}else{AppTheme.applyWindow(this,BLACK);}Fonts.setContentView(this,root);
  }
  private View nav(){
    boolean dk=page.equals("reels");int barBg=dk?0xff060706:BLACK;int fg=dk?AppTheme.PHOTO_TEXT:WHITE;int onFg=dk?0xff060706:BLACK;LinearLayout bar=row();bar.setPadding(d(12),d(4),d(12),d(4));bar.setBackgroundColor(barBg);
    int[] icons={R.drawable.ph_house,R.drawable.ph_magnifying_glass,R.drawable.ic_reels_loop,R.drawable.ph_heart,R.drawable.ph_user_circle};
    String[] names={"Feed","Search","Reels","Activity","Profile"};
    int[] fills={R.drawable.ph_house_fill,0,R.drawable.ic_reels_loop,R.drawable.ph_heart_fill,R.drawable.ph_user_circle_fill};
    String[] pages={"feed","","reels","","profile"};
    for(int i=0;i<5;i++){
      final int idx=i;final String p=pages[i];
      boolean active=!p.isEmpty()&&(page.equals(p)||(p.equals("profile")&&page.equals("posts")));
      int tint=active?onFg:fg;
      FrameLayout item=new FrameLayout(this);item.setBackground(shape(active?fg:0x00000000,22,0));
      item.setContentDescription(names[i]+(active?", selected":""));item.setFocusable(true);
      ImageView symbol=new ImageView(this);symbol.setImageResource(active&&fills[i]!=0?fills[i]:icons[i]);symbol.setColorFilter(tint);symbol.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
      item.addView(symbol,new FrameLayout.LayoutParams(d(26),d(26),Gravity.CENTER));
      if(p.isEmpty())item.setOnClickListener(v->info(names[idx]+" is not connected in this design preview."));else item.setOnClickListener(v->render(p));Motion.press(item);if(active)Motion.pop(item);
      bar.addView(item,new LinearLayout.LayoutParams(0,d(54),1));
    }
    return bar;
  }
  /** Pull down to reload; the new page fades in. Reduced-motion: no fade. */
  private boolean fadeInNext=false;
  private boolean reduceMotion(){return android.provider.Settings.Global.getFloat(getContentResolver(),android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,1f)==0f;}
  private View pullToRefresh(View child,String target){
    androidx.swiperefreshlayout.widget.SwipeRefreshLayout srl=new androidx.swiperefreshlayout.widget.SwipeRefreshLayout(this);
    srl.setColorSchemeColors(BEIGE);srl.setProgressBackgroundColorSchemeColor(0xff302d29);
    srl.addView(child);
    srl.setOnRefreshListener(()->srl.postDelayed(()->{fadeInNext=true;render(target);},reduceMotion()?0:700));
    return srl;
  }
  private ScrollView scroll(LinearLayout parent,int bg){ScrollView s=new ScrollView(this);s.setFillViewport(false);s.setBackgroundColor(bg);parent.addView(s,new LinearLayout.LayoutParams(-1,0,1));return s;}
  private TextView chip(String s,int color,int bg,int stroke,Runnable r){return button(s,color,bg,stroke,r);}
  /** Feed follows the approved design: header, story row, post cards with a username row. Sample content only. */
  private void feed(){
    body.setBackgroundColor(BLACK);
    LinearLayout header=row();header.setPadding(d(16),d(10),d(16),d(6));
    header.addView(icon(R.drawable.ph_plus_square,"Create post, not connected",WHITE,SURF,()->info("Creating posts is not connected in this design preview.")),new LinearLayout.LayoutParams(d(48),d(48)));
    TextView brand=strong("Meranoli",20,WHITE);brand.setGravity(Gravity.CENTER);header.addView(brand,new LinearLayout.LayoutParams(0,d(48),1));
    header.addView(icon(R.drawable.ph_bell,"Notifications, not connected",WHITE,SURF,()->info("Notifications are not connected in this design preview.")),new LinearLayout.LayoutParams(d(48),d(48)));
    header.addView(icon(R.drawable.ph_paper_plane_tilt,"Messages",WHITE,SURF,()->render("messages")),new LinearLayout.LayoutParams(d(48),d(48)));
    body.addView(header);
    ScrollView sc=new ScrollView(this);sc.setFillViewport(false);sc.setBackgroundColor(BLACK);body.addView(pullToRefresh(sc,"feed"),new LinearLayout.LayoutParams(-1,0,1));LinearLayout wrap=column();wrap.setPadding(d(16),d(8),d(16),d(24));sc.addView(wrap);
    LinearLayout stories=row();String[] names={"Irma","Amanda","Luiz","Nina","Izza"};String[] pics={"sample_profile.jpg","sample_feed.jpg","sample_forest.jpg","sample_profile.jpg","sample_feed.jpg"};
    for(int i=0;i<5;i++){
      LinearLayout item=column();item.setGravity(Gravity.CENTER);
      FrameLayout ring=new FrameLayout(this);ring.setBackground(storyRing());ring.addView(image(pics[i],29),new FrameLayout.LayoutParams(d(58),d(58),Gravity.CENTER));
      if(i==4){TextView live=strong("LIVE",9,INK);live.setPadding(d(6),d(1),d(6),d(1));live.setBackground(shape(0xffF4A77B,8,0));ring.addView(live,new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL));}
      item.addView(ring,new LinearLayout.LayoutParams(d(68),d(68)));
      TextView label=text(names[i],12,WHITE);label.setGravity(Gravity.CENTER);item.addView(label);
      item.setOnClickListener(v->info("Stories are not connected in this design preview."));
      stories.addView(item,new LinearLayout.LayoutParams(0,-2,1));
    }
    wrap.addView(stories);space(wrap,16);
    int cardHeight=Math.min(d(460),Math.max(d(300),getResources().getDisplayMetrics().widthPixels-d(32)));
    wrap.addView(postCard(new String[]{"sample_feed.jpg","sample_forest.jpg","sample_profile.jpg"},"Example profile","A moment to reconnect.",cardHeight),new LinearLayout.LayoutParams(-1,-2));
    space(wrap,20);
    wrap.addView(postCard("sample_forest.jpg","Example profile","A quiet moment outdoors.",cardHeight),new LinearLayout.LayoutParams(-1,-2));
    space(wrap,20);
    wrap.addView(reelsCard(cardHeight),new LinearLayout.LayoutParams(-1,-2));
  }
  private View postCard(String asset,String name,String caption,int photoHeight){return postCard(new String[]{asset},name,caption,photoHeight);}
  private View postCard(String[] assets,String name,String caption,int photoHeight){
    LinearLayout card=column();
    LinearLayout head=row();head.setPadding(0,0,0,d(10));
    head.addView(image("sample_profile.jpg",16),new LinearLayout.LayoutParams(d(32),d(32)));
    TextView who=strong(name,14,WHITE);who.setPadding(d(10),0,0,0);who.setOnClickListener(v->render("profile"));head.addView(who,new LinearLayout.LayoutParams(0,-2,1));
    head.addView(followToggle(0xfff2f1ea,0xff060706,0),new LinearLayout.LayoutParams(-2,d(34)));
    head.addView(icon(R.drawable.ph_dots_three,"More options",WHITE,0x00000000,()->info("Example profile, not connected.")),new LinearLayout.LayoutParams(d(48),d(48)));
    card.addView(head);
    final int n=assets.length;
    FrameLayout photo=new FrameLayout(this);photo.setBackground(shape(SURF,22,0));photo.setClipToOutline(true);
    androidx.viewpager2.widget.ViewPager2 pager=new androidx.viewpager2.widget.ViewPager2(this);
    pager.setOffscreenPageLimit(1);
    pager.setAdapter(new androidx.recyclerview.widget.RecyclerView.Adapter<androidx.recyclerview.widget.RecyclerView.ViewHolder>(){
      @Override public int getItemCount(){return n;}
      @Override public androidx.recyclerview.widget.RecyclerView.ViewHolder onCreateViewHolder(android.view.ViewGroup parent,int type){
        FrameLayout f=new FrameLayout(parent.getContext());f.setLayoutParams(new androidx.recyclerview.widget.RecyclerView.LayoutParams(-1,-1));
        return new androidx.recyclerview.widget.RecyclerView.ViewHolder(f){};}
      @Override public void onBindViewHolder(androidx.recyclerview.widget.RecyclerView.ViewHolder h,int pos){
        FrameLayout f=(FrameLayout)h.itemView;f.removeAllViews();f.addView(image(assets[pos],0),new FrameLayout.LayoutParams(-1,-1));}
    });
    photo.addView(pager,new FrameLayout.LayoutParams(-1,-1));
    final boolean[] liked={false};
    final LottieAnimationView likeHeart=Motion.heartView(this);
    final LottieAnimationView big=bigHeart();
    photo.addView(big,new FrameLayout.LayoutParams(d(120),d(120),Gravity.CENTER));
    pager.setClickable(true);
    final TextView[] likesRef=new TextView[1];
    Runnable bumpLikes=()->{if(likesRef[0]!=null){likesRef[0].setText(liked[0]?"1,205 likes":"1,204 likes");Motion.pop(likesRef[0]);}};
    pager.setOnTouchListener(doubleTapLike(liked,likeHeart,big,bumpLikes));
    card.addView(photo,new LinearLayout.LayoutParams(-1,photoHeight));
    final TextView counter=strong("1/"+n,13,0xffffffff);counter.setPadding(d(10),d(4),d(10),d(4));counter.setBackground(shape(0xf2060706,12,0x80F2F1EA));
    FrameLayout.LayoutParams cp=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.END);cp.setMargins(0,d(12),d(12),0);
    if(n>1)photo.addView(counter,cp);
    final View[] dotViews=new View[n];
    LinearLayout dots=row();dots.setGravity(Gravity.CENTER);dots.setPadding(0,d(10),0,0);
    for(int i=0;i<n;i++){dotViews[i]=new View(this);dotViews[i].setBackground(shape(i==0?WHITE:MUTED,4,0));LinearLayout.LayoutParams dp=new LinearLayout.LayoutParams(d(7),d(7));if(i>0)dp.leftMargin=d(5);dots.addView(dotViews[i],dp);}
    if(n>1)card.addView(dots);
    pager.registerOnPageChangeCallback(new androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback(){
      @Override public void onPageSelected(int p){counter.setText((p+1)+"/"+n);for(int i=0;i<n;i++)dotViews[i].setBackground(shape(i==p?WHITE:MUTED,4,0));Motion.pop(dotViews[p]);}
    });
    LinearLayout actions=row();actions.setPadding(0,d(2),0,0);
    FrameLayout likeBox=new FrameLayout(this);likeBox.setPadding(d(8),d(8),d(8),d(8));likeBox.setContentDescription("Like");
    likeBox.addView(likeHeart,new FrameLayout.LayoutParams(-1,-1));
    likeBox.setOnClickListener(v->{liked[0]=!liked[0];Motion.heart(likeHeart,liked[0],true);bumpLikes.run();});
    Motion.press(likeBox);
    actions.addView(likeBox,new LinearLayout.LayoutParams(d(48),d(48)));
    actions.addView(actionIcon(R.drawable.ph_chat_circle,"Comments",WHITE,0x00000000,this::comments),new LinearLayout.LayoutParams(d(48),d(48)));
    actions.addView(actionIcon(R.drawable.ph_repeat,"Repost",WHITE,0x00000000,()->info("Reposting is not connected in this design preview.")),new LinearLayout.LayoutParams(d(48),d(48)));
    actions.addView(actionIcon(R.drawable.ph_paper_plane_tilt,"Share",WHITE,0x00000000,()->info("Sharing is not connected.")),new LinearLayout.LayoutParams(d(48),d(48)));
    actions.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));
    actions.addView(toggleIcon(R.drawable.ph_bookmark_simple,"Save",WHITE,BEIGE),new LinearLayout.LayoutParams(d(48),d(48)));
    card.addView(actions);
    TextView likes=strong("1,204 likes",14,WHITE);likes.setPadding(d(12),d(4),0,0);card.addView(likes);
    likesRef[0]=likes;
    android.text.SpannableString cs=new android.text.SpannableString(name+" "+caption);cs.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),0,name.length(),0);
    TextView cap=text("",14,WHITE);cap.setText(cs);cap.setPadding(d(12),d(4),d(12),0);card.addView(cap);
    TextView all=text("View all 56 comments",13,MUTED);all.setPadding(d(12),d(6),0,0);all.setOnClickListener(v->comments());card.addView(all);
    TextView when=text("2 HOURS AGO",11,MUTED);when.setPadding(d(12),d(6),0,0);card.addView(when);
    return card;
  }
  /** Big heart for a double tap. Hidden at rest; fades out after the animation. */
  private LottieAnimationView bigHeart(){
    final LottieAnimationView big=Motion.heartView(this);
    big.setVisibility(View.GONE);
    big.addAnimatorListener(new android.animation.AnimatorListenerAdapter(){
      @Override public void onAnimationEnd(android.animation.Animator a){big.animate().alpha(0f).setDuration(200).withEndAction(()->big.setVisibility(View.GONE)).start();}
    });
    return big;
  }
  /** Double tap likes (once) and plays the big heart. Single taps and scrolls pass through. */
  private View.OnTouchListener doubleTapLike(final boolean[] liked,final LottieAnimationView rail,final LottieAnimationView big,final Runnable onLike){
    final android.view.GestureDetector gd=new android.view.GestureDetector(this,new android.view.GestureDetector.SimpleOnGestureListener(){
      @Override public boolean onDown(android.view.MotionEvent e){return true;}
      @Override public boolean onDoubleTap(android.view.MotionEvent e){
        if(!liked[0]){liked[0]=true;Motion.heart(rail,true,true);onLike.run();}
        if(!reduceMotion()){big.animate().cancel();big.setAlpha(1f);big.setVisibility(View.VISIBLE);big.setProgress(0f);big.playAnimation();}
        return true;
      }});
    return (v,e)->{gd.onTouchEvent(e);return false;};
  }
  /** Sample typing state: the preview and "Typing" dots take turns. Nothing is sent or received. Reduce-motion: no fade. */
  private void typingLoop(final View preview,final View typing,final View[] dots){
    Motion.typingDots(dots);
    if(reduceMotion()){preview.setAlpha(0f);typing.setAlpha(1f);return;}
    final android.os.Handler h=new android.os.Handler(android.os.Looper.getMainLooper());
    final boolean[] on={false};
    final Runnable[] step=new Runnable[1];
    step[0]=()->{
      if(!typing.isAttachedToWindow()) return;
      on[0]=!on[0];
      preview.animate().alpha(on[0]?0f:1f).setDuration(200).start();
      typing.animate().alpha(on[0]?1f:0f).setDuration(200).start();
      h.postDelayed(step[0],on[0]?4000L:6000L);
    };
    h.postDelayed(step[0],1500L);
  }
  /** Feed reels card: sample still, labelled, opens the reels screen. Beta has no video; a debug-only test clip may play here. */
  private View reelsCard(int h){
    LinearLayout card=column();
    FrameLayout f=new FrameLayout(this);f.setBackground(shape(SURF,22,0));f.setClipToOutline(true);
    f.addView(image("sample_forest.jpg",0),new FrameLayout.LayoutParams(-1,-1));
    ImageView play=new ImageView(this);play.setImageResource(R.drawable.ph_play_circle_fill);play.setColorFilter(WHITE);
    if(BuildConfig.DEBUG){
      int rid=getResources().getIdentifier("test_reel","raw",getPackageName());
      if(rid!=0){
        VideoView vv=new VideoView(this);f.addView(vv,new FrameLayout.LayoutParams(-1,-1));
        vv.setOnClickListener(w->render("reels"));
        vv.setVideoURI(android.net.Uri.parse("android.resource://"+getPackageName()+"/"+rid));
        vv.setOnPreparedListener(mp->{mp.setLooping(true);mp.setVolume(0f,0f);vv.start();play.setVisibility(View.GONE);});
      }
    }
    play.setOnClickListener(w->render("reels"));
    f.addView(play,new FrameLayout.LayoutParams(d(64),d(64),Gravity.CENTER));
    TextView label=strong("Sample reel",12,WHITE);label.setPadding(d(10),d(4),d(10),d(4));label.setBackground(shape(0x88060706,12,0));
    FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.START);lp.setMargins(d(12),d(12),0,0);f.addView(label,lp);
    f.setOnClickListener(v->render("reels"));Motion.press(f);
    label.setOnClickListener(w->render("reels"));
    card.addView(f,new LinearLayout.LayoutParams(-1,h));
    TextView cap=text("Reels are sample stills in Beta. Tap to open.",13,MUTED);cap.setPadding(d(12),d(8),d(12),0);card.addView(cap);
    return card;
  }
  /** Reels follow the Instagram reels layout: full-screen still, top bar, right action column, creator row, caption, audio line. Still images only. */
  private void reels(){
    int PT=AppTheme.PHOTO_TEXT;
    FrameLayout f=new FrameLayout(this);body.addView(pullToRefresh(f,"reels"),new LinearLayout.LayoutParams(-1,-1));
    f.addView(image("sample_forest.jpg",0),new FrameLayout.LayoutParams(-1,-1));
    View shade=new View(this);shade.setBackground(fade());f.addView(shade,new FrameLayout.LayoutParams(-1,-1));
    LinearLayout over=column();over.setPadding(d(14),d(12),d(14),d(14));f.addView(over,new FrameLayout.LayoutParams(-1,-1));
    final boolean[] reelLiked={false};
    final LottieAnimationView railHeart=Motion.heartView(this);
    final LottieAnimationView reelBig=bigHeart();
    f.addView(reelBig,new FrameLayout.LayoutParams(d(120),d(120),Gravity.CENTER));
    f.setClickable(true);
    final TextView[] reelCount=new TextView[1];
    f.setOnTouchListener(doubleTapLike(reelLiked,railHeart,reelBig,()->{if(reelCount[0]!=null)Motion.pop(reelCount[0]);}));
    LinearLayout top=row();
    top.addView(actionIcon(R.drawable.ph_plus_square,"Create, not connected",PT,0x00000000,()->info("Creating reels is not connected in this design preview.")),new LinearLayout.LayoutParams(d(44),d(44)));
    TextView label=strong("Reels",18,PT);label.setGravity(Gravity.CENTER);top.addView(label,new LinearLayout.LayoutParams(0,d(44),1));
    top.addView(actionIcon(R.drawable.ph_speaker_high,"Sound, still image",PT,0x00000000,()->info("These reels are still sample images, not video.")),new LinearLayout.LayoutParams(d(44),d(44)));
    over.addView(top);
    over.addView(new View(this),new LinearLayout.LayoutParams(1,0,1));
    LinearLayout bottom=row();bottom.setGravity(Gravity.BOTTOM);
    LinearLayout left=column();left.setPadding(d(4),0,d(8),0);
    LinearLayout creator=row();
    creator.addView(image("sample_profile.jpg",18),new LinearLayout.LayoutParams(d(36),d(36)));
    TextView who=strong("example.profile",14,PT);who.setPadding(d(10),0,d(10),0);who.setOnClickListener(v->render("profile"));creator.addView(who,new LinearLayout.LayoutParams(-2,-2));
    creator.addView(followToggle(0xfff2f1ea,0xff060706,0),new LinearLayout.LayoutParams(-2,d(32)));
    left.addView(creator);
    space(left,10);
    left.addView(text("A quiet moment outdoors.",14,PT));
    space(left,8);
    left.addView(text("♪  Original audio",12,PT));
    bottom.addView(left,new LinearLayout.LayoutParams(0,-2,1));
    LinearLayout right=column();right.setGravity(Gravity.CENTER);
    String[][] acts={{"ph_heart","1.2K","Like"},{"ph_chat_circle","128","Comments"},{"ph_paper_plane_tilt","96","Share"},{"ph_bookmark_simple","34","Save"},{"ph_dots_three","","More"}};
    for(String[] ac:acts){
      int res=ac[0].equals("ph_heart")?R.drawable.ph_heart:ac[0].equals("ph_chat_circle")?R.drawable.ph_chat_circle:ac[0].equals("ph_paper_plane_tilt")?R.drawable.ph_paper_plane_tilt:ac[0].equals("ph_bookmark_simple")?R.drawable.ph_bookmark_simple:R.drawable.ph_dots_three;
      Runnable act=ac[2].equals("Comments")?this::comments:()->info(ac[2]+" is not connected in this design preview.");
      if(ac[0].equals("ph_heart")){
        FrameLayout hb=new FrameLayout(this);hb.setPadding(d(8),d(8),d(8),d(8));hb.setContentDescription("Like");
        hb.addView(railHeart,new FrameLayout.LayoutParams(-1,-1));
        hb.setOnClickListener(v->{reelLiked[0]=!reelLiked[0];Motion.heart(railHeart,reelLiked[0],true);if(reelCount[0]!=null)Motion.pop(reelCount[0]);});
        Motion.press(hb);
        right.addView(hb,new LinearLayout.LayoutParams(d(48),d(48)));
      }else if(ac[2].equals("Save")){
        right.addView(toggleIcon(res,ac[2],PT,BEIGE),new LinearLayout.LayoutParams(d(48),d(48)));
      }else right.addView(actionIcon(res,ac[2],PT,0x00000000,act),new LinearLayout.LayoutParams(d(48),d(48)));
      if(!ac[1].isEmpty()){TextView c=text(ac[1],12,PT);c.setGravity(Gravity.CENTER);right.addView(c);if(ac[0].equals("ph_heart"))reelCount[0]=c;}
    }
    bottom.addView(right,new LinearLayout.LayoutParams(-2,-2));
    over.addView(bottom);
    space(over,6);
  }
  private void profile(){
    body.setBackgroundColor(BLACK);
    ScrollView sc=scroll(body,BLACK);LinearLayout wrap=column();sc.addView(wrap);
    FrameLayout cover=new FrameLayout(this);
    cover.addView(image("sample_forest.jpg",0),new FrameLayout.LayoutParams(-1,-1));
    View shade=new View(this);shade.setBackground(fade());cover.addView(shade,new FrameLayout.LayoutParams(-1,-1));
    LinearLayout top=row();top.setPadding(d(14),d(12),d(14),0);
    top.addView(icon(R.drawable.ph_arrow_left,"Back to feed",AppTheme.PHOTO_TEXT,0x88403b35,()->render("feed")),new LinearLayout.LayoutParams(d(44),d(44)));
    top.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));
    top.addView(icon(R.drawable.ph_gear,"Settings, not connected",AppTheme.PHOTO_TEXT,0x88403b35,()->info("Settings are not connected in this design preview.")),new LinearLayout.LayoutParams(d(44),d(44)));
    cover.addView(top,new FrameLayout.LayoutParams(-1,-2,Gravity.TOP));
    FrameLayout ring=new FrameLayout(this);ring.setBackground(shape(BLACK,50,BEIGE));ring.setPadding(d(3),d(3),d(3),d(3));
    ring.addView(image("sample_profile.jpg",46),new FrameLayout.LayoutParams(d(88),d(88)));
    FrameLayout.LayoutParams rp=new FrameLayout.LayoutParams(d(96),d(96),Gravity.BOTTOM|Gravity.START);rp.leftMargin=d(18);
    cover.addView(ring,rp);
    wrap.addView(cover,new LinearLayout.LayoutParams(-1,d(200)));
    LinearLayout details=column();details.setPadding(d(18),d(12),d(18),0);
    details.addView(strong("Example profile",22,WHITE));
    details.addView(text("@example · design preview",14,MUTED));
    space(details,10);
    details.addView(text("A sample bio for the layout preview. Nothing here is connected yet.",14,WHITE));
    space(details,16);
    LinearLayout stats=row();
    for(String l:new String[]{"Posts","Followers","Following"}){LinearLayout st=column();st.setGravity(Gravity.CENTER);TextView n=strong("—",17,WHITE);n.setGravity(Gravity.CENTER);st.addView(n);TextView t=text(l,12,MUTED);t.setGravity(Gravity.CENTER);st.addView(t);stats.addView(st,new LinearLayout.LayoutParams(0,-2,1));}
    details.addView(stats);
    space(details,16);
    LinearLayout actions=row();
    actions.addView(followToggle(0xfff2f1ea,0xff060706,0),new LinearLayout.LayoutParams(0,d(44),1));
    LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(0,d(44),1);mp.leftMargin=d(10);
    actions.addView(chip("Message",0xff181613,BEIGE,0,()->render("messages")),mp);
    details.addView(actions);
    space(details,14);
    LinearLayout tabs=row();
    int[] tabIcons={R.drawable.ph_squares_four,R.drawable.ph_bookmark_simple,R.drawable.ph_heart};
    String[] tabNames={"Posts","Saved","Liked"};
    for(int i=0;i<3;i++){
      final int idx=i;
      ImageView t=new ImageView(this);t.setImageResource(tabIcons[i]);t.setColorFilter(i==0?WHITE:MUTED);t.setPadding(d(10),d(10),d(10),d(10));t.setContentDescription(tabNames[i]);
      t.setOnClickListener(v->{Motion.pop(v);info(tabNames[idx]+" is not connected in this design preview.");});
      LinearLayout cell=column();cell.setGravity(Gravity.CENTER);cell.addView(t,new LinearLayout.LayoutParams(d(48),d(48)));
      View line=new View(this);line.setBackgroundColor(i==0?WHITE:0x00000000);cell.addView(line,new LinearLayout.LayoutParams(d(48),d(2)));
      tabs.addView(cell,new LinearLayout.LayoutParams(0,-2,1));
    }
    details.addView(tabs);
    wrap.addView(details,new LinearLayout.LayoutParams(-1,-2));
    String[] grid={"sample_forest.jpg","sample_feed.jpg","sample_profile.jpg","sample_feed.jpg","sample_forest.jpg","sample_profile.jpg","sample_profile.jpg","sample_forest.jpg","sample_feed.jpg"};
    LinearLayout gridBox=column();gridBox.setPadding(d(1),d(12),d(1),d(24));
    for(int r=0;r<3;r++){LinearLayout gr=row();for(int c=0;c<3;c++){LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(0,d(124),1);gp.setMargins(d(1),d(1),d(1),d(1));gr.addView(image(grid[r*3+c],0),gp);}gridBox.addView(gr);}
    wrap.addView(gridBox,new LinearLayout.LayoutParams(-1,-2));
  }
  /** Photo that fills the whole header: centre-cropped, never stretched, with a dark shade for legible text. */
  static final class CoverPhotoDrawable extends Drawable {
    private final android.graphics.Bitmap bm; private final android.graphics.Paint photo=new android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG); private final android.graphics.Paint shade=new android.graphics.Paint();
    CoverPhotoDrawable(android.graphics.Bitmap b){bm=b;}
    @Override protected void onBoundsChange(android.graphics.Rect r){shade.setShader(new android.graphics.LinearGradient(0,r.top,0,r.bottom,new int[]{0xcc060706,0x88060706,0xf2060706},null,android.graphics.Shader.TileMode.CLAMP));}
    @Override public void draw(android.graphics.Canvas c){
      android.graphics.Rect b=getBounds();
      float s=Math.max(b.width()/(float)bm.getWidth(),b.height()/(float)bm.getHeight());
      int dw=Math.round(bm.getWidth()*s),dh=Math.round(bm.getHeight()*s);
      int l=b.left+(b.width()-dw)/2,t=b.top+(b.height()-dh)/2;
      c.save();c.clipRect(b);c.drawBitmap(bm,null,new android.graphics.Rect(l,t,l+dw,t+dh),photo);c.drawRect(b,shade);c.restore();
    }
    @Override public void setAlpha(int a){}
    @Override public void setColorFilter(android.graphics.ColorFilter f){}
    @Override public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
  }
  private int statusBarHeight(){int id=getResources().getIdentifier("status_bar_height","dimen","android");return id>0?getResources().getDimensionPixelSize(id):d(24);}
  /** Messages list, laid out like the approved reference (gradient header, story row, list with online dots), in app colours. Sample data only. */
  private void messages(){
    body.setBackgroundColor(BLACK);
    ScrollView sc=scroll(body,BLACK);LinearLayout wrap=column();wrap.setPadding(0,0,0,d(24));sc.addView(wrap);
    LinearLayout header=column();header.setPadding(d(18),statusBarHeight()+d(12),d(18),d(20));
    GradientDrawable hbg=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xff53463c,0xff302d29});
    float r=d(28);hbg.setCornerRadii(new float[]{0,0,0,0,r,r,r,r});
    Drawable hero=hbg;
    try(InputStream pin=getAssets().open("sample_forest.jpg")){
      hero=new CoverPhotoDrawable(android.graphics.BitmapFactory.decodeStream(pin));
    }catch(Exception e){hero=hbg;}
    header.setBackground(hero);
    header.setClipToOutline(true);
    header.setOutlineProvider(new android.view.ViewOutlineProvider(){@Override public void getOutline(View v,android.graphics.Outline o){o.setRoundRect(0,-(int)(r*2),v.getWidth(),v.getHeight(),r);}});
    LinearLayout top=row();
    top.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));
    top.addView(icon(R.drawable.ph_pencil_simple,"New message, not connected",AppTheme.PHOTO_TEXT,0x33ffffff,()->info("New messages are not connected in this design preview.")),new LinearLayout.LayoutParams(d(44),d(44)));
    header.addView(top);
    TextView title=strong("Messages",26,AppTheme.PHOTO_TEXT);header.addView(title);
    space(header,14);
    LinearLayout search=row();search.setPadding(d(14),0,d(14),0);search.setBackground(shape(0x33ffffff,16,0));search.setOnClickListener(v->info("Search is not connected in this design preview."));
    ImageView glass=new ImageView(this);glass.setImageResource(R.drawable.ph_magnifying_glass);glass.setColorFilter(AppTheme.PHOTO_TEXT);search.addView(glass,new LinearLayout.LayoutParams(d(20),d(20)));
    TextView hint=text("Search",15,AppTheme.PHOTO_TEXT);hint.setPadding(d(10),0,0,0);hint.setAlpha(0.8f);search.addView(hint,new LinearLayout.LayoutParams(0,d(44),1));
    header.addView(search,new LinearLayout.LayoutParams(-1,d(44)));
    space(header,20);
    LinearLayout stories=row();
    LinearLayout add=column();add.setGravity(Gravity.CENTER);
    FrameLayout addCircle=new FrameLayout(this);addCircle.setBackground(shape(0x33ffffff,30,0));
    ImageView plus=new ImageView(this);plus.setImageResource(R.drawable.ph_plus);plus.setColorFilter(AppTheme.PHOTO_TEXT);addCircle.addView(plus,new FrameLayout.LayoutParams(d(24),d(24),Gravity.CENTER));
    add.addView(addCircle,new LinearLayout.LayoutParams(d(60),d(60)));
    TextView addLabel=text("Add",12,AppTheme.PHOTO_TEXT);addLabel.setGravity(Gravity.CENTER);add.addView(addLabel);
    add.setOnClickListener(v->info("Adding people is not connected in this design preview."));
    stories.addView(add,new LinearLayout.LayoutParams(0,-2,1));
    String[] sn={"Adison","Charlie","James","Kira"};String[] sp={"sample_feed.jpg","sample_forest.jpg","sample_profile.jpg","sample_feed.jpg"};
    for(int i=0;i<4;i++){LinearLayout item=column();item.setGravity(Gravity.CENTER);item.addView(image(sp[i],30),new LinearLayout.LayoutParams(d(60),d(60)));TextView l=text(sn[i],12,AppTheme.PHOTO_TEXT);l.setGravity(Gravity.CENTER);item.addView(l);item.setOnClickListener(v->render("chat"));stories.addView(item,new LinearLayout.LayoutParams(0,-2,1));}
    header.addView(stories);
    wrap.addView(header,new LinearLayout.LayoutParams(-1,-2));
    LinearLayout list=column();list.setPadding(d(18),d(12),d(18),0);
    String[] names={"Irma","Amanda","Luiz","Nina","Izza"};String[] last={"Sample message preview","Sounds good, see you soon","Sent a photo","Thanks for the update","Are we still on for Monday?"};String[] times={"Just now","1h","3h","Yesterday","Mon"};String[] pics={"sample_profile.jpg","sample_feed.jpg","sample_forest.jpg","sample_profile.jpg","sample_feed.jpg"};boolean[] online={true,false,true,false,false};boolean[] unread={true,false,false,false,false};
    for(int i=0;i<5;i++){
      LinearLayout row=row();row.setPadding(0,d(10),0,d(10));row.setFocusable(true);row.setContentDescription(names[i]);
      FrameLayout avatar=new FrameLayout(this);avatar.addView(image(pics[i],26),new FrameLayout.LayoutParams(d(54),d(54)));
      if(online[i]){View dot=new View(this);dot.setBackground(shape(0xff22c55e,6,BLACK));avatar.addView(dot,new FrameLayout.LayoutParams(d(14),d(14),Gravity.BOTTOM|Gravity.END));}
      row.addView(avatar,new LinearLayout.LayoutParams(d(54),d(54)));
      LinearLayout mid=column();mid.setPadding(d(14),0,d(8),0);
      TextView nm=strong(names[i],16,WHITE);mid.addView(nm);
      TextView pv=text(last[i],14,unread[i]?WHITE:MUTED);pv.setMaxLines(1);
      if(i==1){
        FrameLayout pvWrap=new FrameLayout(this);pvWrap.addView(pv,new FrameLayout.LayoutParams(-1,-2));
        LinearLayout tl=row();tl.addView(text("Typing",14,BEIGE));
        View[] tdots=new View[3];
        for(int k=0;k<3;k++){tdots[k]=new View(this);tdots[k].setBackground(shape(BEIGE,3,0));LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(d(5),d(5));tp.leftMargin=d(k==0?6:3);tl.addView(tdots[k],tp);}
        tl.setAlpha(0f);pvWrap.addView(tl,new FrameLayout.LayoutParams(-2,-2));
        mid.addView(pvWrap,new LinearLayout.LayoutParams(-1,-2));
        typingLoop(pv,tl,tdots);
      }else mid.addView(pv);
      row.addView(mid,new LinearLayout.LayoutParams(0,-2,1));
      LinearLayout end=column();end.setGravity(Gravity.END);end.setMinimumWidth(d(72));TextView tt=text(times[i],12,MUTED);tt.setSingleLine(true);end.addView(tt);
      if(unread[i]){View dot=new View(this);dot.setBackground(shape(BEIGE,5,0));end.addView(dot,new LinearLayout.LayoutParams(d(10),d(10)));}
      row.addView(end,new LinearLayout.LayoutParams(-2,-2));
      row.setOnClickListener(v->render("chat"));Motion.press(row);
      list.addView(row,new LinearLayout.LayoutParams(-1,-2));
    }
    wrap.addView(list,new LinearLayout.LayoutParams(-1,-2));
  }
  /** Chat screen: bubbles, input bar. Sample messages only; nothing is sent. */
  private void chat(){
    body.setBackgroundColor(BLACK);
    LinearLayout head=row();head.setPadding(d(10),d(10),d(14),d(8));
    head.addView(icon(R.drawable.ph_arrow_left,"Back to messages",WHITE,0x00000000,()->render("messages")),new LinearLayout.LayoutParams(d(48),d(48)));
    head.addView(image("sample_profile.jpg",18),new LinearLayout.LayoutParams(d(36),d(36)));
    LinearLayout who=column();who.setPadding(d(10),0,0,0);who.addView(strong("Example contact",15,WHITE));who.addView(text("Sample conversation",12,MUTED));
    head.addView(who,new LinearLayout.LayoutParams(0,-2,1));
    head.addView(icon(R.drawable.ph_dots_three,"Chat options",WHITE,0x00000000,()->info("Chat options are not connected in this design preview.")),new LinearLayout.LayoutParams(d(48),d(48)));
    body.addView(head);
    ScrollView sc=scroll(body,BLACK);LinearLayout wrap=column();wrap.setPadding(d(14),d(8),d(14),d(12));sc.addView(wrap);
    TextView day=text("Sample messages, not sent",12,MUTED);day.setGravity(Gravity.CENTER);day.setPadding(d(10),d(4),d(10),d(4));day.setBackground(shape(SURF,12,0));
    LinearLayout dayRow=row();dayRow.setGravity(Gravity.CENTER);dayRow.addView(day);wrap.addView(dayRow);space(wrap,12);
    bubble(wrap,"Hi, are we still on for this afternoon?",false);
    bubble(wrap,"Yes. I can bring the samples.",true);
    bubble(wrap,"Perfect. See you at the cafe.",false);
    bubble(wrap,"Sounds good.",true);
    LinearLayout input=row();input.setPadding(d(14),d(8),d(14),d(12));
    TextView field=text("Message…",15,MUTED);field.setPadding(d(16),0,d(16),0);field.setBackground(shape(SURF,22,0));field.setOnClickListener(v->info("Sending messages is not connected in this design preview."));
    input.addView(field,new LinearLayout.LayoutParams(0,d(46),1));
    input.addView(icon(R.drawable.ph_paper_plane_tilt,"Send, not connected",INK,BEIGE,()->info("Sending messages is not connected in this design preview.")),new LinearLayout.LayoutParams(d(46),d(46)));
    body.addView(input);
  }
  private void bubble(LinearLayout parent,String t,boolean mine){
    TextView b=text(t,15,mine?INK:WHITE);b.setPadding(d(14),d(10),d(14),d(10));b.setMaxWidth(Math.round(getResources().getDisplayMetrics().widthPixels*0.72f));b.setBackground(shape(mine?BEIGE:SURF,18,0));
    LinearLayout r=row();
    if(mine){r.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));r.addView(b);}else{r.addView(b);r.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));}
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=d(8);parent.addView(r,lp);
  }
  private void posts(){
    ScrollView sc=scroll(body,BLACK);LinearLayout wrap=column();wrap.setPadding(d(18),d(16),d(18),d(22));sc.addView(wrap);LinearLayout top=row();top.addView(icon(R.drawable.ph_arrow_left,"Back to profile",WHITE,SURF,()->render("profile")),new LinearLayout.LayoutParams(d(48),d(48)));TextView title=strong("Profile posts",17,WHITE);title.setGravity(Gravity.CENTER);top.addView(title,new LinearLayout.LayoutParams(0,d(48),1));top.addView(icon(R.drawable.ph_dots_three,"More options",WHITE,SURF,()->info("Example profile · not connected.")),new LinearLayout.LayoutParams(d(48),d(48)));wrap.addView(top);space(wrap,18);
    LinearLayout identity=column();identity.setGravity(Gravity.CENTER);identity.addView(image("sample_profile.jpg",50),new LinearLayout.LayoutParams(d(72),d(72)));space(identity,8);TextView name=strong("Example profile",18,WHITE);name.setGravity(Gravity.CENTER);identity.addView(name);TextView bio=text("A sample profile for this preview.",13,BEIGE);bio.setGravity(Gravity.CENTER);identity.addView(bio);space(identity,14);TextView stats=text("—  Posts       —  Followers       —  Following",13,WHITE);stats.setGravity(Gravity.CENTER);identity.addView(stats);space(identity,12);identity.addView(chip("Follow",WHITE,0x00000000,WHITE,()->info("Following is not connected.")),new LinearLayout.LayoutParams(d(140),d(48)));wrap.addView(identity);space(wrap,22);
    TextView notice=text("Example images · posts are not connected",12,MUTED);wrap.addView(notice);space(wrap,10);String[] assets={"sample_forest.jpg","sample_feed.jpg","sample_profile.jpg","sample_feed.jpg","sample_forest.jpg","sample_profile.jpg"};int index=0;for(int i=0;i<2;i++){LinearLayout row=row();for(int j=0;j<3;j++){ImageView im=image(assets[index++],10);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,d(120),1);if(j>0)p.leftMargin=d(5);row.addView(im,p);}wrap.addView(row);space(wrap,5);}
  }
  private void comments(){
    Dialog dialog=new Dialog(this);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);LinearLayout sheet=column();sheet.setPadding(d(20),d(12),d(20),d(24));sheet.setBackground(shape(BLACK,24,0xff514941));
    View handle=new View(this);handle.setBackground(shape(BEIGE,2,0));LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(d(40),d(4));hp.gravity=Gravity.CENTER_HORIZONTAL;sheet.addView(handle,hp);LinearLayout head=row();head.addView(strong("Comments",19,WHITE),new LinearLayout.LayoutParams(0,d(50),1));head.addView(icon(R.drawable.ph_x,"Close comments",WHITE,SURF,dialog::dismiss),new LinearLayout.LayoutParams(d(48),d(48)));sheet.addView(head);space(sheet,8);TextView input=text("Add a comment…",14,MUTED);input.setPadding(d(14),0,d(14),0);input.setBackground(shape(SURF,16,0));input.setOnClickListener(v->info("Comments are not connected yet."));sheet.addView(input,new LinearLayout.LayoutParams(-1,d(48)));space(sheet,20);
    TextView empty=strong("No comments yet",16,WHITE);sheet.addView(empty);space(sheet,8);sheet.addView(text("This is a shared layout preview. Comments and reactions are not connected.",14,BEIGE));space(sheet,18);LinearLayout reactions=row();reactions.addView(icon(R.drawable.ph_thumbs_up,"Thumbs up",WHITE,SURF,()->info("Comment reactions are not connected.")),new LinearLayout.LayoutParams(d(48),d(48)));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(d(48),d(48));bp.leftMargin=d(8);reactions.addView(icon(R.drawable.ph_thumbs_down,"Thumbs down",WHITE,SURF,()->info("Comment reactions are not connected.")),bp);sheet.addView(reactions);
    dialog.setContentView(sheet);Window w=dialog.getWindow();if(w!=null){w.setBackgroundDrawableResource(android.R.color.transparent);w.setGravity(Gravity.BOTTOM);w.setLayout(WindowManager.LayoutParams.MATCH_PARENT,WindowManager.LayoutParams.WRAP_CONTENT);w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);WindowManager.LayoutParams a=w.getAttributes();a.dimAmount=.55f;w.setAttributes(a);}dialog.show();if(dialog.getWindow()!=null)dialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT,WindowManager.LayoutParams.WRAP_CONTENT);
  }
  @Override public void onBackPressed(){if(page.equals("posts"))render("profile");else if(page.equals("chat"))render("messages");else if(!page.equals("feed"))render("feed");else super.onBackPressed();}
}
