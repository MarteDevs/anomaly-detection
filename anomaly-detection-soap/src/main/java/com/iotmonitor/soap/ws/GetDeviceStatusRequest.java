package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@Data
@XmlRootElement(name = "getDeviceStatusRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class GetDeviceStatusRequest {
    @XmlElement(required = true) private String deviceId;
}
