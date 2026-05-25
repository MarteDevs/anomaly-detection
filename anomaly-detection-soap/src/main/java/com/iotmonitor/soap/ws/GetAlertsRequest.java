package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@Data
@XmlRootElement(name = "getAlertsRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class GetAlertsRequest {
    @XmlElement(required = true) private String city;
    @XmlElement(required = true) private String fromDate;
    @XmlElement(required = true) private String toDate;
    private String severity;
}
