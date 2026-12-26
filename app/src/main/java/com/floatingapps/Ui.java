package com.floatingapps;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Shared preferences, themes and view helpers. */
final class Ui {
    static final String BRAND = "AlleySparkGames \u2728";
    static final String[] THEMES = {"Midnight", "Light", "Neon", "Purple"};
    // background, card, text, accent, text on accent, header start, header end, subtitle
    private static final int[][] COLORS = {
        {0xFF101216, 0xFF1D2026, 0xFFFFFFFF, 0xFF5AA9FF, 0xFF04182E, 0xFF0567B8, 0xFF00A6E8, 0xFFB4BAC6},
        {0xFFF2F4F8, 0xFFFFFFFF, 0xFF11141A, 0xFF0567B8, 0xFFFFFFFF, 0xFF0567B8, 0xFF00A6E8, 0xFF5B6270},
        {0xFF05070A, 0xFF0F1620, 0xFFE8FFF6, 0xFF00F0A8, 0xFF00150D, 0xFF0047FF, 0xFF00D9A0, 0xFF8FB8AC},
        {0xFF140E22, 0xFF241A3D, 0xFFF3EEFF, 0xFFA98BFF, 0xFF160A38, 0xFF4527C9, 0xFFC13BD6, 0xFFC2B6E0},
    };

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("floating", Context.MODE_PRIVATE);
    }

    static int[] colors(Context c) {
        return COLORS[prefs(c).getInt("theme", 0) % COLORS.length];
    }

    static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    static GradientDrawable gradient(Context c) {
        int[] col = colors(c);
        return new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{col[5], col[6]});
    }

    static Drawable ripple(Context c, Drawable content) {
        return new RippleDrawable(ColorStateList.valueOf(0x33888888), content, content);
    }

    /** Builds a screen with a gradient header and returns its scrollable column. */
    static LinearLayout screen(Activity a, String title, String navIcon, View.OnClickListener nav) {
        int[] col = colors(a);
        LinearLayout page = new LinearLayout(a);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(col[0]);

        LinearLayout header = new LinearLayout(a);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackground(gradient(a));
        header.setPadding(dp(a, 8), dp(a, 12), dp(a, 16), dp(a, 12));
        TextView icon = text(a, navIcon, 26);
        icon.setTextColor(0xFFFFFFFF);
        icon.setGravity(Gravity.CENTER);
        icon.setOnClickListener(nav);
        header.addView(icon, new LinearLayout.LayoutParams(dp(a, 48), dp(a, 48)));
        TextView t = text(a, title, 21);
        t.setTextColor(0xFFFFFFFF);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(dp(a, 12), 0, 0, 0);
        header.addView(t);
        page.addView(header);

        ScrollView scroll = new ScrollView(a);
        LinearLayout column = new LinearLayout(a);
        column.setOrientation(LinearLayout.VERTICAL);
        int p = dp(a, 16);
        column.setPadding(p, dp(a, 4), p, p);
        scroll.addView(column);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        a.setContentView(page);
        a.getWindow().setStatusBarColor(col[5]);
        a.getWindow().setNavigationBarColor(col[0]);
        return column;
    }

    static TextView text(Context c, String s, int size) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(colors(c)[2]);
        return t;
    }

    static void section(LinearLayout parent, String label) {
        Context c = parent.getContext();
        TextView t = text(c, label, 14);
        t.setTextColor(colors(c)[3]);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, dp(c, 18), 0, 0);
        parent.addView(t);
    }

    /** A rounded card with an accent bar, icon, title and subtitle. Returns the card. */
    static LinearLayout card(LinearLayout parent, int accent, String icon, String title,
                             String subtitle, View.OnClickListener click) {
        Context c = parent.getContext();
        LinearLayout card = new LinearLayout(c);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(c, 12), dp(c, 14), dp(c, 14), dp(c, 14));
        card.setBackground(ripple(c, round(colors(c)[1], dp(c, 18))));

        View bar = new View(c);
        bar.setBackground(round(accent, dp(c, 3)));
        card.addView(bar, new LinearLayout.LayoutParams(dp(c, 5), dp(c, 40)));

        TextView i = text(c, icon, 24);
        i.setGravity(Gravity.CENTER);
        card.addView(i, new LinearLayout.LayoutParams(dp(c, 56), -2));

        LinearLayout words = new LinearLayout(c);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView head = text(c, title, 17);
        head.setTypeface(Typeface.DEFAULT_BOLD);
        words.addView(head);
        TextView sub = text(c, subtitle, 13);
        sub.setTextColor(colors(c)[7]);
        sub.setTag("subtitle");
        words.addView(sub);
        card.addView(words, new LinearLayout.LayoutParams(0, -2, 1));

        if (click != null) {
            TextView arrow = text(c, "\u203A", 24);
            arrow.setTextColor(colors(c)[7]);
            card.addView(arrow);
            card.setOnClickListener(click);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(c, 10);
        parent.addView(card, lp);
        return card;
    }

    static Button button(LinearLayout parent, String label, View.OnClickListener l) {
        Context c = parent.getContext();
        Button b = new Button(c);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(colors(c)[4]);
        b.setBackground(ripple(c, round(colors(c)[3], dp(c, 14))));
        b.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(c, 52));
        lp.topMargin = dp(c, 12);
        parent.addView(b, lp);
        return b;
    }
}
