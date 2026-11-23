package by.bsuir.winevault.service;

import by.bsuir.winevault.model.*;
import by.bsuir.winevault.repository.WineRepository;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Фасадный сервисный слой управления винной коллекцией и жизненным циклом.
 */
public class WineService {

    private final WineRepository repository;
    private final AgingCalculator agingCalculator;

    public WineService(WineRepository repository, AgingCalculator agingCalculator) {
        this.repository = Objects.requireNonNull(repository, "WineRepository cannot be null");
        this.agingCalculator = Objects.requireNonNull(agingCalculator, "AgingCalculator cannot be null");
    }

    /**
     * Прецедент UC-01 + UC-02: Регистрация нового вина, расчет выдержки и сохранение.
     */
    public WineItem registerWine(WineItem wine) {
        Objects.requireNonNull(wine, "Wine item cannot be null");

        // Расчет плато зрелости
        AgingCalculator.DrinkingWindow window = agingCalculator.calculateDrinkingWindow(wine);
        wine.setPeakStartDate(window.getPeakStartDate());
        wine.setPeakEndDate(window.getPeakEndDate());

        // Первичная оценка статуса выдержки
        if (wine.getLocation() != null) {
            BottleStatus calculatedStatus = agingCalculator.evaluateAgingStatus(wine, LocalDate.now());
            wine.setStatus(calculatedStatus);
        } else {
            wine.setStatus(BottleStatus.PURCHASED);
        }

        return repository.save(wine);
    }

    /**
     * Назначение ячейки погреба для купленной бутылки.
     */
    public WineItem assignLocation(UUID bottleId, CellarLocation newLocation) {
        WineItem wine = repository.findById(bottleId)
                .orElseThrow(() -> new NoSuchElementException("Wine bottle not found: " + bottleId));

        wine.setLocation(newLocation);
        BottleStatus currentStatus = agingCalculator.evaluateAgingStatus(wine, LocalDate.now());
        wine.setStatus(currentStatus);

        return repository.save(wine);
    }

    /**
     * Прецедент UC-05: Фиксация распития бутылки с дегустационной заметкой.
     */
    public WineItem consumeWine(UUID bottleId, TastingNote note) {
        WineItem wine = repository.findById(bottleId)
                .orElseThrow(() -> new NoSuchElementException("Wine bottle not found: " + bottleId));

        wine.setStatus(BottleStatus.CONSUMED);
        wine.setDateConsumed(LocalDate.now());
        wine.setLocation(null); // Освобождение ячейки в погребе
        if (note != null) {
            wine.setTastingNote(note);
        }

        return repository.save(wine);
    }

    /**
     * Прецедент UC-03: Периодический мониторинг сроков выдержки (триггер clockTick).
     */
    public int refreshAllAgingStatuses(LocalDate referenceDate) {
        List<WineItem> allWines = repository.findAll();
        int updatedCount = 0;

        for (WineItem wine : allWines) {
            if (wine.getStatus() == BottleStatus.AGING || wine.getStatus() == BottleStatus.AT_PEAK || wine.getStatus() == BottleStatus.OVERDUE) {
                BottleStatus newStatus = agingCalculator.evaluateAgingStatus(wine, referenceDate);
                if (newStatus != wine.getStatus()) {
                    wine.setStatus(newStatus);
                    repository.save(wine);
                    updatedCount++;
                }
            }
        }
        return updatedCount;
    }

    /**
     * Прецедент UC-04: Быстрый фильтр вин на пике зрелости.
     */
    public List<WineItem> findWinesAtPeak(LocalDate referenceDate) {
        return repository.findAll().stream()
                .filter(w -> w.getStatus() != BottleStatus.CONSUMED && w.getStatus() != BottleStatus.ARCHIVED)
                .filter(w -> w.isAtPeak(referenceDate))
                .sorted(Comparator.comparing(WineItem::getPeakEndDate))
                .collect(Collectors.toList());
    }

    /**
     * Поиск вин по подстроке наименования, сорту или региону.
     */
    public List<WineItem> searchWines(String query) {
        if (query == null || query.trim().isEmpty()) {
            return repository.findAll();
        }
        String q = query.trim().toLowerCase();
        return repository.findAll().stream()
                .filter(w -> (w.getName() != null && w.getName().toLowerCase().contains(q)) ||
                             (w.getGrapeVariety() != null && w.getGrapeVariety().toLowerCase().contains(q)) ||
                             (w.getRegion() != null && w.getRegion().toLowerCase().contains(q)))
                .collect(Collectors.toList());
    }

    public List<WineItem> getAllBottles() {
        return repository.findAll();
    }

    public Optional<WineItem> getBottleById(UUID id) {
        return repository.findById(id);
    }

    public void removeBottle(UUID id) {
        repository.deleteById(id);
    }
}
