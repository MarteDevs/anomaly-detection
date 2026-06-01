package com.iotmonitor.soap.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity @Data @Table(name = "predictions")
public class Prediction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String city;
    private String riskLevel;
    private Double riskScore;
    private String pollutionPeakHour;
    private Double pollutionPeakValue;
    private Double anomalyProbability;
    private Double earthquakeProbability;
    private Double forecastTemperature;
    private String forecastCondition;
    private LocalDateTime generatedAt;

    private String predictedEarthquakeEpicenter;
    private Double predictedEarthquakeMagnitude;
    private String predictedEarthquakeTimeFrame;
    
    @Column(length = 1000)
    private String predictionJustification;
}
