package com.meranoli.beta;
public final class AttributionChoiceCheck {
 public static void main(String[] args){
  String[] expected={"Instagram","Facebook","X","Reddit","TikTok","YouTube","Google","ChatGPT","Claude","Gemini","A friend or family member","Other","I don’t remember"};
  if(AttributionChoice.count()!=expected.length)throw new AssertionError("count");
  for(int i=0;i<expected.length;i++)if(!expected[i].equals(AttributionChoice.label(i)))throw new AssertionError("choice "+i);
  if(AttributionChoice.isValid(-1)||AttributionChoice.isValid(expected.length))throw new AssertionError("bounds");
  try{AttributionChoice.label(-1);throw new AssertionError("expected failure");}catch(IllegalArgumentException expectedError){}
  System.out.println("Attribution choice list/bounds passed. UI and persistence not tested.");
 }
}
