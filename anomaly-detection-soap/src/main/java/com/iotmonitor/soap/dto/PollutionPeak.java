package com.iotmonitor.soap.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @AllArgsConstructor @NoArgsConstructor
public class PollutionPeak {
    private String hour;
    private double value;
    private String message;
}
