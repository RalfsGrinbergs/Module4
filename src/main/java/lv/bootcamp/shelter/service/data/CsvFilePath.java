package lv.bootcamp.shelter.service.data;

import java.nio.file.Path;

public record CsvFilePath(
        Path filePath,
        ImportResult importResult
) {
}
