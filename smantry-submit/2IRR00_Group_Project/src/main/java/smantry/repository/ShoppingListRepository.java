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
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import smantry.model.ShoppingListItem;

/**
 * File-backed repository for ShoppingListItem objects.
 *
 * <p>Merges items with the same name rather than creating duplicates, so adding
 * the same ingredient twice simply increases the total quantity.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class ShoppingListRepository {

    private final Map<String, ShoppingListItem> store = new LinkedHashMap<>();
    private final File dataFile;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Constructs the repository, loading from dataFile if it exists.
     *
     * @param dataFile JSON file for persistence
     */
    public ShoppingListRepository(File dataFile) {
        this.dataFile = dataFile;
        load();
    }

    /** Loads items from the data file into the in-memory store. */
    private void load() {
        if (!dataFile.exists()) {
            return;
        }
        try (Reader reader = new FileReader(dataFile)) {
            Type listType = new TypeToken<List<ShoppingListItem>>() { }.getType();
            List<ShoppingListItem> items = gson.fromJson(reader, listType);
            if (items != null) {
                items.forEach(item -> store.put(item.getId(), item));
            }
        } catch (IOException e) {
            System.err.println("[ShoppingList] Load error: " + e.getMessage());
        }
    }

    /**
     * Persists the current list to the data file.
     *
     * <p><b>Post-condition:</b> file reflects current shopping list state.</p>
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
            System.err.println("[ShoppingList] Save error: " + e.getMessage());
        }
    }

    /**
     * Adds an item, merging quantity if the same name already exists.
     *
     * <p><b>Post-condition:</b> no duplicate names exist in the list.</p>
     *
     * @param item item to add; must not be null
     */
    public void add(ShoppingListItem item) {
        Optional<ShoppingListItem> existing = store.values().stream()
            .filter(stored -> stored.getName().equalsIgnoreCase(item.getName()))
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
    public void remove(String id) {
        store.remove(id);
        save();
    }

    /**
     * Toggles the checked state of the item with the given ID.
     *
     * @param id item ID to toggle
     */
    public void toggleChecked(String id) {
        ShoppingListItem item = store.get(id);
        if (item != null) {
            item.setChecked(!item.isChecked());
            save();
        }
    }

    /** Removes all items from the list and saves. */
    public void clear() {
        store.clear();
        save();
    }

    /**
     * Returns all shopping list items as an unmodifiable list.
     *
     * @return unmodifiable list of all items
     */
    public List<ShoppingListItem> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(store.values()));
    }

}
