package by.bsuir.winevault.service;

import by.bsuir.winevault.model.BottleStatus;
import by.bsuir.winevault.model.SweetnessLevel;
import by.bsuir.winevault.model.WineItem;
import by.bsuir.winevault.model.WineType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class AgingCalculatorTest {

    private AgingCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new AgingCalculator();
    }

    @Test
    @DisplayName("Красное вино урожая 2018 года должно достичь пика через 5-12 лет")
    void testRedWineDrinkingWindow() {
        WineItem bordeaux = new WineItem("Chateau Margaux", "Cabernet Sauvignon", 2018, "Bordeaux",
                WineType.RED, SweetnessLevel.DRY, 13.5);

        AgingCalculator.DrinkingWindow window = calculator.calculateDrinkingWindow(bordeaux);

        assertThat(window.getPeakStartDate()).isEqualTo(LocalDate.of(2023, 9, 1));
        assertThat(window.getPeakEndDate()).isEqualTo(LocalDate.of(2030, 9, 1));
    }

    @Test
    @DisplayName("Оценка статуса зрелости: ДО пика -> AGING, НА пике -> AT_PEAK, ПОСЛЕ пика -> OVERDUE")
    void testAgingStatusProgression() {
        WineItem wine = new WineItem("Test Barolo", "Nebbiolo", 2015, "Piedmont",
                WineType.RED, SweetnessLevel.DRY, 14.0);
        // Peak is 2020-09-01 to 2027-09-01

        // In 2018 -> AGING
        BottleStatus status2018 = calculator.evaluateAgingStatus(wine, LocalDate.of(2018, 5, 1));
        assertThat(status2018).isEqualTo(BottleStatus.AGING);

        // In 2024 -> AT_PEAK
        BottleStatus status2024 = calculator.evaluateAgingStatus(wine, LocalDate.of(2024, 6, 1));
        assertThat(status2024).isEqualTo(BottleStatus.AT_PEAK);

        // In 2035 -> OVERDUE
        BottleStatus status2035 = calculator.evaluateAgingStatus(wine, LocalDate.of(2035, 1, 1));
        assertThat(status2035).isEqualTo(BottleStatus.OVERDUE);
    }
}
