package by.bsuir.winevault.service;

import by.bsuir.winevault.model.BottleStatus;
import by.bsuir.winevault.model.WineItem;
import by.bsuir.winevault.model.WineType;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Расчетный компонент сортовой зрелости и окон потребления (Drinking Window).
 * Реализует математическую модель созревания по ГОСТ 19.701-90 (SDD раздел 3.5).
 */
public class AgingCalculator {

    public static class DrinkingWindow {
        private final LocalDate peakStartDate;
        private final LocalDate peakEndDate;

        public DrinkingWindow(LocalDate peakStartDate, LocalDate peakEndDate) {
            this.peakStartDate = peakStartDate;
            this.peakEndDate = peakEndDate;
        }

        public LocalDate getPeakStartDate() {
            return peakStartDate;
        }

        public LocalDate getPeakEndDate() {
            return peakEndDate;
        }
    }

    /**
     * Расчет оптимального плато выдержки на основе типа вина и года сбора урожая.
     */
    public DrinkingWindow calculateDrinkingWindow(WineItem wine) {
        int harvestYear = wine.getVintageYear();
        LocalDate harvestDate = LocalDate.of(harvestYear, 9, 1); // Стандартное окончание сбора урожая

        int yearsToPeakStart;
        int yearsToPeakEnd;

        if (wine.getType() == WineType.RED) {
            // Красные коллекционные вина требуют более длительного старения
            yearsToPeakStart = 5;
            yearsToPeakEnd = 12;
        } else if (wine.getType() == WineType.WHITE) {
            // Белые вина достигают гармонии раньше
            yearsToPeakStart = 2;
            yearsToPeakEnd = 5;
        } else if (wine.getType() == WineType.FORTIFIED || wine.getType() == WineType.DESSERT) {
            // Крепленые и десертные вина обладают колоссальным потенциалом старения
            yearsToPeakStart = 8;
            yearsToPeakEnd = 25;
        } else if (wine.getType() == WineType.SPARKLING) {
            // Игристые вина
            yearsToPeakStart = 1;
            yearsToPeakEnd = 4;
        } else {
            // Розовые и столовые вина
            yearsToPeakStart = 1;
            yearsToPeakEnd = 3;
        }

        LocalDate peakStart = harvestDate.plusYears(yearsToPeakStart);
        LocalDate peakEnd = harvestDate.plusYears(yearsToPeakEnd);

        return new DrinkingWindow(peakStart, peakEnd);
    }

    /**
     * Расчет процента созревания P = (Tcur - Tharvest) / (Tpeak - Tharvest) * 100%
     */
    public double calculateMaturityProgress(WineItem wine, LocalDate referenceDate) {
        LocalDate harvestDate = LocalDate.of(wine.getVintageYear(), 9, 1);
        DrinkingWindow window = calculateDrinkingWindow(wine);

        long totalDaysToPeak = ChronoUnit.DAYS.between(harvestDate, window.getPeakStartDate());
        long elapsedDays = ChronoUnit.DAYS.between(harvestDate, referenceDate);

        if (totalDaysToPeak <= 0) return 100.0;
        return (double) elapsedDays / (double) totalDaysToPeak * 100.0;
    }

    /**
     * Оценка формального статуса зрелости по временной шкале:
     * P < 85%: AGING
     * 85% <= P <= 115%: AT_PEAK
     * P > 115%: OVERDUE
     */
    public BottleStatus evaluateAgingStatus(WineItem wine, LocalDate referenceDate) {
        DrinkingWindow window = calculateDrinkingWindow(wine);

        if (referenceDate.isBefore(window.getPeakStartDate())) {
            return BottleStatus.AGING;
        } else if (!referenceDate.isAfter(window.getPeakEndDate())) {
            return BottleStatus.AT_PEAK;
        } else {
            return BottleStatus.OVERDUE;
        }
    }
}
