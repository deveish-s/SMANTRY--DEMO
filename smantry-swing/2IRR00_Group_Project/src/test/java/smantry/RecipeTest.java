package smantry;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import smantry.model.Ingredient;
import smantry.model.Recipe;

/**
 * Unit tests for Recipe.
 *
 * <p>Covers requiresIngredient logic, getSummary formatting, and robustness
 * with null and edge-case inputs.</p>
 */
@DisplayName("Recipe")
class RecipeTest {

    /** Returns a sample omelette recipe for use in tests. */
    private Recipe omelette() {
        return new Recipe("R1", "Omelette", "Breakfast", 10, "Whisk and fry.",
            List.of(
                new Ingredient("Eggs", 3, "pieces"),
                new Ingredient("Butter", 10, "grams")
            )
        );
    }

    @Test
    @DisplayName("requiresIngredient returns true for exact name match")
    void requiresIngredientExact() {
        assertTrue(omelette().requiresIngredient("Eggs"));
    }

    @Test
    @DisplayName("requiresIngredient is case-insensitive")
    void requiresIngredientCaseInsensitive() {
        assertTrue(omelette().requiresIngredient("eggs"));
        assertTrue(omelette().requiresIngredient("BUTTER"));
    }

    @Test
    @DisplayName("requiresIngredient returns true for partial match")
    void requiresIngredientPartial() {
        assertTrue(omelette().requiresIngredient("butt"));
    }

    @Test
    @DisplayName("requiresIngredient returns false for unknown ingredient")
    void requiresIngredientUnknown() {
        assertFalse(omelette().requiresIngredient("Garlic"));
    }

    @Test
    @DisplayName("requiresIngredient returns false for null input")
    void requiresIngredientNull() {
        assertFalse(omelette().requiresIngredient(null));
    }

    @Test
    @DisplayName("getIngredients returns unmodifiable list")
    void getIngredientsUnmodifiable() {
        assertThrows(UnsupportedOperationException.class,
            () -> omelette().getIngredients().add(new Ingredient("X", 1, "g"))
        );
    }

    @Test
    @DisplayName("null ingredients in constructor results in empty list")
    void constructorNullIngredients() {
        Recipe recipe = new Recipe("R1", "Test", "Lunch", 5, "Instructions", null);
        assertNotNull(recipe.getIngredients());
        assertTrue(recipe.getIngredients().isEmpty());
    }

    @Test
    @DisplayName("getSummary returns correctly formatted string")
    void getSummaryFormat() {
        assertEquals("Omelette (Breakfast, 10 min, 2 ingredients)",
            omelette().getSummary());
    }

    @Test
    @DisplayName("getSummary uses singular for one ingredient")
    void getSummarySingular() {
        Recipe recipe = new Recipe("R1", "Toast", "Breakfast", 5, "Toast it.",
            List.of(new Ingredient("Bread", 2, "slices"))
        );
        assertEquals("Toast (Breakfast, 5 min, 1 ingredient)", recipe.getSummary());
    }

}
