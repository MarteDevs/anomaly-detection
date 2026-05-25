package com.iotmonitor.soap.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EarthquakeData {
    private double magnitude;
    private double depth;
    private double latitude;
    private double longitude;
    private LocalDateTime time;
    private String place;
}
