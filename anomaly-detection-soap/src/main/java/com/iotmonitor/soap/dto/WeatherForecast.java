package com.iotmonitor.soap.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor
public class WeatherForecast {
    private double temperature;
    private String condition;
    private double humidity;
    private String message;
}
