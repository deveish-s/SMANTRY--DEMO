package smantry.service;

import smantry.model.Recipe;
import smantry.repository.RecipeLibrary;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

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
     * @param library recipe data store; must not be {@code null}
     */
    public RecipeService(RecipeLibrary library) { this.library = library; }

    /**
     * Adds a new recipe, generating an ID if one is not set.
     *
     * @param recipe recipe to add; must not be {@code null}
     * @return the added recipe with its assigned ID
     */
    public Recipe addRecipe(Recipe recipe) {
        if (recipe.getId() == null || recipe.getId().isBlank())
            recipe.setId("R-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        library.add(recipe);
        return recipe;
    }

    /**
     * Removes a recipe by ID.
     *
     * @param id recipe ID to remove
     * @throws java.util.NoSuchElementException if not found
     */
    public void removeRecipe(String id) { library.remove(id); }

    /**
     * Searches the library by keyword (name, category, or ingredient).
     *
     * @param keyword search string; blank returns all recipes
     * @return matching recipes
     */
    public List<Recipe> searchByKeyword(String keyword) { return library.searchByKeyword(keyword); }

    /** @return all recipes */
    public List<Recipe> getAllRecipes() { return library.findAll(); }

    /**
     * @param id recipe ID
     * @return Optional with the recipe, or empty if not found
     */
    public Optional<Recipe> findById(String id) { return library.findById(id); }

    /** @return all distinct categories, sorted */
    public Set<String> allCategories() { return library.allCategories(); }
}
