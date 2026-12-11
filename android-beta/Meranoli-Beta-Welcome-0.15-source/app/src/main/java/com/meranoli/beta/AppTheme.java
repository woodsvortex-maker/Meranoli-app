package com.meranoli.beta;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.view.View;

/** App-wide light and dark theme. Default is light. The user picks light, dark, or phone setting in Settings. */
public final class AppTheme {
  private static final String PREFS = "meranoli_prefs", KEY = "theme_mode";
  /** Fixed colours used on filled buttons and photos, identical in both themes. */
  public static final int BEIGE = 0xffcdb49e, ON_BEIGE = 0xff181613, PHOTO_TEXT = 0xfff2f1ea;

  public static String mode(Context c) { return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "light"); }
  public static void setMode(Context c, String m) { c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, m).apply(); }

  public static boolean isDark(Context c) {
    String m = mode(c);
    if ("dark".equals(m)) return true;
    if ("system".equals(m)) return (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    return false;
  }

  public static int bg(Context c) { return isDark(c) ? 0xff060706 : 0xfff6f3ee; }
  public static int text(Context c) { return isDark(c) ? 0xfff2f1ea : 0xff272421; }
  public static int muted(Context c) { return isDark(c) ? 0xffa99b8e : 0xff797570; }
  public static int surface(Context c) { return isDark(c) ? 0xff302d29 : 0xffeae5df; }

  /** Sets the status and navigation bar colours and the icon colour (dark icons on light backgrounds). */
  public static void applyWindow(Activity a, int bg) {
    a.getWindow().setStatusBarColor(bg);
    a.getWindow().setNavigationBarColor(bg);
    boolean dark = isDark(a);
    View v = a.getWindow().getDecorView();
    int f = v.getSystemUiVisibility();
    if (Build.VERSION.SDK_INT >= 23) f = dark ? (f & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR) : (f | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
    if (Build.VERSION.SDK_INT >= 26) f = dark ? (f & ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR) : (f | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    v.setSystemUiVisibility(f);
  }
}
