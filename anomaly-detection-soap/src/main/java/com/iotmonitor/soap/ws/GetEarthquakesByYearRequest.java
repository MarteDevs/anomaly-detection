package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@Data
@XmlRootElement(name = "getEarthquakesByYearRequest", namespace = "http://iotmonitor.com/soap")
@XmlAccessorType(XmlAccessType.FIELD)
public class GetEarthquakesByYearRequest {
    @XmlElement(required = true)
    private int year;

    @XmlElement(required = true)
    private double minMagnitude;
}
