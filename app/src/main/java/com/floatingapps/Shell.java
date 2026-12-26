package com.floatingapps;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import rikka.shizuku.Shizuku;

/** Small wrapper around the Shizuku user service. */
final class Shell {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static IShell service;
    private static boolean binding;

    private static final ServiceConnection CONNECTION = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            service = IShell.Stub.asInterface(binder);
            binding = false;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            service = null;
            binding = false;
        }
    };

    static boolean shizukuRunning() {
        return Shizuku.pingBinder();
    }

    static boolean permitted() {
        return shizukuRunning() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
    }

    static boolean ready() {
        return service != null && shizukuRunning();
    }

    static void connect(Context c) {
        if (ready() || binding || !permitted()) return;
        binding = true;
        Shizuku.UserServiceArgs args = new Shizuku.UserServiceArgs(
                new ComponentName(c.getPackageName(), ShellService.class.getName()))
            .daemon(false)
            .processNameSuffix("shell")
            .version(1);
        Shizuku.bindUserService(args, CONNECTION);
    }

    /** Runs a command off the main thread; the result arrives on the main thread. */
    static void run(String command, Consumer<String> done) {
        IShell s = service;
        if (s == null) {
            done.accept("Error: not connected");
            return;
        }
        WORKER.execute(() -> {
            String result;
            try {
                result = s.run(command);
            } catch (Exception e) {
                result = "Error: " + e.getMessage();
            }
            String value = result;
            MAIN.post(() -> done.accept(value));
        });
    }
}
