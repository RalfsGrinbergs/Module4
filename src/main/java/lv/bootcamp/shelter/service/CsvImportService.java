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

@Slf4j
public class CsvImportService {

    public ImportResult importAnimals(Path inputPath) {
        log.info("Starting import from {}", inputPath);

        List<Animal> allAnimals = new ArrayList<>();
        boolean exists = Files.exists(inputPath);
        int skippedRows = 0;
        if (exists) {
            try (BufferedReader br = Files.newBufferedReader(inputPath, StandardCharsets.UTF_8)) {
                br.readLine();
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(",", -1);
                    if (parts.length < 5) {
                        log.warn("Skipped malformed row {}", line);
                        continue;
                    }

                    String name;
                    if (parts[0].trim().isBlank()) {
                        log.warn("Name is blank, skipped for: {}", line);
                        skippedRows++;
                        continue;
                    }
                    name = parts[0].trim();

                    String species;
                    if (parts[1].trim().isBlank()) {
                        log.warn("Species is blank, skipped for: {}", line);
                        skippedRows++;
                        continue;
                    }
                    species = parts[1].trim();

                    Integer age;
                    try {
                        if (parts[2].trim().isBlank()) {
                            age = null;
                        } else {
                            age = Integer.parseInt(parts[2].trim());
                        }
                    } catch (NumberFormatException e) {
                        log.warn("age is not number, skipped for: {}", line);
                        skippedRows++;
                        continue;
                    }

                    boolean vaccinated = Boolean.parseBoolean(parts[3].trim());

                    LocalDate intakeDate;
                    try {
                        intakeDate = LocalDate.parse(parts[4].trim(),
                                DateTimeFormatter.ofPattern("dd.MM.yyyy"));
                    } catch (DateTimeParseException e) {
                        log.warn("Incorrect date format for: {}", line);
                        skippedRows++;
                        continue;
                    }

                    Animal animal = new Animal(name, species, age, vaccinated, intakeDate);
                    allAnimals.add(animal);
                    log.info("Animal {}, is added", name);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return new ImportResult(allAnimals, skippedRows);
    }
}
