package com.machinepulse.service;

import com.machinepulse.model.VibrationData;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Generates simulated vibration data every second.
 *
 * Normal range : 0.01 – 0.05 RMS
 * Spike range : 0.20 – 0.50 RMS (injected ~5 % of the time)
 * Alert threshold : configurable (default 0.10)
 */
@Service
public class VibrationService {

    private static final int MAX_HISTORY = 50;
    private static final double DEFAULT_THRESHOLD = 0.10;
    private static final double SPIKE_PROBABILITY = 0.05;

    private final LinkedList<VibrationData> history = new LinkedList<>();
    private final Random random = new Random();
    private final AtomicReference<Double> currentThreshold = new AtomicReference<>(DEFAULT_THRESHOLD);

    // ── Scheduled generator (runs every 1 000 ms) ──

    @Scheduled(fixedRate = 1000)
    public void generate() {
        double rms;
        double peak;

        if (random.nextDouble() < SPIKE_PROBABILITY) {
            rms = 0.20 + random.nextDouble() * 0.30;
            peak = rms + random.nextDouble() * 0.10;
        } else {
            rms = 0.01 + random.nextDouble() * 0.04;
            peak = rms + random.nextDouble() * 0.02;
        }

        rms = Math.round(rms * 10000.0) / 10000.0;
        peak = Math.round(peak * 10000.0) / 10000.0;

        String status = rms > currentThreshold.get() ? "ALERT" : "OK";

        VibrationData data = new VibrationData(LocalDateTime.now(), rms, peak, status);

        synchronized (history) {
            history.addLast(data);
            if (history.size() > MAX_HISTORY) {
                history.removeFirst();
            }
        }
    }

    // ── Public accessors ──

    public VibrationData getLatest() {
        synchronized (history) {
            if (history.isEmpty()) {
                return new VibrationData(LocalDateTime.now(), 0.0, 0.0, "OK");
            }
            return history.getLast();
        }
    }

    public List<VibrationData> getHistory() {
        synchronized (history) {
            return Collections.unmodifiableList(new ArrayList<>(history));
        }
    }

    /** Accept data pushed from Arduino / ESP32. */
    public void ingest(VibrationData data) {
        if (data.getTimestamp() == null) {
            data.setTimestamp(LocalDateTime.now());
        }
        String status = data.getRms() > currentThreshold.get() ? "ALERT" : "OK";
        data.setStatus(status);

        synchronized (history) {
            history.addLast(data);
            if (history.size() > MAX_HISTORY) {
                history.removeFirst();
            }
        }
    }

    public void setThreshold(double threshold) {
        currentThreshold.set(threshold);
    }

    public double getThreshold() {
        return currentThreshold.get();
    }
}
