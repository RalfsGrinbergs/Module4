package lv.bootcamp.shelter.service;

import lombok.extern.slf4j.Slf4j;
import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.service.data.ImportResult;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Slf4j
public class CsvImportService {
    public ImportResult importAnimals(Path inputPath) {
        List<Animal> allAnimals = new ArrayList<>();
        List<Integer> invalidRowNumbers = new ArrayList<>();
        int skippedRows = 0;
        int lineNumber = 0;
        log.info("Starting import from {}", inputPath);
        boolean exists = Files.exists(inputPath);
        if (exists) {
            try (BufferedReader br = Files.newBufferedReader(inputPath, StandardCharsets.UTF_8)) {
                br.readLine();
                String line;
                while ((line = br.readLine()) != null) {
                    lineNumber++;
                    try {
                        String[] parts = line.split(",", -1);
                        if (parts.length < 5) {
                            log.warn("Skipped malformed row {}", line);
                            invalidRowNumbers.add(lineNumber);
                            continue;
                        }

                        String name = parts[0].trim();
                        if (name.isBlank()) {
                            log.warn("Name is blank, skipped for: {}", line);
                            skippedRows++;
                            invalidRowNumbers.add(lineNumber);
                            continue;
                        }

                        String species = parts[1].trim();
                        if (species.isBlank()) {
                            log.warn("Species is blank, skipped for: {}", line);
                            skippedRows++;
                            invalidRowNumbers.add(lineNumber);
                            continue;
                        }
                        Integer age = null;
                        if (!parts[2].trim().isEmpty()) {
                            age = Integer.parseInt(parts[2].trim());
                        }
                        boolean vaccinated = Boolean.parseBoolean(parts[3].trim());
                        LocalDate intakeDate;
                        intakeDate = LocalDate.parse(parts[4].trim(), DateTimeFormatter.ofPattern("dd.MM.yyyy"));
                        Animal animal = new Animal(name, species, age, vaccinated, intakeDate);
                        allAnimals.add(animal);
                        log.info("Animal {}, is added", name);
                    } catch (NumberFormatException e) {
                        log.warn("age is not number, skipped for: {}", line);
                        invalidRowNumbers.add(lineNumber);
                        skippedRows++;
                    } catch (DateTimeParseException e) {
                        log.warn("Incorrect date format for: {}", line);
                        invalidRowNumbers.add(lineNumber);
                        skippedRows++;
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to read from file: " + inputPath, e);
            }
        }
        return new ImportResult(allAnimals, skippedRows, invalidRowNumbers);
    }
    public ImportResult importMultipleCsv(Path inputDirection) {
        int skippedRowsMultiple = 0;
        List<Integer> invalidRowNumbersMultiple = new ArrayList<>();
        ArrayList<Animal> multipleDirectoryAnimals = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(inputDirection)) {
            paths.filter(p -> p.toString().endsWith(".csv"))
                    .forEach(path -> {
                        ImportResult result = importAnimals(path);
                        multipleDirectoryAnimals.addAll(result.allAnimals());
                    });

        } catch (IOException e) {
            log.error("Failed to read directory/files: ", e);
            throw new RuntimeException(e);
        }
        return new ImportResult(multipleDirectoryAnimals, skippedRowsMultiple, invalidRowNumbersMultiple);
    }
}
