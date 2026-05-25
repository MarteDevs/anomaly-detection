package com.iotmonitor.soap.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WeatherData {
    @JsonProperty("current")
    private CurrentWeather current;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CurrentWeather {
        @JsonProperty("temperature_2m")
        private double temperature2m;
        @JsonProperty("relative_humidity_2m")
        private double relativeHumidity2m;
        @JsonProperty("wind_speed_10m")
        private double windSpeed10m;
        @JsonProperty("precipitation")
        private double precipitation;
    }

    public double getTemperature() {
        return current != null ? current.getTemperature2m() : 0.0;
    }
    public double getHumidity() {
        return current != null ? current.getRelativeHumidity2m() : 0.0;
    }
    public double getWindSpeed() {
        return current != null ? current.getWindSpeed10m() : 0.0;
    }
}
