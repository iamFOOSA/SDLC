package by.bsuir.winevault.service;

import by.bsuir.winevault.model.*;
import by.bsuir.winevault.repository.CellCollisionException;
import by.bsuir.winevault.repository.WineRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WineServiceTest {

    private WineRepository inMemoryRepository;
    private AgingCalculator calculator;
    private WineService wineService;

    @BeforeEach
    void setUp() {
        inMemoryRepository = new WineRepository() {
            private final Map<UUID, WineItem> map = new HashMap<>();

            @Override
            public List<WineItem> findAll() {
                return new ArrayList<>(map.values());
            }

            @Override
            public Optional<WineItem> findById(UUID id) {
                return Optional.ofNullable(map.get(id));
            }

            @Override
            public WineItem save(WineItem item) {
                if (item.getLocation() != null && isLocationOccupied(item.getLocation(), item.getId())) {
                    throw new CellCollisionException(item.getLocation());
                }
                map.put(item.getId(), item);
                return item;
            }

            @Override
            public void deleteById(UUID id) {
                map.remove(id);
            }

            @Override
            public boolean isLocationOccupied(CellarLocation location, UUID excludeBottleId) {
                return map.values().stream()
                        .filter(w -> excludeBottleId == null || !w.getId().equals(excludeBottleId))
                        .filter(w -> w.getStatus() != BottleStatus.CONSUMED && w.getStatus() != BottleStatus.ARCHIVED)
                        .anyMatch(w -> location.equals(w.getLocation()));
            }

            @Override
            public void saveAll(List<WineItem> items) {
                items.forEach(this::save);
            }
        };

        calculator = new AgingCalculator();
        wineService = new WineService(inMemoryRepository, calculator);
    }

    @Test
    @DisplayName("Успешная регистрация бутылки с расчетом плато зрелости")
    void testRegisterWineSuccess() {
        WineItem wine = new WineItem("Riesling Reserve", "Riesling", 2021, "Mosel",
                WineType.WHITE, SweetnessLevel.DRY, 12.0);

        WineItem registered = wineService.registerWine(wine);

        assertThat(registered.getId()).isNotNull();
        assertThat(registered.getPeakStartDate()).isEqualTo(LocalDate.of(2023, 9, 1));
        assertThat(registered.getPeakEndDate()).isEqualTo(LocalDate.of(2026, 9, 1));
        assertThat(registered.getStatus()).isEqualTo(BottleStatus.PURCHASED);
    }

    @Test
    @DisplayName("Обнаружение коллизии ячеек при назначении одного места двум бутылкам")
    void testCellCollisionDetection() {
        WineItem wine1 = new WineItem("Wine A", "Merlot", 2019, "Bordeaux",
                WineType.RED, SweetnessLevel.DRY, 13.5);
        wine1.setLocation(new CellarLocation("A", 1, 1, 1));
        wineService.registerWine(wine1);

        WineItem wine2 = new WineItem("Wine B", "Pinot Noir", 2020, "Burgundy",
                WineType.RED, SweetnessLevel.DRY, 13.0);
        wine2.setLocation(new CellarLocation("A", 1, 1, 1)); // Та же ячейка!

        assertThatThrownBy(() -> wineService.registerWine(wine2))
                .isInstanceOf(CellCollisionException.class)
                .hasMessageContaining("A-S1-R1-P1");
    }

    @Test
    @DisplayName("Переход в состояние CONSUMED освобождает ячейку погреба")
    void testConsumeWineFreesCell() {
        WineItem wine = new WineItem("Brunello", "Sangiovese", 2016, "Tuscany",
                WineType.RED, SweetnessLevel.DRY, 14.5);
        CellarLocation loc = new CellarLocation("Rack1", 2, 3, 5);
        wine.setLocation(loc);
        wineService.registerWine(wine);

        assertThat(inMemoryRepository.isLocationOccupied(loc, null)).isTrue();

        TastingNote note = new TastingNote(LocalDate.now(), 95, "Black cherry, tobacco", "Silky tannins", "Superb!");
        WineItem consumed = wineService.consumeWine(wine.getId(), note);

        assertThat(consumed.getStatus()).isEqualTo(BottleStatus.CONSUMED);
        assertThat(consumed.getLocation()).isNull();
        assertThat(consumed.getTastingNote()).isNotNull();
        assertThat(consumed.getTastingNote().getScore()).isEqualTo(95);

        // Ячейка теперь свободна
        assertThat(inMemoryRepository.isLocationOccupied(loc, null)).isFalse();
    }
}
