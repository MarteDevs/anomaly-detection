package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
@XmlRootElement(name = "getAlertsResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class GetAlertsResponse {
    @XmlElement(name = "alerts")
    private List<AlertInfo> alerts = new ArrayList<>();
}
