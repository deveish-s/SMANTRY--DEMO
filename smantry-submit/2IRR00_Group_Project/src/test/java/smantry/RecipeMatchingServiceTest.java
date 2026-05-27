package smantry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import smantry.model.Ingredient;
import smantry.model.PantryItem;
import smantry.model.Recipe;
import smantry.model.RecipeSuggestion;
import smantry.repository.PantryRepository;
import smantry.repository.RecipeLibrary;
import smantry.service.RecipeMatchingService;

/**
 * Unit tests for RecipeMatchingService.
 *
 * <p>Each test writes an empty JSON array to the temporary files before
 * constructing the repositories. This prevents RecipeLibrary from loading the
 * bundled databank, ensuring every test starts with a completely empty
 * library.</p>
 */
@DisplayName("RecipeMatchingService")
class RecipeMatchingServiceTest {

    private PantryRepository pantry;
    private RecipeLibrary library;
    private RecipeMatchingService service;
    private File pantryFile;
    private File recipesFile;

    /** Creates fresh empty temp files and repositories before each test. */
    @BeforeEach
    void setUp() throws IOException {
        pantryFile = File.createTempFile("pantry-match-test", ".json");
        recipesFile = File.createTempFile("recipes-match-test", ".json");
        try (FileWriter fw = new FileWriter(pantryFile)) {
            fw.write("[]");
        }
        try (FileWriter fw = new FileWriter(recipesFile)) {
            fw.write("[]");
        }
        pantry = new PantryRepository(pantryFile);
        library = new RecipeLibrary(recipesFile);
        service = new RecipeMatchingService(pantry, library);
    }

    /** Deletes both temporary files after each test. */
    @AfterEach
    void tearDown() {
        pantryFile.delete();
        recipesFile.delete();
    }

    @Test
    @DisplayName("100% match when all ingredients are present in sufficient quantity")
    void fullMatch() {
        pantry.add(new PantryItem("P1", "Eggs", 3, "pieces", null));
        pantry.add(new PantryItem("P2", "Butter", 20, "grams", null));
        library.add(new Recipe("R1", "Omelette", "Breakfast", 10, "Instructions",
            List.of(
                new Ingredient("Eggs", 3, "pieces"),
                new Ingredient("Butter", 10, "grams")
            )
        ));
        RecipeMatchingService.SuggestionResult result = service.getSuggestions(3);
        assertEquals(1, result.suggestions.size());
        assertEquals(100, result.suggestions.get(0).getMatchPercent());
        assertFalse(result.suggestions.get(0).hasMissingIngredients());
    }

    @Test
    @DisplayName("No suggestions returned when pantry is empty")
    void noMatchEmptyPantry() {
        library.add(new Recipe("R1", "Pasta", "Dinner", 20, "Instructions",
            List.of(new Ingredient("Pasta", 200, "grams"))
        ));
        RecipeMatchingService.SuggestionResult result = service.getSuggestions(3);
        assertEquals(0, result.suggestions.size());
    }

    @Test
    @DisplayName("Partial match correctly identifies missing ingredients")
    void partialMatchMissingIngredients() {
        pantry.add(new PantryItem("P1", "Eggs", 3, "pieces", null));
        library.add(new Recipe("R1", "Omelette", "Breakfast", 10, "Instructions",
            List.of(
                new Ingredient("Eggs", 3, "pieces"),
                new Ingredient("Butter", 10, "grams")
            )
        ));
        RecipeMatchingService.SuggestionResult result = service.getSuggestions(3);
        assertEquals(1, result.suggestions.size());
        RecipeSuggestion suggestion = result.suggestions.get(0);
        assertEquals(50, suggestion.getMatchPercent());
        assertTrue(suggestion.hasMissingIngredients());
        assertEquals("Butter", suggestion.getMissingIngredients().get(0).getName());
    }

    @Test
    @DisplayName("Insufficient pantry quantity counts as a missing ingredient")
    void insufficientQuantityCountsMissing() {
        pantry.add(new PantryItem("P1", "Flour", 50, "grams", null));
        library.add(new Recipe("R1", "Bread", "Lunch", 60, "Instructions",
            List.of(new Ingredient("Flour", 200, "grams"))
        ));
        RecipeMatchingService.SuggestionResult result = service.getSuggestions(3);
        if (!result.suggestions.isEmpty()) {
            assertTrue(result.suggestions.get(0).hasMissingIngredients());
        }
    }

    @Test
    @DisplayName("Recipe using expiring item sorts before higher-score non-expiring recipe")
    void expiryItemSortsFirst() {
        pantry.add(new PantryItem("P1", "Milk", 500, "ml",
            LocalDate.now().plusDays(1)));
        pantry.add(new PantryItem("P2", "Eggs", 6, "pieces",
            LocalDate.now().plusDays(30)));
        pantry.add(new PantryItem("P3", "Butter", 50, "grams",
            LocalDate.now().plusDays(30)));
        pantry.add(new PantryItem("P4", "Flour", 500, "grams",
            LocalDate.now().plusDays(30)));
        library.add(new Recipe("R1", "Pancakes", "Breakfast", 15, "Instructions",
            List.of(
                new Ingredient("Milk", 200, "ml"),
                new Ingredient("Eggs", 2, "pieces"),
                new Ingredient("Flour", 200, "grams")
            )
        ));
        library.add(new Recipe("R2", "Omelette", "Breakfast", 10, "Instructions",
            List.of(
                new Ingredient("Eggs", 2, "pieces"),
                new Ingredient("Butter", 10, "grams")
            )
        ));
        RecipeMatchingService.SuggestionResult result = service.getSuggestions(3);
        assertFalse(result.suggestions.isEmpty());
        assertTrue(result.suggestions.get(0).isUsesExpiringItems());
    }

    @Test
    @DisplayName("usesExpiringItems is flagged correctly for expiring pantry item")
    void usesExpiringItemsFlagged() {
        pantry.add(new PantryItem("P1", "Eggs", 6, "pieces",
            LocalDate.now().plusDays(2)));
        library.add(new Recipe("R1", "Scrambled Eggs", "Breakfast", 10,
            "Instructions",
            List.of(new Ingredient("Eggs", 3, "pieces"))
        ));
        RecipeMatchingService.SuggestionResult result = service.getSuggestions(3);
        assertEquals(1, result.suggestions.size());
        assertTrue(result.suggestions.get(0).isUsesExpiringItems());
    }

    @Test
    @DisplayName("Scenario A: broadens search and sets notification when no expiry matches")
    void scenarioABroadened() {
        pantry.add(new PantryItem("P1", "Pasta", 400, "grams",
            LocalDate.now().plusDays(60)));
        library.add(new Recipe("R1", "Pasta Bake", "Dinner", 30, "Instructions",
            List.of(new Ingredient("Pasta", 200, "grams"))
        ));
        RecipeMatchingService.SuggestionResult result = service.getSuggestions(3);
        assertTrue(result.broadenedSearch);
        assertNotNull(result.notification);
        assertFalse(result.notification.isBlank());
    }

    @Test
    @DisplayName("Scenario A is not triggered when expiry matches exist")
    void scenarioANotTriggered() {
        pantry.add(new PantryItem("P1", "Milk", 500, "ml",
            LocalDate.now().plusDays(1)));
        library.add(new Recipe("R1", "Warm Milk", "Snack", 5, "Instructions",
            List.of(new Ingredient("Milk", 200, "ml"))
        ));
        RecipeMatchingService.SuggestionResult result = service.getSuggestions(3);
        assertFalse(result.broadenedSearch);
    }

    @Test
    @DisplayName("Empty recipe library returns empty suggestion list")
    void emptyLibraryNoSuggestions() {
        pantry.add(new PantryItem("P1", "Eggs", 6, "pieces",
            LocalDate.now().plusDays(1)));
        assertTrue(service.getSuggestions(3).suggestions.isEmpty());
    }

    @Test
    @DisplayName("getSuggestions with no arguments uses default threshold")
    void defaultThresholdOverload() {
        RecipeMatchingService.SuggestionResult result = service.getSuggestions();
        assertNotNull(result);
        assertNotNull(result.suggestions);
    }

}
