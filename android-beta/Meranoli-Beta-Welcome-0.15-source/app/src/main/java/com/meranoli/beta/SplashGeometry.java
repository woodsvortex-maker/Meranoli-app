package com.meranoli.beta;
/** Geometry in the 720x1560 preview space, proportionally scaled to the available area. */
final class SplashGeometry {
  static final long DURATION_MS=3500, REDUCED_MS=550;
  static final float DESIGN_WIDTH=720f, DESIGN_HEIGHT=1560f;
  // 337/720 ~= 46.8% for logo + name; the extra beta badge makes 399/720 ~=55.4%.
  static float scale(float w,float h){return Math.min(w/DESIGN_WIDTH,h/DESIGN_HEIGHT);}
  static float ease(float x){x=Math.max(0f,Math.min(1f,x));return x*x*(3f-2f*x);}
  static float open(float t){return ease((t-1.22f)/.92f);}
  static float logoX(float t){float q=open(t);return (360f-69f/2f)*(1-q)+160f*q;}
  static float alpha(float t){return 1f-ease((t-3.03f)/.42f);}
  static boolean finished(long elapsed,boolean reduced){return elapsed >= (reduced?REDUCED_MS:DURATION_MS);}
}
