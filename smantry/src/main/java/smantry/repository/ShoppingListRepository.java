package smantry.repository;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import smantry.model.ShoppingListItem;

import java.io.*;
import java.lang.reflect.Type;
import java.util.*;

/**
 * File-backed repository for {@link ShoppingListItem} objects.
 *
 * <p>Merges items with the same name rather than creating duplicates.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class ShoppingListRepository {

    private final Map<String, ShoppingListItem> store = new LinkedHashMap<>();
    private final File dataFile;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Constructs the repository, loading from {@code dataFile} if it exists.
     *
     * @param dataFile JSON file for persistence
     */
    public ShoppingListRepository(File dataFile) {
        this.dataFile = dataFile;
        load();
    }

    private void load() {
        if (!dataFile.exists()) return;
        try (Reader r = new FileReader(dataFile)) {
            Type t = new TypeToken<List<ShoppingListItem>>(){}.getType();
            List<ShoppingListItem> items = gson.fromJson(r, t);
            if (items != null) items.forEach(i -> store.put(i.getId(), i));
        } catch (IOException e) {
            System.err.println("[ShoppingList] Load error: " + e.getMessage());
        }
    }

    /** Persists the current list to the data file. */
    public void save() {
        try {
            if (dataFile.getParentFile() != null) dataFile.getParentFile().mkdirs();
            try (Writer w = new FileWriter(dataFile)) {
                gson.toJson(new ArrayList<>(store.values()), w);
            }
        } catch (IOException e) {
            System.err.println("[ShoppingList] Save error: " + e.getMessage());
        }
    }

    /**
     * Adds an item, merging quantity if the same name already exists.
     *
     * @param item item to add; must not be {@code null}
     */
    public void add(ShoppingListItem item) {
        Optional<ShoppingListItem> existing = store.values().stream()
                .filter(i -> i.getName().equalsIgnoreCase(item.getName()))
                .findFirst();
        if (existing.isPresent()) {
            existing.get().setQuantity(existing.get().getQuantity() + item.getQuantity());
        } else {
            store.put(item.getId(), item);
        }
        save();
    }

    /**
     * Removes an item by ID.
     *
     * @param id item ID to remove
     */
    public void remove(String id) { store.remove(id); save(); }

    /**
     * Toggles the checked state of an item.
     *
     * @param id item ID to toggle
     */
    public void toggleChecked(String id) {
        ShoppingListItem item = store.get(id);
        if (item != null) { item.setChecked(!item.isChecked()); save(); }
    }

    /** Removes all items from the list. */
    public void clear() { store.clear(); save(); }

    /** @return unmodifiable list of all shopping items */
    public List<ShoppingListItem> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(store.values()));
    }
}
