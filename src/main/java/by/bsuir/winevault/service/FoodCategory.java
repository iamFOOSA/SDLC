package by.bsuir.winevault.service;

/**
 * Категория гастрономических блюд для подбора винного сопровождения (SommelierEngine).
 */
public enum FoodCategory {
    RED_MEAT("Красное мясо и дичь"),
    POULTRY("Птица"),
    SEAFOOD("Рыба и морепродукты"),
    CHEESE("Выдержанные сыры"),
    DESSERT("Десерты и фрукты");

    private final String displayName;

    FoodCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
