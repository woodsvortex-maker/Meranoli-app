package com.meranoli.beta;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Reels layout preview: full-screen sample still, right action column, creator row, bottom bar. Sample content only. */
public class ReelsActivity extends Activity {
    private static final int BG = 0xFF060706, TXT = 0xFFF2F1EA, MUTED = 0xFFCDB49E, SUB = 0xFFA99B8E, SURF = 0xFF302D29, ACCENT = 0xFFCDB49E;

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private TextView text(String t, int sp, int color) {
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextSize(sp);
        v.setTextColor(color);
        return v;
    }

    private void circle(ImageView v) {
        v.setClipToOutline(true);
        v.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) { outline.setOval(0, 0, view.getWidth(), view.getHeight()); }
        });
    }

    private void action(LinearLayout col, String count, String label) {
        TextView c = text(count, 16, TXT);
        c.setGravity(Gravity.CENTER_HORIZONTAL);
        c.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        TextView l = text(label, 11, MUTED);
        l.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.addView(c);
        box.addView(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.bottomMargin = dp(22);
        col.addView(box, lp);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BG);

        ImageView photo = new ImageView(this);
        photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        try {
            Bitmap b = BitmapFactory.decodeStream(getAssets().open("sample_feed.jpg"));
            photo.setImageBitmap(b);
        } catch (Exception ignored) { }
        root.addView(photo, new FrameLayout.LayoutParams(-1, -1));

        View shade = new View(this);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0x99060706, 0x00060706, 0x00060706, 0xD9060706}));
        root.addView(shade, new FrameLayout.LayoutParams(-1, -1));

        // Top bar: Close on the left, title centred.
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(16), dp(44), dp(16), dp(12));
        TextView close = text("Close", 15, TXT);
        close.setOnClickListener(v -> finish());
        TextView title = text("Reels", 18, TXT);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setGravity(Gravity.CENTER);
        top.addView(close, new LinearLayout.LayoutParams(0, -2, 1f));
        top.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        top.addView(new View(this), new LinearLayout.LayoutParams(0, -2, 1f));
        root.addView(top, new FrameLayout.LayoutParams(-1, -2, Gravity.TOP));

        // Right-hand action column.
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        action(col, "1.2K", "Like");
        action(col, "128", "Comment");
        action(col, "96", "Share");
        action(col, "More", "");
        FrameLayout.LayoutParams colLp = new FrameLayout.LayoutParams(-2, -2, Gravity.END | Gravity.BOTTOM);
        colLp.setMargins(0, 0, dp(14), dp(170));
        root.addView(col, colLp);

        // Creator row, bottom left.
        LinearLayout creator = new LinearLayout(this);
        creator.setOrientation(LinearLayout.VERTICAL);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        ImageView avatar = new ImageView(this);
        avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
        try {
            avatar.setImageBitmap(BitmapFactory.decodeStream(getAssets().open("sample_profile.jpg")));
        } catch (Exception ignored) { }
        circle(avatar);
        row.addView(avatar, new LinearLayout.LayoutParams(dp(36), dp(36)));
        TextView name = text("lena.writes", 15, TXT);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(-2, -2);
        nameLp.setMargins(dp(10), 0, dp(12), 0);
        row.addView(name, nameLp);
        TextView follow = text("Follow", 13, BG);
        follow.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        follow.setGravity(Gravity.CENTER);
        follow.setPadding(dp(14), dp(6), dp(14), dp(6));
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(ACCENT);
        pill.setCornerRadius(dp(18));
        follow.setBackground(pill);
        follow.setOnClickListener(v -> {
            boolean following = "Following".contentEquals(((TextView) v).getText());
            ((TextView) v).setText(following ? "Follow" : "Following");
            ((TextView) v).setTextColor(following ? BG : TXT);
            GradientDrawable d = new GradientDrawable();
            d.setCornerRadius(dp(18));
            if (following) d.setColor(ACCENT); else { d.setColor(Color.TRANSPARENT); d.setStroke(dp(1), TXT); }
            v.setBackground(d);
        });
        row.addView(follow, new LinearLayout.LayoutParams(-2, -2));
        creator.addView(row);
        TextView audio = text("Original audio", 12, SUB);
        LinearLayout.LayoutParams audioLp = new LinearLayout.LayoutParams(-2, -2);
        audioLp.setMargins(dp(46), dp(6), 0, 0);
        creator.addView(audio, audioLp);
        FrameLayout.LayoutParams creatorLp = new FrameLayout.LayoutParams(-2, -2, Gravity.START | Gravity.BOTTOM);
        creatorLp.setMargins(dp(16), 0, dp(80), dp(96));
        root.addView(creator, creatorLp);

        // Bottom bar.
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER_VERTICAL);
        nav.setPadding(dp(8), dp(10), dp(8), dp(10));
        GradientDrawable bar = new GradientDrawable();
        bar.setColor(0xE6302D29);
        bar.setCornerRadius(dp(28));
        nav.setBackground(bar);
        String[] labels = {"Home", "Search", "+", "Likes", "Profile"};
        for (String l : labels) {
            TextView t = text(l, l.equals("+") ? 18 : 12, l.equals("+") ? BG : MUTED);
            t.setGravity(Gravity.CENTER);
            if (l.equals("+")) {
                GradientDrawable c = new GradientDrawable();
                c.setShape(GradientDrawable.OVAL);
                c.setColor(ACCENT);
                t.setBackground(c);
                t.setPadding(dp(12), dp(6), dp(12), dp(6));
            }
            nav.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
        }
        FrameLayout.LayoutParams navLp = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        navLp.setMargins(dp(12), 0, dp(12), dp(14));
        root.addView(nav, navLp);

        Fonts.setContentView(this, root);
    }
}
