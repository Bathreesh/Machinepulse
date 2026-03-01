package com.machinepulse.controller;

import com.machinepulse.model.TemperatureData;
import com.machinepulse.service.TemperatureService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for temperature telemetry data (DHT22 + DS18B20).
 */
@RestController
@RequestMapping("/api")
public class TemperatureController {

    private final TemperatureService temperatureService;

    public TemperatureController(TemperatureService temperatureService) {
        this.temperatureService = temperatureService;
    }

    /**
     * GET /api/temperature
     * Returns the latest temperature reading.
     */
    @GetMapping("/temperature")
    public TemperatureData getLatest() {
        return temperatureService.getLatest();
    }

    /**
     * POST /api/temperature
     * Accept a temperature reading pushed from Arduino / ESP32.
     */
    @PostMapping("/temperature")
    public Map<String, String> ingest(@RequestBody TemperatureData data) {
        temperatureService.ingest(data);
        return Map.of("status", "received");
    }

    /**
     * GET /api/temperature/history
     * Returns the last 50 readings for chart rendering.
     */
    @GetMapping("/temperature/history")
    public List<TemperatureData> getHistory() {
        return temperatureService.getHistory();
    }

    /**
     * POST /api/temperature/threshold
     * Dynamically change the alert thresholds.
     * Body: { "tempThreshold": 38.0, "humidThreshold": 80.0 }
     */
    @PostMapping("/temperature/threshold")
    public Map<String, Object> setThreshold(@RequestBody Map<String, Double> body) {
        if (body.containsKey("tempThreshold")) {
            temperatureService.setTempThreshold(body.get("tempThreshold"));
        }
        if (body.containsKey("humidThreshold")) {
            temperatureService.setHumidThreshold(body.get("humidThreshold"));
        }
        return Map.of(
                "message", "Thresholds updated",
                "tempThreshold", temperatureService.getTempThreshold(),
                "humidThreshold", temperatureService.getHumidThreshold());
    }

    /**
     * GET /api/temperature/threshold
     */
    @GetMapping("/temperature/threshold")
    public Map<String, Object> getThreshold() {
        return Map.of(
                "tempThreshold", temperatureService.getTempThreshold(),
                "humidThreshold", temperatureService.getHumidThreshold());
    }
}
