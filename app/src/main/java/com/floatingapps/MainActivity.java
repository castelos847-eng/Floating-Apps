package com.floatingapps;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    // Rebuilt on resume so theme and permission changes show right away.
    @Override
    protected void onResume() {
        super.onResume();
        LinearLayout root = Ui.screen(this, "Floating Apps");
        boolean allowed = Settings.canDrawOverlays(this);
        TextView status = Ui.text(this, allowed
            ? "Ready na ang overlay permission."
            : "Kailangan muna ang \"Display over other apps\" permission.", 15);
        root.addView(status);

        if (!allowed) {
            Ui.button(root, "Payagan ang overlay", v -> startActivity(new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()))));
        }
        Ui.button(root, "Simulan ang floating bubble", v -> {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Payagan muna ang overlay", Toast.LENGTH_SHORT).show();
                return;
            }
            startForegroundService(new Intent(this, OverlayService.class));
        });
        Ui.button(root, "Ihinto", v -> stopService(new Intent(this, OverlayService.class)));
        Ui.button(root, "Pumili ng apps", v -> startActivity(new Intent(this, AppPickerActivity.class)));
        Ui.button(root, "Settings", v -> startActivity(new Intent(this, SettingsActivity.class)));
    }
}
