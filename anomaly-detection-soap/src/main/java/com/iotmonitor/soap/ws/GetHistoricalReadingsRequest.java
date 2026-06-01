package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@Data
@XmlRootElement(name = "getHistoricalReadingsRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class GetHistoricalReadingsRequest {
    @XmlElement(required = true) private String departmentCode;
    @XmlElement(required = true) private int limit;
}
