package com.floatingapps;

import android.app.ActivityManager;
import android.app.ActivityOptions;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.HashSet;

/** Draws the draggable bubble, the app panel and the stats overlay. */
public class OverlayService extends Service implements Choreographer.FrameCallback {
    static boolean running;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private WindowManager wm;
    private View bubble, panel;
    private TextView stats;
    private int frames;
    private long lastSample;
    private long lastDump;
    private int appFps = -1;
    private boolean sampling;

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onCreate() {
        super.onCreate();
        startInForeground();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        if (!android.provider.Settings.canDrawOverlays(this)) {
            stopSelf();
            return;
        }
        Shell.connect(this);
        addBubble();
        addStats();
        running = true;
    }

    private void startInForeground() {
        NotificationChannel ch = new NotificationChannel("overlay", "Floating bubble",
            NotificationManager.IMPORTANCE_LOW);
        getSystemService(NotificationManager.class).createNotificationChannel(ch);
        Notification n = new Notification.Builder(this, "overlay")
            .setContentTitle("Floating Apps is running")
            .setSmallIcon(R.drawable.ic_launcher)
            .build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(1, n);
        }
    }

    private WindowManager.LayoutParams params(int w, int h, int x, int y) {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(w, h,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START;
        p.x = x;
        p.y = y;
        p.alpha = Ui.prefs(this).getInt("opacity", 90) / 100f;
        return p;
    }

    private void addBubble() {
        int size = Ui.dp(this, Ui.prefs(this).getInt("size", 56));
        ImageView v = new ImageView(this);
        v.setImageResource(R.drawable.ic_launcher);
        v.setPadding(8, 8, 8, 8);
        v.setBackground(Ui.round(Ui.colors(this)[3], size / 4));
        WindowManager.LayoutParams p = params(size, size, 0, Ui.dp(this, 160));
        drag(v, p, this::togglePanel);
        bubble = v;
        wm.addView(v, p);
    }

    /** Drag to move; a touch without movement counts as a tap. */
    private void drag(View v, WindowManager.LayoutParams p, Runnable onTap) {
        int slop = ViewConfiguration.get(this).getScaledTouchSlop();
        v.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY;
            int startX, startY;
            boolean moved;

            @Override
            public boolean onTouch(View view, MotionEvent e) {
                float dx = e.getRawX() - downX, dy = e.getRawY() - downY;
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = e.getRawX();
                        downY = e.getRawY();
                        startX = p.x;
                        startY = p.y;
                        moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (Math.abs(dx) > slop || Math.abs(dy) > slop) moved = true;
                        if (moved) {
                            p.x = startX + (int) dx;
                            p.y = startY + (int) dy;
                            wm.updateViewLayout(view, p);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!moved && onTap != null) onTap.run();
                        return true;
                    default:
                        return false;
                }
            }
        });
    }

    private void togglePanel() {
        if (panel != null) {
            closePanel();
            return;
        }
        PackageManager pm = getPackageManager();
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(this, 12);
        list.setPadding(pad, pad, pad, pad);

        for (String pkg : Ui.prefs(this).getStringSet("apps", new HashSet<>())) {
            try {
                String name = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
                ImageView icon = new ImageView(this);
                icon.setImageDrawable(pm.getApplicationIcon(pkg));
                TextView label = Ui.text(this, name, 16);
                label.setPadding(pad, 0, 0, 0);
                LinearLayout row = new LinearLayout(this);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(0, pad / 2, 0, pad / 2);
                row.addView(icon, new LinearLayout.LayoutParams(Ui.dp(this, 36), Ui.dp(this, 36)));
                row.addView(label);
                row.setOnClickListener(v -> open(pkg));
                list.addView(row);
            } catch (PackageManager.NameNotFoundException ignored) {
                // App was uninstalled; skip it.
            }
        }
        if (list.getChildCount() == 0) list.addView(Ui.text(this, "No apps selected yet.", 15));

        TextView close = Ui.text(this, "✕ Close", 15);
        close.setPadding(0, pad, 0, 0);
        close.setOnClickListener(v -> closePanel());
        list.addView(close);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackground(Ui.round(Ui.colors(this)[1], Ui.dp(this, 18)));
        scroll.addView(list);
        DisplayMetrics m = getResources().getDisplayMetrics();
        panel = scroll;
        wm.addView(panel, params(Ui.dp(this, 230), m.heightPixels / 2,
            Ui.dp(this, 70), m.heightPixels / 5));
    }

    private void closePanel() {
        if (panel != null) wm.removeView(panel);
        panel = null;
    }

    private void open(String pkg) {
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i == null) return;
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        closePanel();
        if (Ui.prefs(this).getBoolean("freeform", true)) {
            if (Shell.ready() && i.getComponent() != null) {
                openFloating(i.getComponent().flattenToString());
                return;
            }
            Toast.makeText(this, "Shizuku is not connected, so the app may open full screen",
                Toast.LENGTH_LONG).show();
        }
        try {
            if (Ui.prefs(this).getBoolean("freeform", true)) {
                // Honored only on devices with freeform windows enabled.
                DisplayMetrics m = getResources().getDisplayMetrics();
                ActivityOptions o = ActivityOptions.makeBasic();
                o.setLaunchBounds(new Rect(m.widthPixels / 10, m.heightPixels / 6,
                    m.widthPixels * 9 / 10, m.heightPixels * 2 / 3));
                startActivity(i, o.toBundle());
            } else {
                startActivity(i);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Cannot open this app", Toast.LENGTH_SHORT).show();
        }
    }

    /** Windowing mode 5 is Android's freeform (floating) window. */
    private void openFloating(String component) {
        String quoted = "'" + component.replace("'", "") + "'";
        Shell.run("am start --windowingMode 5 -f 0x10000000 -n " + quoted, out -> {
            if (out.contains("Error") || out.contains("Exception")) {
                Toast.makeText(this, "Cannot float this app", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** Reads how many frames SurfaceFlinger presented for the busiest app since the last read. */
    private void sampleFps() {
        if (sampling) return;
        sampling = true;
        String command = "dumpsys SurfaceFlinger --timestats -dump | grep -E 'layerName|totalFrames';"
            + " dumpsys SurfaceFlinger --timestats -clear -enable";
        Shell.run(command, out -> {
            sampling = false;
            long now = System.nanoTime();
            double seconds = (now - lastDump) / 1e9;
            boolean first = lastDump == 0;
            lastDump = now;
            if (first || seconds <= 0 || out.startsWith("Error")) return;
            String layer = null;
            int most = 0;
            for (String line : out.split("\n")) {
                line = line.trim();
                if (line.startsWith("layerName")) {
                    layer = line;
                } else if (layer != null && line.startsWith("totalFrames")
                        && !layer.contains(getPackageName())) {
                    try {
                        most = Math.max(most,
                            Integer.parseInt(line.substring(line.indexOf('=') + 1).trim()));
                    } catch (NumberFormatException ignored) {
                        // Unexpected format on this device; skip the line.
                    }
                }
            }
            appFps = (int) Math.round(most / seconds);
        });
    }

    private void addStats() {
        SharedPreferences p = Ui.prefs(this);
        if (!p.getBoolean("show_fps", true) && !p.getBoolean("show_ram", true)
                && !p.getBoolean("show_battery", true)) return;
        stats = Ui.text(this, "...", 12);
        stats.setBackground(Ui.round(Ui.colors(this)[1], Ui.dp(this, 10)));
        int pad = Ui.dp(this, 8);
        stats.setPadding(pad, pad / 2, pad, pad / 2);
        WindowManager.LayoutParams lp = params(-2, -2, Ui.dp(this, 12), Ui.dp(this, 48));
        drag(stats, lp, null);
        wm.addView(stats, lp);
        lastSample = System.nanoTime();
        if (p.getBoolean("show_fps", true)) Choreographer.getInstance().postFrameCallback(this);
        handler.post(update);
    }

    // Fallback without Shizuku: counts display refreshes, not app frames.
    @Override
    public void doFrame(long time) {
        frames++;
        Choreographer.getInstance().postFrameCallback(this);
    }

    private final Runnable update = new Runnable() {
        @Override
        public void run() {
            SharedPreferences p = Ui.prefs(OverlayService.this);
            long now = System.nanoTime();
            double seconds = (now - lastSample) / 1e9;
            StringBuilder s = new StringBuilder();
            if (p.getBoolean("show_fps", true)) {
                if (Shell.ready()) {
                    sampleFps();
                    s.append("FPS ").append(appFps < 0 ? "..." : String.valueOf(appFps)).append('\n');
                } else if (frames > 0 && seconds > 0) {
                    Shell.connect(OverlayService.this);
                    s.append("Screen Hz ").append(Math.round(frames / seconds)).append('\n');
                }
            }
            frames = 0;
            lastSample = now;
            if (p.getBoolean("show_ram", true)) {
                ActivityManager.MemoryInfo mem = new ActivityManager.MemoryInfo();
                getSystemService(ActivityManager.class).getMemoryInfo(mem);
                double gb = 1024.0 * 1024 * 1024;
                s.append(String.format("RAM %.1f / %.1f GB%n",
                    (mem.totalMem - mem.availMem) / gb, mem.totalMem / gb));
            }
            if (p.getBoolean("show_battery", true)) {
                Intent b = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                if (b != null) {
                    int level = b.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
                    int scale = b.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                    int temp = b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
                    s.append("BAT ").append(level * 100 / Math.max(scale, 1))
                        .append("%  ").append(temp / 10f).append("°C");
                }
            }
            stats.setText(s.toString().trim());
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    public void onDestroy() {
        if (Shell.ready()) Shell.run("dumpsys SurfaceFlinger --timestats -disable", out -> { });
        running = false;
        handler.removeCallbacksAndMessages(null);
        Choreographer.getInstance().removeFrameCallback(this);
        closePanel();
        if (bubble != null) wm.removeView(bubble);
        if (stats != null) wm.removeView(stats);
        super.onDestroy();
    }
}
