package com.machinepulse.controller;

import com.machinepulse.model.MotorData;
import com.machinepulse.service.MotorService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for motor health telemetry (Voltage + Current).
 */
@RestController
@RequestMapping("/api")
public class MotorController {

    private final MotorService motorService;

    public MotorController(MotorService motorService) {
        this.motorService = motorService;
    }

    /**
     * GET /api/motor
     * Returns the latest motor reading.
     */
    @GetMapping("/motor")
    public MotorData getLatest() {
        return motorService.getLatest();
    }

    /**
     * POST /api/motor
     * Accept a motor reading pushed from Arduino / ESP32.
     */
    @PostMapping("/motor")
    public Map<String, String> ingest(@RequestBody MotorData data) {
        motorService.ingest(data);
        return Map.of("status", "received");
    }

    /**
     * GET /api/motor/history
     * Returns the last 50 readings for chart rendering.
     */
    @GetMapping("/motor/history")
    public List<MotorData> getHistory() {
        return motorService.getHistory();
    }

    /**
     * POST /api/motor/threshold
     * Set the current overload threshold.
     */
    @PostMapping("/motor/threshold")
    public Map<String, Object> setThreshold(@RequestBody Map<String, Double> body) {
        if (body.containsKey("threshold")) {
            motorService.setThreshold(body.get("threshold"));
        }
        return Map.of(
                "message", "Current threshold updated",
                "threshold", motorService.getThreshold());
    }

    /**
     * GET /api/motor/threshold
     */
    @GetMapping("/motor/threshold")
    public Map<String, Object> getThreshold() {
        return Map.of("threshold", motorService.getThreshold());
    }

    /**
     * POST /api/motor/voltage-threshold
     * Set the low voltage threshold.
     */
    @PostMapping("/motor/voltage-threshold")
    public Map<String, Object> setVoltageThreshold(@RequestBody Map<String, Double> body) {
        if (body.containsKey("threshold")) {
            motorService.setVoltageThreshold(body.get("threshold"));
        }
        return Map.of(
                "message", "Voltage threshold updated",
                "threshold", motorService.getVoltageThreshold());
    }

    /**
     * GET /api/motor/voltage-threshold
     */
    @GetMapping("/motor/voltage-threshold")
    public Map<String, Object> getVoltageThreshold() {
        return Map.of("threshold", motorService.getVoltageThreshold());
    }
}
