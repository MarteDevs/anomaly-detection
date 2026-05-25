package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@Data
@XmlRootElement(name = "sendReadingRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class SendReadingRequest {
    @XmlElement(required = true) private String deviceId;
    @XmlElement(required = true) private String sensorType;
    @XmlElement(required = true) private double value;
    @XmlElement(required = true) private String unit;
    @XmlElement(required = true) private String city;
    @XmlElement(required = true) private double latitude;
    @XmlElement(required = true) private double longitude;
}
