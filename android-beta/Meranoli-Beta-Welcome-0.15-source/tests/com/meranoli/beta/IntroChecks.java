package com.meranoli.beta;
public final class IntroChecks {
 static void ok(boolean b,String message){if(!b)throw new AssertionError(message);}
 public static void main(String[] args){
   int count=0;
   for(int seen=0;seen<2;seen++)for(int legacy=0;legacy<2;legacy++)for(int signed=0;signed<2;signed++){
     boolean expected=seen==0&&legacy==0&&signed==0;
     ok(IntroRoute.shouldShow(seen!=0,legacy!=0,signed!=0)==expected,"route truth table");count++;
   }
   for(float[] s:new float[][]{{720,1560,2},{1080,2160,3},{1080,2340,3},{640,1280,2},{360,780,1},{480,900,1.5f}}){
     float w=s[0],h=s[1],density=s[2],sc=Math.min(w/720,h/1560),dw=720*sc,dh=1560*sc,l=(w-dw)/2,t=(h-dh)/2;
     float[] b=IntroGeometry.button(l,t,dw,dh,density);
     float cx=l+dw*360/720f,cy=t+dh*1376/1560f;
     ok(cx>=b[0]&&cx<=b[2]&&cy>=b[1]&&cy<=b[3],"button center");
     ok(b[2]-b[0]>=48*density-.01f&&b[3]-b[1]>=48*density-.01f,"touch area");
     ok(b[0]>=l&&b[2]<=l+dw&&b[1]>=t&&b[3]<=t+dh,"bounds");count++;
   }
   System.out.println(count+" intro one-time-routing and button-geometry checks passed");
 }
}
