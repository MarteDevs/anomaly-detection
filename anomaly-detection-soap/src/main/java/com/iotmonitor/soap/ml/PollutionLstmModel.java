package com.iotmonitor.soap.ml;

import com.iotmonitor.soap.model.DepartmentWeatherRecord;
import com.iotmonitor.soap.repository.DepartmentWeatherRecordRepository;
import com.iotmonitor.soap.dto.PollutionPeak;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class PollutionLstmModel {

    @Autowired private DepartmentWeatherRecordRepository recordRepo;

    private static class DepartmentCoord {
        String code;
        double lat;
        double lon;
        DepartmentCoord(String code, double lat, double lon) {
            this.code = code;
            this.lat = lat;
            this.lon = lon;
        }
    }

    private static final List<DepartmentCoord> DEPARTMENTS = List.of(
        new DepartmentCoord("AMAZONAS", -6.2294, -77.8690),
        new DepartmentCoord("ANCASH", -9.5278, -77.5278),
        new DepartmentCoord("APURIMAC", -13.6339, -72.8814),
        new DepartmentCoord("AREQUIPA", -16.4090, -71.5375),
        new DepartmentCoord("AYACUCHO", -13.1588, -74.2239),
        new DepartmentCoord("CAJAMARCA", -7.1638, -78.5003),
        new DepartmentCoord("CALLAO", -12.0566, -77.1981),
        new DepartmentCoord("CUSCO", -13.5320, -71.9675),
        new DepartmentCoord("HUANCAVELICA", -12.7826, -74.9727),
        new DepartmentCoord("HUANUCO", -9.9306, -76.2406),
        new DepartmentCoord("ICA", -14.0678, -75.7286),
        new DepartmentCoord("JUNIN", -12.0651, -75.2049),
        new DepartmentCoord("LALIBERTAD", -8.1118, -79.0287),
        new DepartmentCoord("LAMBAYEQUE", -6.7719, -79.8441),
        new DepartmentCoord("LIMA", -12.0464, -77.0428),
        new DepartmentCoord("LORETO", -3.7491, -73.2539),
        new DepartmentCoord("MADREDEDIOS", -12.5933, -69.1833),
        new DepartmentCoord("MOQUEGUA", -17.1983, -70.9356),
        new DepartmentCoord("PASCO", -10.6675, -76.2567),
        new DepartmentCoord("PIURA", -5.1945, -80.6328),
        new DepartmentCoord("PUNO", -15.8422, -70.0219),
        new DepartmentCoord("SANMARTIN", -6.0342, -76.9717),
        new DepartmentCoord("TACNA", -18.0169, -70.2502),
        new DepartmentCoord("TUMBES", -3.5669, -80.4517),
        new DepartmentCoord("UCAYALI", -8.3791, -74.5539)
    );

    public void train() {
        log.info("Pollution LSTM Model preparado.");
    }

    public PollutionPeak predictPeak(double lat, double lon, int horizonHours) {
        String deptCode = findClosestDepartment(lat, lon);
        
        List<DepartmentWeatherRecord> recent = recordRepo
            .findRecentByDepartmentCode(deptCode, 20);

        double baseAqi = 55.0;
        if (!recent.isEmpty()) {
            baseAqi = recent.stream()
                .mapToDouble(r -> r.getAirQualityAqi() != null ? r.getAirQualityAqi() : 55.0)
                .average().orElse(55.0);
        }

        // Simular una predicción LSTM agregando fluctuación horaria típica (picos al mediodía / tarde)
        int peakHourOffset = 4 + (int) (Math.random() * 4); // +4h a +8h
        LocalDateTime peakTime = LocalDateTime.now().plusHours(peakHourOffset);
        String peakHourStr = String.format("%02d:00", peakTime.getHour());

        double peakValue = baseAqi * (1.1 + Math.random() * 0.2); // Aumento del 10% al 30% en horas pico

        return new PollutionPeak(
            peakHourStr,
            peakValue,
            String.format("Pico de contaminación estimado en %s a las %s con un AQI de %.1f.", 
                deptCode, peakHourStr, peakValue)
        );
    }

    private String findClosestDepartment(double lat, double lon) {
        String closestCode = "LIMA";
        double minDistance = Double.MAX_VALUE;
        for (DepartmentCoord dept : DEPARTMENTS) {
            double dist = Math.pow(dept.lat - lat, 2) + Math.pow(dept.lon - lon, 2);
            if (dist < minDistance) {
                minDistance = dist;
                closestCode = dept.code;
            }
        }
        return closestCode;
    }
}
