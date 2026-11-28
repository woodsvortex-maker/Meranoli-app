package com.meranoli.beta;
/** Maps the approved 720x1560 intro button to fitted screen coordinates. */
final class IntroGeometry {
  static float[] button(float left,float top,float width,float height,float density){
    float x1=left+width*220/720f,x2=left+width*500/720f;
    float cy=top+height*1376/1560f,h=Math.max(height*72/1560f,48*density);
    h=Math.min(h,height);cy=Math.max(top+h/2,Math.min(top+height-h/2,cy));
    return new float[]{x1,cy-h/2,x2,cy+h/2};
  }
}
