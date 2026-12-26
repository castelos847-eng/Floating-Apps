package com.floatingapps;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

/** Loading screen. */
public class SplashActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable next = () -> {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        int[] col = Ui.colors(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setBackgroundColor(col[0]);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_launcher);
        box.addView(logo, new LinearLayout.LayoutParams(Ui.dp(this, 110), Ui.dp(this, 110)));

        TextView title = Ui.text(this, "Floating Apps", 28);
        title.setPadding(0, Ui.dp(this, 18), 0, Ui.dp(this, 24));
        title.setGravity(Gravity.CENTER);
        box.addView(title);

        ProgressBar bar = new ProgressBar(this);
        bar.setIndeterminateTintList(ColorStateList.valueOf(col[3]));
        box.addView(bar);
        setContentView(box);

        logo.setAlpha(0f);
        logo.animate().alpha(1f).setDuration(900);
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.postDelayed(next, 1500);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(next);
        super.onPause();
    }
}
