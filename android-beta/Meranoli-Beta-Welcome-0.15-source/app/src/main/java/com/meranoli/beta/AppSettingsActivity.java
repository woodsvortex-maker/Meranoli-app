package com.meranoli.beta;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Native Settings screen. Appearance: light (default), dark, or phone setting. */
public final class AppSettingsActivity extends Activity {
  private int BG, TXT, MUTED, SURF;

  private int d(float n) { return (int) (getResources().getDisplayMetrics().density * n + .5f); }

  @Override public void onCreate(Bundle s) { super.onCreate(s); build(); }

  private void build() {
    BG = AppTheme.bg(this); TXT = AppTheme.text(this); MUTED = AppTheme.muted(this); SURF = AppTheme.surface(this);
    AppTheme.applyWindow(this, BG);
    LinearLayout root = new LinearLayout(this);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setBackgroundColor(BG);
    root.setPadding(d(20), d(16), d(20), d(24));
    TextView back = text("Back", 16, TXT);
    back.setPadding(0, d(12), d(16), d(12));
    back.setOnClickListener(v -> finish());
    root.addView(back);
    TextView title = text("Settings", 28, TXT);
    root.addView(title);
    space(root, 22);
    root.addView(text("Appearance", 14, MUTED));
    space(root, 8);
    String mode = AppTheme.mode(this);
    String[][] opts = {
        {"light", "Light", "The app starts in light mode"},
        {"dark", "Dark", "Obsidian black"},
        {"system", "Phone setting", "Follow light or dark from your phone"}};
    for (String[] o : opts) { root.addView(option(o[0], o[1], o[2], o[0].equals(mode))); space(root, 10); }
    root.addView(text("Your choice is saved on this device.", 13, MUTED));
    Fonts.setContentView(this, root);
  }

  private LinearLayout option(final String key, String label, String sub, boolean selected) {
    LinearLayout row = new LinearLayout(this);
    row.setOrientation(LinearLayout.HORIZONTAL);
    row.setGravity(Gravity.CENTER_VERTICAL);
    row.setPadding(d(16), d(14), d(16), d(14));
    row.setBackground(shape(SURF, 16, 0));
    row.setFocusable(true);
    row.setContentDescription(label + (selected ? ", selected" : ""));
    LinearLayout col = new LinearLayout(this);
    col.setOrientation(LinearLayout.VERTICAL);
    col.addView(text(label, 16, TXT));
    col.addView(text(sub, 13, MUTED));
    row.addView(col, new LinearLayout.LayoutParams(0, -2, 1));
    View dot = new View(this);
    dot.setBackground(shape(selected ? AppTheme.BEIGE : 0, 11, AppTheme.BEIGE));
    row.addView(dot, new LinearLayout.LayoutParams(d(22), d(22)));
    row.setOnClickListener(v -> { AppTheme.setMode(this, key); build(); });
    return row;
  }

  private TextView text(String t, int size, int color) {
    TextView v = new TextView(this);
    v.setText(t); v.setTextColor(color); v.setTextSize(size);
    return v;
  }

  private void space(LinearLayout l, int h) { l.addView(new View(this), new LinearLayout.LayoutParams(1, d(h))); }

  private GradientDrawable shape(int c, int r, int border) {
    GradientDrawable b = new GradientDrawable();
    b.setColor(c);
    b.setCornerRadius(d(r));
    if (border != 0) b.setStroke(d(1), border);
    return b;
  }
}
