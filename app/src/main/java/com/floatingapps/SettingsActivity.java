package com.floatingapps;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

public class SettingsActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        build();
    }

    private void build() {
        LinearLayout root = Ui.screen(this, "Settings");

        int theme = Ui.prefs(this).getInt("theme", 0);
        Ui.button(root, "Theme: " + Ui.THEMES[theme], v -> {
            Ui.prefs(this).edit().putInt("theme", (theme + 1) % Ui.THEMES.length).apply();
            build();
        });

        toggle(root, "Ipakita ang FPS (screen)", "show_fps");
        toggle(root, "Ipakita ang RAM", "show_ram");
        toggle(root, "Ipakita ang battery at init", "show_battery");
        toggle(root, "Buksan ang apps sa maliit na window", "freeform");

        slider(root, "Laki ng bubble", "size", 40, 90, 56);
        slider(root, "Opacity (%)", "opacity", 30, 100, 90);

        TextView note = Ui.text(this, "Ihinto at simulan ulit ang bubble para magbago ang itsura nito.", 13);
        note.setPadding(0, Ui.dp(this, 20), 0, 0);
        root.addView(note);
    }

    private void toggle(LinearLayout root, String label, String key) {
        Switch s = new Switch(this);
        s.setText(label);
        s.setTextSize(16);
        s.setTextColor(Ui.colors(this)[2]);
        s.setThumbTintList(ColorStateList.valueOf(Ui.colors(this)[3]));
        s.setPadding(0, Ui.dp(this, 18), 0, 0);
        s.setChecked(Ui.prefs(this).getBoolean(key, true));
        s.setOnCheckedChangeListener((v, on) -> Ui.prefs(this).edit().putBoolean(key, on).apply());
        root.addView(s, new LinearLayout.LayoutParams(-1, -2));
    }

    private void slider(LinearLayout root, String label, String key, int min, int max, int def) {
        int value = Ui.prefs(this).getInt(key, def);
        TextView t = Ui.text(this, label + ": " + value, 16);
        t.setPadding(0, Ui.dp(this, 22), 0, Ui.dp(this, 8));
        root.addView(t);
        SeekBar bar = new SeekBar(this);
        bar.setMax(max - min);
        bar.setProgress(value - min);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar b, int p, boolean fromUser) {
                t.setText(label + ": " + (p + min));
                Ui.prefs(SettingsActivity.this).edit().putInt(key, p + min).apply();
            }
            @Override public void onStartTrackingTouch(SeekBar b) { }
            @Override public void onStopTrackingTouch(SeekBar b) { }
        });
        root.addView(bar, new LinearLayout.LayoutParams(-1, -2));
    }
}
