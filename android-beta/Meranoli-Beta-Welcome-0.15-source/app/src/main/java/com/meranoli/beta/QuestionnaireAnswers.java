package com.meranoli.beta;
import java.util.Set;
/** Selection policy separated from Android views to make the choices testable. */
public final class QuestionnaireAnswers {
  private QuestionnaireAnswers() {}
  public static void update(int step, Set<String> set, String value, boolean checked) {
    if(step==0) {set.clear(); if(checked)set.add(value); return;}
    if(checked){
      if(step==3){if(value.equals("I’m open to everyone"))set.clear();else set.remove("I’m open to everyone");}
      set.add(value);
    } else set.remove(value);
  }
}
