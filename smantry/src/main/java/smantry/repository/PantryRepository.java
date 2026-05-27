package smantry.repository;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import smantry.model.PantryItem;

import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * File-backed repository for {@link PantryItem} objects.
 *
 * <p>Persists data as a JSON array in a local file. Implements the
 * <em>Repository</em> design pattern: all data-access logic lives here,
 * keeping services free of persistence concerns.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class PantryRepository {

    private final Map<String, PantryItem> store = new LinkedHashMap<>();
    private final File dataFile;
    private final Gson gson;

    /**
     * Constructs the repository, loading any existing data from {@code dataFile}.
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

    // ── Persistence ───────────────────────────────────────────────────────────

    private void load() {
        if (!dataFile.exists()) return;
        try (Reader r = new FileReader(dataFile)) {
            Type t = new TypeToken<List<PantryItem>>(){}.getType();
            List<PantryItem> items = gson.fromJson(r, t);
            if (items != null) items.forEach(i -> store.put(i.getId(), i));
        } catch (IOException e) {
            System.err.println("[PantryRepository] Load error: " + e.getMessage());
        }
    }

    /**
     * Persists the current store to the data file.
     *
     * <p><b>Post-condition:</b> the file contains the current pantry state.</p>
     */
    public void save() {
        try {
            if (dataFile.getParentFile() != null) dataFile.getParentFile().mkdirs();
            try (Writer w = new FileWriter(dataFile)) {
                gson.toJson(new ArrayList<>(store.values()), w);
            }
        } catch (IOException e) {
            System.err.println("[PantryRepository] Save error: " + e.getMessage());
        }
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    /**
     * Adds a new pantry item.
     *
     * <p><b>Pre-condition:</b> no item with the same ID exists.</p>
     *
     * @param item item to add; must not be {@code null}
     * @throws IllegalArgumentException if an item with the same ID already exists
     */
    public void add(PantryItem item) {
        Objects.requireNonNull(item);
        if (store.containsKey(item.getId()))
            throw new IllegalArgumentException("Item ID already exists: " + item.getId());
        store.put(item.getId(), item);
        save();
    }

    /**
     * Replaces an existing item.
     *
     * <p><b>Pre-condition:</b> an item with {@code item.getId()} must exist.</p>
     *
     * @param item updated item; must not be {@code null}
     * @throws NoSuchElementException if the ID is not found
     */
    public void update(PantryItem item) {
        Objects.requireNonNull(item);
        if (!store.containsKey(item.getId()))
            throw new NoSuchElementException("Item not found: " + item.getId());
        store.put(item.getId(), item);
        save();
    }

    /**
     * Removes an item by ID.
     *
     * <p><b>Pre-condition:</b> an item with {@code id} must exist.</p>
     *
     * @param id item ID to remove
     * @throws NoSuchElementException if the ID is not found
     */
    public void remove(String id) {
        if (!store.containsKey(id))
            throw new NoSuchElementException("Item not found: " + id);
        store.remove(id);
        save();
    }

    /**
     * Finds an item by ID.
     *
     * @param id item ID to look up
     * @return {@link Optional} containing the item, or empty if not found
     */
    public Optional<PantryItem> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    /**
     * Returns all pantry items.
     *
     * @return unmodifiable snapshot of all items
     */
    public List<PantryItem> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(store.values()));
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    /**
     * Returns items expiring within {@code days} days, sorted earliest first.
     *
     * @param days near-expiry threshold; must be &ge; 0
     * @return sorted list of near-expiry items
     */
    public List<PantryItem> findNearExpiry(int days) {
        return store.values().stream()
                .filter(i -> i.isNearExpiry(days))
                .sorted(Comparator.comparing(PantryItem::daysUntilExpiry))
                .collect(Collectors.toList());
    }

    /** @return near-expiry items using {@link PantryItem#DEFAULT_NEAR_EXPIRY_DAYS} */
    public List<PantryItem> findNearExpiry() {
        return findNearExpiry(PantryItem.DEFAULT_NEAR_EXPIRY_DAYS);
    }

    /**
     * Finds an item by name (case-insensitive exact match).
     *
     * @param name item name to search for
     * @return {@link Optional} containing the item, or empty if not found
     */
    public Optional<PantryItem> findByName(String name) {
        String lower = name.toLowerCase();
        return store.values().stream()
                .filter(i -> i.getName().toLowerCase().equals(lower))
                .findFirst();
    }

    /**
     * Removes all items with quantity exactly zero.
     *
     * <p>Satisfies the constraint that zero-quantity items must not persist
     * for more than 24 hours.</p>
     *
     * @return number of items removed
     */
    public int purgeZeroQuantityItems() {
        List<String> ids = store.values().stream()
                .filter(i -> i.getQuantity() == 0)
                .map(PantryItem::getId)
                .collect(Collectors.toList());
        ids.forEach(store::remove);
        if (!ids.isEmpty()) save();
        return ids.size();
    }

    /** @return total number of pantry items */
    public int count() { return store.size(); }
}
