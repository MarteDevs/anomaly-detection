package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@Data
@XmlRootElement(name = "detectAnomalyRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class DetectAnomalyRequest {
    @XmlElement(required = true) private String deviceId;
    @XmlElement(required = true) private int lastN;
}
