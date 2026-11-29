package com.meranoli.beta;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.view.View;
import android.view.Window;

/** Edge-to-edge onboarding background, with content kept clear of system bars. */
final class OnboardingScreenLayout {
  private OnboardingScreenLayout() {}

  @SuppressWarnings("deprecation")
  static void apply(Activity activity, View root) {
    Window window=activity.getWindow();
    window.setStatusBarColor(Color.TRANSPARENT);
    window.setNavigationBarColor(Color.TRANSPARENT);
    if(Build.VERSION.SDK_INT>=29) window.setNavigationBarContrastEnforced(false);
    if(Build.VERSION.SDK_INT>=30) window.setDecorFitsSystemWindows(false);
    window.getDecorView().setSystemUiVisibility(
        View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    root.setOnApplyWindowInsetsListener((view,insets)->{
      view.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),
          insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
      return insets.consumeSystemWindowInsets();
    });
  }
}
