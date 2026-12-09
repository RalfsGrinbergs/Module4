package lv.bootcamp.shelter;

import lombok.extern.slf4j.Slf4j;
import lv.bootcamp.shelter.service.CsvImportService;
import lv.bootcamp.shelter.service.data.CsvFilePath;
import lv.bootcamp.shelter.service.data.ImportResult;
import lv.bootcamp.shelter.service.ReportExportService;
import lv.bootcamp.shelter.service.ShelterAnalyticsService;
import lv.bootcamp.shelter.service.data.ShelterReportData;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
public class ShelterCsvApplication {

    public static void main(String[] args) {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        try {
            Path inputPathMultiple = Path.of("src", "main", "resources", "data");
            Path inputPath = Path.of("src", "main", "resources", "data", "intake.csv");
            Path outputPath = Path.of("output", "upload-report.txt" + timestamp);
            Path outputPathMultiple = Path.of("output", "upload-report-multiple.txt" + timestamp);
            Path jsonOutputPath = Path.of("output", "JsonUpload-report.json" + timestamp);
            CsvImportService importService = new CsvImportService();
            ShelterAnalyticsService analyticsService = new ShelterAnalyticsService();
            ReportExportService reportExportService = new ReportExportService();
            ImportResult importResult = importService.importAnimals(inputPath);
            ShelterReportData reportData = analyticsService.buildReportData(importResult);
            reportExportService.writeReport(outputPath, reportData);
            reportExportService.writeJsonReport(jsonOutputPath, reportData);
            List<CsvFilePath> importedFiles = importService.importMultipleCsv(inputPathMultiple);
            for(CsvFilePath file : importedFiles) {
                Files.writeString(outputPathMultiple, "===" + file.filePath().getFileName() + "====\n",
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                reportExportService.writeReport(outputPathMultiple, analyticsService.buildReportData(file.importResult()));

            }
        } catch (IOException|RuntimeException e) {
            log.error("Exception occurred:", e);
        }
    }
}

