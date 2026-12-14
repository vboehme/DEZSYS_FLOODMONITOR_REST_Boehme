package com.example.floodmonitor.model;

public class StationStatistics {
    private double minWaterLevel;
    private double maxWaterLevel;
    private double averageWaterLevel;
    private double averageFlowRate;
    private double totalRainfall;
    private int measurementCount;
    private int warningCount;
    private int criticalCount;

    public StationStatistics() {}

    public StationStatistics(double minWaterLevel, double maxWaterLevel, double averageWaterLevel,
                             double averageFlowRate, double totalRainfall, int measurementCount,
                             int warningCount, int criticalCount) {
        this.minWaterLevel = minWaterLevel;
        this.maxWaterLevel = maxWaterLevel;
        this.averageWaterLevel = averageWaterLevel;
        this.averageFlowRate = averageFlowRate;
        this.totalRainfall = totalRainfall;
        this.measurementCount = measurementCount;
        this.warningCount = warningCount;
        this.criticalCount = criticalCount;
    }

    public double getMinWaterLevel() { return minWaterLevel; }
    public void setMinWaterLevel(double minWaterLevel) { this.minWaterLevel = minWaterLevel; }
    public double getMaxWaterLevel() { return maxWaterLevel; }
    public void setMaxWaterLevel(double maxWaterLevel) { this.maxWaterLevel = maxWaterLevel; }
    public double getAverageWaterLevel() { return averageWaterLevel; }
    public void setAverageWaterLevel(double averageWaterLevel) { this.averageWaterLevel = averageWaterLevel; }
    public double getAverageFlowRate() { return averageFlowRate; }
    public void setAverageFlowRate(double averageFlowRate) { this.averageFlowRate = averageFlowRate; }
    public double getTotalRainfall() { return totalRainfall; }
    public void setTotalRainfall(double totalRainfall) { this.totalRainfall = totalRainfall; }
    public int getMeasurementCount() { return measurementCount; }
    public void setMeasurementCount(int measurementCount) { this.measurementCount = measurementCount; }
    public int getWarningCount() { return warningCount; }
    public void setWarningCount(int warningCount) { this.warningCount = warningCount; }
    public int getCriticalCount() { return criticalCount; }
    public void setCriticalCount(int criticalCount) { this.criticalCount = criticalCount; }
}