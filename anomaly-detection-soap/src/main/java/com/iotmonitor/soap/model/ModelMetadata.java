package com.iotmonitor.soap.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity @Data @Table(name = "model_metadata")
public class ModelMetadata {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String modelName;
    private String version;
    private Integer trainingSamples;
    private Double f1Score;
    private Double accuracy;
    private LocalDateTime trainedAt;
    private Boolean isActive;
}
