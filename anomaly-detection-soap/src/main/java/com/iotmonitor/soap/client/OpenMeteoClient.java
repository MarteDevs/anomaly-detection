package com.iotmonitor.soap.client;

import com.iotmonitor.soap.dto.AirQualityData;
import com.iotmonitor.soap.dto.WeatherData;
import com.iotmonitor.soap.dto.WeatherHistoricalData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@Slf4j
public class OpenMeteoClient {

    private final RestTemplate rest = new RestTemplate();

    private static final String WEATHER_URL =
        "https://api.open-meteo.com/v1/forecast" +
        "?latitude={lat}&longitude={lon}" +
        "&current=temperature_2m,relative_humidity_2m,wind_speed_10m,precipitation";

    private static final String WEATHER_HISTORICAL_URL =
        "https://archive-api.open-meteo.com/v1/archive" +
        "?latitude={lat}&longitude={lon}" +
        "&start_date={start}&end_date={end}" +
        "&hourly=temperature_2m";

    private static final String AIR_URL =
        "https://air-quality-api.open-meteo.com/v1/air-quality" +
        "?latitude={lat}&longitude={lon}" +
        "&current=pm10,pm2_5,carbon_monoxide,nitrogen_dioxide,european_aqi";

    public WeatherData getCurrentWeather(double lat, double lon) {
        try {
            return rest.getForObject(WEATHER_URL, WeatherData.class, lat, lon);
        } catch (Exception e) {
            log.error("Error fetching weather data: {}", e.getMessage());
            return null;
        }
    }

    public WeatherHistoricalData getHistoricalWeather(double lat, double lon,
                                                       String startDate, String endDate) {
        try {
            return rest.getForObject(WEATHER_HISTORICAL_URL,
                WeatherHistoricalData.class, lat, lon, startDate, endDate);
        } catch (Exception e) {
            log.error("Error fetching historical weather: {}", e.getMessage());
            return null;
        }
    }

    public AirQualityData getAirQuality(double lat, double lon) {
        try {
            return rest.getForObject(AIR_URL, AirQualityData.class, lat, lon);
        } catch (Exception e) {
            log.error("Error fetching air quality: {}", e.getMessage());
            return null;
        }
    }
}
