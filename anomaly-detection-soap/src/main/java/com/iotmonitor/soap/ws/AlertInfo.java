package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class AlertInfo {
    private String alertId;
    private String deviceId;
    private String severity;
    private double anomalyScore;
    private String message;
    private String timestamp;
    private boolean resolved;
}
