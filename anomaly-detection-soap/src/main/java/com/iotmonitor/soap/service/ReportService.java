package com.iotmonitor.soap.service;

import com.iotmonitor.soap.client.UsgsClient;
import com.iotmonitor.soap.dto.EarthquakeData;
import com.iotmonitor.soap.model.Alert;
import com.iotmonitor.soap.model.DepartmentWeatherRecord;
import com.iotmonitor.soap.repository.AlertRepository;
import com.iotmonitor.soap.repository.DepartmentWeatherRecordRepository;
import com.iotmonitor.soap.ws.GenerateReportRequest;
import com.iotmonitor.soap.ws.GenerateReportResponse;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class ReportService {

    @Autowired private DepartmentWeatherRecordRepository recordRepo;
    @Autowired private AlertRepository alertRepo;
    @Autowired private UsgsClient usgsClient;

    private static final Map<String, String> CITY_TO_CODE = Map.ofEntries(
        Map.entry("Amazonas", "AMAZONAS"),
        Map.entry("Ancash", "ANCASH"),
        Map.entry("Apurímac", "APURIMAC"),
        Map.entry("Arequipa", "AREQUIPA"),
        Map.entry("Ayacucho", "AYACUCHO"),
        Map.entry("Cajamarca", "CAJAMARCA"),
        Map.entry("Callao", "CALLAO"),
        Map.entry("Cusco", "CUSCO"),
        Map.entry("Huancavelica", "HUANCAVELICA"),
        Map.entry("Huánuco", "HUANUCO"),
        Map.entry("Ica", "ICA"),
        Map.entry("Junín", "JUNIN"),
        Map.entry("La Libertad", "LALIBERTAD"),
        Map.entry("Lambayeque", "LAMBAYEQUE"),
        Map.entry("Lima", "LIMA"),
        Map.entry("Loreto", "LORETO"),
        Map.entry("Madre de Dios", "MADREDEDIOS"),
        Map.entry("Moquegua", "MOQUEGUA"),
        Map.entry("Pasco", "PASCO"),
        Map.entry("Piura", "PIURA"),
        Map.entry("Puno", "PUNO"),
        Map.entry("San Martín", "SANMARTIN"),
        Map.entry("Tacna", "TACNA"),
        Map.entry("Tumbes", "TUMBES"),
        Map.entry("Ucayali", "UCAYALI")
    );

    public GenerateReportResponse generateReport(GenerateReportRequest req) {
        LocalDateTime from = parseDateTime(req.getFromDate());
        LocalDateTime to = parseDateTime(req.getToDate());
        String city = req.getCity();

        String deptCode = CITY_TO_CODE.getOrDefault(city, "LIMA");

        List<DepartmentWeatherRecord> readings = recordRepo
            .findByDepartmentCodeAndTimestampBetween(deptCode, from, to);
        List<Alert> alerts = alertRepo
            .findByCityAndTimestampBetween(city, from, to);

        try {
            byte[] pdfBytes = generatePdf(city, from, to, readings, alerts);

            GenerateReportResponse resp = new GenerateReportResponse();
            resp.setPdfBase64(Base64.getEncoder().encodeToString(pdfBytes));
            resp.setFileName(String.format("reporte_%s_%s.pdf",
                city.toLowerCase().replace(" ", "_"),
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"))));
            resp.setGeneratedAt(LocalDateTime.now()
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            return resp;
        } catch (Exception e) {
            log.error("Error generando PDF: {}", e.getMessage(), e);
            GenerateReportResponse resp = new GenerateReportResponse();
            resp.setPdfBase64("");
            resp.setFileName("error.pdf");
            resp.setGeneratedAt(LocalDateTime.now()
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            return resp;
        }
    }

    private byte[] generatePdf(String city, LocalDateTime from, LocalDateTime to,
                                List<DepartmentWeatherRecord> readings, List<Alert> alerts)
            throws DocumentException {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // A4 Page with 36pt (0.5 inch) margins for a clean professional look
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(doc, baos);
        doc.open();

        // Coordinates check to filter earthquakes
        double deptLat = -9.19;
        double deptLon = -75.0152;
        if (!readings.isEmpty()) {
            deptLat = readings.get(0).getLatitude() != null ? readings.get(0).getLatitude() : -9.19;
            deptLon = readings.get(0).getLongitude() != null ? readings.get(0).getLongitude() : -75.0152;
        }

        // Fetch and filter regional earthquakes within 300 km during the period
        List<EarthquakeData> localEqs = new ArrayList<>();
        try {
            List<EarthquakeData> earthquakes = usgsClient.getLast30Days();
            for (EarthquakeData eq : earthquakes) {
                double dist = haversineDistance(deptLat, deptLon, eq.getLatitude(), eq.getLongitude());
                boolean inTimeRange = !eq.getTime().isBefore(from) && !eq.getTime().isAfter(to);
                if (dist <= 300 && inTimeRange) {
                    localEqs.add(eq);
                }
            }
        } catch (Exception e) {
            log.error("Error fetching or filtering USGS data for report: {}", e.getMessage());
        }

        // 1. Header Title Block
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new BaseColor(30, 41, 59));
        Paragraph titlePara = new Paragraph("SISMOCLIMA PERÚ — REPORTE INTEGRAL REGIONAL", titleFont);
        doc.add(titlePara);

        // Slate blue divider line
        Paragraph line = new Paragraph();
        line.add(new Chunk(new com.itextpdf.text.pdf.draw.LineSeparator(2.5f, 100f, new BaseColor(59, 130, 246), Element.ALIGN_CENTER, -4f)));
        doc.add(line);
        doc.add(new Paragraph(" "));

        // 2. Metadata Section
        Font metaLabelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, new BaseColor(107, 114, 128));
        Font metaValueFont = FontFactory.getFont(FontFactory.HELVETICA, 10, new BaseColor(17, 24, 39));

        PdfPTable metaTable = new PdfPTable(2);
        metaTable.setWidthPercentage(100);
        try {
            metaTable.setWidths(new float[]{1.1f, 0.9f});
        } catch (Exception e) {
            // ignore
        }

        PdfPCell cell1 = new PdfPCell();
        cell1.setBorder(Rectangle.NO_BORDER);
        cell1.addElement(new Paragraph("REGIÓN / DEPARTAMENTO:", metaLabelFont));
        cell1.addElement(new Paragraph(city.toUpperCase(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new BaseColor(37, 99, 235))));
        metaTable.addCell(cell1);

        PdfPCell cell2 = new PdfPCell();
        cell2.setBorder(Rectangle.NO_BORDER);
        cell2.addElement(new Paragraph("PERIODO DE ANÁLISIS:", metaLabelFont));
        cell2.addElement(new Paragraph(from.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + 
            " a " + to.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), metaValueFont));
        cell2.addElement(new Paragraph(String.format("Registros: %d | Alertas: %d | Sismos Locales: %d", 
            readings.size(), alerts.size(), localEqs.size()), metaValueFont));
        metaTable.addCell(cell2);

        doc.add(metaTable);
        doc.add(new Paragraph(" "));

        // 3. Dynamic Executive Summary Callout Box (Including seismology summary)
        if (!readings.isEmpty()) {
            PdfPTable summaryBox = new PdfPTable(1);
            summaryBox.setWidthPercentage(100);
            
            PdfPCell summaryCell = new PdfPCell();
            summaryCell.setBackgroundColor(new BaseColor(243, 244, 246)); // #f3f4f6
            summaryCell.setBorderWidthLeft(4f);
            summaryCell.setBorderColorLeft(new BaseColor(59, 130, 246)); // blue accent
            summaryCell.setBorderWidthTop(0f);
            summaryCell.setBorderWidthBottom(0f);
            summaryCell.setBorderWidthRight(0f);
            summaryCell.setPadding(10f);

            Font summaryTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, new BaseColor(31, 41, 55));
            Font summaryTextFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, new BaseColor(55, 65, 81));

            summaryCell.addElement(new Paragraph("SÍNTESIS EJECUTIVA DE DIAGNÓSTICO METEOROLÓGICO Y SÍSMICO", summaryTitleFont));
            summaryCell.addElement(new Paragraph(" "));
            summaryCell.addElement(new Paragraph(generateExecutiveSummaryWithSeismology(city, readings, alerts, localEqs), summaryTextFont));
            summaryBox.addCell(summaryCell);

            doc.add(summaryBox);
            doc.add(new Paragraph(" "));
        }

        // 4. Statistics & Line Charts Grid (2 columns)
        if (!readings.isEmpty()) {
            List<Double> tempsList = readings.stream()
                .map(r -> r.getTemperature() != null ? r.getTemperature() : 0.0)
                .toList();
            List<Double> aqisList = readings.stream()
                .map(r -> r.getAirQualityAqi() != null ? r.getAirQualityAqi() : 0.0)
                .toList();

            byte[] tempChartBytes = generateLineChart("EVOLUCIÓN DE TEMPERATURA CLIMATOLÓGICA", tempsList, "°C");
            byte[] aqiChartBytes = generateLineChart("EVOLUCIÓN DE CALIDAD DE AIRE (AQI)", aqisList, "AQI");

            PdfPTable statsTable = new PdfPTable(2);
            statsTable.setWidthPercentage(100);
            try {
                statsTable.setWidths(new float[]{1.0f, 1.0f});
            } catch (Exception e) {
                // ignore
            }

            Font sectionTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, new BaseColor(30, 41, 59));
            Font statsBodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9, new BaseColor(75, 85, 99));

            // Left Column: Temperature
            PdfPCell tempCol = new PdfPCell();
            tempCol.setBorder(Rectangle.NO_BORDER);
            tempCol.setPaddingRight(10f);
            tempCol.addElement(new Paragraph("Estadísticas de Temperatura", sectionTitleFont));
            tempCol.addElement(new Paragraph(" "));
            
            double meanTemp = tempsList.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            double maxTemp = tempsList.stream().mapToDouble(Double::doubleValue).max().orElse(0);
            double minTemp = tempsList.stream().mapToDouble(Double::doubleValue).min().orElse(0);
            
            tempCol.addElement(new Paragraph(String.format("• Media Registrada: %.2f °C\n• Máxima Absoluta: %.2f °C\n• Mínima Absoluta: %.2f °C", meanTemp, maxTemp, minTemp), statsBodyFont));
            tempCol.addElement(new Paragraph(" "));
            if (tempChartBytes != null) {
                try {
                    Image tempImg = Image.getInstance(tempChartBytes);
                    tempImg.scaleToFit(240, 110);
                    tempImg.setAlignment(Element.ALIGN_CENTER);
                    tempCol.addElement(tempImg);
                } catch (Exception e) {
                    log.error("Error inserting temp chart: {}", e.getMessage());
                }
            }
            statsTable.addCell(tempCol);

            // Right Column: AQI
            PdfPCell aqiCol = new PdfPCell();
            aqiCol.setBorder(Rectangle.NO_BORDER);
            aqiCol.setPaddingLeft(10f);
            aqiCol.addElement(new Paragraph("Estadísticas de Calidad del Aire (AQI)", sectionTitleFont));
            aqiCol.addElement(new Paragraph(" "));

            double meanAqi = aqisList.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            double maxAqi = aqisList.stream().mapToDouble(Double::doubleValue).max().orElse(0);

            aqiCol.addElement(new Paragraph(String.format("• AQI Promedio: %.1f\n• AQI Máximo Pico: %.1f\n• Estado General: %s", meanAqi, maxAqi, getAqiClass(meanAqi)), statsBodyFont));
            aqiCol.addElement(new Paragraph(" "));
            if (aqiChartBytes != null) {
                try {
                    Image aqiImg = Image.getInstance(aqiChartBytes);
                    aqiImg.scaleToFit(240, 110);
                    aqiImg.setAlignment(Element.ALIGN_CENTER);
                    aqiCol.addElement(aqiImg);
                } catch (Exception e) {
                    log.error("Error inserting aqi chart: {}", e.getMessage());
                }
            }
            statsTable.addCell(aqiCol);

            doc.add(statsTable);
            doc.add(new Paragraph(" "));
        }

        // 5. Regional Seismicity Section
        Font secHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new BaseColor(30, 41, 59));
        doc.add(new Paragraph("Actividad Sísmica Regional en el Periodo (Radio 300 km)", secHeaderFont));
        doc.add(new Paragraph(" "));

        if (localEqs.isEmpty()) {
            Font italicFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, new BaseColor(107, 114, 128));
            doc.add(new Paragraph("No se registraron eventos sísmicos significativos en un radio de 300 km de la estación regional durante el periodo analizado.", italicFont));
            doc.add(new Paragraph(" "));
        } else {
            PdfPTable eqTable = new PdfPTable(4);
            eqTable.setWidthPercentage(100);
            try {
                eqTable.setWidths(new float[]{0.8f, 0.8f, 2.2f, 1.2f});
            } catch (Exception e) {
                // ignore
            }

            Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, BaseColor.WHITE);
            Font tableBodyFont = FontFactory.getFont(FontFactory.HELVETICA, 8, new BaseColor(55, 65, 81));
            BaseColor headerBg = new BaseColor(30, 41, 59);

            String[] eqHeaders = {"Magnitud", "Distancia", "Lugar / Epicentro", "Fecha y Hora"};
            for (String h : eqHeaders) {
                PdfPCell cell = new PdfPCell(new Phrase(h, tableHeaderFont));
                cell.setBackgroundColor(headerBg);
                cell.setPadding(6f);
                cell.setHorizontalAlignment(Element.ALIGN_LEFT);
                eqTable.addCell(cell);
            }

            int rowIndex = 0;
            for (EarthquakeData eq : localEqs) {
                BaseColor rowColor = (rowIndex % 2 == 0) ? BaseColor.WHITE : new BaseColor(248, 250, 252);
                double dist = haversineDistance(deptLat, deptLon, eq.getLatitude(), eq.getLongitude());

                PdfPCell c1 = new PdfPCell(new Phrase(String.format("M %.1f", eq.getMagnitude()), tableBodyFont));
                c1.setBackgroundColor(rowColor);
                c1.setPadding(5f);
                eqTable.addCell(c1);

                PdfPCell c2 = new PdfPCell(new Phrase(String.format("%.0f km", dist), tableBodyFont));
                c2.setBackgroundColor(rowColor);
                c2.setPadding(5f);
                eqTable.addCell(c2);

                PdfPCell c3 = new PdfPCell(new Phrase(eq.getPlace(), tableBodyFont));
                c3.setBackgroundColor(rowColor);
                c3.setPadding(5f);
                eqTable.addCell(c3);

                PdfPCell c4 = new PdfPCell(new Phrase(eq.getTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), tableBodyFont));
                c4.setBackgroundColor(rowColor);
                c4.setPadding(5f);
                eqTable.addCell(c4);

                rowIndex++;
            }
            doc.add(eqTable);
            doc.add(new Paragraph(" "));
        }

        // 6. Styled Alerts Table
        if (!alerts.isEmpty()) {
            doc.add(new Paragraph("Alertas Climatológicas y Ambientales Registradas", secHeaderFont));
            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            try {
                table.setWidths(new float[]{1.2f, 0.7f, 0.7f, 2.4f});
            } catch (Exception e) {
                // ignore
            }

            Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, BaseColor.WHITE);
            Font tableBodyFont = FontFactory.getFont(FontFactory.HELVETICA, 8, new BaseColor(55, 65, 81));
            BaseColor headerBg = new BaseColor(30, 41, 59);

            String[] headers = {"Métrica / Indicador", "Severidad", "Score Anomalía", "Mensaje de Alerta"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, tableHeaderFont));
                cell.setBackgroundColor(headerBg);
                cell.setPadding(6f);
                cell.setHorizontalAlignment(Element.ALIGN_LEFT);
                table.addCell(cell);
            }

            int rowIndex = 0;
            for (Alert a : alerts) {
                BaseColor rowColor = (rowIndex % 2 == 0) ? BaseColor.WHITE : new BaseColor(248, 250, 252);
                
                String metricLabel = a.getDeviceId();
                if (metricLabel != null) {
                    if (metricLabel.endsWith("-TEMP")) {
                        metricLabel = "Temperatura Climatológica";
                    } else if (metricLabel.endsWith("-AQI")) {
                        metricLabel = "Calidad del Aire (AQI)";
                    }
                }

                PdfPCell c1 = new PdfPCell(new Phrase(metricLabel, tableBodyFont));
                c1.setBackgroundColor(rowColor);
                c1.setPadding(5f);
                table.addCell(c1);

                PdfPCell c2 = new PdfPCell(new Phrase(a.getSeverity(), tableBodyFont));
                c2.setBackgroundColor(rowColor);
                c2.setPadding(5f);
                table.addCell(c2);

                PdfPCell c3 = new PdfPCell(new Phrase(String.format("%.3f", a.getAnomalyScore()), tableBodyFont));
                c3.setBackgroundColor(rowColor);
                c3.setPadding(5f);
                table.addCell(c3);

                PdfPCell c4 = new PdfPCell(new Phrase(a.getMessage(), tableBodyFont));
                c4.setBackgroundColor(rowColor);
                c4.setPadding(5f);
                table.addCell(c4);

                rowIndex++;
            }
            doc.add(table);
        }

        doc.close();
        return baos.toByteArray();
    }

    private String generateExecutiveSummaryWithSeismology(String city, List<DepartmentWeatherRecord> readings, List<Alert> alerts, List<EarthquakeData> earthquakes) {
        double[] temps = readings.stream()
            .mapToDouble(r -> r.getTemperature() != null ? r.getTemperature() : 0.0)
            .toArray();
        double meanTemp = Arrays.stream(temps).average().orElse(0);
        double maxTemp = Arrays.stream(temps).max().orElse(0);
        double minTemp = Arrays.stream(temps).min().orElse(0);

        double[] aqis = readings.stream()
            .mapToDouble(r -> r.getAirQualityAqi() != null ? r.getAirQualityAqi() : 0.0)
            .toArray();
        double meanAqi = Arrays.stream(aqis).average().orElse(0);
        double maxAqi = Arrays.stream(aqis).max().orElse(0);

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Durante el periodo analizado, la región de %s reportó un comportamiento climatológico y ambiental ", city));
        
        if (alerts.isEmpty() && meanAqi < 50) {
            sb.append("caracterizado por condiciones óptimas de salubridad y completa estabilidad atmosférica. ");
        } else if (meanAqi < 100) {
            sb.append("dentro de los niveles de dispersión e intervalos de fluctuación estacionales normales. ");
        } else {
            sb.append("con indicios de perturbaciones climatológicas y/o picos de contaminación por encima de los límites recomendados. ");
        }

        sb.append(String.format("La temperatura del aire registró una media de %.2f °C, con oscilaciones térmicas comprendidas entre los %.2f °C y %.2f °C. ", meanTemp, minTemp, maxTemp));
        sb.append(String.format("El material particulado y calidad del aire se situaron en un promedio de %.1f AQI, con un pico máximo transitorio de %.1f AQI. ", meanAqi, maxAqi));

        // Incorporating seismology analysis into executive summary
        if (earthquakes.isEmpty()) {
            sb.append("El análisis sismológico instrumental en un radio de 300 km no reporta actividad sísmica perceptible en este lapso, lo que indica un estado de estabilidad cortical y tranquilidad tectónica temporal. ");
        } else {
            double maxMag = earthquakes.stream().mapToDouble(EarthquakeData::getMagnitude).max().orElse(0);
            sb.append(String.format("El monitoreo geofísico registró %d eventos sísmicos en un radio de 300 km, con una magnitud máxima de M %.1f. Este comportamiento tectónico responde a reajustes normales en la placa continental. ", earthquakes.size(), maxMag));
        }

        if (alerts.isEmpty()) {
            sb.append("El algoritmo de machine learning local (Isolation Forest) no registró desvíos significativos de temperatura o calidad del aire, confirmando un escenario ecológico balanceado y libre de riesgos para la salud pública.");
        } else {
            long criticalCount = alerts.stream().filter(a -> "CRITICAL".equalsIgnoreCase(a.getSeverity())).count();
            sb.append(String.format("Se detectaron un total de %d alertas automáticas, de las cuales %d presentaron severidad CRÍTICA. Las fluctuaciones climatológicas inusuales activaron los protocolos locales de alerta temprana para mitigar contingencias ambientales.", alerts.size(), criticalCount));
        }

        return sb.toString();
    }

    private byte[] generateLineChart(String title, List<Double> values, String unit) {
        if (values == null || values.isEmpty()) {
            return null;
        }

        int width = 500;
        int height = 220;
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(width, height, java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = img.createGraphics();

        // Anti-aliasing for professional crisp rendering
        g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);

        // White background
        g.setColor(java.awt.Color.WHITE);
        g.fillRect(0, 0, width, height);

        int paddingLeft = 55;
        int paddingRight = 20;
        int paddingTop = 30;
        int paddingBottom = 40;
        int chartWidth = width - paddingLeft - paddingRight;
        int chartHeight = height - paddingTop - paddingBottom;

        // Draw title
        g.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 11));
        g.setColor(new java.awt.Color(31, 41, 55));
        g.drawString(title, paddingLeft, 20);

        // Min / Max computation
        double max = values.stream().mapToDouble(Double::doubleValue).max().orElse(100.0);
        double min = values.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
        if (max == min) {
            max += 10.0;
            min -= 5.0;
        }
        
        // Add 10% margins
        double range = max - min;
        max += range * 0.15;
        min -= range * 0.15;
        if (min < 0 && min >= -1.0) min = 0.0;

        // Draw horizontal grid lines and Y-axis labels
        g.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 8));
        int gridLines = 4;
        for (int i = 0; i <= gridLines; i++) {
            double ratio = (double) i / gridLines;
            int y = paddingTop + (int) ((1.0 - ratio) * chartHeight);
            
            // Draw grid line
            g.setColor(new java.awt.Color(229, 231, 235));
            g.drawLine(paddingLeft, y, width - paddingRight, y);

            // Draw Y label
            double val = min + ratio * (max - min);
            g.setColor(new java.awt.Color(107, 114, 128));
            g.drawString(String.format("%.1f %s", val, unit), 5, y + 3);
        }

        // Draw X-axis line
        g.setColor(new java.awt.Color(156, 163, 175));
        g.drawLine(paddingLeft, paddingTop + chartHeight, width - paddingRight, paddingTop + chartHeight);

        // Draw data lines
        int n = values.size();
        if (n > 1) {
            // Blue gradient line
            g.setColor(new java.awt.Color(59, 130, 246));
            g.setStroke(new java.awt.BasicStroke(2.0f));
            
            int[] xPoints = new int[n];
            int[] yPoints = new int[n];
            
            for (int i = 0; i < n; i++) {
                double val = values.get(i);
                double yRatio = (val - min) / (max - min);
                xPoints[i] = paddingLeft + (int) (((double) i / (n - 1)) * chartWidth);
                yPoints[i] = paddingTop + (int) ((1.0 - yRatio) * chartHeight);
            }
            g.drawPolyline(xPoints, yPoints, n);

            // Points/markers (if dataset is small enough)
            if (n <= 30) {
                g.setColor(new java.awt.Color(37, 99, 235));
                for (int i = 0; i < n; i++) {
                    g.fillOval(xPoints[i] - 3, yPoints[i] - 3, 6, 6);
                }
            }
        } else if (n == 1) {
            double val = values.get(0);
            double yRatio = (val - min) / (max - min);
            int x = paddingLeft + chartWidth / 2;
            int y = paddingTop + (int) ((1.0 - yRatio) * chartHeight);
            g.setColor(new java.awt.Color(59, 130, 246));
            g.fillOval(x - 4, y - 4, 8, 8);
        }

        // Draw X labels
        g.setColor(new java.awt.Color(107, 114, 128));
        g.drawString("Inicio del reporte", paddingLeft, paddingTop + chartHeight + 15);
        String finStr = "Fin del reporte";
        int finWidth = g.getFontMetrics().stringWidth(finStr);
        g.drawString(finStr, width - paddingRight - finWidth, paddingTop + chartHeight + 15);

        g.dispose();

        ByteArrayOutputStream chartBaos = new ByteArrayOutputStream();
        try {
            javax.imageio.ImageIO.write(img, "png", chartBaos);
            return chartBaos.toByteArray();
        } catch (Exception e) {
            log.error("Error writing chart image: {}", e.getMessage());
            return null;
        }
    }

    private double haversineDistance(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371; // Earth radius in km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private String getAqiClass(double aqi) {
        if (aqi < 50) return "Óptimo (Saludable)";
        if (aqi < 100) return "Moderado (Aceptable)";
        if (aqi < 150) return "Dañino para grupos sensibles";
        return "Dañino para la salud general";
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
