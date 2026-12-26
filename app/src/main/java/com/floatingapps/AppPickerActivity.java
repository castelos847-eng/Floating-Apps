package com.floatingapps;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.LinearLayout;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Choose which apps appear in the floating panel. */
public class AppPickerActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = Ui.screen(this, "Apps", "\u2190", v -> finish());
        PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = pm.queryIntentActivities(query, 0);
        apps.sort((a, b) -> a.loadLabel(pm).toString().compareToIgnoreCase(b.loadLabel(pm).toString()));

        Set<String> chosen = new HashSet<>(Ui.prefs(this).getStringSet("apps", new HashSet<>()));
        Set<String> seen = new HashSet<>();
        int size = Ui.dp(this, 40);
        for (ResolveInfo info : apps) {
            String pkg = info.activityInfo.packageName;
            if (pkg.equals(getPackageName()) || !seen.add(pkg)) continue;
            CheckBox box = new CheckBox(this);
            box.setText(info.loadLabel(pm));
            box.setTextSize(17);
            box.setTextColor(Ui.colors(this)[2]);
            box.setButtonTintList(ColorStateList.valueOf(Ui.colors(this)[3]));
            Drawable icon = info.loadIcon(pm);
            icon.setBounds(0, 0, size, size);
            box.setCompoundDrawables(null, null, icon, null);
            box.setChecked(chosen.contains(pkg));
            box.setPadding(Ui.dp(this, 8), Ui.dp(this, 8), 0, Ui.dp(this, 8));
            box.setOnCheckedChangeListener((v, on) -> {
                if (on) chosen.add(pkg); else chosen.remove(pkg);
                Ui.prefs(this).edit().putStringSet("apps", new HashSet<>(chosen)).apply();
            });
            root.addView(box, new LinearLayout.LayoutParams(-1, -2));
        }
    }
}
