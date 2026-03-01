package com.machinepulse.service;

import com.machinepulse.model.MotorData;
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
 * Service to handle DC Motor telemetry and simulation.
 */
@Service
public class MotorService {

    private static final int MAX_HISTORY = 50;
    private static final double DEFAULT_VOLTAGE_THRESHOLD = 22.0; // 24V motor
    private static final double CURRENT_THRESHOLD_MAX = 2.5; // 2.5A max for a 50W motor at 24V is tight, but common for
                                                             // fan
    private static final double SPIKE_PROBABILITY = 0.05;

    private final LinkedList<MotorData> history = new LinkedList<>();
    private final Random random = new Random();
    private final AtomicReference<Double> currentThreshold = new AtomicReference<>(CURRENT_THRESHOLD_MAX);
    private final AtomicReference<Double> voltageThreshold = new AtomicReference<>(DEFAULT_VOLTAGE_THRESHOLD);

    @Scheduled(fixedRate = 1000)
    public void generate() {
        double voltage;
        double current;

        // Simulate 24-25V supply
        voltage = 23.5 + random.nextDouble() * 1.5; // 23.5 - 25.0V

        if (random.nextDouble() < SPIKE_PROBABILITY) {
            current = 2.6 + random.nextDouble() * 0.5; // 2.6 - 3.1A (Overload)
        } else {
            current = 0.8 + random.nextDouble() * 0.4; // 0.8 - 1.2A (Normal running)
        }

        voltage = Math.round(voltage * 100.0) / 100.0;
        current = Math.round(current * 100.0) / 100.0;

        String status = (current > currentThreshold.get()) ? "OVERLOAD"
                : (voltage < voltageThreshold.get() ? "UNDERVOLTAGE" : "OK");

        MotorData data = new MotorData(LocalDateTime.now(), voltage, current, status);

        synchronized (history) {
            history.addLast(data);
            if (history.size() > MAX_HISTORY) {
                history.removeFirst();
            }
        }
    }

    public MotorData getLatest() {
        synchronized (history) {
            if (history.isEmpty()) {
                return new MotorData(LocalDateTime.now(), 24.0, 1.0, "OK");
            }
            return history.getLast();
        }
    }

    public List<MotorData> getHistory() {
        synchronized (history) {
            return Collections.unmodifiableList(new ArrayList<>(history));
        }
    }

    public void ingest(MotorData data) {
        if (data.getTimestamp() == null) {
            data.setTimestamp(LocalDateTime.now());
        }

        // Recalculate power and status
        data.setPower(Math.round(data.getVoltage() * data.getCurrent() * 100.0) / 100.0);

        String status = (data.getCurrent() > currentThreshold.get()) ? "OVERLOAD"
                : (data.getVoltage() < voltageThreshold.get() ? "UNDERVOLTAGE" : "OK");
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

    public void setVoltageThreshold(double threshold) {
        voltageThreshold.set(threshold);
    }

    public double getVoltageThreshold() {
        return voltageThreshold.get();
    }
}
