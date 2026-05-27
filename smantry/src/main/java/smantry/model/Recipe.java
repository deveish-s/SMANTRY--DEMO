package smantry.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a recipe stored in the Recipe Library.
 *
 * <p>Holds name, category, preparation time, instructions, and the list of
 * {@link Ingredient}s required. Matched against the user's pantry by
 * {@link smantry.service.RecipeMatchingService}.</p>
 *
 * <p><b>Design pattern:</b> Domain entity in the Repository pattern.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class Recipe {

    private String          id;
    private String          name;
    private String          instructions;
    private String          category;
    private int             prepTimeMinutes;
    private List<Ingredient> ingredients = new ArrayList<>();

    /** No-arg constructor required for Gson deserialisation. */
    public Recipe() {}

    /**
     * Constructs a fully initialised {@code Recipe}.
     *
     * @param id              unique identifier
     * @param name            recipe name; must not be blank
     * @param category        meal category (e.g. "Breakfast", "Dinner")
     * @param prepTimeMinutes preparation time in minutes; must be &ge; 0
     * @param instructions    step-by-step cooking instructions
     * @param ingredients     required ingredients; may be empty but not {@code null}
     */
    public Recipe(String id, String name, String category, int prepTimeMinutes,
                  String instructions, List<Ingredient> ingredients) {
        this.id              = id;
        this.name            = name;
        this.category        = category;
        this.prepTimeMinutes = prepTimeMinutes;
        this.instructions    = instructions;
        this.ingredients     = ingredients != null ? new ArrayList<>(ingredients) : new ArrayList<>();
    }

    // ── Business logic ────────────────────────────────────────────────────────

    /**
     * Returns {@code true} if this recipe requires an ingredient whose name
     * contains the given string (case-insensitive partial match).
     *
     * <p><b>Pre-condition:</b> {@code ingredientName} may be {@code null} — returns {@code false}.</p>
     *
     * @param ingredientName search string to match against ingredient names
     * @return {@code true} if any ingredient name contains {@code ingredientName}
     */
    public boolean requiresIngredient(String ingredientName) {
        if (ingredientName == null) return false;
        String lower = ingredientName.toLowerCase();
        return ingredients.stream()
                .anyMatch(i -> i.getName().toLowerCase().contains(lower));
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    /** @return unique recipe identifier */
    public String           getId()           { return id; }
    /** @return recipe name */
    public String           getName()         { return name; }
    /** @return cooking instructions */
    public String           getInstructions() { return instructions; }
    /** @return meal category */
    public String           getCategory()     { return category; }
    /** @return preparation time in minutes */
    public int              getPrepTimeMinutes() { return prepTimeMinutes; }
    /** @return unmodifiable list of required ingredients */
    public List<Ingredient> getIngredients()  { return Collections.unmodifiableList(ingredients); }

    /** @param id unique identifier */
    public void setId(String id)                              { this.id = id; }
    /** @param name recipe name */
    public void setName(String name)                          { this.name = name; }
    /** @param instructions cooking instructions */
    public void setInstructions(String instructions)          { this.instructions = instructions; }
    /** @param category meal category */
    public void setCategory(String category)                  { this.category = category; }
    /** @param prepTimeMinutes preparation time; must be &ge; 0 */
    public void setPrepTimeMinutes(int prepTimeMinutes)       { this.prepTimeMinutes = prepTimeMinutes; }
    /** @param ingredients list of required ingredients */
    public void setIngredients(List<Ingredient> ingredients)  {
        this.ingredients = ingredients != null ? new ArrayList<>(ingredients) : new ArrayList<>();
    }

    @Override
    public String toString() {
        return String.format("Recipe{id=%s, name=%s, category=%s}", id, name, category);
    }
}
