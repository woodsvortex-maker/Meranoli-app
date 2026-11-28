package com.meranoli.beta;

/** Hit-testing in the original questionnaire image's coordinate system. */
public final class QuestionHitTest {
  public static final int NONE=-1, FIRST=0, SECOND=1, THIRD=2, NEXT=3, BACK=4, CLOSE=5;
  private QuestionHitTest() {}
  public static int target(float x,float y) {
    if (x>=500 && x<=575 && y>=233 && y<=303) return CLOSE;
    if (x>=145 && x<=590 && y>=498 && y<543) return FIRST;
    if (x>=145 && x<=590 && y>=543 && y<587) return SECOND;
    if (x>=145 && x<=590 && y>=587 && y<=635) return THIRD;
    if (x>=420 && x<=570 && y>=680 && y<=770) return NEXT;
    if (x>=323 && x<420 && y>=680 && y<=770) return BACK;
    return NONE;
  }
  public static float imageX(float touchX,float left,float width){return 119f+(touchX-left)/width*498f;}
  public static float imageY(float touchY,float top,float height){return 194f+(touchY-top)/height*620f;}
}
