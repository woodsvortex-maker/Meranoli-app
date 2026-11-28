package com.meranoli.beta;
public final class WelcomeGeometryCheck {
 static void ok(boolean x,String msg){if(!x)throw new AssertionError(msg);}
 public static void main(String[] args){
   int checked=0;
   for(float[] size:new float[][]{{720,1560,2},{1080,2160,3},{1080,2340,3},{640,1280,2},{360,780,1},{480,900,1.5f}}){
     float w=size[0],h=size[1],density=size[2];float sc=Math.min(w/720,h/1560), dw=720*sc,dh=1560*sc,l=(w-dw)/2,t=(h-dh)/2;
     float[][] box=new float[4][];
     for(int i=0;i<4;i++){
       box[i]=WelcomeGeometry.bounds(i,l,t,dw,dh,density);
       float[] b=box[i],a=WelcomeGeometry.AREAS[i];
       float cx=l+dw*(a[0]+a[2])/(2*720f),cy=t+dh*(a[1]+a[3])/(2*1560f);
       ok(cx>=b[0]&&cx<=b[2]&&cy>=b[1]&&cy<=b[3],"target center");
       ok(b[3]-b[1]>=48*density-.01f,"height >=48dp, size="+w+"x"+h+" density="+density+" button="+i+" actual="+(b[3]-b[1]));ok(b[0]>=l&&b[2]<=l+dw,"within image");checked++;
     }
     ok(box[0][3]<=box[1][1]+.01f,"google/email targets do not overlap");
     ok(box[1][3]<=box[2][1]+.01f,"email/signin targets do not overlap");
     ok(box[3][3]<=box[0][1]+.01f,"logo and google do not overlap");
   }
   System.out.println(checked+" welcome target-size and placement checks passed at six screen sizes");
 }
}
