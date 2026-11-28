package com.meranoli.beta;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import java.io.InputStream;
/** Provisional balanced Inter Bold Italic mark and the existing optical signature animation. */
final class SplashMotion {
  private final Bitmap sheet, word, badge;
  private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  private static final int[] CUTS={0,56,90,114,149,185,221,236,256};
  private static final float R=.66f, ICON_W=69, ICON_H=66;
  SplashMotion(Context c){sheet=asset(c,"splash_optical_mark_sheet.png");word=asset(c,"splash_balanced_italic_word.png");badge=asset(c,"splash_balanced_beta.png");}
  private static Bitmap asset(Context c,String name){try(InputStream in=c.getAssets().open(name)){return BitmapFactory.decodeStream(in);}catch(Exception e){android.util.Log.e("MeranoliSplash","Cannot load "+name,e);return null;}}
  void draw(Canvas c,float left,float top,float w,float h,long elapsed,boolean reduced){
    float t=reduced?2.50f:elapsed/1000f;
    float scale=SplashGeometry.scale(w,h),ix=SplashGeometry.logoX(t),fade=SplashGeometry.alpha(t);
    c.save();c.translate(left+w/2,top+h/2);c.scale(scale,scale);c.translate(-360,-780);
    if(sheet!=null){float sample=Math.max(0f,Math.min(48f,t*30f));int i=(int)sample;float mix=sample-i;drawTile(c,i,ix,fade);if(i<48&&mix>0f)drawTile(c,i+1,ix,fade*mix);}
    float type=SplashGeometry.ease((t-1.34f)/.83f),visibility=SplashGeometry.ease((t-1.43f)/.49f)*fade,tracking=.83f+.17f*type;
    if(word!=null&&visibility>0f){
      p.setAlpha(Math.round(255*visibility));
      for(int k=0;k<8;k++){int a=CUTS[k],b=CUTS[k+1];Rect src=new Rect(a,0,b,84);float x=ix+ICON_W+12+Math.round(a*tracking);c.drawBitmap(word,src,new RectF(x,738,x+b-a,822),p);}
    }
    float b=SplashGeometry.ease((t-1.89f)/.31f)*fade;
    if(badge!=null&&b>0f){float x=ix+ICON_W+12+Math.round(256*tracking)+12;p.setAlpha(Math.round(255*b));c.drawBitmap(badge,null,new RectF(x,767,x+50,793),p);}
    p.setAlpha(255);c.restore();
  }
  private void drawTile(Canvas c,int n,float x,float alpha){
    int col=n%7,row=n/7;Rect src=new Rect(col*185,row*180,(col+1)*185,(row+1)*180);
    p.setAlpha(Math.round(255*alpha));float l=x-40*R,top=780-ICON_H/2-40*R;
    c.drawBitmap(sheet,src,new RectF(l,top,l+185*R,top+180*R),p);
  }
}
