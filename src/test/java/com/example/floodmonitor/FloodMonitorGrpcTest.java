package com.example.floodmonitor;

import com.example.floodmonitor.grpc.FloodMonitorGrpcService;
import com.example.floodmonitor.grpc.FloodMonitorMapper;
import com.example.floodmonitor.grpc.v1.*;
import com.example.floodmonitor.model.Measurement;
import com.example.floodmonitor.model.StationStatus;
import com.example.floodmonitor.service.SimulationService;
import io.grpc.ManagedChannel;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import io.grpc.stub.StreamObserver;
import io.grpc.testing.GrpcCleanupRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class FloodMonitorGrpcTest {

    private Clock testClock;
    private SimulationService simulationService;
    private FloodMonitorServiceGrpc.FloodMonitorServiceBlockingStub blockingStub;
    private FloodMonitorServiceGrpc.FloodMonitorServiceStub asyncStub;

    @BeforeEach
    void setUp() throws Exception {
        testClock = Clock.fixed(Instant.parse("2026-05-01T10:00:00Z"), ZoneOffset.UTC);
        simulationService = new SimulationService(testClock);

        String serverName = InProcessServerBuilder.generateName();
        GrpcCleanupRule cleanup = new GrpcCleanupRule();
        cleanup.register(InProcessServerBuilder.forName(serverName)
                .directExecutor()
                .addService(new FloodMonitorGrpcService(simulationService))
                .build()
                .start());

        ManagedChannel channel = cleanup.register(
                InProcessChannelBuilder.forName(serverName).directExecutor().build()
        );
        blockingStub = FloodMonitorServiceGrpc.newBlockingStub(channel);
        asyncStub = FloodMonitorServiceGrpc.newStub(channel);
    }

    @Test
    void listStationsAndDistinguishOmittedIsActiveFromFalse() {
        ListStationsResponse all = blockingStub.listStations(ListStationsRequest.getDefaultInstance());
        assertTrue(all.getStationsCount() >= 4);

        ListStationsResponse inactiveOnly = blockingStub.listStations(
                ListStationsRequest.newBuilder().setIsActive(false).build()
        );
        assertEquals(1, inactiveOnly.getStationsCount());
        assertEquals("ST-004", inactiveOnly.getStations(0).getId());
    }

    @Test
    void unknownStationReturnsNotFound() {
        StatusRuntimeException ex = assertThrows(StatusRuntimeException.class, () ->
                blockingStub.getStation(GetStationRequest.newBuilder().setStationId("ST-999").build())
        );
        assertEquals(Status.Code.NOT_FOUND, ex.getStatus().getCode());
    }

    @Test
    void invalidPeriodReturnsInvalidArgument() {
        ListMeasurementsRequest req = ListMeasurementsRequest.newBuilder()
                .setStationId("ST-001")
                .setFrom(FloodMonitorMapper.toTimestamp(Instant.parse("2026-05-01T12:00:00Z")))
                .setTo(FloodMonitorMapper.toTimestamp(Instant.parse("2026-05-01T08:00:00Z")))
                .build();

        StatusRuntimeException ex = assertThrows(StatusRuntimeException.class, () ->
                blockingStub.listMeasurements(req)
        );
        assertEquals(Status.Code.INVALID_ARGUMENT, ex.getStatus().getCode());
    }

    @Test
    void subscriptionDeliversNewMeasurementsOnly() throws Exception {
        List<Measurement> received = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch latch = new CountDownLatch(2);
        AtomicReference<Throwable> errorRef = new AtomicReference<>();

        asyncStub.subscribeMeasurements(
                SubscribeMeasurementsRequest.newBuilder().setStationId("ST-001").build(),
                new StreamObserver<>() {
                    @Override
                    public void onNext(com.example.floodmonitor.grpc.v1.Measurement value) {
                        received.add(new Measurement(
                                value.getStationId(),
                                Instant.ofEpochSecond(value.getTimestamp().getSeconds(), value.getTimestamp().getNanos()),
                                value.getWaterLevel(), value.getFlowRate(), value.getRainfall(),
                                value.getTemperature(), value.getBatteryLevel(),
                                StationStatus.ONLINE, com.example.floodmonitor.model.WarningLevel.NORMAL
                        ));
                        latch.countDown();
                    }

                    @Override
                    public void onError(Throwable t) {
                        errorRef.set(t);
                    }

                    @Override
                    public void onCompleted() {}
                }
        );

        simulationService.simulateStep(Instant.parse("2026-05-01T10:01:00Z"), null);
        simulationService.simulateStep(Instant.parse("2026-05-01T10:02:00Z"), null);

        assertTrue(latch.await(3, TimeUnit.SECONDS));
        assertNull(errorRef.get());
        assertEquals(2, received.size());
    }
}