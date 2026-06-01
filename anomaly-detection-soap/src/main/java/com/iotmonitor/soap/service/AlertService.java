package com.iotmonitor.soap.service;

import com.iotmonitor.soap.model.Alert;
import com.iotmonitor.soap.repository.AlertRepository;
import com.iotmonitor.soap.ws.AlertInfo;
import com.iotmonitor.soap.ws.GetAlertsRequest;
import com.iotmonitor.soap.ws.GetAlertsResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class AlertService {

    @Autowired private AlertRepository alertRepo;

    public GetAlertsResponse getAlerts(GetAlertsRequest req) {
        LocalDateTime from = parseDateTime(req.getFromDate());
        LocalDateTime to = parseDateTime(req.getToDate());

        List<Alert> alerts;
        if (req.getSeverity() != null && !req.getSeverity().isEmpty()) {
            alerts = alertRepo.findByCityAndSeverityAndTimestampBetween(
                req.getCity(), req.getSeverity(), from, to);
        } else {
            alerts = alertRepo.findByCityAndTimestampBetween(req.getCity(), from, to);
        }

        GetAlertsResponse resp = new GetAlertsResponse();
        for (Alert a : alerts) {
            AlertInfo info = new AlertInfo();
            info.setAlertId(a.getId().toString());
            info.setDeviceId(a.getDeviceId());
            info.setSeverity(a.getSeverity());
            info.setAnomalyScore(a.getAnomalyScore());
            info.setMessage(a.getMessage());
            info.setTimestamp(a.getTimestamp()
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            info.setResolved(a.getResolved());
            resp.getAlerts().add(info);
        }
        return resp;
    }

    private LocalDateTime parseDateTime(String str) {
        if (str == null || str.isEmpty()) {
            return LocalDateTime.now();
        }
        try {
            return LocalDateTime.parse(str);
        } catch (Exception e) {
            try {
                return java.time.OffsetDateTime.parse(str).toLocalDateTime();
            } catch (Exception ex) {
                return LocalDateTime.now();
            }
        }
    }
}
