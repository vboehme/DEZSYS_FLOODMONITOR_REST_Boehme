package com.example.floodmonitor;

import com.example.floodmonitor.model.WarningLevel;
import com.example.floodmonitor.service.SimulationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "simulation.enabled=false",
        "grpc.server.port=0"
})
@AutoConfigureMockMvc
class FloodMonitorApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SimulationService simulationService;

    @BeforeEach
    void resetState() {
        simulationService.initStations();
    }

    @Test
    void getStationsAsJson() throws Exception {
        mockMvc.perform(get("/api/v1/stations").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))));
    }

    @Test
    void getStationsAsXml() throws Exception {
        mockMvc.perform(get("/api/v1/stations").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/List/item/id").exists());
    }

    @Test
    void getExistingStation() throws Exception {
        mockMvc.perform(get("/api/v1/stations/ST-001").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is("ST-001")));
    }

    @Test
    void getUnknownStationReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/stations/ST-999").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    void getLatestMeasurement() throws Exception {
        mockMvc.perform(get("/api/v1/stations/ST-001/measurements/latest").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stationId", is("ST-001")));
    }

    @Test
    void filterMeasurementsByTimeRange() throws Exception {
        Instant now = Instant.now();
        String from = now.minusSeconds(3600).toString();
        String to = now.plusSeconds(3600).toString();

        mockMvc.perform(get("/api/v1/stations/ST-001/measurements")
                        .param("from", from)
                        .param("to", to)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())));
    }

    @Test
    void invalidTimeRangeFromAfterToReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/stations/ST-001/measurements")
                        .param("from", "2026-05-01T12:00:00Z")
                        .param("to", "2026-05-01T08:00:00Z")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    void warningLevelsNormalWarningCritical() throws Exception {
        var station = simulationService.getStationById("ST-001");
        station.setWarningWaterLevel(300.0);
        station.setCriticalWaterLevel(420.0);

        mockMvc.perform(get("/api/v1/stations/ST-001/measurements/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.warningLevel", is(WarningLevel.NORMAL.name())));

        Instant now = Instant.now();
        simulationService.injectMeasurementForTest(
                "ST-001",
                new com.example.floodmonitor.model.Measurement(
                        "ST-001", now, 320.0, 750.0, 5.0, 14.0, 90,
                        com.example.floodmonitor.model.StationStatus.ONLINE, WarningLevel.WARNING
                ),
                null
        );

        mockMvc.perform(get("/api/v1/stations?warningLevel=WARNING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id", is("ST-001")))
                .andExpect(jsonPath("$[0].currentWarningLevel", is("WARNING")));

        simulationService.injectMeasurementForTest(
                "ST-001",
                new com.example.floodmonitor.model.Measurement(
                        "ST-001", now, 450.0, 1050.0, 18.0, 13.5, 88,
                        com.example.floodmonitor.model.StationStatus.ONLINE, WarningLevel.CRITICAL
                ),
                null
        );

        mockMvc.perform(get("/api/v1/stations?warningLevel=CRITICAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id", is("ST-001")))
                .andExpect(jsonPath("$[0].currentWarningLevel", is("CRITICAL")));
    }

    @Test
    void unsupportedAcceptHeaderReturns406() throws Exception {
        mockMvc.perform(get("/api/v1/stations").header("Accept", "application/pdf"))
                .andExpect(status().isNotAcceptable());
    }

    @Test
    void maxLimitExceededReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/stations/ST-001/measurements").param("limit", "5000"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }
}