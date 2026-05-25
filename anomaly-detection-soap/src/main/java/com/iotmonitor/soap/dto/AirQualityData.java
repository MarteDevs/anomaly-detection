package com.iotmonitor.soap.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AirQualityData {
    @JsonProperty("current")
    private CurrentAirQuality current;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CurrentAirQuality {
        @JsonProperty("pm10")
        private double pm10;
        @JsonProperty("pm2_5")
        private double pm25;
        @JsonProperty("carbon_monoxide")
        private double carbonMonoxide;
        @JsonProperty("nitrogen_dioxide")
        private double nitrogenDioxide;
        @JsonProperty("european_aqi")
        private double europeanAqi;
    }

    public double getPm10() { return current != null ? current.getPm10() : 0.0; }
    public double getPm25() { return current != null ? current.getPm25() : 0.0; }
    public double getAqi()  { return current != null ? current.getEuropeanAqi() : 0.0; }
}
