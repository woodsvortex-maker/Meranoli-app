package com.meranoli.beta;

/** One shared icon mapping for the attribution and questionnaire screens. */
final class AttributionIcons {
  private static final int[] ICONS={
      R.drawable.attribution_color_instagram,
      R.drawable.attribution_color_facebook,
      R.drawable.attribution_color_x,
      R.drawable.attribution_color_reddit,
      R.drawable.attribution_color_tiktok,
      R.drawable.attribution_color_youtube,
      R.drawable.attribution_color_google,
      R.drawable.survey_openai,
      R.drawable.attribution_color_claude,
      R.drawable.attribution_color_googlegemini,
      R.drawable.attribution_family_friends,
      0, 0
  };
  private AttributionIcons() {}
  static int count() { return ICONS.length; }
  static int forChoice(int index) { return index>=0 && index<ICONS.length ? ICONS[index] : 0; }
}
