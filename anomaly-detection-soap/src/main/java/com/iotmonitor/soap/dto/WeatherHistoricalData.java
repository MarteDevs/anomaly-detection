package com.iotmonitor.soap.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WeatherHistoricalData {
    @JsonProperty("hourly")
    private HourlyData hourly;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class HourlyData {
        @JsonProperty("temperature_2m")
        private List<Double> temperature2m;
        @JsonProperty("time")
        private List<String> time;
    }
}
