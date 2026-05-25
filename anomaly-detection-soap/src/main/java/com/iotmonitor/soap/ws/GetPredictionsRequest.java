package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@Data
@XmlRootElement(name = "getPredictionsRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class GetPredictionsRequest {
    @XmlElement(required = true) private String city;
    @XmlElement(required = true) private double latitude;
    @XmlElement(required = true) private double longitude;
    @XmlElement(required = true) private int horizonHours;
}
