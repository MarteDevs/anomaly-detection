package com.iotmonitor.soap.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity @Data @Table(name = "alerts")
public class Alert {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String deviceId;
    private String city;
    private String severity;
    private Double anomalyScore;
    private String message;
    private LocalDateTime timestamp;
    private Boolean resolved;
}
