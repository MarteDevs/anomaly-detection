package com.iotmonitor.soap.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity @Data @Table(name = "sensor_readings")
public class SensorReading {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String deviceId;
    private String sensorType;
    private Double value;
    private String unit;
    private String city;
    private Double latitude;
    private Double longitude;
    private LocalDateTime timestamp;
    private Boolean isAnomaly;
    private Double anomalyScore;
    private String severity;
}
