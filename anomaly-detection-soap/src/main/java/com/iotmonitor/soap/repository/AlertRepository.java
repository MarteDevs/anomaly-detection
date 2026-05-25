package com.iotmonitor.soap.repository;

import com.iotmonitor.soap.model.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByCityAndTimestampBetween(String city, LocalDateTime from, LocalDateTime to);
    List<Alert> findByResolvedFalse();
    List<Alert> findByCityAndSeverityAndTimestampBetween(
        String city, String severity, LocalDateTime from, LocalDateTime to);
}
