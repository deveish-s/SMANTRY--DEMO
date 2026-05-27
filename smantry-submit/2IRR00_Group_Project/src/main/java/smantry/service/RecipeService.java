package smantry.service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import smantry.model.Recipe;
import smantry.repository.RecipeLibrary;

/**
 * Service for recipe library use-cases: search, view details, add, and remove.
 *
 * <p><b>Design pattern (Facade):</b> Hides repository details from the REST layer.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class RecipeService {

    private final RecipeLibrary library;

    /**
     * Constructs a RecipeService backed by the given library.
     *
     * @param library recipe data store; must not be null
     */
    public RecipeService(RecipeLibrary library) {
        this.library = library;
    }

    /**
     * Adds a new recipe, generating an ID if one is not provided.
     *
     * <p><b>Pre-condition:</b> recipe.getName() must not be blank.</p>
     * <p><b>Post-condition:</b> recipe is persisted with a non-blank ID.</p>
     *
     * @param recipe recipe to add; must not be null
     * @return the added recipe with its assigned ID
     */
    public Recipe addRecipe(Recipe recipe) {
        if (recipe.getId() == null || recipe.getId().isBlank()) {
            recipe.setId("R-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        }
        library.add(recipe);
        return recipe;
    }

    /**
     * Removes a recipe by ID.
     *
     * <p><b>Pre-condition:</b> a recipe with the given ID must exist.</p>
     *
     * @param id recipe ID to remove
     * @throws java.util.NoSuchElementException if not found
     */
    public void removeRecipe(String id) {
        library.remove(id);
    }

    /**
     * Searches the library by keyword in name, category, or ingredient.
     *
     * @param keyword search string; blank returns all recipes
     * @return matching recipes
     */
    public List<Recipe> searchByKeyword(String keyword) {
        return library.searchByKeyword(keyword);
    }

    /**
     * Returns all recipes in the library.
     *
     * @return all recipes
     */
    public List<Recipe> getAllRecipes() {
        return library.findAll();
    }

    /**
     * Finds a recipe by its unique ID.
     *
     * @param id recipe ID
     * @return Optional with the recipe, or empty if not found
     */
    public Optional<Recipe> findById(String id) {
        return library.findById(id);
    }

    /**
     * Returns all distinct categories, sorted alphabetically.
     *
     * @return sorted set of category strings
     */
    public Set<String> allCategories() {
        return library.allCategories();
    }

}
