package smantry;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import smantry.model.Ingredient;
import smantry.model.Recipe;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Recipe}.
 */
@DisplayName("Recipe")
class RecipeTest {

    private Recipe omelette() {
        return new Recipe("R1","Omelette","Breakfast",10,"Whisk and fry.",
                List.of(new Ingredient("Eggs",3,"pieces"),
                        new Ingredient("Butter",10,"grams")));
    }

    @Test @DisplayName("requiresIngredient true for exact name")
    void requires_exact() { assertTrue(omelette().requiresIngredient("Eggs")); }

    @Test @DisplayName("requiresIngredient is case-insensitive")
    void requires_caseInsensitive() {
        assertTrue(omelette().requiresIngredient("eggs"));
        assertTrue(omelette().requiresIngredient("BUTTER"));
    }

    @Test @DisplayName("requiresIngredient true for partial match")
    void requires_partial() { assertTrue(omelette().requiresIngredient("butt")); }

    @Test @DisplayName("requiresIngredient false for unknown ingredient")
    void requires_unknown() { assertFalse(omelette().requiresIngredient("Garlic")); }

    @Test @DisplayName("requiresIngredient false for null")
    void requires_null() { assertFalse(omelette().requiresIngredient(null)); }

    @Test @DisplayName("getIngredients returns unmodifiable list")
    void ingredients_unmodifiable() {
        assertThrows(UnsupportedOperationException.class,
                () -> omelette().getIngredients().add(new Ingredient("X",1,"g")));
    }

    @Test @DisplayName("null ingredients in constructor treated as empty")
    void constructor_nullIngredients() {
        Recipe r = new Recipe("R1","Test","Lunch",5,"Instructions", null);
        assertNotNull(r.getIngredients());
        assertTrue(r.getIngredients().isEmpty());
    }
}
