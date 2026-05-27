package smantry.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import smantry.model.Recipe;

/**
 * File-backed repository for Recipe objects (the Recipe Library).
 *
 * <p>On construction the repository loads from the data file only. The caller
 * (Main) is responsible for seeding the bundled databank via
 * loadBundledDatabank() when the library is empty. This keeps tests clean,
 * since test code simply starts with an empty file.</p>
 *
 * <p><b>Design pattern:</b> Repository pattern.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class RecipeLibrary {

    private final Map<String, Recipe> store = new LinkedHashMap<>();
    private final File dataFile;
    private final Gson gson;

    /**
     * Constructs the library, loading from dataFile if it exists and has data.
     * Does NOT auto-load the bundled databank.
     *
     * @param dataFile JSON file for persistence
     */
    public RecipeLibrary(File dataFile) {
        this.dataFile = dataFile;
        this.gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .setPrettyPrinting()
            .create();
        load();
    }

    /** Loads recipes from the data file into the in-memory store. */
    private void load() {
        if (!dataFile.exists()) {
            return;
        }
        try (Reader reader = new FileReader(dataFile)) {
            Type listType = new TypeToken<List<Recipe>>() { }.getType();
            List<Recipe> recipes = gson.fromJson(reader, listType);
            if (recipes != null) {
                recipes.forEach(recipe -> store.put(recipe.getId(), recipe));
                System.out.println(
                    "[RecipeLibrary] Loaded " + store.size() + " recipes from file."
                );
            }
        } catch (IOException e) {
            System.err.println("[RecipeLibrary] Load error: " + e.getMessage());
        }
    }

    /**
     * Loads the bundled recipes.json from the classpath and saves it to file.
     * Should only be called when the library is empty.
     *
     * <p><b>Post-condition:</b> count() > 0 if the bundled file exists.</p>
     */
    public void loadBundledDatabank() {
        InputStream stream = getClass()
            .getClassLoader()
            .getResourceAsStream("recipes.json");
        if (stream == null) {
            System.err.println(
                "[RecipeLibrary] No bundled recipes.json found on classpath."
            );
            return;
        }
        try (Reader reader = new InputStreamReader(stream)) {
            Type listType = new TypeToken<List<Recipe>>() { }.getType();
            List<Recipe> recipes = gson.fromJson(reader, listType);
            if (recipes != null) {
                recipes.forEach(recipe -> store.put(recipe.getId(), recipe));
                System.out.println(
                    "[RecipeLibrary] Loaded " + store.size() + " bundled recipes."
                );
                save();
            }
        } catch (IOException e) {
            System.err.println(
                "[RecipeLibrary] Bundled databank error: " + e.getMessage()
            );
        }
    }

    /**
     * Persists the current store to the data file.
     *
     * <p><b>Post-condition:</b> file reflects current recipe library state.</p>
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
            System.err.println("[RecipeLibrary] Save error: " + e.getMessage());
        }
    }

    /**
     * Adds a recipe to the library.
     *
     * <p><b>Pre-condition:</b> no recipe with the same ID exists.</p>
     *
     * @param recipe recipe to add; must not be null
     * @throws IllegalArgumentException if ID already exists
     */
    public void add(Recipe recipe) {
        Objects.requireNonNull(recipe);
        if (store.containsKey(recipe.getId())) {
            throw new IllegalArgumentException(
                "Recipe ID already exists: " + recipe.getId()
            );
        }
        store.put(recipe.getId(), recipe);
        save();
    }

    /**
     * Removes a recipe by ID.
     *
     * <p><b>Pre-condition:</b> a recipe with the given ID must exist.</p>
     *
     * @param id recipe ID to remove
     * @throws NoSuchElementException if not found
     */
    public void remove(String id) {
        if (!store.containsKey(id)) {
            throw new NoSuchElementException("Recipe not found: " + id);
        }
        store.remove(id);
        save();
    }

    /**
     * Finds a recipe by its unique ID.
     *
     * @param id recipe ID
     * @return Optional with the recipe, or empty if not found
     */
    public Optional<Recipe> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    /**
     * Returns all recipes as an unmodifiable list.
     *
     * @return unmodifiable list of all recipes
     */
    public List<Recipe> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(store.values()));
    }

    /**
     * Searches recipes by keyword in name, category, or ingredient list.
     *
     * <p>Matching is case-insensitive and partial.</p>
     *
     * @param keyword search string; if blank, returns all recipes
     * @return matching recipes
     */
    public List<Recipe> searchByKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String lower = keyword.toLowerCase();
        return store.values().stream()
            .filter(recipe -> recipe.getName().toLowerCase().contains(lower)
                || (recipe.getCategory() != null
                    && recipe.getCategory().toLowerCase().contains(lower))
                || recipe.requiresIngredient(lower))
            .collect(Collectors.toList());
    }

    /**
     * Returns all recipes that require at least one of the given ingredient names.
     *
     * @param names set of ingredient names (lowercase) to match against
     * @return recipes containing any of the named ingredients
     */
    public List<Recipe> findByAnyIngredient(Collection<String> names) {
        if (names == null || names.isEmpty()) {
            return Collections.emptyList();
        }
        return store.values().stream()
            .filter(recipe -> names.stream().anyMatch(recipe::requiresIngredient))
            .collect(Collectors.toList());
    }

    /**
     * Returns all distinct categories across all recipes, sorted alphabetically.
     *
     * @return sorted set of category strings
     */
    public Set<String> allCategories() {
        return store.values().stream()
            .map(Recipe::getCategory)
            .filter(Objects::nonNull)
            .collect(Collectors.toCollection(TreeSet::new));
    }

    /**
     * Returns the total number of recipes in the library.
     *
     * @return recipe count
     */
    public int count() {
        return store.size();
    }

}
