package com.meranoli.beta;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Feed layout preview: story row, two sample posts with Follow, action row, bottom bar. Sample content only. */
public class FeedActivity extends Activity {
    private static final int BG = 0xFF060706, TXT = 0xFFF2F1EA, MUTED = 0xFFCDB49E, SUB = 0xFFA99B8E, SURF = 0xFF302D29, ACCENT = 0xFFCDB49E;

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private TextView text(String t, int sp, int color) {
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextSize(sp);
        v.setTextColor(color);
        return v;
    }

    private TextView medium(String t, int sp, int color) {
        TextView v = text(t, sp, color);
        v.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return v;
    }

    private Bitmap asset(String name) {
        try { return BitmapFactory.decodeStream(getAssets().open(name)); } catch (Exception e) { return null; }
    }

    /** Clips a view to a circle or a rounded rectangle. */
    private void clip(View v, final int radiusPx) {
        v.setClipToOutline(true);
        v.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline o) {
                if (radiusPx < 0) o.setOval(0, 0, view.getWidth(), view.getHeight());
                else o.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radiusPx);
            }
        });
    }

    private GradientDrawable pill(int fill, int stroke, int radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(radiusPx);
        if (fill != 0) d.setColor(fill);
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private View story(String name, int imageSrc, boolean live) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        FrameLayout ring = new FrameLayout(this);
        View outline = new View(this);
        GradientDrawable r = new GradientDrawable();
        r.setShape(GradientDrawable.OVAL);
        r.setStroke(dp(2), ACCENT);
        outline.setBackground(r);
        ring.addView(outline, new FrameLayout.LayoutParams(dp(68), dp(68)));
        ImageView img = new ImageView(this);
        img.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Bitmap b = asset(imageSrc == 0 ? "sample_profile.jpg" : imageSrc == 1 ? "sample_forest.jpg" : "sample_feed.jpg");
        if (b != null) img.setImageBitmap(b);
        clip(img, -1);
        FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(dp(60), dp(60), Gravity.CENTER);
        ring.addView(img, ip);
        box.addView(ring, new LinearLayout.LayoutParams(dp(68), dp(68)));
        TextView label = text(name, 12, TXT);
        label.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.topMargin = dp(6);
        box.addView(label, lp);
        if (live) {
            TextView pill = text("Live", 10, BG);
            pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            pill.setPadding(dp(7), dp(2), dp(7), dp(2));
            pill.setBackground(pill(ACCENT, 0, dp(8)));
            LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(-2, -2);
            pl.topMargin = dp(4);
            box.addView(pill, pl);
        }
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(-2, -2);
        bl.setMargins(0, 0, dp(16), 0);
        box.setLayoutParams(bl);
        return box;
    }

    private LinearLayout post(String user, int avatarSrc, int photoSrc) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(pill(SURF, 0, dp(18)));
        card.setPadding(dp(12), dp(12), dp(12), dp(12));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        ImageView av = new ImageView(this);
        av.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Bitmap ab = asset(avatarSrc == 0 ? "sample_profile.jpg" : "sample_forest.jpg");
        if (ab != null) av.setImageBitmap(ab);
        clip(av, -1);
        head.addView(av, new LinearLayout.LayoutParams(dp(36), dp(36)));
        TextView name = medium(user, 15, TXT);
        LinearLayout.LayoutParams nl = new LinearLayout.LayoutParams(0, -2, 1f);
        nl.setMargins(dp(10), 0, dp(10), 0);
        head.addView(name, nl);
        TextView follow = medium("Follow", 13, BG);
        follow.setGravity(Gravity.CENTER);
        follow.setPadding(dp(14), dp(7), dp(14), dp(7));
        follow.setBackground(pill(ACCENT, 0, dp(18)));
        follow.setOnClickListener(v -> {
            TextView t = (TextView) v;
            boolean now = "Follow".contentEquals(t.getText());
            t.setText(now ? "Following" : "Follow");
            t.setTextColor(now ? TXT : BG);
            t.setBackground(now ? pill(0, TXT, dp(18)) : pill(ACCENT, 0, dp(18)));
        });
        head.addView(follow, new LinearLayout.LayoutParams(-2, -2));
        card.addView(head, new LinearLayout.LayoutParams(-1, -2));

        ImageView photo = new ImageView(this);
        photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Bitmap pb = asset(photoSrc == 0 ? "sample_feed.jpg" : "sample_forest.jpg");
        if (pb != null) photo.setImageBitmap(pb);
        clip(photo, dp(14));
        LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(-1, dp(340));
        pl.topMargin = dp(12);
        card.addView(photo, pl);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        String[][] items = {{"12.5K", "Like"}, {"450", "Comment"}, {"110", "Share"}};
        for (String[] it : items) {
            LinearLayout a = new LinearLayout(this);
            a.setOrientation(LinearLayout.HORIZONTAL);
            a.setGravity(Gravity.CENTER_VERTICAL);
            TextView c = medium(it[0], 14, TXT);
            TextView l = text(it[1], 12, MUTED);
            LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(-2, -2);
            ll.setMargins(dp(6), 0, dp(16), 0);
            a.addView(c);
            a.addView(l, ll);
            actions.addView(a, new LinearLayout.LayoutParams(-2, -2));
        }
        LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(-1, -2);
        al.topMargin = dp(12);
        card.addView(actions, al);
        return card;
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BG);

        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);

        // Top bar: Menu on the left, wordmark centred, Alerts on the right.
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(16), dp(44), dp(16), dp(12));
        TextView menu = medium("Menu", 13, TXT);
        menu.setPadding(dp(12), dp(7), dp(12), dp(7));
        menu.setBackground(pill(0, SUB, dp(16)));
        menu.setOnClickListener(v -> finish());
        TextView brand = medium("Meranoli", 20, TXT);
        brand.setGravity(Gravity.CENTER);
        TextView alerts = medium("Alerts", 13, TXT);
        alerts.setPadding(dp(12), dp(7), dp(12), dp(7));
        alerts.setBackground(pill(0, SUB, dp(16)));
        top.addView(menu, new LinearLayout.LayoutParams(-2, -2));
        top.addView(brand, new LinearLayout.LayoutParams(0, -2, 1f));
        top.addView(alerts, new LinearLayout.LayoutParams(-2, -2));
        column.addView(top, new LinearLayout.LayoutParams(-1, -2));

        // Story row.
        HorizontalScrollView storyScroll = new HorizontalScrollView(this);
        storyScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout stories = new LinearLayout(this);
        stories.setOrientation(LinearLayout.HORIZONTAL);
        stories.setPadding(dp(16), dp(8), dp(16), dp(16));
        stories.addView(story("Irma", 0, false));
        stories.addView(story("Amanda", 1, false));
        stories.addView(story("Luiz", 2, false));
        stories.addView(story("Nina", 0, false));
        stories.addView(story("Izaa", 1, true));
        storyScroll.addView(stories);
        column.addView(storyScroll, new LinearLayout.LayoutParams(-1, -2));

        // Posts.
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout posts = new LinearLayout(this);
        posts.setOrientation(LinearLayout.VERTICAL);
        posts.setPadding(dp(16), 0, dp(16), dp(120));
        posts.addView(post("lena.writes", 0, 0), new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(-1, -2);
        gap.topMargin = dp(16);
        posts.addView(post("marcelo.jpg", 1, 1), gap);
        scroll.addView(posts);
        column.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        root.addView(column, new FrameLayout.LayoutParams(-1, -1));

        // Bottom bar.
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER_VERTICAL);
        nav.setPadding(dp(8), dp(10), dp(8), dp(10));
        nav.setBackground(pill(0xE6302D29, 0, dp(28)));
        String[] labels = {"Home", "Search", "+", "Likes", "Profile"};
        for (String l : labels) {
            boolean plus = l.equals("+");
            TextView t = text(l, plus ? 18 : 12, plus ? BG : MUTED);
            t.setGravity(Gravity.CENTER);
            if (plus) {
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
