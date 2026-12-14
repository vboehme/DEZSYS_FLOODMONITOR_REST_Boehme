package com.example.floodmonitor.controller;

import com.example.floodmonitor.exception.InvalidParameterException;
import com.example.floodmonitor.model.Measurement;
import com.example.floodmonitor.model.Station;
import com.example.floodmonitor.model.StationStatistics;
import com.example.floodmonitor.model.WarningLevel;
import com.example.floodmonitor.service.SimulationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
public class StationController {

    private final SimulationService simulationService;

    @Value("${security.api-key:}")
    private String configuredApiKey;

    public StationController(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    private ResponseEntity<Void> checkApiKey(String apiKeyHeader) {
        if (configuredApiKey != null && !configuredApiKey.isBlank()) {
            if (!configuredApiKey.equals(apiKeyHeader)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
        }
        return null;
    }

    @GetMapping("/stations")
    public ResponseEntity<List<Station>> getStations(
            @RequestHeader(value = "X-API-Key", required = false) String apiKey,
            @RequestParam(required = false) String river,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) String warningLevel) {
        ResponseEntity<Void> auth = checkApiKey(apiKey);
        if (auth != null) return ResponseEntity.status(auth.getStatusCode()).build();

        WarningLevel parsedLevel = parseWarningLevel(warningLevel);
        return ResponseEntity.ok(simulationService.getStations(river, isActive, parsedLevel));
    }

    @GetMapping("/stations/{stationId}")
    public ResponseEntity<Station> getStationById(
            @RequestHeader(value = "X-API-Key", required = false) String apiKey,
            @PathVariable String stationId) {
        ResponseEntity<Void> auth = checkApiKey(apiKey);
        if (auth != null) return ResponseEntity.status(auth.getStatusCode()).build();

        return ResponseEntity.ok(simulationService.getStationById(stationId));
    }

    @GetMapping("/stations/{stationId}/measurements/latest")
    public ResponseEntity<Measurement> getLatestMeasurement(
            @RequestHeader(value = "X-API-Key", required = false) String apiKey,
            @PathVariable String stationId) {
        ResponseEntity<Void> auth = checkApiKey(apiKey);
        if (auth != null) return ResponseEntity.status(auth.getStatusCode()).build();

        return ResponseEntity.ok(simulationService.getLatestMeasurement(stationId));
    }

    @GetMapping("/stations/{stationId}/measurements")
    public ResponseEntity<List<Measurement>> getMeasurements(
            @RequestHeader(value = "X-API-Key", required = false) String apiKey,
            @PathVariable String stationId,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String warningLevel) {
        ResponseEntity<Void> auth = checkApiKey(apiKey);
        if (auth != null) return ResponseEntity.status(auth.getStatusCode()).build();

        Instant fromInstant = parseInstant(from, "from");
        Instant toInstant = parseInstant(to, "to");
        WarningLevel parsedLevel = parseWarningLevel(warningLevel);

        return ResponseEntity.ok(simulationService.getMeasurements(stationId, fromInstant, toInstant, limit, parsedLevel));
    }

    @GetMapping("/stations/{stationId}/statistics")
    public ResponseEntity<StationStatistics> getStatistics(
            @RequestHeader(value = "X-API-Key", required = false) String apiKey,
            @PathVariable String stationId,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        ResponseEntity<Void> auth = checkApiKey(apiKey);
        if (auth != null) return ResponseEntity.status(auth.getStatusCode()).build();

        Instant fromInstant = parseInstant(from, "from");
        Instant toInstant = parseInstant(to, "to");
        List<Measurement> list = simulationService.getMeasurements(stationId, fromInstant, toInstant, 1000, null);
        return ResponseEntity.ok(simulationService.calculateStatistics(list));
    }

    @GetMapping("/alerts")
    public ResponseEntity<List<Measurement>> getAlerts(
            @RequestHeader(value = "X-API-Key", required = false) String apiKey,
            @RequestParam(required = false) String warningLevel,
            @RequestParam(required = false) String river) {
        ResponseEntity<Void> auth = checkApiKey(apiKey);
        if (auth != null) return ResponseEntity.status(auth.getStatusCode()).build();

        WarningLevel parsedLevel = parseWarningLevel(warningLevel);
        return ResponseEntity.ok(simulationService.getAlerts(parsedLevel, river));
    }

    private Instant parseInstant(String value, String paramName) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Instant.parse(value);
        } catch (DateTimeParseException ex) {
            throw new InvalidParameterException("Ungueltiges ISO-8601-Datum fuer '" + paramName + "': " + value);
        }
    }

    private WarningLevel parseWarningLevel(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return WarningLevel.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new InvalidParameterException("Ungueltige Warnstufe: " + value);
        }
    }
}