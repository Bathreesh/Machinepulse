package com.machinepulse.model;

import java.time.LocalDateTime;

/**
 * Represents a single temperature reading from DHT22 and DS18B20 sensors.
 */
public class TemperatureData {

    private LocalDateTime timestamp;
    private double dhtTemp; // DHT22 temperature (°C)
    private double dhtHumidity; // DHT22 humidity (%)
    private double ds18Temp; // DS18B20 temperature (°F)
    private String status; // "OK" or "ALERT"

    public TemperatureData() {
    }

    public TemperatureData(LocalDateTime timestamp, double dhtTemp, double dhtHumidity,
            double ds18Temp, String status) {
        this.timestamp = timestamp;
        this.dhtTemp = dhtTemp;
        this.dhtHumidity = dhtHumidity;
        this.ds18Temp = ds18Temp;
        this.status = status;
    }

    // ── Getters & Setters ──

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public double getDhtTemp() {
        return dhtTemp;
    }

    public void setDhtTemp(double dhtTemp) {
        this.dhtTemp = dhtTemp;
    }

    public double getDhtHumidity() {
        return dhtHumidity;
    }

    public void setDhtHumidity(double dhtHumidity) {
        this.dhtHumidity = dhtHumidity;
    }

    public double getDs18Temp() {
        return ds18Temp;
    }

    public void setDs18Temp(double ds18Temp) {
        this.ds18Temp = ds18Temp;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "TemperatureData{" +
                "timestamp=" + timestamp +
                ", dhtTemp=" + dhtTemp +
                ", dhtHumidity=" + dhtHumidity +
                ", ds18Temp=" + ds18Temp +
                ", status='" + status + '\'' +
                '}';
    }
}
