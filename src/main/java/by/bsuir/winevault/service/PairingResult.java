package by.bsuir.winevault.service;

import by.bsuir.winevault.model.WineItem;
import java.util.Objects;

/**
 * Результат подбора гастрономической пары «Вино — Блюдо».
 */
public class PairingResult {
    private final WineItem wine;
    private final int compatibilityScore;
    private final String recommendation;

    public PairingResult(WineItem wine, int compatibilityScore, String recommendation) {
        this.wine = Objects.requireNonNull(wine, "Wine cannot be null");
        this.compatibilityScore = Math.max(0, Math.min(100, compatibilityScore));
        this.recommendation = Objects.requireNonNull(recommendation, "Recommendation cannot be null");
    }

    public WineItem getWine() {
        return wine;
    }

    public int getCompatibilityScore() {
        return compatibilityScore;
    }

    public String getRecommendation() {
        return recommendation;
    }
}
