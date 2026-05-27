package smantry;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import smantry.model.Ingredient;
import smantry.model.Recipe;
import smantry.model.RecipeSuggestion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link RecipeSuggestion}.
 */
@DisplayName("RecipeSuggestion")
class RecipeSuggestionTest {

    private Recipe dummy(String name) {
        return new Recipe("R1", name, "Dinner", 20, "Instructions", Collections.emptyList());
    }

    @Test @DisplayName("getMatchPercent 100 for score 1.0")
    void percent_full() {
        assertEquals(100, new RecipeSuggestion(dummy("A"),1.0,Collections.emptyList(),false).getMatchPercent());
    }

    @Test @DisplayName("getMatchPercent 0 for score 0.0")
    void percent_zero() {
        assertEquals(0, new RecipeSuggestion(dummy("A"),0.0,Collections.emptyList(),false).getMatchPercent());
    }

    @Test @DisplayName("getMatchPercent rounds 0.666 to 67")
    void percent_rounded() {
        assertEquals(67, new RecipeSuggestion(dummy("A"),2.0/3.0,Collections.emptyList(),false).getMatchPercent());
    }

    @Test @DisplayName("hasMissingIngredients false when empty")
    void missing_empty() {
        assertFalse(new RecipeSuggestion(dummy("A"),1.0,Collections.emptyList(),false).hasMissingIngredients());
    }

    @Test @DisplayName("hasMissingIngredients true when list has items")
    void missing_nonEmpty() {
        var s = new RecipeSuggestion(dummy("A"),0.5,
                List.of(new Ingredient("Garlic",2,"cloves")),false);
        assertTrue(s.hasMissingIngredients());
        assertEquals(1, s.getMissingIngredients().size());
    }

    @Test @DisplayName("getMissingIngredients is unmodifiable")
    void missing_unmodifiable() {
        var list = new ArrayList<Ingredient>();
        list.add(new Ingredient("Garlic",2,"cloves"));
        var s = new RecipeSuggestion(dummy("A"),0.5,list,false);
        assertThrows(UnsupportedOperationException.class,
                () -> s.getMissingIngredients().add(new Ingredient("X",1,"g")));
    }

    @Test @DisplayName("Expiring suggestion sorts before non-expiring")
    void sort_expiringFirst() {
        var exp    = new RecipeSuggestion(dummy("A"),0.5,Collections.emptyList(),true);
        var notExp = new RecipeSuggestion(dummy("B"),0.9,Collections.emptyList(),false);
        assertTrue(exp.compareTo(notExp) < 0);
        assertTrue(notExp.compareTo(exp) > 0);
    }

    @Test @DisplayName("Higher score sorts before lower when both non-expiring")
    void sort_scoreDesc() {
        var high = new RecipeSuggestion(dummy("A"),0.9,Collections.emptyList(),false);
        var low  = new RecipeSuggestion(dummy("B"),0.4,Collections.emptyList(),false);
        assertTrue(high.compareTo(low) < 0);
    }

    @Test @DisplayName("Equal scores returns 0")
    void sort_equal() {
        var a = new RecipeSuggestion(dummy("A"),0.5,Collections.emptyList(),false);
        var b = new RecipeSuggestion(dummy("B"),0.5,Collections.emptyList(),false);
        assertEquals(0, a.compareTo(b));
    }

    @Test @DisplayName("null missingIngredients treated as empty")
    void missing_null() {
        var s = new RecipeSuggestion(dummy("A"),1.0,null,false);
        assertFalse(s.hasMissingIngredients());
        assertNotNull(s.getMissingIngredients());
    }
}
