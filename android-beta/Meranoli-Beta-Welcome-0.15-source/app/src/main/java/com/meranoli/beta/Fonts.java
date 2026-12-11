package com.meranoli.beta;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.HashMap;
import java.util.Map;

/** One font for the whole app: Inter (SIL OFL), bundled as static weights in assets/fonts. */
final class Fonts {
    private static final Map<String, Typeface> CACHE = new HashMap<>();

    private Fonts() {}

    static Typeface get(Context c, String weight) {
        synchronized (CACHE) {
            Typeface t = CACHE.get(weight);
            if (t == null) {
                t = Typeface.createFromAsset(c.getAssets(), "fonts/Inter-" + weight + ".ttf");
                CACHE.put(weight, t);
            }
            return t;
        }
    }

    /** Sets Inter on every text view in the tree. Titles (20sp and up) get Medium, bold stays bold, the rest Regular. */
    static void apply(View v, Context c) {
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            float sp = tv.getTextSize() / c.getResources().getDisplayMetrics().scaledDensity;
            boolean bold = tv.getTypeface() != null && tv.getTypeface().isBold();
            String weight = bold ? "Bold" : (sp >= 20f ? "Medium" : "Regular");
            tv.setTypeface(get(c, weight), bold ? Typeface.BOLD : Typeface.NORMAL);
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) apply(g.getChildAt(i), c);
        }
    }

    /** Drop-in for Activity.setContentView that applies the app font first. */
    static void setContentView(Activity a, View v) {
        apply(v, a);
        a.setContentView(v);
    }
}
