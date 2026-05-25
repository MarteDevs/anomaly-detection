package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@Data
@XmlRootElement(name = "sendReadingResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class SendReadingResponse {
    private String readingId;
    private String status;
    private boolean isAnomaly;
    private String message;
}
