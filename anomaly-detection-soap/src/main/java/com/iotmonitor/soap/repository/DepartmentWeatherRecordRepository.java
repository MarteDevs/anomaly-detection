package com.iotmonitor.soap.repository;

import com.iotmonitor.soap.model.DepartmentWeatherRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DepartmentWeatherRecordRepository extends JpaRepository<DepartmentWeatherRecord, Long> {
    
    List<DepartmentWeatherRecord> findByDepartmentCodeOrderByTimestampDesc(String departmentCode);
    
    Optional<DepartmentWeatherRecord> findTopByDepartmentCodeOrderByTimestampDesc(String departmentCode);
    
    List<DepartmentWeatherRecord> findByDepartmentCodeAndTimestampBetween(
        String departmentCode, LocalDateTime from, LocalDateTime to);
    
    @Query("SELECT r FROM DepartmentWeatherRecord r WHERE r.departmentCode = :dept ORDER BY r.timestamp DESC LIMIT :limit")
    List<DepartmentWeatherRecord> findRecentByDepartmentCode(@Param("dept") String departmentCode, @Param("limit") int limit);

    List<DepartmentWeatherRecord> findByTimestampBetween(LocalDateTime from, LocalDateTime to);
    
    List<DepartmentWeatherRecord> findByDepartmentCodeOrderByTimestampAsc(String departmentCode);
}
