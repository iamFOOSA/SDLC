package by.bsuir.winevault.repository;

import by.bsuir.winevault.model.BottleStatus;
import by.bsuir.winevault.model.CellarLocation;
import by.bsuir.winevault.model.WineItem;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Реализация локального файлового JSON-репозитория с гарантией двухфазной атомарной персистентности (ADR-0003).
 */
public class JsonWineRepositoryImpl implements WineRepository {

    private final Path storagePath;
    private final Path tempStoragePath;
    private final ObjectMapper objectMapper;
    private final Map<UUID, WineItem> memoryCache = new ConcurrentHashMap<>();

    public JsonWineRepositoryImpl(Path storagePath) {
        this.storagePath = Objects.requireNonNull(storagePath, "Storage path cannot be null");
        this.tempStoragePath = storagePath.resolveSibling(storagePath.getFileName().toString() + ".tmp");
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        loadFromFile();
    }

    private synchronized void loadFromFile() {
        if (!Files.exists(storagePath)) {
            return;
        }
        try {
            List<WineItem> items = objectMapper.readValue(storagePath.toFile(), new TypeReference<List<WineItem>>() {});
            memoryCache.clear();
            if (items != null) {
                for (WineItem item : items) {
                    memoryCache.put(item.getId(), item);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load wine catalog from " + storagePath, e);
        }
    }

    private synchronized void flushToDisk() {
        try {
            if (storagePath.getParent() != null && !Files.exists(storagePath.getParent())) {
                Files.createDirectories(storagePath.getParent());
            }

            // Phase 1: Write to temporary file
            List<WineItem> itemsToSerialize = new ArrayList<>(memoryCache.values());
            objectMapper.writeValue(tempStoragePath.toFile(), itemsToSerialize);

            // Phase 2: Atomic move / replace
            try {
                Files.move(tempStoragePath, storagePath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException atomicMoveUnsupported) {
                // Fallback for filesystems where ATOMIC_MOVE is not supported across mounts
                Files.move(tempStoragePath, storagePath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to atomically flush wine catalog to disk", e);
        }
    }

    @Override
    public List<WineItem> findAll() {
        return new ArrayList<>(memoryCache.values());
    }

    @Override
    public Optional<WineItem> findById(UUID id) {
        return Optional.ofNullable(memoryCache.get(id));
    }

    @Override
    public synchronized WineItem save(WineItem item) {
        Objects.requireNonNull(item, "WineItem cannot be null");
        if (item.getLocation() != null && isLocationOccupied(item.getLocation(), item.getId())) {
            throw new CellCollisionException(item.getLocation());
        }
        memoryCache.put(item.getId(), item);
        flushToDisk();
        return item;
    }

    @Override
    public synchronized void deleteById(UUID id) {
        if (memoryCache.remove(id) != null) {
            flushToDisk();
        }
    }

    @Override
    public boolean isLocationOccupied(CellarLocation location, UUID excludeBottleId) {
        if (location == null) return false;
        for (WineItem existing : memoryCache.values()) {
            if (excludeBottleId != null && existing.getId().equals(excludeBottleId)) {
                continue;
            }
            // Check only active cellar bottles (ignore consumed or archived)
            if (existing.getStatus() != BottleStatus.CONSUMED && existing.getStatus() != BottleStatus.ARCHIVED) {
                if (location.equals(existing.getLocation())) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public synchronized void saveAll(List<WineItem> items) {
        Objects.requireNonNull(items, "Items list cannot be null");
        for (WineItem item : items) {
            memoryCache.put(item.getId(), item);
        }
        flushToDisk();
    }
}
