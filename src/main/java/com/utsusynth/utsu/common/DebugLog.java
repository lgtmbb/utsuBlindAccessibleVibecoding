package com.utsusynth.utsu.common;

import javafx.application.Platform;
import javafx.scene.input.KeyEvent;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Plain-text diagnostics, readable with a screen reader or any text editor: startup line,
 * uncaught exceptions, and -- the point of this class -- a watchdog that notices when the UI
 * thread stops responding and then writes every thread's stack trace plus the most recent key
 * events, which is what is needed to find out where a freeze happens.
 */
public final class DebugLog {
    private static volatile Path file;
    private static final ArrayDeque<String> KEYS = new ArrayDeque<>();
    private static volatile long lastPong = System.nanoTime();
    private static final AtomicBoolean PING_PENDING = new AtomicBoolean(false);

    private DebugLog() {}

    public static synchronized void init(String buildNumber) {
        if (file != null) {
            return;
        }
        try {
            Path dir = Paths.get(System.getProperty("user.home"), "Utsu2-logs");
            Files.createDirectories(dir);
            file = dir.resolve("utsu2-build-" + (buildNumber.isEmpty() ? "dev" : buildNumber)
                    + ".log");
        } catch (IOException | RuntimeException e) {
            return;
        }
        log("Started. build=" + buildNumber + " java=" + System.getProperty("java.version")
                + " os=" + System.getProperty("os.name") + " jnuEncoding="
                + System.getProperty("sun.jnu.encoding"));
        Thread.setDefaultUncaughtExceptionHandler((thread, error) ->
                log("Uncaught exception in thread " + thread.getName() + ":\n" + stack(error)));
        Thread watchdog = new Thread(DebugLog::watch, "utsu2-watchdog");
        watchdog.setDaemon(true);
        watchdog.start();
    }

    public static String getLogPath() {
        return file == null ? "(logging is not active)" : file.toAbsolutePath().toString();
    }

    public static void keyEvent(KeyEvent event) {
        String line = event.getCode() + (event.isShiftDown() ? " +Shift" : "")
                + (event.isControlDown() ? " +Ctrl" : "") + (event.isAltDown() ? " +Alt" : "")
                + " target=" + (event.getTarget() == null ? "null"
                        : event.getTarget().getClass().getSimpleName());
        synchronized (KEYS) {
            KEYS.addLast(line);
            while (KEYS.size() > 40) {
                KEYS.removeFirst();
            }
        }
    }

    public static synchronized void log(String message) {
        if (file == null) {
            return;
        }
        try {
            Files.write(file, (LocalDateTime.now() + "  " + message + System.lineSeparator())
                    .getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException | RuntimeException e) {
            // Diagnostics must never break the program.
        }
    }

    private static String stack(Throwable error) {
        StringWriter writer = new StringWriter();
        error.printStackTrace(new PrintWriter(writer));
        return writer.toString();
    }

    private static void watch() {
        boolean dumped = false;
        while (true) {
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                return;
            }
            long silentMs = (System.nanoTime() - lastPong) / 1_000_000;
            if (silentMs > 6000) {
                if (!dumped) {
                    dumped = true;
                    dumpAll("UI thread has not responded for " + silentMs + " ms");
                }
            } else {
                dumped = false;
            }
            if (PING_PENDING.compareAndSet(false, true)) {
                Platform.runLater(() -> {
                    lastPong = System.nanoTime();
                    PING_PENDING.set(false);
                });
            }
        }
    }

    private static void dumpAll(String reason) {
        StringBuilder text = new StringBuilder(reason).append("\nRecent key events (oldest first):\n");
        synchronized (KEYS) {
            for (String line : KEYS) {
                text.append("  ").append(line).append("\n");
            }
        }
        for (Map.Entry<Thread, StackTraceElement[]> entry : Thread.getAllStackTraces().entrySet()) {
            text.append("Thread ").append(entry.getKey().getName()).append(" (")
                    .append(entry.getKey().getState()).append(")\n");
            for (StackTraceElement element : entry.getValue()) {
                text.append("    at ").append(element).append("\n");
            }
        }
        log(text.toString());
    }
}
