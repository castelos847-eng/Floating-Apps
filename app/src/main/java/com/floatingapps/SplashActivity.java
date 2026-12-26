package com.floatingapps;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

/** Loading screen with a progress bar and rotating tips. */
public class SplashActivity extends Activity {
    private static final String[] TIPS = {
        "Drag the bubble anywhere on your screen.",
        "Pick your favorite apps in the Apps menu.",
        "Try the Neon theme for a glowing look.",
        "Turn off battery optimization so the bubble stays alive.",
        "You can drag the FPS and RAM box too.",
    };
    private final Handler handler = new Handler(Looper.getMainLooper());
    private ProgressBar bar;
    private TextView percent, tip;
    private int progress;
    private int firstTip;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            progress++;
            bar.setProgress(progress);
            percent.setText("Loading... " + progress + "%");
            tip.setText("\uD83D\uDCA1 Tip: " + TIPS[(firstTip + progress / 35) % TIPS.length]);
            if (progress < 100) {
                handler.postDelayed(this, 35);
            } else {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
                finish();
            }
        }
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        firstTip = (int) (System.currentTimeMillis() % TIPS.length);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setBackground(Ui.gradient(this));
        int p = Ui.dp(this, 32);
        box.setPadding(p, p, p, p);

        LinearLayout middle = new LinearLayout(this);
        middle.setOrientation(LinearLayout.VERTICAL);
        middle.setGravity(Gravity.CENTER);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_launcher);
        middle.addView(logo, new LinearLayout.LayoutParams(Ui.dp(this, 112), Ui.dp(this, 112)));
        TextView title = white("Floating Apps", 34);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(0, Ui.dp(this, 18), 0, Ui.dp(this, 4));
        middle.addView(title);
        middle.addView(white(Ui.BRAND, 16));
        box.addView(middle, new LinearLayout.LayoutParams(-1, 0, 1));

        bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        bar.setProgressTintList(ColorStateList.valueOf(0xFFFFFFFF));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(0x66FFFFFF));
        bar.setScaleY(2.5f);
        box.addView(bar, new LinearLayout.LayoutParams(-1, -2));

        percent = white("Loading... 0%", 13);
        percent.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 18));
        box.addView(percent);

        tip = white("", 14);
        tip.setMinLines(2);
        box.addView(tip);
        setContentView(box);

        logo.setScaleX(0.6f);
        logo.setScaleY(0.6f);
        logo.animate().scaleX(1f).scaleY(1f).setDuration(700);
    }

    private TextView white(String s, int size) {
        TextView t = Ui.text(this, s, size);
        t.setTextColor(0xFFFFFFFF);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.post(tick);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(tick);
        super.onPause();
    }
}
