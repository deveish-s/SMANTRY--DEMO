package smantry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import smantry.model.Ingredient;
import smantry.model.Recipe;
import smantry.model.RecipeSuggestion;

/**
 * Unit tests for RecipeSuggestion.
 *
 * <p>Covers match percentage calculation, missing ingredient detection,
 * natural sort ordering, and robustness with null inputs.</p>
 */
@DisplayName("RecipeSuggestion")
class RecipeSuggestionTest {

    /** Returns a minimal recipe with the given name. */
    private Recipe dummy(String name) {
        return new Recipe("R1", name, "Dinner", 20, "Instructions",
            Collections.emptyList());
    }

    @Test
    @DisplayName("getMatchPercent returns 100 for score 1.0")
    void matchPercentFull() {
        RecipeSuggestion suggestion = new RecipeSuggestion(
            dummy("A"), 1.0, Collections.emptyList(), false
        );
        assertEquals(100, suggestion.getMatchPercent());
    }

    @Test
    @DisplayName("getMatchPercent returns 0 for score 0.0")
    void matchPercentZero() {
        RecipeSuggestion suggestion = new RecipeSuggestion(
            dummy("A"), 0.0, Collections.emptyList(), false
        );
        assertEquals(0, suggestion.getMatchPercent());
    }

    @Test
    @DisplayName("getMatchPercent rounds 0.666 to 67")
    void matchPercentRounded() {
        RecipeSuggestion suggestion = new RecipeSuggestion(
            dummy("A"), 2.0 / 3.0, Collections.emptyList(), false
        );
        assertEquals(67, suggestion.getMatchPercent());
    }

    @Test
    @DisplayName("hasMissingIngredients returns false for empty list")
    void missingIngredientsEmpty() {
        RecipeSuggestion suggestion = new RecipeSuggestion(
            dummy("A"), 1.0, Collections.emptyList(), false
        );
        assertFalse(suggestion.hasMissingIngredients());
    }

    @Test
    @DisplayName("hasMissingIngredients returns true when list has items")
    void missingIngredientsNonEmpty() {
        RecipeSuggestion suggestion = new RecipeSuggestion(
            dummy("A"), 0.5,
            List.of(new Ingredient("Garlic", 2, "cloves")),
            false
        );
        assertTrue(suggestion.hasMissingIngredients());
        assertEquals(1, suggestion.getMissingIngredients().size());
    }

    @Test
    @DisplayName("getMissingIngredients returns unmodifiable list")
    void missingIngredientsUnmodifiable() {
        List<Ingredient> missing = new ArrayList<>();
        missing.add(new Ingredient("Garlic", 2, "cloves"));
        RecipeSuggestion suggestion = new RecipeSuggestion(
            dummy("A"), 0.5, missing, false
        );
        assertThrows(UnsupportedOperationException.class,
            () -> suggestion.getMissingIngredients().add(new Ingredient("X", 1, "g"))
        );
    }

    @Test
    @DisplayName("isReadyToCook returns true when 100% match and no missing")
    void readyToCookTrue() {
        RecipeSuggestion suggestion = new RecipeSuggestion(
            dummy("A"), 1.0, Collections.emptyList(), false
        );
        assertTrue(suggestion.isReadyToCook());
    }

    @Test
    @DisplayName("isReadyToCook returns false when ingredients are missing")
    void readyToCookFalse() {
        RecipeSuggestion suggestion = new RecipeSuggestion(
            dummy("A"), 0.5,
            List.of(new Ingredient("Garlic", 2, "cloves")),
            false
        );
        assertFalse(suggestion.isReadyToCook());
    }

    @Test
    @DisplayName("Expiring suggestion sorts before non-expiring suggestion")
    void sortExpiringFirst() {
        RecipeSuggestion expiring = new RecipeSuggestion(
            dummy("A"), 0.5, Collections.emptyList(), true
        );
        RecipeSuggestion notExpiring = new RecipeSuggestion(
            dummy("B"), 0.9, Collections.emptyList(), false
        );
        assertTrue(expiring.compareTo(notExpiring) < 0);
        assertTrue(notExpiring.compareTo(expiring) > 0);
    }

    @Test
    @DisplayName("Higher match score sorts before lower when both non-expiring")
    void sortByScoreDescending() {
        RecipeSuggestion high = new RecipeSuggestion(
            dummy("A"), 0.9, Collections.emptyList(), false
        );
        RecipeSuggestion low = new RecipeSuggestion(
            dummy("B"), 0.4, Collections.emptyList(), false
        );
        assertTrue(high.compareTo(low) < 0);
    }

    @Test
    @DisplayName("compareTo returns 0 for equal scores and same expiry status")
    void sortEqual() {
        RecipeSuggestion first = new RecipeSuggestion(
            dummy("A"), 0.5, Collections.emptyList(), false
        );
        RecipeSuggestion second = new RecipeSuggestion(
            dummy("B"), 0.5, Collections.emptyList(), false
        );
        assertEquals(0, first.compareTo(second));
    }

    @Test
    @DisplayName("null missingIngredients is treated as empty list")
    void nullMissingIngredients() {
        RecipeSuggestion suggestion = new RecipeSuggestion(
            dummy("A"), 1.0, null, false
        );
        assertFalse(suggestion.hasMissingIngredients());
        assertNotNull(suggestion.getMissingIngredients());
    }

}
