package com.meranoli.beta;
public final class SplashGeometryCheck {
  static void ok(boolean x,String msg){if(!x)throw new AssertionError(msg);}
  static void near(float x,float y,float tolerance,String msg){ok(Math.abs(x-y)<=tolerance,msg+": "+x+" != "+y);}
  public static void main(String[] args){
    near(SplashGeometry.logoX(0),325.5f,.01f,"logo initially centered");
    near(SplashGeometry.logoX(2.3f),160f,.01f,"final lockup origin");
    near(SplashGeometry.alpha(0),1f,.001f,"initial opacity");near(SplashGeometry.alpha(3.5f),0f,.001f,"exit opacity");
    ok(!SplashGeometry.finished(3499,false)&&SplashGeometry.finished(3500,false),"motion duration");
    ok(!SplashGeometry.finished(549,true)&&SplashGeometry.finished(550,true),"reduced duration");
    for(float[] size:new float[][]{{360,780},{393,852},{320,640},{720,1560},{240,400},{768,1024}}){
      float w=size[0],h=size[1],s=SplashGeometry.scale(w,h);
      ok(399*s<=w*.555f,"full lockup fits");ok(337*s<=w*.469f,"mark/name width");ok(100*s<=h,"logo fits height");
    }
    for(int i=0;i<=210;i++){float t=i/60f;float x=SplashGeometry.logoX(t),a=SplashGeometry.alpha(t);ok(x>=159.999f&&x<=325.501f,"logo bounded");ok(a>=0&&a<=1,"alpha bounded");}
    System.out.println("Splash sizing, timing and reduced-motion checks passed");
  }
}
