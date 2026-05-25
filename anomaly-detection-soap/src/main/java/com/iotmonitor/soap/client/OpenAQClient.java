package com.iotmonitor.soap.client;

import com.iotmonitor.soap.dto.AirQualityData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@Slf4j
public class OpenAQClient {

    private final RestTemplate rest = new RestTemplate();

    public AirQualityData getAirQuality(double lat, double lon) {
        try {
            String url = "https://air-quality-api.open-meteo.com/v1/air-quality" +
                "?latitude={lat}&longitude={lon}" +
                "&current=pm10,pm2_5,carbon_monoxide,nitrogen_dioxide,european_aqi";
            return rest.getForObject(url, AirQualityData.class, lat, lon);
        } catch (Exception e) {
            log.error("Error fetching OpenAQ data: {}", e.getMessage());
            return null;
        }
    }
}
