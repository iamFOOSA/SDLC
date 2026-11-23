package by.bsuir.winevault.repository;

import by.bsuir.winevault.model.CellarLocation;

/**
 * Исключение коллизии размещения бутылки в уже занятой ячейке хранилища.
 */
public class CellCollisionException extends RuntimeException {
    private final CellarLocation location;

    public CellCollisionException(CellarLocation location) {
        super(String.format("Cellar location %s is already occupied by another active bottle", location.toCoordinateString()));
        this.location = location;
    }

    public CellarLocation getLocation() {
        return location;
    }
}
