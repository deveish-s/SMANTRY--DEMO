package smantry.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import smantry.model.PantryItem;

/**
 * File-backed repository for PantryItem objects.
 *
 * <p>Persists data as a JSON array in a local file. Implements the Repository
 * design pattern: all data-access logic lives here, keeping services free of
 * persistence concerns.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class PantryRepository {

    private final Map<String, PantryItem> store = new LinkedHashMap<>();
    private final File dataFile;
    private final Gson gson;

    /**
     * Constructs the repository, loading any existing data from dataFile.
     *
     * @param dataFile JSON file for persistence; created on first save if absent
     */
    public PantryRepository(File dataFile) {
        this.dataFile = dataFile;
        this.gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .setPrettyPrinting()
            .create();
        load();
    }

    /** Loads all items from the data file into the in-memory store. */
    private void load() {
        if (!dataFile.exists()) {
            return;
        }
        try (Reader reader = new FileReader(dataFile)) {
            Type listType = new TypeToken<List<PantryItem>>() { }.getType();
            List<PantryItem> items = gson.fromJson(reader, listType);
            if (items != null) {
                items.forEach(item -> store.put(item.getId(), item));
            }
        } catch (IOException e) {
            System.err.println("[PantryRepository] Load error: " + e.getMessage());
        }
    }

    /**
     * Persists the current store to the data file.
     *
     * <p><b>Post-condition:</b> the file reflects the current pantry state.</p>
     */
    public void save() {
        try {
            if (dataFile.getParentFile() != null) {
                dataFile.getParentFile().mkdirs();
            }
            try (Writer writer = new FileWriter(dataFile)) {
                gson.toJson(new ArrayList<>(store.values()), writer);
            }
        } catch (IOException e) {
            System.err.println("[PantryRepository] Save error: " + e.getMessage());
        }
    }

    /**
     * Adds a new pantry item to the store.
     *
     * <p><b>Pre-condition:</b> no item with the same ID exists in the store.</p>
     * <p><b>Post-condition:</b> item is persisted to file.</p>
     *
     * @param item item to add; must not be null
     * @throws IllegalArgumentException if an item with the same ID already exists
     */
    public void add(PantryItem item) {
        Objects.requireNonNull(item);
        if (store.containsKey(item.getId())) {
            throw new IllegalArgumentException(
                "Item ID already exists: " + item.getId()
            );
        }
        store.put(item.getId(), item);
        save();
    }

    /**
     * Replaces an existing item with an updated version.
     *
     * <p><b>Pre-condition:</b> an item with item.getId() must exist in the store.</p>
     * <p><b>Post-condition:</b> updated item is persisted to file.</p>
     *
     * @param item updated item; must not be null
     * @throws NoSuchElementException if the ID is not found
     */
    public void update(PantryItem item) {
        Objects.requireNonNull(item);
        if (!store.containsKey(item.getId())) {
            throw new NoSuchElementException("Item not found: " + item.getId());
        }
        store.put(item.getId(), item);
        save();
    }

    /**
     * Removes an item from the store by ID.
     *
     * <p><b>Pre-condition:</b> an item with the given ID must exist.</p>
     * <p><b>Post-condition:</b> item is removed from file.</p>
     *
     * @param id item ID to remove
     * @throws NoSuchElementException if the ID is not found
     */
    public void remove(String id) {
        if (!store.containsKey(id)) {
            throw new NoSuchElementException("Item not found: " + id);
        }
        store.remove(id);
        save();
    }

    /**
     * Finds an item by its unique ID.
     *
     * @param id item ID to look up
     * @return Optional containing the item, or empty if not found
     */
    public Optional<PantryItem> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    /**
     * Returns all pantry items as an unmodifiable snapshot.
     *
     * @return unmodifiable list of all items
     */
    public List<PantryItem> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(store.values()));
    }

    /**
     * Returns items expiring within the given number of days, sorted earliest first.
     *
     * @param days near-expiry threshold; must be >= 0
     * @return sorted list of near-expiry items
     */
    public List<PantryItem> findNearExpiry(int days) {
        return store.values().stream()
            .filter(item -> item.isNearExpiry(days))
            .sorted(Comparator.comparing(PantryItem::daysUntilExpiry))
            .collect(Collectors.toList());
    }

    /**
     * Returns near-expiry items using the default threshold.
     *
     * @return near-expiry items sorted by earliest expiry
     */
    public List<PantryItem> findNearExpiry() {
        return findNearExpiry(PantryItem.DEFAULT_NEAR_EXPIRY_DAYS);
    }

    /**
     * Finds an item by name using a case-insensitive exact match.
     *
     * @param name item name to search for
     * @return Optional containing the item, or empty if not found
     */
    public Optional<PantryItem> findByName(String name) {
        String lower = name.toLowerCase();
        return store.values().stream()
            .filter(item -> item.getName().toLowerCase().equals(lower))
            .findFirst();
    }

    /**
     * Removes all items with a quantity of exactly zero.
     *
     * <p>Satisfies the constraint that zero-quantity items must not persist
     * for more than 24 hours.</p>
     *
     * @return number of items removed
     */
    public int purgeZeroQuantityItems() {
        List<String> ids = store.values().stream()
            .filter(item -> item.getQuantity() == 0)
            .map(PantryItem::getId)
            .collect(Collectors.toList());
        ids.forEach(store::remove);
        if (!ids.isEmpty()) {
            save();
        }
        return ids.size();
    }

    /**
     * Returns the total number of items in the store.
     *
     * @return item count
     */
    public int count() {
        return store.size();
    }

}
