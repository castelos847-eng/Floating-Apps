package com.floatingapps;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
    private View drawer;
    private final Shizuku.OnBinderReceivedListener binderListener = this::render;
    private final Shizuku.OnRequestPermissionResultListener permissionListener =
        (request, result) -> render();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Shizuku.addBinderReceivedListener(binderListener);
        Shizuku.addRequestPermissionResultListener(permissionListener);
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    // Rebuilt on resume so theme and permission changes show right away.
    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        drawer = null;
        LinearLayout root = Ui.screen(this, Ui.BRAND, "\u2630", v -> openDrawer());
        addSwitchCard(root);

        boolean overlay = Settings.canDrawOverlays(this);
        boolean unrestricted = getSystemService(PowerManager.class)
            .isIgnoringBatteryOptimizations(getPackageName());
        if (!overlay || !unrestricted) Ui.section(root, "Fix these first");
        if (!overlay) {
            Ui.card(root, 0xFFFF6B6B, "\uD83D\uDD13", "Display over other apps",
                "Required so the bubble can float.", v -> askOverlay());
        }
        if (!unrestricted) {
            Ui.card(root, 0xFFFFB454, "\uD83D\uDD0B", "Battery optimization",
                "Turn it off so Android does not close the bubble.",
                v -> startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)));
        }

        Ui.section(root, "Use your apps anywhere");
        Shell.connect(this);
        Ui.card(root, 0xFF5AA9FF, "\uD83E\uDE9F", "Floating windows and real FPS",
            Shell.permitted() ? "Shizuku allowed. Tap to enable floating windows."
                : "Needs the Shizuku app. Tap to set up.", v -> setUpFloating());
        Ui.card(root, 0xFF5BE0A0, "\uD83D\uDCF1", "Apps",
            "Choose what appears in the floating panel", v -> go(AppPickerActivity.class));

        Ui.section(root, "Make it yours");
        Ui.card(root, 0xFFFF9F6B, "\uD83C\uDFA8", "Theme: " + Ui.THEMES[Ui.prefs(this).getInt("theme", 0)],
            "Tap to switch colors", v -> nextTheme());
        Ui.card(root, 0xFFB79CFF, "\u2699\uFE0F", "Settings",
            "FPS, RAM, battery, bubble size and opacity", v -> go(SettingsActivity.class));
    }

    @Override
    protected void onDestroy() {
        Shizuku.removeBinderReceivedListener(binderListener);
        Shizuku.removeRequestPermissionResultListener(permissionListener);
        super.onDestroy();
    }

    private void setUpFloating() {
        if (!Shell.shizukuRunning()) {
            Toast.makeText(this, "Install and start the Shizuku app first", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://shizuku.rikka.app/download/")));
        } else if (!Shell.permitted()) {
            Shizuku.requestPermission(1);
        } else if (!Shell.ready()) {
            Shell.connect(this);
            Toast.makeText(this, "Connecting... tap again in a moment", Toast.LENGTH_SHORT).show();
        } else {
            Shell.run("settings put global enable_freeform_support 1;"
                + " settings put global force_resizable_activities 1", out ->
                Toast.makeText(this, out.trim().isEmpty()
                    ? "Floating windows enabled. Restart your phone once."
                    : "Failed: " + out.trim(), Toast.LENGTH_LONG).show());
        }
    }

    private void addSwitchCard(LinearLayout root) {
        boolean on = OverlayService.running;
        LinearLayout card = Ui.card(root, 0xFF5BE0A0, "\uD83E\uDEE7",
            on ? "Floating Apps is running" : "Floating Apps is off",
            "Use the switch to show or hide the bubble.", null);
        Switch s = new Switch(this);
        s.setThumbTintList(ColorStateList.valueOf(Ui.colors(this)[3]));
        s.setChecked(on);
        s.setOnCheckedChangeListener((button, checked) -> {
            if (checked && !Settings.canDrawOverlays(this)) {
                button.setChecked(false);
                Toast.makeText(this, "Allow \"Display over other apps\" first", Toast.LENGTH_SHORT).show();
                askOverlay();
                return;
            }
            Intent service = new Intent(this, OverlayService.class);
            if (checked) startForegroundService(service); else stopService(service);
            // Give the service a moment, then refresh the card text.
            button.postDelayed(this::render, 400);
        });
        card.addView(s);
    }

    private void askOverlay() {
        startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:" + getPackageName())));
    }

    private void go(Class<?> screen) {
        closeDrawer();
        startActivity(new Intent(this, screen));
    }

    private void nextTheme() {
        int theme = Ui.prefs(this).getInt("theme", 0);
        Ui.prefs(this).edit().putInt("theme", (theme + 1) % Ui.THEMES.length).apply();
        render();
    }

    private void openDrawer() {
        if (drawer != null) return;
        FrameLayout shade = new FrameLayout(this);
        shade.setBackgroundColor(0x99000000);
        shade.setOnClickListener(v -> closeDrawer());

        ScrollView panel = new ScrollView(this);
        panel.setBackgroundColor(Ui.colors(this)[1]);
        panel.setClickable(true);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        panel.addView(list);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setGravity(Gravity.CENTER);
        head.setBackground(Ui.gradient(this));
        int p = Ui.dp(this, 24);
        head.setPadding(p, p, p, p);
        head.addView(headText("\uD83E\uDEE7", 48));
        TextView name = headText("Floating Apps", 26);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        head.addView(name);
        head.addView(headText(Ui.BRAND, 14));
        list.addView(head);

        item(list, "\uD83C\uDFE0  Home", v -> closeDrawer());
        item(list, "\uD83D\uDCF1  Apps", v -> go(AppPickerActivity.class));
        item(list, "\uD83C\uDFA8  Change theme", v -> nextTheme());
        item(list, "\u2699\uFE0F  Settings", v -> go(SettingsActivity.class));

        int width = getResources().getDisplayMetrics().widthPixels * 82 / 100;
        shade.addView(panel, new FrameLayout.LayoutParams(width, -1));
        addContentView(shade, new FrameLayout.LayoutParams(-1, -1));
        panel.setTranslationX(-width);
        panel.animate().translationX(0).setDuration(220);
        drawer = shade;
    }

    private TextView headText(String s, int size) {
        TextView t = Ui.text(this, s, size);
        t.setTextColor(0xFFFFFFFF);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private void item(LinearLayout list, String label, View.OnClickListener click) {
        TextView t = Ui.text(this, label, 17);
        t.setPadding(Ui.dp(this, 24), Ui.dp(this, 18), 0, Ui.dp(this, 18));
        t.setBackground(Ui.ripple(this, Ui.round(Ui.colors(this)[1], 0)));
        t.setOnClickListener(click);
        list.addView(t, new LinearLayout.LayoutParams(-1, -2));
    }

    private void closeDrawer() {
        if (drawer == null) return;
        ((android.view.ViewGroup) drawer.getParent()).removeView(drawer);
        drawer = null;
    }

    @Override
    public void onBackPressed() {
        if (drawer != null) closeDrawer(); else super.onBackPressed();
    }
}
