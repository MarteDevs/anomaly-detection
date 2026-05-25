package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@Data
@XmlRootElement(name = "compareDevicesRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class CompareDevicesRequest {
    @XmlElement(required = true) private String deviceId1;
    @XmlElement(required = true) private String deviceId2;
}
