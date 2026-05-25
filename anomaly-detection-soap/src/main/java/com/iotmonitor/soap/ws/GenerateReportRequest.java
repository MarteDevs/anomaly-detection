package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@Data
@XmlRootElement(name = "generateReportRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class GenerateReportRequest {
    @XmlElement(required = true) private String city;
    @XmlElement(required = true) private String fromDate;
    @XmlElement(required = true) private String toDate;
}
