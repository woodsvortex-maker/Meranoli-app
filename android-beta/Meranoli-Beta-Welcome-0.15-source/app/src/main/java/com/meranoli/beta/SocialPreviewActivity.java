package com.meranoli.beta;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.AssetManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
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
  private static final int BLACK=0xff090a0a, INK=0xff181613, WHITE=0xfff8f4ec, MUTED=0xffa99b8e, BEIGE=0xffcdb49e, PAPER=0xfff7f4ef;
  private LinearLayout root,body; private String page="feed";
  private int d(float n){return (int)(getResources().getDisplayMetrics().density*n+.5f);}
  @Override public void onCreate(Bundle s){super.onCreate(s);getWindow().getDecorView().setSystemUiVisibility(0);getWindow().setStatusBarColor(BLACK);getWindow().setNavigationBarColor(BLACK);if(s!=null)page=s.getString("page","feed");render(page);}
  @Override protected void onSaveInstanceState(Bundle b){b.putString("page",page);super.onSaveInstanceState(b);}
  private GradientDrawable shape(int c,int r,int border){GradientDrawable b=new GradientDrawable();b.setColor(c);b.setCornerRadius(d(r));if(border!=0)b.setStroke(d(1),border);return b;}
  private GradientDrawable fade(){return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0x22000000,0x00000000,0x15000000,0xdd000000});}
  private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
  private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
  private TextView text(String t,int size,int color){TextView v=new TextView(this);v.setText(t);v.setTextColor(color);v.setTextSize(size);v.setGravity(Gravity.CENTER_VERTICAL);return v;}
  private TextView strong(String t,int size,int color){TextView v=text(t,size,color);v.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));return v;}
  private TextView button(String t,int color,int fill,int stroke,Runnable action){TextView v=strong(t,14,color);v.setGravity(Gravity.CENTER);v.setPadding(d(14),0,d(14),0);v.setBackground(shape(fill,24,stroke));v.setMinHeight(d(44));v.setOnClickListener(w->action.run());return v;}
  private ImageButton icon(int resource,String description,int tint,int fill,Runnable action){ImageButton v=new ImageButton(this);v.setImageResource(resource);v.setColorFilter(tint);v.setContentDescription(description);v.setScaleType(ImageView.ScaleType.CENTER_INSIDE);v.setPadding(d(12),d(12),d(12),d(12));v.setBackground(shape(fill,24,0));v.setOnClickListener(w->action.run());return v;}
  private ImageButton referenceIcon(String asset,String description,int fill,Runnable action){
    ImageButton v=new ImageButton(this);try(InputStream in=getAssets().open(asset)){v.setImageDrawable(Drawable.createFromStream(in,null));}catch(Exception e){v.setImageResource(R.drawable.ic_more);v.setColorFilter(WHITE);}
    v.setContentDescription(description);v.setScaleType(ImageView.ScaleType.CENTER_INSIDE);v.setPadding(d(10),d(10),d(10),d(10));v.setBackground(shape(fill,24,0));v.setOnClickListener(w->action.run());return v;
  }
  private void info(String s){new android.app.AlertDialog.Builder(this).setTitle("Design preview").setMessage(s).setPositiveButton("OK",null).show();}
  private void space(LinearLayout l,int h){l.addView(new View(this),new LinearLayout.LayoutParams(1,d(h)));}
  private ImageView image(String asset,int radius){ImageView v=new ImageView(this);try(InputStream in=getAssets().open(asset)){v.setImageDrawable(Drawable.createFromStream(in,null));}catch(Exception e){v.setBackgroundColor(0xff302d29);}v.setScaleType(ImageView.ScaleType.CENTER_CROP);if(radius>0){v.setBackground(shape(0xff292722,radius,0));v.setClipToOutline(true);}return v;}
  private void render(String p){
    page=p;root=column();root.setBackgroundColor(BLACK);
    root.setOnApplyWindowInsetsListener((v,in)->{v.setPadding(in.getSystemWindowInsetLeft(),in.getSystemWindowInsetTop(),in.getSystemWindowInsetRight(),in.getSystemWindowInsetBottom());return in.consumeSystemWindowInsets();});
    body=column();root.addView(body,new LinearLayout.LayoutParams(-1,0,1));
    if(p.equals("feed"))feed();else if(p.equals("reels"))reels();else if(p.equals("profile"))profile();else posts();
    if(!p.equals("feed"))root.addView(nav(),new LinearLayout.LayoutParams(-1,d(64)));Fonts.setContentView(this,root);
  }
  private View nav(){
    LinearLayout bar=row();bar.setPadding(d(12),d(3),d(12),d(3));bar.setBackgroundColor(BLACK);
    String[] names={"Feed","Reels","Profile"};String[] pages={"feed","reels","profile"};int[] icons={R.drawable.ic_feed,R.drawable.ic_reels,R.drawable.ic_profile};
    for(int i=0;i<3;i++){final String p=pages[i];boolean active=page.equals(p)||(p.equals("profile")&&page.equals("posts"));int tint=active?INK:WHITE;
      LinearLayout item=column();item.setGravity(Gravity.CENTER);item.setBackground(shape(active?WHITE:0x00000000,22,0));item.setContentDescription(names[i]+(active?", selected":""));item.setFocusable(true);item.setOnClickListener(v->render(p));
      ImageView symbol=new ImageView(this);if(i==1){try(InputStream in=getAssets().open("reference_reels.png")){symbol.setImageDrawable(Drawable.createFromStream(in,null));}catch(Exception e){symbol.setImageResource(icons[i]);}}else symbol.setImageResource(icons[i]);symbol.setColorFilter(tint);symbol.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);item.addView(symbol,new LinearLayout.LayoutParams(d(22),d(22)));
      TextView label=text(names[i],11,tint);label.setGravity(Gravity.CENTER);label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);item.addView(label);bar.addView(item,new LinearLayout.LayoutParams(0,d(54),1));
    }return bar;
  }
  private ScrollView scroll(LinearLayout parent,int bg){ScrollView s=new ScrollView(this);s.setFillViewport(false);s.setBackgroundColor(bg);parent.addView(s,new LinearLayout.LayoutParams(-1,0,1));return s;}
  private TextView chip(String s,int color,int bg,int stroke,Runnable r){return button(s,color,bg,stroke,r);}
  /** Original supplied bar, with only Loop replaced by the Meranoli wordmark.
   * Transparent native touch targets preserve the screenshot's appearance. */
  private final class ReferenceHeader extends FrameLayout {
    private final ImageView art;private final View[] controls=new View[4];
    private final float[] centers={375f/666f,457f/666f,538f/666f,618f/666f};
    ReferenceHeader(){super(SocialPreviewActivity.this);art=image("feed_header_reference.png",0);art.setScaleType(ImageView.ScaleType.FIT_XY);art.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);addView(art);
      String[] labels={"Reels","Messages","Notifications","Profile"};Runnable[] actions={()->render("reels"),()->info("Messages are not connected in this design preview."),()->info("Notifications are not connected in this design preview."),()->render("profile")};
      for(int i=0;i<4;i++){final Runnable action=actions[i];View v=new View(SocialPreviewActivity.this);v.setBackgroundColor(Color.TRANSPARENT);v.setContentDescription(labels[i]);v.setFocusable(true);v.setOnClickListener(x->action.run());controls[i]=v;addView(v);}
    }
    @Override protected void onMeasure(int w,int h){int width=MeasureSpec.getSize(w);int height=Math.max(d(48),Math.round(width*96f/666f));setMeasuredDimension(width,height);art.measure(MeasureSpec.makeMeasureSpec(width,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(height,MeasureSpec.EXACTLY));int size=Math.min(d(48),Math.max(1,Math.round(width*.12f)));for(View v:controls)v.measure(MeasureSpec.makeMeasureSpec(size,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(height,MeasureSpec.EXACTLY));}
    @Override protected void onLayout(boolean changed,int l,int t,int r,int b){int w=r-l,h=b-t;art.layout(0,0,w,h);for(int i=0;i<4;i++){int size=controls[i].getMeasuredWidth();int x=Math.max(0,Math.min(w-size,Math.round(w*centers[i]-size/2f)));controls[i].layout(x,0,x+size,h);}}
  }
  private void feed(){
    body.setBackgroundColor(PAPER);LinearLayout headerContainer=column();headerContainer.setPadding(d(14),d(14),d(14),d(8));headerContainer.addView(new ReferenceHeader(),new LinearLayout.LayoutParams(-1,-2));body.addView(headerContainer);
    ScrollView sc=scroll(body,PAPER);LinearLayout wrap=column();wrap.setPadding(d(18),d(12),d(18),d(24));sc.addView(wrap);
    TextView banner=text("Your circles  ·  Examples",13,0xff75685d);wrap.addView(banner);space(wrap,14);
    LinearLayout stories=row();String[] titles={"Example","Circle","Moments","Profile"};String[] pics={"sample_feed.jpg","sample_profile.jpg","sample_forest.jpg","sample_feed.jpg"};for(int i=0;i<4;i++){final int j=i;LinearLayout item=column();item.setGravity(Gravity.CENTER);ImageView im=image(pics[i],50);item.addView(im,new LinearLayout.LayoutParams(d(55),d(55)));TextView label=text(titles[i],12,INK);label.setGravity(Gravity.CENTER);item.addView(label);item.setOnClickListener(v->{if(j==3)render("profile");else info("Example circles are not connected.");});stories.addView(item,new LinearLayout.LayoutParams(0,-2,1));}wrap.addView(stories);space(wrap,22);
    wrap.addView(strong("Example feed",16,INK));space(wrap,12);
    int cardHeight=Math.min(d(460),Math.max(d(280),Math.round((getResources().getDisplayMetrics().widthPixels-d(36))*.98f)));
    wrap.addView(postCard("sample_feed.jpg","A moment to reconnect."),new LinearLayout.LayoutParams(-1,cardHeight));space(wrap,20);wrap.addView(postCard("sample_forest.jpg","A quiet moment outdoors."),new LinearLayout.LayoutParams(-1,cardHeight));
  }
  private View postCard(String asset,String caption){
    FrameLayout card=new FrameLayout(this);card.setBackground(shape(0xff33302b,26,0));card.setClipToOutline(true);card.addView(image(asset,0),new FrameLayout.LayoutParams(-1,-1));View fade=new View(this);fade.setBackground(fade());card.addView(fade,new FrameLayout.LayoutParams(-1,-1));
    LinearLayout overlay=column();overlay.setPadding(d(15),d(14),d(15),d(16));card.addView(overlay,new FrameLayout.LayoutParams(-1,-1));
    LinearLayout top=row();top.setPadding(d(8),d(4),d(8),d(4));top.setBackground(shape(0x99302c28,28,0));ImageView avatar=image("sample_profile.jpg",24);top.addView(avatar,new LinearLayout.LayoutParams(d(38),d(38)));TextView name=strong("  Example profile",14,WHITE);name.setOnClickListener(v->render("profile"));top.addView(name,new LinearLayout.LayoutParams(0,d(44),1));top.addView(chip("Follow",WHITE,0x33312c26,WHITE,()->info("Following is not connected in this preview.")),new LinearLayout.LayoutParams(-2,d(44)));overlay.addView(top);overlay.addView(new View(this),new LinearLayout.LayoutParams(1,0,1));
    LinearLayout actions=row();actions.addView(referenceIcon("reference_heart.png","Like",0x44302c28,()->info("Reactions are not connected.")),new LinearLayout.LayoutParams(d(48),d(48)));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(d(48),d(48));cp.leftMargin=d(6);actions.addView(referenceIcon("reference_comment.png","Comments",0x66302c28,this::comments),cp);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(d(48),d(48));sp.leftMargin=d(6);actions.addView(referenceIcon("reference_share.png","Share",0x44302c28,()->info("Sharing is not connected.")),sp);overlay.addView(actions);TextView cap=strong(caption,16,WHITE);cap.setPadding(d(4),d(8),0,0);overlay.addView(cap);TextView detail=text("Example post · design preview",12,0xffe4dace);detail.setPadding(d(4),d(4),0,0);overlay.addView(detail);return card;
  }
  private void reels(){
    FrameLayout f=new FrameLayout(this);body.addView(f,new LinearLayout.LayoutParams(-1,-1));f.addView(image("sample_forest.jpg",0),new FrameLayout.LayoutParams(-1,-1));View shade=new View(this);shade.setBackground(fade());f.addView(shade,new FrameLayout.LayoutParams(-1,-1));LinearLayout over=column();over.setPadding(d(18),d(16),d(18),d(12));f.addView(over,new FrameLayout.LayoutParams(-1,-1));
    LinearLayout top=row();top.addView(icon(R.drawable.ic_back,"Back to feed",WHITE,0x88403b35,()->render("feed")),new LinearLayout.LayoutParams(d(48),d(48)));TextView label=strong("REELS · STILL PREVIEW",12,WHITE);label.setPadding(d(12),0,0,0);top.addView(label,new LinearLayout.LayoutParams(0,d(48),1));top.addView(icon(R.drawable.ic_sound,"Sound",WHITE,0x88403b35,()->info("This is a still image, not a video or audio player.")),new LinearLayout.LayoutParams(d(48),d(48)));over.addView(top);over.addView(new View(this),new LinearLayout.LayoutParams(1,0,1));TextView who=strong("Example profile  ›",16,WHITE);who.setOnClickListener(v->render("profile"));over.addView(who);space(over,10);over.addView(text("A quiet moment outdoors.",15,WHITE));space(over,14);
    LinearLayout acts=row();acts.addView(referenceIcon("reference_heart.png","Like",0x66403b35,()->info("Reactions are not connected.")),new LinearLayout.LayoutParams(d(48),d(48)));LinearLayout.LayoutParams commentParams=new LinearLayout.LayoutParams(d(48),d(48));commentParams.leftMargin=d(6);acts.addView(referenceIcon("reference_comment.png","Comments",0x66403b35,this::comments),commentParams);LinearLayout.LayoutParams shareParams=new LinearLayout.LayoutParams(d(48),d(48));shareParams.leftMargin=d(6);acts.addView(referenceIcon("reference_share.png","Share",0x66403b35,()->info("Sharing is not connected.")),shareParams);over.addView(acts);space(over,8);View line=new View(this);line.setBackgroundColor(BEIGE);over.addView(line,new LinearLayout.LayoutParams(-1,d(2)));space(over,6);over.addView(text("Still image · playback not connected",11,WHITE));
  }
  private void profile(){
    FrameLayout f=new FrameLayout(this);body.addView(f,new LinearLayout.LayoutParams(-1,-1));f.addView(image("sample_profile.jpg",0),new FrameLayout.LayoutParams(-1,-1));View shade=new View(this);shade.setBackground(fade());f.addView(shade,new FrameLayout.LayoutParams(-1,-1));LinearLayout over=column();over.setPadding(d(18),d(14),d(18),d(14));f.addView(over,new FrameLayout.LayoutParams(-1,-1));LinearLayout top=row();top.addView(icon(R.drawable.ic_back,"Back to feed",WHITE,0x88403b35,()->render("feed")),new LinearLayout.LayoutParams(d(48),d(48)));top.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));top.addView(chip("See posts",WHITE,0xaa24201d,WHITE,()->render("posts")));over.addView(top);over.addView(new View(this),new LinearLayout.LayoutParams(1,0,1));
    LinearLayout panel=column();panel.setPadding(d(22),d(20),d(22),d(18));panel.setBackground(shape(0xe6090a0a,22,0xff534b44));TextView title=strong("Example\nProfile",30,WHITE);panel.addView(title);space(panel,4);panel.addView(text("@example · PREVIEW",13,BEIGE));space(panel,12);panel.addView(text("A sample profile for the design preview.",15,WHITE));space(panel,16);LinearLayout stats=row();for(String s:new String[]{"—\nFollowers","—\nFollowing","—\nPosts"}){TextView v=text(s,13,WHITE);stats.addView(v,new LinearLayout.LayoutParams(0,-2,1));}panel.addView(stats);space(panel,18);LinearLayout actions=row();actions.addView(chip("Follow",WHITE,0x00000000,WHITE,()->info("Following is not connected.")),new LinearLayout.LayoutParams(0,d(48),1));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,d(48),1);lp.leftMargin=d(10);actions.addView(chip("See posts",INK,WHITE,0,()->render("posts")),lp);panel.addView(actions);over.addView(panel);
  }
  private void posts(){
    ScrollView sc=scroll(body,BLACK);LinearLayout wrap=column();wrap.setPadding(d(18),d(16),d(18),d(22));sc.addView(wrap);LinearLayout top=row();top.addView(icon(R.drawable.ic_back,"Back to profile",WHITE,0xff2a2723,()->render("profile")),new LinearLayout.LayoutParams(d(48),d(48)));TextView title=strong("Profile posts",17,WHITE);title.setGravity(Gravity.CENTER);top.addView(title,new LinearLayout.LayoutParams(0,d(48),1));top.addView(icon(R.drawable.ic_more,"More options",WHITE,0xff2a2723,()->info("Example profile · not connected.")),new LinearLayout.LayoutParams(d(48),d(48)));wrap.addView(top);space(wrap,18);
    LinearLayout identity=column();identity.setGravity(Gravity.CENTER);identity.addView(image("sample_profile.jpg",50),new LinearLayout.LayoutParams(d(72),d(72)));space(identity,8);TextView name=strong("Example profile",18,WHITE);name.setGravity(Gravity.CENTER);identity.addView(name);TextView bio=text("A sample profile for this preview.",13,BEIGE);bio.setGravity(Gravity.CENTER);identity.addView(bio);space(identity,14);TextView stats=text("—  Posts       —  Followers       —  Following",13,WHITE);stats.setGravity(Gravity.CENTER);identity.addView(stats);space(identity,12);identity.addView(chip("Follow",WHITE,0x00000000,WHITE,()->info("Following is not connected.")),new LinearLayout.LayoutParams(d(140),d(48)));wrap.addView(identity);space(wrap,22);
    TextView notice=text("Example images · posts are not connected",12,MUTED);wrap.addView(notice);space(wrap,10);String[] assets={"sample_forest.jpg","sample_feed.jpg","sample_profile.jpg","sample_feed.jpg","sample_forest.jpg","sample_profile.jpg"};int index=0;for(int i=0;i<2;i++){LinearLayout row=row();for(int j=0;j<3;j++){ImageView im=image(assets[index++],10);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,d(120),1);if(j>0)p.leftMargin=d(5);row.addView(im,p);}wrap.addView(row);space(wrap,5);}
  }
  private void comments(){
    Dialog dialog=new Dialog(this);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);LinearLayout sheet=column();sheet.setPadding(d(20),d(12),d(20),d(24));sheet.setBackground(shape(0xff191817,24,0xff514941));
    TextView handle=text("━━━━",14,BEIGE);handle.setGravity(Gravity.CENTER);sheet.addView(handle);LinearLayout head=row();head.addView(strong("Comments",19,WHITE),new LinearLayout.LayoutParams(0,d(50),1));head.addView(icon(R.drawable.ic_close,"Close comments",WHITE,0xff302d29,dialog::dismiss),new LinearLayout.LayoutParams(d(48),d(48)));sheet.addView(head);space(sheet,8);TextView input=text("Add a comment…",14,MUTED);input.setPadding(d(14),0,d(14),0);input.setBackground(shape(0xff302d29,16,0));input.setOnClickListener(v->info("Comments are not connected yet."));sheet.addView(input,new LinearLayout.LayoutParams(-1,d(48)));space(sheet,20);
    TextView empty=strong("No comments yet",16,WHITE);sheet.addView(empty);space(sheet,8);sheet.addView(text("This is a shared layout preview. Comments and reactions are not connected.",14,BEIGE));space(sheet,18);LinearLayout reactions=row();reactions.addView(chip("👍",WHITE,0xff302d29,0,()->info("Comment reactions are not connected.")),new LinearLayout.LayoutParams(d(48),d(48)));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(d(48),d(48));bp.leftMargin=d(8);reactions.addView(chip("👎",WHITE,0xff302d29,0,()->info("Comment reactions are not connected.")),bp);sheet.addView(reactions);
    dialog.setContentView(sheet);Window w=dialog.getWindow();if(w!=null){w.setBackgroundDrawableResource(android.R.color.transparent);w.setGravity(Gravity.BOTTOM);w.setLayout(WindowManager.LayoutParams.MATCH_PARENT,WindowManager.LayoutParams.WRAP_CONTENT);w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);WindowManager.LayoutParams a=w.getAttributes();a.dimAmount=.55f;w.setAttributes(a);}dialog.show();if(dialog.getWindow()!=null)dialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT,WindowManager.LayoutParams.WRAP_CONTENT);
  }
  @Override public void onBackPressed(){if(page.equals("posts"))render("profile");else if(!page.equals("feed"))render("feed");else super.onBackPressed();}
}
