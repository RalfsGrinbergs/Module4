package lv.bootcamp.shelter;

import lombok.extern.slf4j.Slf4j;
import lv.bootcamp.shelter.service.CsvImportService;
import lv.bootcamp.shelter.service.data.CsvFilePath;
import lv.bootcamp.shelter.service.data.ImportResult;
import lv.bootcamp.shelter.service.ReportExportService;
import lv.bootcamp.shelter.service.ShelterAnalyticsService;
import lv.bootcamp.shelter.service.data.ShelterReportData;

import java.nio.file.Path;
import java.util.List;

@Slf4j
public class ShelterCsvApplication {

    public static void main(String[] args) {
        try {
           Path dataDir = Path.of("src", "main", "resources", "data");
           Path inputPath = dataDir.resolve("intake.csv");
           Path singleDir = Path.of("output", "single");
           Path multipleDir = Path.of("output", "multiple");
            CsvImportService importService = new CsvImportService();
            ShelterAnalyticsService analyticsService = new ShelterAnalyticsService();
            ReportExportService reportExportService = new ReportExportService();
            ImportResult importResult = importService.importAnimals(inputPath);
            ShelterReportData reportData = analyticsService.buildReportData(importResult);
            reportExportService.writeReport(singleDir,inputPath,reportData);
            reportExportService.writeJsonReport(singleDir,inputPath, reportData);
            List<CsvFilePath> importedFiles = importService.importMultipleCsv(dataDir);
            for(CsvFilePath file : importedFiles) {
                ShelterReportData data = analyticsService.buildReportData(file.importResult());
                reportExportService.writeReport(multipleDir, file.filePath(), data);
            }
        } catch (RuntimeException e) {
            log.error("Exception occurred:", e);
        }
    }
}

