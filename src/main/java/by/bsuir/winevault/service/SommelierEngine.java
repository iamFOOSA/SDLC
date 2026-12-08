package by.bsuir.winevault.service;

import by.bsuir.winevault.model.BottleStatus;
import by.bsuir.winevault.model.SweetnessLevel;
import by.bsuir.winevault.model.WineItem;
import by.bsuir.winevault.model.WineType;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Движок виртуального сомелье для подбора оптимального вина к блюду из доступного погреба.
 */
public class SommelierEngine {

    /**
     * Подбирает доступные в погребе вина к указанной категории блюда,
     * сортируя по индексу совместимости и статусу зрелости.
     */
    public List<PairingResult> findPairings(FoodCategory food, List<WineItem> cellar) {
        Objects.requireNonNull(food, "FoodCategory cannot be null");
        Objects.requireNonNull(cellar, "Cellar list cannot be null");

        return cellar.stream()
                .filter(w -> w.getStatus() != BottleStatus.CONSUMED && w.getStatus() != BottleStatus.ARCHIVED)
                .map(w -> evaluatePairing(w, food))
                .filter(r -> r.getCompatibilityScore() >= 50)
                .sorted(Comparator.comparingInt(PairingResult::getCompatibilityScore).reversed())
                .collect(Collectors.toList());
    }

    private PairingResult evaluatePairing(WineItem wine, FoodCategory food) {
        int score = 30;
        String reason = "Базовое сочетание";

        WineType type = wine.getType();
        SweetnessLevel sweetness = wine.getSweetness();

        switch (food) {
            case RED_MEAT -> {
                if (type == WineType.RED && sweetness == SweetnessLevel.DRY) {
                    score = 90;
                    reason = "Идеальный танинный баланс к красному мясу";
                } else if (type == WineType.RED) {
                    score = 75;
                    reason = "Хорошая плотность для мясных блюд";
                }
            }
            case SEAFOOD -> {
                if ((type == WineType.WHITE || type == WineType.SPARKLING) && sweetness == SweetnessLevel.DRY) {
                    score = 92;
                    reason = "Высокая кислотность и свежесть подчеркивают морепродукты";
                } else if (type == WineType.ROSE) {
                    score = 70;
                    reason = "Легкое гастрономическое сопровождение";
                }
            }
            case POULTRY -> {
                if (type == WineType.WHITE || type == WineType.ROSE) {
                    score = 85;
                    reason = "Гармоничная структура для блюд из птицы";
                } else if (type == WineType.RED && wine.getAlcoholPercentage() <= 13.5) {
                    score = 78;
                    reason = "Элегантное красное средней тельности";
                }
            }
            case CHEESE -> {
                if (type == WineType.FORTIFIED || type == WineType.RED) {
                    score = 88;
                    reason = "Насыщенный букет уравновешивает выдержанные сыры";
                } else if (type == WineType.WHITE && sweetness != SweetnessLevel.DRY) {
                    score = 82;
                    reason = "Контраст сладости и пикантности сыра";
                }
            }
            case DESSERT -> {
                if (type == WineType.DESSERT || sweetness == SweetnessLevel.SWEET || sweetness == SweetnessLevel.SEMI_SWEET) {
                    score = 95;
                    reason = "Сладость вина соответствует десерту";
                } else if (type == WineType.SPARKLING) {
                    score = 75;
                    reason = "Освежающее завершение трапезы";
                }
            }
        }

        if (wine.getStatus() == BottleStatus.AT_PEAK) {
            score = Math.min(100, score + 8);
            reason += " (на пике зрелости!)";
        } else if (wine.getStatus() == BottleStatus.OVERDUE) {
            score = Math.min(100, score + 5);
            reason += " (рекомендуется открыть в первую очередь)";
        }

        return new PairingResult(wine, score, reason);
    }
}
