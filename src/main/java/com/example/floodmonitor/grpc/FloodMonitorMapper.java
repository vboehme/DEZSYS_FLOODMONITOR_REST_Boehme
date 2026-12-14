package com.example.floodmonitor.grpc;

import com.example.floodmonitor.exception.InvalidParameterException;
import com.example.floodmonitor.grpc.v1.*;
import com.example.floodmonitor.model.StationStatus;
import com.example.floodmonitor.model.WarningLevel;
import com.google.protobuf.Timestamp;

import java.time.Instant;

public final class FloodMonitorMapper {

    private FloodMonitorMapper() {}

    public static Timestamp toTimestamp(Instant instant) {
        return Timestamp.newBuilder()
                .setSeconds(instant.getEpochSecond())
                .setNanos(instant.getNano())
                .build();
    }

    public static Instant fromTimestamp(Timestamp ts, String fieldName) {
        if (ts == null) return null;
        if (ts.getNanos() < 0 || ts.getNanos() > 999_999_999) {
            throw new InvalidParameterException("Ungueltiger Timestamp fuer '" + fieldName + "'");
        }
        return Instant.ofEpochSecond(ts.getSeconds(), ts.getNanos());
    }

    public static com.example.floodmonitor.grpc.v1.WarningLevel toProtoWarningLevel(WarningLevel level) {
        if (level == null) return com.example.floodmonitor.grpc.v1.WarningLevel.WARNING_LEVEL_UNSPECIFIED;
        return switch (level) {
            case NORMAL -> com.example.floodmonitor.grpc.v1.WarningLevel.WARNING_LEVEL_NORMAL;
            case WARNING -> com.example.floodmonitor.grpc.v1.WarningLevel.WARNING_LEVEL_WARNING;
            case CRITICAL -> com.example.floodmonitor.grpc.v1.WarningLevel.WARNING_LEVEL_CRITICAL;
            case UNKNOWN -> com.example.floodmonitor.grpc.v1.WarningLevel.WARNING_LEVEL_UNKNOWN;
        };
    }

    public static WarningLevel fromProtoWarningLevel(com.example.floodmonitor.grpc.v1.WarningLevel protoLevel) {
        if (protoLevel == null) return null;
        return switch (protoLevel) {
            case WARNING_LEVEL_NORMAL -> WarningLevel.NORMAL;
            case WARNING_LEVEL_WARNING -> WarningLevel.WARNING;
            case WARNING_LEVEL_CRITICAL -> WarningLevel.CRITICAL;
            case WARNING_LEVEL_UNKNOWN -> WarningLevel.UNKNOWN;
            case WARNING_LEVEL_UNSPECIFIED, UNRECOGNIZED ->
                    throw new InvalidParameterException("Ungueltige oder nicht angegebene Warnstufe");
        };
    }

    public static com.example.floodmonitor.grpc.v1.StationStatus toProtoStatus(StationStatus status) {
        if (status == null) return com.example.floodmonitor.grpc.v1.StationStatus.STATION_STATUS_UNSPECIFIED;
        return switch (status) {
            case ONLINE -> com.example.floodmonitor.grpc.v1.StationStatus.STATION_STATUS_ONLINE;
            case MAINTENANCE -> com.example.floodmonitor.grpc.v1.StationStatus.STATION_STATUS_MAINTENANCE;
            case OFFLINE -> com.example.floodmonitor.grpc.v1.StationStatus.STATION_STATUS_OFFLINE;
        };
    }

    public static Station toProtoStation(com.example.floodmonitor.model.Station s) {
        Station.Builder builder = Station.newBuilder()
                .setId(s.getId())
                .setName(s.getName())
                .setRiver(s.getRiver())
                .setNormalWaterLevel(s.getNormalWaterLevel())
                .setWarningWaterLevel(s.getWarningWaterLevel())
                .setCriticalWaterLevel(s.getCriticalWaterLevel())
                .setIsActive(s.isActive())
                .setStatus(toProtoStatus(s.getStatus()))
                .setCurrentWarningLevel(toProtoWarningLevel(s.getCurrentWarningLevel()));

        if (s.getLocation() != null) {
            builder.setLocation(Location.newBuilder()
                    .setLatitude(s.getLocation().getLatitude())
                    .setLongitude(s.getLocation().getLongitude())
                    .build());
        }
        return builder.build();
    }

    public static Measurement toProtoMeasurement(com.example.floodmonitor.model.Measurement m) {
        return Measurement.newBuilder()
                .setStationId(m.getStationId())
                .setTimestamp(toTimestamp(m.getTimestamp()))
                .setWaterLevel(m.getWaterLevel())
                .setFlowRate(m.getFlowRate())
                .setRainfall(m.getRainfall())
                .setTemperature(m.getTemperature())
                .setBatteryLevel(m.getBatteryLevel())
                .setStatus(toProtoStatus(m.getStatus()))
                .setWarningLevel(toProtoWarningLevel(m.getWarningLevel()))
                .build();
    }
}