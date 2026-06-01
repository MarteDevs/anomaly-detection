package com.iotmonitor.soap.service;

import com.iotmonitor.soap.model.DepartmentWeatherRecord;
import com.iotmonitor.soap.repository.DepartmentWeatherRecordRepository;
import com.iotmonitor.soap.ws.CompareDevicesResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class ComparisonService {

    @Autowired private DepartmentWeatherRecordRepository recordRepo;

    public CompareDevicesResponse compare(String deviceId1, String deviceId2) {
        // Parse departmentCode and metric for both deviceIds
        String deptCode1 = "LIMA";
        boolean isTemp1 = true;
        if (deviceId1 != null && deviceId1.startsWith("METEO-")) {
            String[] parts = deviceId1.split("-");
            if (parts.length >= 3) {
                deptCode1 = parts[1];
                isTemp1 = parts[2].equalsIgnoreCase("TEMP");
            }
        }

        String deptCode2 = "AREQUIPA";
        boolean isTemp2 = true;
        if (deviceId2 != null && deviceId2.startsWith("METEO-")) {
            String[] parts = deviceId2.split("-");
            if (parts.length >= 3) {
                deptCode2 = parts[1];
                isTemp2 = parts[2].equalsIgnoreCase("TEMP");
            }
        }

        List<DepartmentWeatherRecord> readings1 = recordRepo.findRecentByDepartmentCode(deptCode1, 100);
        List<DepartmentWeatherRecord> readings2 = recordRepo.findRecentByDepartmentCode(deptCode2, 100);

        final boolean isTempMetric1 = isTemp1;
        double[] vals1 = readings1.stream()
            .mapToDouble(r -> isTempMetric1 ? (r.getTemperature() != null ? r.getTemperature() : 0.0)
                                           : (r.getAirQualityAqi() != null ? r.getAirQualityAqi() : 0.0))
            .toArray();

        final boolean isTempMetric2 = isTemp2;
        double[] vals2 = readings2.stream()
            .mapToDouble(r -> isTempMetric2 ? (r.getTemperature() != null ? r.getTemperature() : 0.0)
                                           : (r.getAirQualityAqi() != null ? r.getAirQualityAqi() : 0.0))
            .toArray();

        double mean1 = mean(vals1), std1 = std(vals1, mean1);
        double mean2 = mean(vals2), std2 = std(vals2, mean2);
        double corr = correlation(vals1, vals2, mean1, mean2, std1, std2);

        CompareDevicesResponse resp = new CompareDevicesResponse();
        resp.setDevice1Mean(round(mean1));
        resp.setDevice2Mean(round(mean2));
        resp.setDevice1StdDev(round(std1));
        resp.setDevice2StdDev(round(std2));
        resp.setCorrelation(round(corr));

        resp.setMoreStableDevice(std1 <= std2 ? deviceId1 : deviceId2);
        resp.setRecommendation(generateRecommendation(std1, std2, corr, deviceId1, deviceId2));

        return resp;
    }

    private String generateRecommendation(double std1, double std2,
                                           double corr, String d1, String d2) {
        StringBuilder sb = new StringBuilder();
        if (std1 <= std2) {
            sb.append(String.format("%s presenta mayor estabilidad climatológica (StdDev: %.2f vs %.2f). ", d1, std1, std2));
        } else {
            sb.append(String.format("%s presenta mayor estabilidad climatológica (StdDev: %.2f vs %.2f). ", d2, std2, std1));
        }
        if (Math.abs(corr) > 0.7) sb.append("Las variables de ambas estaciones muestran alta correlación sincrónica.");
        else if (Math.abs(corr) > 0.3) sb.append("Correlación moderada detectada.");
        else sb.append("Baja o nula correlación climatológica.");
        return sb.toString();
    }

    private double mean(double[] arr) {
        return arr.length == 0 ? 0.0 : Arrays.stream(arr).average().orElse(0.0);
    }

    private double std(double[] arr, double mean) {
        if (arr.length == 0) return 0.0;
        return Math.sqrt(Arrays.stream(arr)
            .map(v -> Math.pow(v - mean, 2)).average().orElse(0.0));
    }

    private double correlation(double[] a, double[] b,
                                double ma, double mb, double sa, double sb) {
        int n = Math.min(a.length, b.length);
        if (n == 0 || sa == 0 || sb == 0) return 0.0;
        double sum = 0.0;
        for (int i = 0; i < n; i++) {
            sum += ((a[i] - ma) / sa) * ((b[i] - mb) / sb);
        }
        return sum / n;
    }

    private double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
