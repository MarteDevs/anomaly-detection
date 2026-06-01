package com.iotmonitor.soap.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "department_weather_records")
public class DepartmentWeatherRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String departmentCode; // e.g. "LIMA"

    @Column(nullable = false)
    private String departmentName; // e.g. "Lima"

    private Double latitude;
    private Double longitude;
    private Double temperature;
    private Double relativeHumidity;
    private Double windSpeed;
    private Double precipitation;
    private Double airQualityAqi;
    private Double pm25;
    private Double pm10;
    
    private LocalDateTime timestamp;
    private Boolean isAnomaly;
    private Double anomalyScore;
    private String severity; // NORMAL, LOW, HIGH, CRITICAL
}
