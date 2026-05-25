package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@Data
@XmlRootElement(name = "detectAnomalyResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class DetectAnomalyResponse {
    private boolean isAnomaly;
    private double anomalyScore;
    private String severity;
    private String message;
}
