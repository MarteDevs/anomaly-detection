package com.iotmonitor.soap.ws;

import jakarta.xml.bind.annotation.*;
import lombok.Data;

@Data
@XmlRootElement(name = "generateReportResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class GenerateReportResponse {
    private String pdfBase64;
    private String fileName;
    private String generatedAt;
}
