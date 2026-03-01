package com.machinepulse.controller;

import com.machinepulse.model.VibrationData;
import com.machinepulse.service.VibrationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for vibration telemetry data.
 */
@RestController
@RequestMapping("/api")
public class VibrationController {

    private final VibrationService vibrationService;

    public VibrationController(VibrationService vibrationService) {
        this.vibrationService = vibrationService;
    }

    /**
     * GET /api/vibration
     * Returns the latest single vibration reading.
     */
    @GetMapping("/vibration")
    public VibrationData getLatest() {
        return vibrationService.getLatest();
    }

    /**
     * POST /api/vibration
     * Accept a vibration reading pushed from Arduino / ESP32.
     */
    @PostMapping("/vibration")
    public Map<String, String> ingest(@RequestBody VibrationData data) {
        vibrationService.ingest(data);
        return Map.of("status", "received");
    }

    /**
     * GET /api/vibration/history
     * Returns the last 50 readings for chart rendering.
     */
    @GetMapping("/vibration/history")
    public List<VibrationData> getHistory() {
        return vibrationService.getHistory();
    }

    /**
     * POST /api/vibration/threshold
     * Dynamically change the alert threshold.
     */
    @PostMapping("/vibration/threshold")
    public Map<String, Object> setThreshold(@RequestBody Map<String, Double> body) {
        double newThreshold = body.getOrDefault("threshold", 0.10);
        vibrationService.setThreshold(newThreshold);
        return Map.of("message", "Threshold updated", "threshold", newThreshold);
    }

    /**
     * GET /api/vibration/threshold
     */
    @GetMapping("/vibration/threshold")
    public Map<String, Object> getThreshold() {
        return Map.of("threshold", vibrationService.getThreshold());
    }
}
