package com.floatingapps;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Shared preferences, themes and small view helpers. */
final class Ui {
    static final String[] THEMES = {"Dark", "Light", "Neon", "Purple"};
    // background, card, text, accent, text on accent
    private static final int[][] COLORS = {
        {0xFF121212, 0xFF232323, 0xFFFFFFFF, 0xFF4F8CFF, 0xFFFFFFFF},
        {0xFFF5F5F7, 0xFFFFFFFF, 0xFF111111, 0xFF0066CC, 0xFFFFFFFF},
        {0xFF05070A, 0xFF0F1620, 0xFFE8FFF6, 0xFF00E5A0, 0xFF00150D},
        {0xFF171028, 0xFF281D45, 0xFFF3EEFF, 0xFF8B6CFF, 0xFFFFFFFF},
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

    /** Builds a scrollable themed screen and returns its content column. */
    static LinearLayout screen(Activity a, String title) {
        int[] col = colors(a);
        ScrollView scroll = new ScrollView(a);
        scroll.setBackgroundColor(col[0]);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = dp(a, 20);
        root.setPadding(p, p * 2, p, p);
        scroll.addView(root);
        a.setContentView(scroll);
        a.getWindow().setStatusBarColor(col[0]);
        a.getWindow().setNavigationBarColor(col[0]);
        a.getWindow().getDecorView().setSystemUiVisibility(
            prefs(a).getInt("theme", 0) == 1 ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR : 0);
        TextView t = text(a, title, 26);
        t.setPadding(0, 0, 0, p);
        root.addView(t);
        return root;
    }

    static TextView text(Context c, String s, int size) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(colors(c)[2]);
        return t;
    }

    static Button button(LinearLayout parent, String label, View.OnClickListener l) {
        Context c = parent.getContext();
        Button b = new Button(c);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(colors(c)[4]);
        b.setBackground(round(colors(c)[3], dp(c, 14)));
        b.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(c, 52));
        lp.topMargin = dp(c, 12);
        parent.addView(b, lp);
        return b;
    }
}
