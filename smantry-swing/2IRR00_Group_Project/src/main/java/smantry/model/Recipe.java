package smantry.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a recipe stored in the Recipe Library.
 *
 * <p>Holds name, category, preparation time, instructions, and the list of
 * Ingredients required. Matched against the user's pantry by
 * RecipeMatchingService.</p>
 *
 * <p><b>Design pattern:</b> Domain entity in the Repository pattern.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class Recipe {

    private String id;
    private String name;
    private String instructions;
    private String category;
    private int prepTimeMinutes;
    private List<Ingredient> ingredients = new ArrayList<>();

    /** No-arg constructor required for Gson deserialisation. */
    public Recipe() {
    }

    /**
     * Constructs a fully initialised Recipe.
     *
     * @param id              unique identifier
     * @param name            recipe name; must not be blank
     * @param category        meal category (e.g. Breakfast, Dinner)
     * @param prepTimeMinutes preparation time in minutes; must be >= 0
     * @param instructions    step-by-step cooking instructions
     * @param ingredients     required ingredients; may be empty but not null
     */
    public Recipe(String id, String name, String category, int prepTimeMinutes,
            String instructions, List<Ingredient> ingredients) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.prepTimeMinutes = prepTimeMinutes;
        this.instructions = instructions;
        this.ingredients = ingredients != null
            ? new ArrayList<>(ingredients)
            : new ArrayList<>();
    }

    /**
     * Returns true if this recipe requires an ingredient whose name contains
     * the given string (case-insensitive partial match).
     *
     * <p><b>Pre-condition:</b> ingredientName may be null, returns false.</p>
     *
     * @param ingredientName search string to match against ingredient names
     * @return true if any ingredient name contains ingredientName
     */
    public boolean requiresIngredient(String ingredientName) {
        if (ingredientName == null) {
            return false;
        }
        String lower = ingredientName.toLowerCase();
        return ingredients.stream()
            .anyMatch(i -> i.getName().toLowerCase().contains(lower));
    }

    /**
     * Returns a formatted summary string for display in lists.
     *
     * @return summary e.g. Omelette (Breakfast, 10 min, 2 ingredients)
     */
    public String getSummary() {
        String plural = ingredients.size() == 1 ? "" : "s";
        return String.format("%s (%s, %d min, %d ingredient%s)",
            name, category, prepTimeMinutes, ingredients.size(), plural);
    }

    /**
     * Returns the unique recipe identifier.
     *
     * @return recipe ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the recipe name.
     *
     * @return name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the cooking instructions.
     *
     * @return instructions
     */
    public String getInstructions() {
        return instructions;
    }

    /**
     * Returns the meal category.
     *
     * @return category (e.g. Breakfast)
     */
    public String getCategory() {
        return category;
    }

    /**
     * Returns the preparation time in minutes.
     *
     * @return prep time in minutes
     */
    public int getPrepTimeMinutes() {
        return prepTimeMinutes;
    }

    /**
     * Returns an unmodifiable view of the ingredient list.
     *
     * @return unmodifiable list of ingredients
     */
    public List<Ingredient> getIngredients() {
        return Collections.unmodifiableList(ingredients);
    }

    /**
     * Sets the unique identifier.
     *
     * @param id unique identifier
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Sets the recipe name.
     *
     * @param name recipe name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Sets the cooking instructions.
     *
     * @param instructions cooking instructions
     */
    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    /**
     * Sets the meal category.
     *
     * @param category meal category
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Sets the preparation time.
     *
     * @param prepTimeMinutes preparation time in minutes; must be >= 0
     */
    public void setPrepTimeMinutes(int prepTimeMinutes) {
        this.prepTimeMinutes = prepTimeMinutes;
    }

    /**
     * Sets the list of required ingredients.
     *
     * @param ingredients list of required ingredients
     */
    public void setIngredients(List<Ingredient> ingredients) {
        this.ingredients = ingredients != null
            ? new ArrayList<>(ingredients)
            : new ArrayList<>();
    }

    @Override
    public String toString() {
        return String.format("Recipe{id=%s, name=%s, category=%s}",
            id, name, category);
    }

}
