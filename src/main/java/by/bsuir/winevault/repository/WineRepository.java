package by.bsuir.winevault.repository;

import by.bsuir.winevault.model.CellarLocation;
import by.bsuir.winevault.model.WineItem;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Интерфейс абстракции персистентного слоя каталога вин.
 */
public interface WineRepository {

    List<WineItem> findAll();

    Optional<WineItem> findById(UUID id);

    WineItem save(WineItem item);

    void deleteById(UUID id);

    boolean isLocationOccupied(CellarLocation location, UUID excludeBottleId);

    void saveAll(List<WineItem> items);
}
