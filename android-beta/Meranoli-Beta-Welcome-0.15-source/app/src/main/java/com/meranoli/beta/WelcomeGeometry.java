package com.meranoli.beta;
/** Screenshot-faithful design coordinates; hit targets expand to at least 48dp. */
final class WelcomeGeometry {
  static final float W=720f,H=1560f;
  static final float[][] AREAS={{60,1032,660,1122},{60,1145,660,1235},{140,1275,580,1355},{175,824,545,947}};
  static float[] bounds(int kind,float left,float top,float width,float height,float density){
    float[] a=AREAS[kind];float x1=left+width*a[0]/W,x2=left+width*a[2]/W;
    float cy=top+height*(a[1]+a[3])/(2*H),h=Math.max(height*(a[3]-a[1])/H,48f*density);
    // Keep adjacent expanded targets disjoint, even on shorter phones.
    float low=top,high=top+height;
    float splitLogoGoogle=top+height*(885.5f+1077f)/(2*H);
    float emailCenter=top+height*1190f/H;
    float emailHalf=Math.max(height*90f/(2*H),24f*density);
    if(kind==0){low=splitLogoGoogle;high=emailCenter-emailHalf;}
    else if(kind==1){low=emailCenter-emailHalf;high=emailCenter+emailHalf;}
    else if(kind==2){low=emailCenter+emailHalf;}
    else{high=splitLogoGoogle;}
    h=Math.min(h,high-low);cy=Math.max(low+h/2,Math.min(high-h/2,cy));
    return new float[]{x1,cy-h/2,x2,cy+h/2};
  }
}
