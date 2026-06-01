package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@Data
@XmlRootElement(name = "getPredictionsResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class GetPredictionsResponse {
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
