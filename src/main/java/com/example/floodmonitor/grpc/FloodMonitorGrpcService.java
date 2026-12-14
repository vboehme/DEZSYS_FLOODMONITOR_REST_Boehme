package com.example.floodmonitor.grpc;

import com.example.floodmonitor.exception.InvalidParameterException;
import com.example.floodmonitor.exception.StationNotFoundException;
import com.example.floodmonitor.grpc.v1.*;
import com.example.floodmonitor.model.WarningLevel;
import com.example.floodmonitor.service.SimulationService;
import io.grpc.Context;
import io.grpc.Status;
import io.grpc.stub.ServerCallStreamObserver;
import io.grpc.stub.StreamObserver;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class FloodMonitorGrpcService extends FloodMonitorServiceGrpc.FloodMonitorServiceImplBase {

    private final SimulationService simulationService;
    private final ExecutorService streamExecutor = Executors.newCachedThreadPool();

    public FloodMonitorGrpcService(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    private void handleError(Throwable t, StreamObserver<?> observer) {
        if (t instanceof InvalidParameterException) {
            observer.onError(Status.INVALID_ARGUMENT.withDescription(t.getMessage()).asRuntimeException());
        } else if (t instanceof StationNotFoundException) {
            observer.onError(Status.NOT_FOUND.withDescription(t.getMessage()).asRuntimeException());
        } else {
            observer.onError(Status.INTERNAL.withDescription("Interner Serverfehler").asRuntimeException());
        }
    }

    @Override
    public void listStations(ListStationsRequest request, StreamObserver<ListStationsResponse> responseObserver) {
        try {
            String river = request.hasRiver() ? request.getRiver() : null;
            Boolean isActive = request.hasIsActive() ? request.getIsActive() : null;
            WarningLevel level = request.hasWarningLevel()
                    ? FloodMonitorMapper.fromProtoWarningLevel(request.getWarningLevel())
                    : null;

            List<Station> stations = simulationService.getStations(river, isActive, level).stream()
                    .map(FloodMonitorMapper::toProtoStation)
                    .toList();

            responseObserver.onNext(ListStationsResponse.newBuilder().addAllStations(stations).build());
            responseObserver.onCompleted();
        } catch (Throwable t) {
            handleError(t, responseObserver);
        }
    }

    @Override
    public void getStation(GetStationRequest request, StreamObserver<Station> responseObserver) {
        try {
            if (request.getStationId().isBlank()) {
                throw new InvalidParameterException("station_id darf nicht leer sein");
            }
            Station station = FloodMonitorMapper.toProtoStation(simulationService.getStationById(request.getStationId()));
            responseObserver.onNext(station);
            responseObserver.onCompleted();
        } catch (Throwable t) {
            handleError(t, responseObserver);
        }
    }

    @Override
    public void getLatestMeasurement(GetLatestMeasurementRequest request, StreamObserver<Measurement> responseObserver) {
        try {
            if (request.getStationId().isBlank()) {
                throw new InvalidParameterException("station_id darf nicht leer sein");
            }
            Measurement m = FloodMonitorMapper.toProtoMeasurement(
                    simulationService.getLatestMeasurement(request.getStationId()));
            responseObserver.onNext(m);
            responseObserver.onCompleted();
        } catch (Throwable t) {
            handleError(t, responseObserver);
        }
    }

    @Override
    public void listMeasurements(ListMeasurementsRequest request, StreamObserver<ListMeasurementsResponse> responseObserver) {
        try {
            if (request.getStationId().isBlank()) {
                throw new InvalidParameterException("station_id darf nicht leer sein");
            }
            Instant from = request.hasFrom() ? FloodMonitorMapper.fromTimestamp(request.getFrom(), "from") : null;
            Instant to = request.hasTo() ? FloodMonitorMapper.fromTimestamp(request.getTo(), "to") : null;
            Integer limit = request.hasLimit() ? request.getLimit() : null;
            WarningLevel level = request.hasWarningLevel()
                    ? FloodMonitorMapper.fromProtoWarningLevel(request.getWarningLevel())
                    : null;

            List<Measurement> list = simulationService
                    .getMeasurements(request.getStationId(), from, to, limit, level).stream()
                    .map(FloodMonitorMapper::toProtoMeasurement)
                    .toList();

            responseObserver.onNext(ListMeasurementsResponse.newBuilder().addAllMeasurements(list).build());
            responseObserver.onCompleted();
        } catch (Throwable t) {
            handleError(t, responseObserver);
        }
    }

    @Override
    public void listAlerts(ListAlertsRequest request, StreamObserver<ListAlertsResponse> responseObserver) {
        try {
            String river = request.hasRiver() ? request.getRiver() : null;
            WarningLevel level = request.hasWarningLevel()
                    ? FloodMonitorMapper.fromProtoWarningLevel(request.getWarningLevel())
                    : null;

            List<Measurement> alerts = simulationService.getAlerts(level, river).stream()
                    .map(FloodMonitorMapper::toProtoMeasurement)
                    .toList();

            responseObserver.onNext(ListAlertsResponse.newBuilder().addAllAlerts(alerts).build());
            responseObserver.onCompleted();
        } catch (Throwable t) {
            handleError(t, responseObserver);
        }
    }

    @Override
    public void subscribeMeasurements(SubscribeMeasurementsRequest request, StreamObserver<Measurement> responseObserver) {
        try {
            if (request.getStationId().isBlank()) {
                throw new InvalidParameterException("station_id darf nicht leer sein");
            }
            WarningLevel filter = request.hasWarningLevel()
                    ? FloodMonitorMapper.fromProtoWarningLevel(request.getWarningLevel())
                    : null;

            SimulationService.SubscriptionHandle handle =
                    simulationService.registerSubscription(request.getStationId(), filter);

            AtomicBoolean terminalSent = new AtomicBoolean(false);
            Object sendLock = new Object();

            Runnable cleanup = () -> simulationService.removeSubscription(handle);

            if (responseObserver instanceof ServerCallStreamObserver<Measurement> callObserver) {
                callObserver.setOnCancelHandler(cleanup);
            }

            Context.current().addListener(ctx -> {
                cleanup.run();
                if (ctx.isCancelled() && terminalSent.compareAndSet(false, true)) {
                    synchronized (sendLock) {
                        Status status = ctx.cancellationCause() != null
                                ? Status.DEADLINE_EXCEEDED.withDescription("Deadline abgelaufen")
                                : Status.CANCELLED.withDescription("Client hat Stream abgebrochen");
                        responseObserver.onError(status.asRuntimeException());
                    }
                }
            }, streamExecutor);

            streamExecutor.submit(() -> {
                try {
                    while (!handle.isClosed() && !Context.current().isCancelled()) {
                        com.example.floodmonitor.model.Measurement item = handle.getQueue().take();
                        if (handle.isClosed() || terminalSent.get()) {
                            break;
                        }
                        synchronized (sendLock) {
                            if (!terminalSent.get()) {
                                responseObserver.onNext(FloodMonitorMapper.toProtoMeasurement(item));
                            }
                        }
                    }
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                } finally {
                    cleanup.run();
                    if (terminalSent.compareAndSet(false, true)) {
                        synchronized (sendLock) {
                            responseObserver.onCompleted();
                        }
                    }
                }
            });
        } catch (Throwable t) {
            handleError(t, responseObserver);
        }
    }

    public void notifyQueueOverflow(SimulationService.SubscriptionHandle handle, StreamObserver<Measurement> observer,
                                    AtomicBoolean terminalSent, Object sendLock) {
        if (terminalSent.compareAndSet(false, true)) {
            synchronized (sendLock) {
                observer.onError(Status.RESOURCE_EXHAUSTED
                        .withDescription("Subscriber-Queue voll (Slow Client)")
                        .asRuntimeException());
            }
        }
    }
}