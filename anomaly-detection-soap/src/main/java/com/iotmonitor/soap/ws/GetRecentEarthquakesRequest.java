package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@Data
@XmlRootElement(name = "getRecentEarthquakesRequest", namespace = "http://iotmonitor.com/soap")
@XmlAccessorType(XmlAccessType.FIELD)
public class GetRecentEarthquakesRequest {
}
