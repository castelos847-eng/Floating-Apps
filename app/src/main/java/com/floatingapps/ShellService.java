package com.floatingapps;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/** Runs inside Shizuku's process with ADB (shell) rights. */
public class ShellService extends IShell.Stub {
    @Override
    public void destroy() {
        System.exit(0);
    }

    @Override
    public String run(String command) {
        StringBuilder out = new StringBuilder();
        try {
            Process p = new ProcessBuilder("sh", "-c", command).redirectErrorStream(true).start();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line;
                while ((line = r.readLine()) != null) {
                    // Keep replies well under the Binder size limit.
                    if (out.length() < 200_000) out.append(line).append('\n');
                }
            }
            p.waitFor();
        } catch (Exception e) {
            out.append("Error: ").append(e.getMessage());
        }
        return out.toString();
    }
}
