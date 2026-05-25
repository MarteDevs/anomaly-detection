package com.iotmonitor.soap.service;

import com.iotmonitor.soap.model.SensorReading;
import com.iotmonitor.soap.repository.SensorReadingRepository;
import com.iotmonitor.soap.ws.CompareDevicesResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class ComparisonService {

    @Autowired private SensorReadingRepository readingRepo;

    public CompareDevicesResponse compare(String deviceId1, String deviceId2) {
        List<SensorReading> readings1 = readingRepo
            .findTop100ByDeviceIdOrderByTimestampDesc(deviceId1);
        List<SensorReading> readings2 = readingRepo
            .findTop100ByDeviceIdOrderByTimestampDesc(deviceId2);

        double[] vals1 = readings1.stream()
            .mapToDouble(SensorReading::getValue).toArray();
        double[] vals2 = readings2.stream()
            .mapToDouble(SensorReading::getValue).toArray();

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
            sb.append(String.format("%s es más estable (StdDev: %.2f vs %.2f). ", d1, std1, std2));
        } else {
            sb.append(String.format("%s es más estable (StdDev: %.2f vs %.2f). ", d2, std2, std1));
        }
        if (Math.abs(corr) > 0.7) sb.append("Los sensores están altamente correlacionados.");
        else if (Math.abs(corr) > 0.3) sb.append("Correlación moderada entre sensores.");
        else sb.append("Baja correlación — podrían medir fenómenos distintos.");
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
