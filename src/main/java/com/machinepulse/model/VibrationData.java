package com.machinepulse.model;

import java.time.LocalDateTime;

/**
 * Represents a single vibration reading with RMS, peak value, timestamp,
 * and alert status.
 */
public class VibrationData {

    private LocalDateTime timestamp;
    private double rms;
    private double peak;
    private String status; // "OK" or "ALERT"

    public VibrationData() {
    }

    public VibrationData(LocalDateTime timestamp, double rms, double peak, String status) {
        this.timestamp = timestamp;
        this.rms = rms;
        this.peak = peak;
        this.status = status;
    }

    // ── Getters & Setters ──

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public double getRms() {
        return rms;
    }

    public void setRms(double rms) {
        this.rms = rms;
    }

    public double getPeak() {
        return peak;
    }

    public void setPeak(double peak) {
        this.peak = peak;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "VibrationData{" +
                "timestamp=" + timestamp +
                ", rms=" + rms +
                ", peak=" + peak +
                ", status='" + status + '\'' +
                '}';
    }
}
