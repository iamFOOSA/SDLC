package by.bsuir.winevault.service;

import by.bsuir.winevault.model.WineItem;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * Сервис экспорта винного реестра в формат CSV с поддержкой UTF-8 BOM
 * для корректного открытия в Microsoft Excel.
 */
public class WineCsvExporter {

    private static final String UTF8_BOM = "\uFEFF";

    public void exportToCsv(List<WineItem> wines, Path targetPath) {
        Objects.requireNonNull(wines, "Wines list cannot be null");
        Objects.requireNonNull(targetPath, "Target path cannot be null");

        try {
            if (targetPath.getParent() != null && !Files.exists(targetPath.getParent())) {
                Files.createDirectories(targetPath.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(targetPath, StandardCharsets.UTF_8)) {
                writer.write(UTF8_BOM);
                writer.write("ID;Наименование;Сорт;Винтаж;Регион;Тип;Сахар;Крепость;Статус;Ячейка;Пик с;Пик по");
                writer.newLine();

                for (WineItem w : wines) {
                    String locationStr = w.getLocation() != null ? w.getLocation().toCoordinateString() : "-";
                    String peakStart = w.getPeakStartDate() != null ? w.getPeakStartDate().toString() : "-";
                    String peakEnd = w.getPeakEndDate() != null ? w.getPeakEndDate().toString() : "-";

                    String line = String.join(";",
                            escapeCsv(w.getId().toString()),
                            escapeCsv(w.getName()),
                            escapeCsv(w.getGrapeVariety()),
                            String.valueOf(w.getVintageYear()),
                            escapeCsv(w.getRegion()),
                            w.getType() != null ? w.getType().name() : "-",
                            w.getSweetness() != null ? w.getSweetness().name() : "-",
                            String.format("%.1f", w.getAlcoholPercentage()),
                            w.getStatus() != null ? w.getStatus().name() : "-",
                            escapeCsv(locationStr),
                            peakStart,
                            peakEnd
                    );
                    writer.write(line);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to export wine catalog to CSV: " + targetPath, e);
        }
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(";") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
