package com.meranoli.beta;

/** JVM checks for tap targets and coordinate mapping; does not replace a device test. */
public class QuestionHitTestCheck {
  static void expect(int expected, int actual, String msg) { if(expected!=actual)throw new AssertionError(msg+": "+actual); }
  static void screen(float left,float top,float width,float height){
    float[][] taps={{197,523,0},{218,523,0},{540,523,0},{197,565,1},{540,565,1},{197,608,2},{540,608,2},{490,725,3},{375,725,4},{535,267,5}};
    for(float[] tap:taps){
      float sx=left+(tap[0]-119)/498*width,sy=top+(tap[1]-194)/620*height;
      float x=QuestionHitTest.imageX(sx,left,width),y=QuestionHitTest.imageY(sy,top,height);
      expect((int)tap[2],QuestionHitTest.target(x,y),"tap mapping");
    }
  }
  public static void main(String[] args){
    screen(18,150,324,403.37f);screen(16,100,288,358.55f);screen(30,200,390,485.54f);
    expect(-1,QuestionHitTest.target(250,650),"blank card area");
    expect(-1,QuestionHitTest.target(120,520),"outside card");
    System.out.println("32 questionnaire tap/mapping checks passed at three screen sizes.");
  }
}
