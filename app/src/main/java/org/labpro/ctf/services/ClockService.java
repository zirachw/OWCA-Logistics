package org.labpro.ctf.services;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import javafx.application.Platform;

/**
 * Manage clock.
 */
public class ClockService implements Runnable {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final List<ClockUpdateListener> listeners = new CopyOnWriteArrayList<>();
    private Thread clockThread;
    private volatile boolean running = false;
    private final long updateIntervalMs;

    /** Constructor */
    public ClockService() {
        this(1000);
    }

    /**
     * Constructor with custom update interval.
     *
     * @param updateIntervalMs interval update in milliseconds
     */
    public ClockService(long updateIntervalMs) {
        this.updateIntervalMs = updateIntervalMs;
    }

    /**
     * Interface for listeners to receive clock updates.
     */
    public interface ClockUpdateListener {
        void onTimeUpdate(String time, String date);

        void onClockError(Exception error);
    }

    /**
     * Adding a listener to receive clock updates.
     */
    public void addListener(ClockUpdateListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    /** remove listener */
    public void removeListener(ClockUpdateListener listener) {
        listeners.remove(listener);
    }

    /** Start service */
    public synchronized void start() {
        if (!running) {
            running = true;
            clockThread = new Thread(this, "ClockService-Thread");
            clockThread.setDaemon(
                    true);
            clockThread.start();
        }
    }

    /** Stop service */
    public synchronized void stop() {
        running = false;
        if (clockThread != null) {
            clockThread.interrupt();
        }
    }

    /** Check if there are running service */
    public boolean isRunning() {
        return running;
    }

    @Override
    public void run() {
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                LocalDateTime now = LocalDateTime.now();
                String time = now.format(TIME_FORMATTER);
                String date = now.format(DATE_FORMATTER);

                Platform.runLater(() -> notifyListeners(time, date));

                Thread.sleep(updateIntervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                Platform.runLater(() -> notifyListenersError(e));
            }
        }
    }

    /** Notify all listener (time update) */
    private void notifyListeners(String time, String date) {
        for (ClockUpdateListener listener : listeners) {
            try {
                listener.onTimeUpdate(time, date);
            } catch (Exception e) {
                System.err.println("Error in clock listener: " + e.getMessage());
            }
        }
    }

    /** Notify all listener (error) */
    private void notifyListenersError(Exception error) {
        for (ClockUpdateListener listener : listeners) {
            try {
                listener.onClockError(error);
            } catch (Exception e) {
                System.err.println("Error in clock error listener: " + e.getMessage());
            }
        }
    }
}
