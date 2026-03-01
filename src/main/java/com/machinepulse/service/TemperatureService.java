package com.machinepulse.service;

import com.machinepulse.model.TemperatureData;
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
 * Generates simulated temperature data every second.
 *
 * DHT22 temp : 22 – 35 °C (spike to 45 °C ~5 %)
 * DHT22 humidity : 40 – 70 % (spike to 90 % ~5 %)
 * DS18B20 temp : 70 – 85 °F (spike to 110 °F ~5 %)
 */
@Service
public class TemperatureService {

    private static final int MAX_HISTORY = 50;
    private static final double DEFAULT_TEMP_THRESHOLD = 38.0; // °C
    private static final double DEFAULT_HUMID_THRESHOLD = 80.0; // %
    private static final double SPIKE_PROBABILITY = 0.05;

    private final LinkedList<TemperatureData> history = new LinkedList<>();
    private final Random random = new Random();
    private final AtomicReference<Double> tempThreshold = new AtomicReference<>(DEFAULT_TEMP_THRESHOLD);
    private final AtomicReference<Double> humidThreshold = new AtomicReference<>(DEFAULT_HUMID_THRESHOLD);

    // ── Scheduled generator (runs every 1 000 ms) ──

    @Scheduled(fixedRate = 1000)
    public void generate() {
        double dhtTemp;
        double dhtHumidity;
        double ds18Temp;

        if (random.nextDouble() < SPIKE_PROBABILITY) {
            dhtTemp = 40.0 + random.nextDouble() * 10.0; // 40–50 °C
            dhtHumidity = 80.0 + random.nextDouble() * 15.0; // 80–95 %
            ds18Temp = 105.0 + random.nextDouble() * 15.0; // 105–120 °F
        } else {
            dhtTemp = 22.0 + random.nextDouble() * 10.0; // 22–32 °C
            dhtHumidity = 40.0 + random.nextDouble() * 25.0; // 40–65 %
            ds18Temp = 72.0 + random.nextDouble() * 10.0; // 72–82 °F
        }

        dhtTemp = Math.round(dhtTemp * 10.0) / 10.0;
        dhtHumidity = Math.round(dhtHumidity * 10.0) / 10.0;
        ds18Temp = Math.round(ds18Temp * 10.0) / 10.0;

        String status = (dhtTemp > tempThreshold.get() || dhtHumidity > humidThreshold.get())
                ? "ALERT"
                : "OK";

        TemperatureData data = new TemperatureData(
                LocalDateTime.now(), dhtTemp, dhtHumidity, ds18Temp, status);

        synchronized (history) {
            history.addLast(data);
            if (history.size() > MAX_HISTORY) {
                history.removeFirst();
            }
        }
    }

    // ── Public accessors ──

    public TemperatureData getLatest() {
        synchronized (history) {
            if (history.isEmpty()) {
                return new TemperatureData(LocalDateTime.now(), 25.0, 50.0, 77.0, "OK");
            }
            return history.getLast();
        }
    }

    public List<TemperatureData> getHistory() {
        synchronized (history) {
            return Collections.unmodifiableList(new ArrayList<>(history));
        }
    }

    /** Accept data pushed from Arduino / ESP32. */
    public void ingest(TemperatureData data) {
        if (data.getTimestamp() == null) {
            data.setTimestamp(LocalDateTime.now());
        }
        String status = (data.getDhtTemp() > tempThreshold.get()
                || data.getDhtHumidity() > humidThreshold.get())
                        ? "ALERT"
                        : "OK";
        data.setStatus(status);

        synchronized (history) {
            history.addLast(data);
            if (history.size() > MAX_HISTORY) {
                history.removeFirst();
            }
        }
    }

    public void setTempThreshold(double threshold) {
        tempThreshold.set(threshold);
    }

    public double getTempThreshold() {
        return tempThreshold.get();
    }

    public void setHumidThreshold(double threshold) {
        humidThreshold.set(threshold);
    }

    public double getHumidThreshold() {
        return humidThreshold.get();
    }
}
