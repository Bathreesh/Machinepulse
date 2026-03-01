package com.machinepulse.model;

import java.time.LocalDateTime;

/**
 * Represents motor metrics: Voltage, Current, and Power.
 */
public class MotorData {

    private LocalDateTime timestamp;
    private double voltage; // Volts
    private double current; // Amps
    private double power; // Watts (V * I)
    private String status; // "OK", "OVERLOAD", "UNDERVOLTAGE"

    public MotorData() {
    }

    public MotorData(LocalDateTime timestamp, double voltage, double current, String status) {
        this.timestamp = timestamp;
        this.voltage = voltage;
        this.current = current;
        this.power = Math.round(voltage * current * 100.0) / 100.0;
        this.status = status;
    }

    // ── Getters & Setters ──

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public double getVoltage() {
        return voltage;
    }

    public void setVoltage(double voltage) {
        this.voltage = voltage;
    }

    public double getCurrent() {
        return current;
    }

    public void setCurrent(double current) {
        this.current = current;
    }

    public double getPower() {
        return power;
    }

    public void setPower(double power) {
        this.power = power;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "MotorData{" +
                "timestamp=" + timestamp +
                ", voltage=" + voltage +
                ", current=" + current +
                ", power=" + power +
                ", status='" + status + '\'' +
                '}';
    }
}
