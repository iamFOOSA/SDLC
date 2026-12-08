package by.bsuir.winevault.service;

import by.bsuir.winevault.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SommelierAndCsvTest {

    private SommelierEngine sommelierEngine;
    private WineCsvExporter csvExporter;

    @BeforeEach
    void setUp() {
        sommelierEngine = new SommelierEngine();
        csvExporter = new WineCsvExporter();
    }

    @Test
    @DisplayName("Подбор красного сухого вина на пике зрелости к красному мясу")
    void testSommelierPairingRedMeat() {
        WineItem bordeaux = new WineItem("Margaux", "Cabernet Sauvignon", 2016, "Bordeaux",
                WineType.RED, SweetnessLevel.DRY, 13.5);
        bordeaux.setStatus(BottleStatus.AT_PEAK);

        WineItem riesling = new WineItem("Mosel Riesling", "Riesling", 2022, "Mosel",
                WineType.WHITE, SweetnessLevel.DRY, 11.5);
        riesling.setStatus(BottleStatus.AGING);

        List<PairingResult> pairings = sommelierEngine.findPairings(FoodCategory.RED_MEAT, List.of(bordeaux, riesling));

        assertThat(pairings).hasSize(1);
        assertThat(pairings.get(0).getWine().getName()).isEqualTo("Margaux");
        assertThat(pairings.get(0).getCompatibilityScore()).isEqualTo(98);
    }

    @Test
    @DisplayName("Экспорт каталога в CSV с UTF-8 BOM")
    void testCsvExportWithBom(@TempDir Path tempDir) throws IOException {
        WineItem wine = new WineItem("Barolo", "Nebbiolo", 2017, "Piedmont",
                WineType.RED, SweetnessLevel.DRY, 14.0);
        wine.setLocation(new CellarLocation("A", 1, 2, 3));

        Path csvFile = tempDir.resolve("export.csv");
        csvExporter.exportToCsv(List.of(wine), csvFile);

        assertThat(Files.exists(csvFile)).isTrue();
        String content = Files.readString(csvFile, StandardCharsets.UTF_8);
        assertThat(content).startsWith("\uFEFFID;Наименование;");
        assertThat(content).contains("Barolo;Nebbiolo;2017;Piedmont");
        assertThat(content).contains("A-S1-R2-P3");
    }
}
