package com.iotmonitor.soap.ml;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor
public class AnomalyResult {
    private boolean anomaly;
    private double score;
    private String severity;
    private String message;

    public boolean isAnomaly() { return anomaly; }
}
