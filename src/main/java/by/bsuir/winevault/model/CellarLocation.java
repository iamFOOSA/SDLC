package by.bsuir.winevault.model;

import java.util.Objects;

/**
 * Координатный адрес физического размещения бутылки в винном хранилище.
 */
public class CellarLocation {
    private String zone;     // Сектор или шкаф (например "Zone A", "Cabinet 1")
    private int shelf;       // Номер полки
    private int row;         // Номер ряда на полке
    private int position;    // Номер посадочной ячейки

    public CellarLocation() {
    }

    public CellarLocation(String zone, int shelf, int row, int position) {
        if (shelf < 1 || row < 1 || position < 1) {
            throw new IllegalArgumentException("Shelf, row, and position must be positive integers");
        }
        this.zone = Objects.requireNonNull(zone, "Zone cannot be null");
        this.shelf = shelf;
        this.row = row;
        this.position = position;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public int getShelf() {
        return shelf;
    }

    public void setShelf(int shelf) {
        this.shelf = shelf;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public String toCoordinateString() {
        return String.format("%s-S%d-R%d-P%d", zone, shelf, row, position);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CellarLocation that = (CellarLocation) o;
        return shelf == that.shelf && row == that.row && position == that.position && Objects.equals(zone, that.zone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(zone, shelf, row, position);
    }

    @Override
    public String toString() {
        return toCoordinateString();
    }
}
