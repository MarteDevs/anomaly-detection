package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
@XmlRootElement(name = "getHistoricalReadingsResponse", namespace = "http://iotmonitor.com/soap")
@XmlAccessorType(XmlAccessType.FIELD)
public class GetHistoricalReadingsResponse {

    @XmlElement(name = "readings")
    private List<WeatherRecordInfo> readings = new ArrayList<>();

    @Data
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class WeatherRecordInfo {
        private double temperature;
        private double airQualityAqi;
        private String timestamp;
    }
}
