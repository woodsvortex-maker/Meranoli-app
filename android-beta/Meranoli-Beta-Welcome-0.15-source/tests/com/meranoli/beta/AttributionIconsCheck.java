package com.meranoli.beta;
public final class AttributionIconsCheck {
  private static void check(boolean value, String message) { if (!value) throw new AssertionError(message); }
  public static void main(String[] args) {
    check(AttributionIcons.count()==AttributionChoice.count(),"every choice has an icon slot");
    check(AttributionChoice.label(8).equals("Claude") && AttributionIcons.forChoice(8)==R.drawable.attribution_color_claude,"colored Claude mapping");
    check(AttributionChoice.label(9).equals("Gemini") && AttributionIcons.forChoice(9)==R.drawable.attribution_color_googlegemini,"colored Gemini mapping");
    check(AttributionChoice.label(10).equals("A friend or family member") && AttributionIcons.forChoice(10)==R.drawable.attribution_family_friends,"family/friends mapping");
    check(AttributionIcons.forChoice(-1)==0 && AttributionIcons.forChoice(AttributionIcons.count())==0,"invalid choice bounds");
    System.out.println("Attribution icon mapping checks passed.");
  }
}
