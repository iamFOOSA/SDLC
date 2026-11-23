package by.bsuir.winevault.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Доменная сущность винного экземпляра (бутылки).
 */
public class WineItem {
    private UUID id;
    private String name;
    private String grapeVariety;
    private int vintageYear;
    private String region;
    private WineType type;
    private SweetnessLevel sweetness;
    private double alcoholPercentage;
    private CellarLocation location;
    private BottleStatus status;
    private LocalDate peakStartDate;
    private LocalDate peakEndDate;
    private LocalDate dateAdded;
    private LocalDate dateConsumed;
    private TastingNote tastingNote;

    public WineItem() {
        this.id = UUID.randomUUID();
        this.status = BottleStatus.PURCHASED;
        this.dateAdded = LocalDate.now();
    }

    public WineItem(String name, String grapeVariety, int vintageYear, String region,
                    WineType type, SweetnessLevel sweetness, double alcoholPercentage) {
        this();
        setName(name);
        setVintageYear(vintageYear);
        setAlcoholPercentage(alcoholPercentage);
        this.grapeVariety = Objects.requireNonNull(grapeVariety, "Grape variety cannot be null");
        this.region = Objects.requireNonNull(region, "Region cannot be null");
        this.type = Objects.requireNonNull(type, "Wine type cannot be null");
        this.sweetness = Objects.requireNonNull(sweetness, "Sweetness level cannot be null");
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Wine name cannot be empty");
        }
        this.name = name.trim();
    }

    public String getGrapeVariety() {
        return grapeVariety;
    }

    public void setGrapeVariety(String grapeVariety) {
        this.grapeVariety = grapeVariety;
    }

    public int getVintageYear() {
        return vintageYear;
    }

    public void setVintageYear(int vintageYear) {
        int currentYear = LocalDate.now().getYear();
        if (vintageYear < 1800 || vintageYear > currentYear) {
            throw new IllegalArgumentException("Vintage year must be between 1800 and " + currentYear);
        }
        this.vintageYear = vintageYear;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public WineType getType() {
        return type;
    }

    public void setType(WineType type) {
        this.type = type;
    }

    public SweetnessLevel getSweetness() {
        return sweetness;
    }

    public void setSweetness(SweetnessLevel sweetness) {
        this.sweetness = sweetness;
    }

    public double getAlcoholPercentage() {
        return alcoholPercentage;
    }

    public void setAlcoholPercentage(double alcoholPercentage) {
        if (alcoholPercentage < 0.0 || alcoholPercentage > 25.0) {
            throw new IllegalArgumentException("Alcohol percentage must be between 0.0 and 25.0 %");
        }
        this.alcoholPercentage = alcoholPercentage;
    }

    public CellarLocation getLocation() {
        return location;
    }

    public void setLocation(CellarLocation location) {
        this.location = location;
        if (location != null && this.status == BottleStatus.PURCHASED) {
            this.status = BottleStatus.CELLAR_PLACED;
        }
    }

    public BottleStatus getStatus() {
        return status;
    }

    public void setStatus(BottleStatus status) {
        this.status = Objects.requireNonNull(status, "Status cannot be null");
    }

    public LocalDate getPeakStartDate() {
        return peakStartDate;
    }

    public void setPeakStartDate(LocalDate peakStartDate) {
        this.peakStartDate = peakStartDate;
    }

    public LocalDate getPeakEndDate() {
        return peakEndDate;
    }

    public void setPeakEndDate(LocalDate peakEndDate) {
        this.peakEndDate = peakEndDate;
    }

    public LocalDate getDateAdded() {
        return dateAdded;
    }

    public void setDateAdded(LocalDate dateAdded) {
        this.dateAdded = dateAdded;
    }

    public LocalDate getDateConsumed() {
        return dateConsumed;
    }

    public void setDateConsumed(LocalDate dateConsumed) {
        this.dateConsumed = dateConsumed;
    }

    public TastingNote getTastingNote() {
        return tastingNote;
    }

    public void setTastingNote(TastingNote tastingNote) {
        this.tastingNote = tastingNote;
    }

    public boolean isAtPeak(LocalDate referenceDate) {
        if (peakStartDate == null || peakEndDate == null) return false;
        return !referenceDate.isBefore(peakStartDate) && !referenceDate.isAfter(peakEndDate);
    }

    public boolean isOverdue(LocalDate referenceDate) {
        if (peakEndDate == null) return false;
        return referenceDate.isAfter(peakEndDate);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WineItem wineItem = (WineItem) o;
        return Objects.equals(id, wineItem.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
