package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
@XmlRootElement(name = "getEarthquakesByYearResponse", namespace = "http://iotmonitor.com/soap")
@XmlAccessorType(XmlAccessType.FIELD)
public class GetEarthquakesByYearResponse {

    @XmlElement(name = "earthquakes")
    private List<EarthquakeInfo> earthquakes = new ArrayList<>();

    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class EarthquakeInfo {
        private double magnitude;
        private String place;
        private String time;
        private double latitude;
        private double longitude;
        private double depth;
    }
}
