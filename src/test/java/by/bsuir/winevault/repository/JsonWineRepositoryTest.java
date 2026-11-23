package by.bsuir.winevault.repository;

import by.bsuir.winevault.model.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonWineRepositoryTest {

    @TempDir
    Path tempDir;

    private Path jsonFile;
    private JsonWineRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        jsonFile = tempDir.resolve("test_wine_catalog.json");
        repository = new JsonWineRepositoryImpl(jsonFile);
    }

    @Test
    @DisplayName("Атомарная запись и чтение каталога из JSON-файла")
    void testAtomicSaveAndReload() throws IOException {
        WineItem wine = new WineItem("Chateau Margaux", "Cabernet Sauvignon", 2018, "Bordeaux",
                WineType.RED, SweetnessLevel.DRY, 13.5);
        wine.setLocation(new CellarLocation("Zone A", 1, 2, 3));

        repository.save(wine);

        assertThat(Files.exists(jsonFile)).isTrue();
        assertThat(Files.size(jsonFile)).isGreaterThan(50);

        // Пересоздаем репозиторий с того же файла (имитация перезапуска системы)
        JsonWineRepositoryImpl newInstance = new JsonWineRepositoryImpl(jsonFile);
        Optional<WineItem> loaded = newInstance.findById(wine.getId());

        assertThat(loaded).isPresent();
        assertThat(loaded.get().getName()).isEqualTo("Chateau Margaux");
        assertThat(loaded.get().getLocation().toCoordinateString()).isEqualTo("Zone A-S1-R2-P3");
    }

    @Test
    @DisplayName("Удаление бутылки из каталога персистится в файл")
    void testDeletePersisted() {
        WineItem wine = new WineItem("Pinot Noir", "Pinot Noir", 2020, "Burgundy",
                WineType.RED, SweetnessLevel.DRY, 13.0);
        repository.save(wine);

        assertThat(repository.findAll()).hasSize(1);

        repository.deleteById(wine.getId());

        assertThat(repository.findAll()).isEmpty();

        // Проверяем с диска
        JsonWineRepositoryImpl reloaded = new JsonWineRepositoryImpl(jsonFile);
        assertThat(reloaded.findAll()).isEmpty();
    }
}
