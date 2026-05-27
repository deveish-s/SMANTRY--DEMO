package smantry.repository;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import smantry.model.Recipe;

import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * File-backed repository for {@link Recipe} objects (the Recipe Library).
 *
 * <p>On construction the repository loads from the data file. If the file is
 * absent or empty, the caller (i.e. {@link smantry.Main}) is responsible for
 * seeding the bundled databank via {@link #loadBundledDatabank()}. This keeps
 * the repository clean and makes unit testing straightforward — tests simply
 * start with an empty file and add only what they need.</p>
 *
 * <p><b>Design pattern:</b> Repository pattern — all recipe persistence logic
 * lives here.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class RecipeLibrary {

    private final Map<String, Recipe> store = new LinkedHashMap<>();
    private final File dataFile;
    private final Gson gson;

    /**
     * Constructs the library, loading from {@code dataFile} if it exists and
     * contains data. Does NOT auto-load the bundled databank.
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

    // ── Persistence ───────────────────────────────────────────────────────────

    private void load() {
        if (!dataFile.exists()) return;
        try (Reader r = new FileReader(dataFile)) {
            Type t = new TypeToken<List<Recipe>>(){}.getType();
            List<Recipe> recipes = gson.fromJson(r, t);
            if (recipes != null) {
                recipes.forEach(recipe -> store.put(recipe.getId(), recipe));
                System.out.println("[RecipeLibrary] Loaded " + store.size() + " recipes from file.");
            }
        } catch (IOException e) {
            System.err.println("[RecipeLibrary] Load error: " + e.getMessage());
        }
    }

    /**
     * Loads the bundled {@code recipes.json} from the classpath and saves it to
     * the data file. Should only be called when the library is empty.
     *
     * <p><b>Post-condition:</b> {@link #count()} &gt; 0 if the bundled file exists.</p>
     */
    public void loadBundledDatabank() {
        InputStream is = getClass().getClassLoader().getResourceAsStream("recipes.json");
        if (is == null) {
            System.err.println("[RecipeLibrary] No bundled recipes.json found on classpath.");
            return;
        }
        try (Reader r = new InputStreamReader(is)) {
            Type t = new TypeToken<List<Recipe>>(){}.getType();
            List<Recipe> recipes = gson.fromJson(r, t);
            if (recipes != null) {
                recipes.forEach(recipe -> store.put(recipe.getId(), recipe));
                System.out.println("[RecipeLibrary] Loaded " + store.size() + " bundled recipes.");
                save();
            }
        } catch (IOException e) {
            System.err.println("[RecipeLibrary] Bundled databank error: " + e.getMessage());
        }
    }

    /** Persists the current store to the data file. */
    public void save() {
        try {
            if (dataFile.getParentFile() != null) dataFile.getParentFile().mkdirs();
            try (Writer w = new FileWriter(dataFile)) {
                gson.toJson(new ArrayList<>(store.values()), w);
            }
        } catch (IOException e) {
            System.err.println("[RecipeLibrary] Save error: " + e.getMessage());
        }
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    /**
     * Adds a recipe to the library.
     *
     * @param recipe recipe to add; must not be {@code null}
     * @throws IllegalArgumentException if ID already exists
     */
    public void add(Recipe recipe) {
        Objects.requireNonNull(recipe);
        if (store.containsKey(recipe.getId()))
            throw new IllegalArgumentException("Recipe ID already exists: " + recipe.getId());
        store.put(recipe.getId(), recipe);
        save();
    }

    /**
     * Removes a recipe by ID.
     *
     * @param id recipe ID to remove
     * @throws NoSuchElementException if not found
     */
    public void remove(String id) {
        if (!store.containsKey(id))
            throw new NoSuchElementException("Recipe not found: " + id);
        store.remove(id);
        save();
    }

    /**
     * Finds a recipe by ID.
     *
     * @param id recipe ID
     * @return {@link Optional} with the recipe, or empty if not found
     */
    public Optional<Recipe> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    /** @return unmodifiable list of all recipes */
    public List<Recipe> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(store.values()));
    }

    // ── Search / filter ───────────────────────────────────────────────────────

    /**
     * Searches recipes by keyword in name, category, or ingredient list
     * (case-insensitive partial match).
     *
     * @param keyword search string; if blank, returns all recipes
     * @return matching recipes
     */
    public List<Recipe> searchByKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) return findAll();
        String lower = keyword.toLowerCase();
        return store.values().stream()
                .filter(r -> r.getName().toLowerCase().contains(lower)
                          || (r.getCategory() != null && r.getCategory().toLowerCase().contains(lower))
                          || r.requiresIngredient(lower))
                .collect(Collectors.toList());
    }

    /**
     * Returns all recipes that require at least one of the given ingredient names.
     *
     * @param names set of ingredient names (lowercase) to match against
     * @return recipes containing any of the named ingredients
     */
    public List<Recipe> findByAnyIngredient(Collection<String> names) {
        if (names == null || names.isEmpty()) return Collections.emptyList();
        return store.values().stream()
                .filter(r -> names.stream().anyMatch(r::requiresIngredient))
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

    /** @return total number of recipes */
    public int count() { return store.size(); }
}
