package com.iotmonitor.soap.dto;

import lombok.Data;

@Data
public class PredictionResult {
    private String city;
    private String riskLevel;
    private double riskScore;
    private String pollutionPeakHour;
    private double pollutionPeakValue;
    private double anomalyProbability;
    private double earthquakeProbability;
    private double forecastTemperature;
    private String forecastCondition;
    private double forecastHumidity;
    private String generatedAt;

    private String predictedEarthquakeEpicenter;
    private double predictedEarthquakeMagnitude;
    private String predictedEarthquakeTimeFrame;
    private String predictionJustification;
}
