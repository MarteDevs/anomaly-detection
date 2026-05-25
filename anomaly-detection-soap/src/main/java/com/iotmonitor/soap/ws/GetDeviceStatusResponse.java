package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@Data
@XmlRootElement(name = "getDeviceStatusResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class GetDeviceStatusResponse {
    private String deviceId;
    private double lastValue;
    private String unit;
    private String sensorType;
    private String trend;
    private String lastUpdated;
    private String status;
}
