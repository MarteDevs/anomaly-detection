package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@Data
@XmlRootElement(name = "compareDevicesResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class CompareDevicesResponse {
    private double device1Mean;
    private double device2Mean;
    private double device1StdDev;
    private double device2StdDev;
    private double correlation;
    private String moreStableDevice;
    private String recommendation;
}
