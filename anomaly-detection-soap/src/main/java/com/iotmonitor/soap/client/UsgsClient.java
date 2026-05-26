package com.iotmonitor.soap.client;

import com.iotmonitor.soap.dto.EarthquakeData;
import com.iotmonitor.soap.dto.UsgsResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class UsgsClient {

    private final RestTemplate rest = new RestTemplate();

    private static final String BASE_URL =
        "https://earthquake.usgs.gov/fdsnws/event/1/query" +
        "?format=geojson&minmagnitude=2.0" +
        "&minlatitude=-18&maxlatitude=-0.1" +
        "&minlongitude=-81&maxlongitude=-68" +
        "&orderby=time&limit=50";

    public List<EarthquakeData> getLast24Hours() {
        try {
            String url = BASE_URL + "&starttime=" + LocalDate.now().minusDays(1);
            UsgsResponse response = rest.getForObject(url, UsgsResponse.class);
            return convertToEarthquakeData(response);
        } catch (Exception e) {
            log.error("Error fetching USGS 24h data: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<EarthquakeData> getLast30Days() {
        try {
            String url = BASE_URL + "&starttime=" + LocalDate.now().minusDays(30);
            UsgsResponse response = rest.getForObject(url, UsgsResponse.class);
            return convertToEarthquakeData(response);
        } catch (Exception e) {
            log.error("Error fetching USGS 30-day data: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<EarthquakeData> getEarthquakesByYear(int year, double minMagnitude) {
        try {
            // Mitigar el tamaño del payload XML forzando magnitud mínima >= 4.0 para búsquedas anuales
            double targetMinMag = Math.max(minMagnitude, 4.0);
            String starttime = year + "-01-01";
            String endtime = year + "-12-31";
            String url = "https://earthquake.usgs.gov/fdsnws/event/1/query" +
                "?format=geojson" +
                "&minlatitude=-18&maxlatitude=-0.1" +
                "&minlongitude=-81&maxlongitude=-68" +
                "&minmagnitude=" + targetMinMag +
                "&starttime=" + starttime +
                "&endtime=" + endtime +
                "&orderby=time";
            log.info("Consultando sismos históricos USGS: {}", url);
            UsgsResponse response = rest.getForObject(url, UsgsResponse.class);
            return convertToEarthquakeData(response);
        } catch (Exception e) {
            log.error("Error al obtener sismos USGS por año {} y magnitud {}: {}", year, minMagnitude, e.getMessage());
            return new ArrayList<>();
        }
    }

    private List<EarthquakeData> convertToEarthquakeData(UsgsResponse response) {
        List<EarthquakeData> result = new ArrayList<>();
        if (response == null || response.getFeatures() == null) return result;

        for (UsgsResponse.Feature f : response.getFeatures()) {
            EarthquakeData eq = new EarthquakeData();
            eq.setMagnitude(f.getProperties().getMag());
            eq.setPlace(f.getProperties().getPlace());
            eq.setTime(LocalDateTime.ofInstant(
                Instant.ofEpochMilli(f.getProperties().getTime()),
                ZoneId.systemDefault()));

            if (f.getGeometry() != null && f.getGeometry().getCoordinates() != null
                && f.getGeometry().getCoordinates().size() >= 3) {
                eq.setLongitude(f.getGeometry().getCoordinates().get(0));
                eq.setLatitude(f.getGeometry().getCoordinates().get(1));
                eq.setDepth(f.getGeometry().getCoordinates().get(2));
            }
            result.add(eq);
        }
        return result;
    }
}
