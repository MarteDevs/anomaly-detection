package com.iotmonitor.soap.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor
public class RiskPrediction {
    private String level;
    private double score;
    private String message;
}
