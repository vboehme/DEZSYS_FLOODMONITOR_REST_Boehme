package com.example.floodmonitor.service;

import com.example.floodmonitor.exception.InvalidParameterException;
import com.example.floodmonitor.exception.StationNotFoundException;
import com.example.floodmonitor.model.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Service
public class SimulationService {

    public static final int DEFAULT_SUBSCRIBER_QUEUE_CAPACITY = 32;

    public static final class SubscriptionHandle {
        private final String id;
        private final String stationId;
        private final WarningLevel warningFilter;
        private final BlockingQueue<Measurement> queue;
        private volatile boolean closed = false;

        SubscriptionHandle(String id, String stationId, WarningLevel warningFilter, int capacity) {
            this.id = id;
            this.stationId = stationId;
            this.warningFilter = warningFilter;
            this.queue = new ArrayBlockingQueue<>(capacity);
        }

        public String getId() { return id; }
        public String getStationId() { return stationId; }
        public WarningLevel getWarningFilter() { return warningFilter; }
        public BlockingQueue<Measurement> getQueue() { return queue; }
        public boolean isClosed() { return closed; }
        public void markClosed() { this.closed = true; }
    }

    @FunctionalInterface
    public interface OverflowListener {
        void onOverflow(SubscriptionHandle handle);
    }

    private final Random random = new Random();
    private final Clock clock;
    private final Map<String, Station> stationStore = new ConcurrentHashMap<>();
    private final Map<String, List<Measurement>> historyStore = new ConcurrentHashMap<>();
    private final Map<String, List<SubscriptionHandle>> subscribersByStation = new ConcurrentHashMap<>();

    @Value("${simulation.enabled:true}")
    private boolean simulationEnabled;

    @Value("${simulation.history-limit:2000}")
    private int historyLimit;

    @Value("${simulation.max-age-seconds:30}")
    private long maxAgeSeconds;

    public SimulationService() {
        this(Clock.systemUTC());
    }

    public SimulationService(Clock clock) {
        this.clock = clock;
        initStations();
    }

    public final void initStations() {
        stationStore.clear();
        historyStore.clear();

        addInitialStation("ST-001", "Station Wien Nussdorf", "Donau",
                new Location(48.2586, 16.3689), 220.0, 300.0, 420.0, true, StationStatus.ONLINE, 235.0, 92);
        addInitialStation("ST-002", "Station Linz", "Donau",
                new Location(48.3069, 14.2858), 250.0, 340.0, 460.0, true, StationStatus.ONLINE, 265.0, 88);
        addInitialStation("ST-003", "Station Salzburg", "Salzach",
                new Location(47.8095, 13.0550), 180.0, 260.0, 380.0, true, StationStatus.ONLINE, 195.0, 76);
        addInitialStation("ST-004", "Station Graz", "Mur",
                new Location(47.0707, 15.4395), 140.0, 210.0, 310.0, false, StationStatus.OFFLINE, 120.0, 40);
    }

    private void addInitialStation(String id, String name, String river, Location location,
                                   double normalLevel, double warningLevel, double criticalLevel,
                                   boolean active, StationStatus status, double initialWaterCm, int battery) {
        Instant now = clock.instant();
        WarningLevel level = status == StationStatus.OFFLINE
                ? WarningLevel.UNKNOWN
                : calculateWarningLevel(initialWaterCm, warningLevel, criticalLevel);

        Station station = new Station(id, name, river, location, normalLevel, warningLevel,
                criticalLevel, active, status, level);
        stationStore.put(id, station);

        double flowRate = round2(initialWaterCm * 2.3);
        Measurement m = new Measurement(id, now, initialWaterCm, flowRate, 0.0, 13.5, battery, status, level);
        List<Measurement> list = Collections.synchronizedList(new ArrayList<>());
        list.add(m);
        historyStore.put(id, list);
    }

    @Scheduled(fixedRateString = "${simulation.interval:10000}")
    public void simulateScheduled() {
        if (!simulationEnabled) {
            return;
        }
        simulateStep(clock.instant(), null);
    }

    public void simulateStep(Instant timestamp, OverflowListener overflowListener) {
        for (Station station : stationStore.values()) {
            if (!station.isActive() || station.getStatus() == StationStatus.OFFLINE) {
                continue;
            }

            List<Measurement> history = historyStore.computeIfAbsent(station.getId(),
                    k -> Collections.synchronizedList(new ArrayList<>()));
            Measurement prev = history.isEmpty() ? null : history.get(history.size() - 1);

            double prevWater = prev != null ? prev.getWaterLevel() : station.getNormalWaterLevel();
            double rainfall = round1(random.nextDouble() < 0.25 ? 5.0 + random.nextDouble() * 20.0 : random.nextDouble() * 3.0);
            double deltaWater = (random.nextDouble() - 0.48) * 12.0 + (rainfall > 10.0 ? rainfall * 1.4 : 0.0);

            double nextWater = Math.max(0.0, round1(prevWater + deltaWater));
            double nextFlow = Math.max(0.0, round1(nextWater * 2.35 + random.nextDouble() * 15.0));
            double nextTemp = round1(clamp((prev != null ? prev.getTemperature() : 13.0) + (random.nextDouble() - 0.5) * 0.6, 1.0, 28.0));

            int prevBattery = prev != null ? prev.getBatteryLevel() : 90;
            int nextBattery = Math.max(0, prevBattery - (random.nextDouble() < 0.35 ? 1 : 0));

            StationStatus nextStatus = station.getStatus();
            if (nextBattery <= 10) {
                nextStatus = StationStatus.MAINTENANCE;
            } else if (nextStatus == StationStatus.MAINTENANCE && nextBattery > 15) {
                nextStatus = StationStatus.ONLINE;
            }

            WarningLevel warningLevel = calculateWarningLevel(nextWater, station.getWarningWaterLevel(), station.getCriticalWaterLevel());
            station.setStatus(nextStatus);
            station.setCurrentWarningLevel(warningLevel);

            Measurement measurement = new Measurement(
                    station.getId(), timestamp, nextWater, nextFlow, rainfall, nextTemp, nextBattery, nextStatus, warningLevel
            );

            synchronized (history) {
                history.add(measurement);
                while (history.size() > historyLimit) {
                    history.remove(0);
                }
            }

            publishMeasurement(measurement, overflowListener);
        }
    }

    public void publishMeasurement(Measurement measurement, OverflowListener overflowListener) {
        List<SubscriptionHandle> subs = subscribersByStation.get(measurement.getStationId());
        if (subs == null || subs.isEmpty()) {
            return;
        }
        for (SubscriptionHandle handle : subs) {
            if (handle.isClosed()) {
                continue;
            }
            if (handle.getWarningFilter() != null && handle.getWarningFilter() != measurement.getWarningLevel()) {
                continue;
            }
            if (!handle.getQueue().offer(measurement)) {
                handle.markClosed();
                removeSubscription(handle);
                if (overflowListener != null) {
                    overflowListener.onOverflow(handle);
                }
            }
        }
    }

    public SubscriptionHandle registerSubscription(String stationId, WarningLevel warningFilter) {
        getStationById(stationId);
        SubscriptionHandle handle = new SubscriptionHandle(
                UUID.randomUUID().toString(), stationId, warningFilter, DEFAULT_SUBSCRIBER_QUEUE_CAPACITY
        );
        subscribersByStation.computeIfAbsent(stationId, k -> new CopyOnWriteArrayList<>()).add(handle);
        return handle;
    }

    public void removeSubscription(SubscriptionHandle handle) {
        if (handle == null) return;
        handle.markClosed();
        List<SubscriptionHandle> subs = subscribersByStation.get(handle.getStationId());
        if (subs != null) {
            subs.remove(handle);
        }
    }

    public int activeSubscriptionCount(String stationId) {
        List<SubscriptionHandle> subs = subscribersByStation.get(stationId);
        return subs == null ? 0 : (int) subs.stream().filter(h -> !h.isClosed()).count();
    }

    public boolean isOutdated(Instant timestamp) {
        if (timestamp == null) return true;
        long age = Duration.between(timestamp, clock.instant()).getSeconds();
        return age > maxAgeSeconds;
    }

    public WarningLevel effectiveWarningLevel(Measurement m, Station station) {
        if (m == null || !station.isActive() || station.getStatus() == StationStatus.OFFLINE || isOutdated(m.getTimestamp())) {
            return WarningLevel.UNKNOWN;
        }
        return calculateWarningLevel(m.getWaterLevel(), station.getWarningWaterLevel(), station.getCriticalWaterLevel());
    }


    public WarningLevel calculateWarningLevel(double waterLevel, double warningThreshold, double criticalThreshold) {
        if (waterLevel < 0 || Double.isNaN(waterLevel)) {
            return WarningLevel.UNKNOWN;
        }
        if (waterLevel >= criticalThreshold) {
            return WarningLevel.CRITICAL;
        }
        if (waterLevel >= warningThreshold) {
            return WarningLevel.WARNING;
        }
        return WarningLevel.NORMAL;
    }

    public List<Station> getStations(String river, Boolean isActive, WarningLevel warningLevel) {
        return stationStore.values().stream()
                .filter(s -> river == null || river.isBlank() || s.getRiver().equalsIgnoreCase(river))
                .filter(s -> isActive == null || s.isActive() == isActive)
                .peek(s -> s.setCurrentWarningLevel(effectiveWarningLevel(peekLatestOrNull(s.getId()), s)))
                .filter(s -> warningLevel == null || s.getCurrentWarningLevel() == warningLevel)
                .sorted(Comparator.comparing(Station::getId))
                .collect(Collectors.toList());
    }

    private Measurement peekLatestOrNull(String stationId) {
        List<Measurement> history = historyStore.get(stationId);
        if (history == null || history.isEmpty()) return null;
        synchronized (history) {
            return history.get(history.size() - 1);
        }
    }

    public Station getStationById(String stationId) {
        Station s = stationStore.get(stationId);
        if (s == null) {
            throw new StationNotFoundException(stationId);
        }
        s.setCurrentWarningLevel(effectiveWarningLevel(peekLatestOrNull(stationId), s));
        return s;
    }

    public Measurement getLatestMeasurement(String stationId) {
        Station s = getStationById(stationId);
        List<Measurement> history = historyStore.get(stationId);
        if (history == null || history.isEmpty()) {
            throw new StationNotFoundException(stationId);
        }
        Measurement latest;
        synchronized (history) {
            latest = history.get(history.size() - 1);
        }
        return new Measurement(
                latest.getStationId(), latest.getTimestamp(), latest.getWaterLevel(),
                latest.getFlowRate(), latest.getRainfall(), latest.getTemperature(),
                latest.getBatteryLevel(), latest.getStatus(), effectiveWarningLevel(latest, s)
        );
    }

    public List<Measurement> getMeasurements(String stationId, Instant from, Instant to, Integer limit, WarningLevel warningLevel) {
        Station s = getStationById(stationId);
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidParameterException("'from' darf nicht nach 'to' liegen");
        }
        int effectiveLimit = (limit == null) ? 100 : limit;
        if (effectiveLimit <= 0 || effectiveLimit > 1000) {
            throw new InvalidParameterException("'limit' muss zwischen 1 und 1000 liegen");
        }

        List<Measurement> history = historyStore.getOrDefault(stationId, List.of());
        synchronized (history) {
            List<Measurement> filtered = history.stream()
                    .filter(m -> from == null || !m.getTimestamp().isBefore(from))
                    .filter(m -> to == null || !m.getTimestamp().isAfter(to))
                    .map(m -> new Measurement(
                            m.getStationId(), m.getTimestamp(), m.getWaterLevel(),
                            m.getFlowRate(), m.getRainfall(), m.getTemperature(),
                            m.getBatteryLevel(), m.getStatus(), effectiveWarningLevel(m, s)
                    ))
                    .filter(m -> warningLevel == null || m.getWarningLevel() == warningLevel)
                    .collect(Collectors.toList());

            if (filtered.size() > effectiveLimit) {
                return filtered.subList(filtered.size() - effectiveLimit, filtered.size());
            }
            return filtered;
        }
    }

    public List<Measurement> getAlerts(WarningLevel warningLevel, String river) {
        return stationStore.values().stream()
                .filter(s -> river == null || river.isBlank() || s.getRiver().equalsIgnoreCase(river))
                .map(s -> {
                    try {
                        return getLatestMeasurement(s.getId());
                    } catch (StationNotFoundException e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .filter(m -> warningLevel != null
                        ? m.getWarningLevel() == warningLevel
                        : (m.getWarningLevel() == WarningLevel.WARNING || m.getWarningLevel() == WarningLevel.CRITICAL))
                .collect(Collectors.toList());
    }

    public StationStatistics calculateStatistics(List<Measurement> measurements) {
        if (measurements == null || measurements.isEmpty()) {
            return new StationStatistics(0.0, 0.0, 0.0, 0.0, 0.0, 0, 0, 0);
        }

        double minWaterLevel = Double.POSITIVE_INFINITY;
        double maxWaterLevel = Double.NEGATIVE_INFINITY;
        double sumWaterLevel = 0.0;
        double sumFlowRate = 0.0;
        double totalRainfall = 0.0;
        int warningCount = 0;
        int criticalCount = 0;

        for (Measurement m : measurements) {
            double water = m.getWaterLevel();
            if (water < minWaterLevel) {
                minWaterLevel = water;
            }
            if (water > maxWaterLevel) {
                maxWaterLevel = water;
            }
            sumWaterLevel += water;
            sumFlowRate += m.getFlowRate();
            totalRainfall += m.getRainfall();

            if (m.getWarningLevel() == WarningLevel.WARNING) {
                warningCount++;
            } else if (m.getWarningLevel() == WarningLevel.CRITICAL) {
                criticalCount++;
            }
        }

        int count = measurements.size();
        return new StationStatistics(
                round2(minWaterLevel),
                round2(maxWaterLevel),
                round2(sumWaterLevel / count),
                round2(sumFlowRate / count),
                round2(totalRainfall),
                count,
                warningCount,
                criticalCount
        );
    }

    public void injectMeasurementForTest(String stationId, Measurement measurement, OverflowListener overflowListener) {
        Station s = getStationById(stationId);
        List<Measurement> history = historyStore.computeIfAbsent(stationId, k -> Collections.synchronizedList(new ArrayList<>()));
        synchronized (history) {
            history.add(measurement);
        }
        s.setStatus(measurement.getStatus());
        s.setCurrentWarningLevel(effectiveWarningLevel(measurement, s));
        publishMeasurement(measurement, overflowListener);
    }

    public void forEachSubscription(String stationId, Consumer<SubscriptionHandle> action) {
        List<SubscriptionHandle> subs = subscribersByStation.get(stationId);
        if (subs != null) {
            for (SubscriptionHandle h : subs) {
                action.accept(h);
            }
        }
    }

    private double round1(double v) { return Math.round(v * 10.0) / 10.0; }
    private double round2(double v) { return Math.round(v * 100.0) / 100.0; }
    private double clamp(double v, double min, double max) { return Math.max(min, Math.min(max, v)); }
}