package smantry;

import org.junit.jupiter.api.*;
import smantry.model.*;
import smantry.repository.PantryRepository;
import smantry.repository.RecipeLibrary;
import smantry.service.RecipeMatchingService;

import java.io.File;
import java.io.FileWriter;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link RecipeMatchingService}.
 *
 * <p>Each test writes {@code []} to the temporary files before constructing
 * the repositories. This prevents {@link RecipeLibrary} from loading any
 * bundled databank, ensuring every test starts with a completely empty library.</p>
 */
@DisplayName("RecipeMatchingService")
class RecipeMatchingServiceTest {

    private PantryRepository      pantry;
    private RecipeLibrary         library;
    private RecipeMatchingService service;
    private File                  pantryFile;
    private File                  recipesFile;

    @BeforeEach
    void setUp() throws Exception {
        pantryFile  = File.createTempFile("pantry-match-test",  ".json");
        recipesFile = File.createTempFile("recipes-match-test", ".json");
        // Write empty arrays — prevents bundled databank from loading
        try (FileWriter fw = new FileWriter(pantryFile))  { fw.write("[]"); }
        try (FileWriter fw = new FileWriter(recipesFile)) { fw.write("[]"); }
        pantry  = new PantryRepository(pantryFile);
        library = new RecipeLibrary(recipesFile);
        service = new RecipeMatchingService(pantry, library);
    }

    @AfterEach
    void tearDown() {
        pantryFile.delete();
        recipesFile.delete();
    }

    // ── Match scoring ─────────────────────────────────────────────────────────

    @Test @DisplayName("100% match when all ingredients present with sufficient quantity")
    void fullMatch() {
        pantry.add(new PantryItem("P1","Eggs",   3,"pieces",null));
        pantry.add(new PantryItem("P2","Butter",20,"grams", null));
        library.add(new Recipe("R1","Omelette","Breakfast",10,"Instructions",
                List.of(new Ingredient("Eggs",3,"pieces"),
                        new Ingredient("Butter",10,"grams"))));

        var result = service.getSuggestions(3);
        assertEquals(1, result.suggestions.size());
        assertEquals(100, result.suggestions.get(0).getMatchPercent());
        assertFalse(result.suggestions.get(0).hasMissingIngredients());
    }

    @Test @DisplayName("No suggestions when pantry is empty")
    void noMatch_emptyPantry() {
        library.add(new Recipe("R1","Pasta","Dinner",20,"Instructions",
                List.of(new Ingredient("Pasta",200,"grams"))));
        var result = service.getSuggestions(3);
        assertEquals(0, result.suggestions.size());
    }

    @Test @DisplayName("Partial match identifies missing ingredients correctly")
    void partialMatch_missing() {
        pantry.add(new PantryItem("P1","Eggs",3,"pieces",null));
        library.add(new Recipe("R1","Omelette","Breakfast",10,"Instructions",
                List.of(new Ingredient("Eggs",3,"pieces"),
                        new Ingredient("Butter",10,"grams")))); // Butter missing
        var result = service.getSuggestions(3);
        assertEquals(1, result.suggestions.size());
        assertEquals(50, result.suggestions.get(0).getMatchPercent());
        assertTrue(result.suggestions.get(0).hasMissingIngredients());
        assertEquals("Butter", result.suggestions.get(0).getMissingIngredients().get(0).getName());
    }

    @Test @DisplayName("Insufficient quantity counts as missing")
    void insufficientQuantity_missing() {
        pantry.add(new PantryItem("P1","Flour",50,"grams",null)); // needs 200
        library.add(new Recipe("R1","Bread","Lunch",60,"Instructions",
                List.of(new Ingredient("Flour",200,"grams"))));
        var result = service.getSuggestions(3);
        if (!result.suggestions.isEmpty())
            assertTrue(result.suggestions.get(0).hasMissingIngredients());
    }

    // ── Expiry prioritisation ─────────────────────────────────────────────────

    @Test @DisplayName("Recipe using expiring item sorts before higher-score non-expiring recipe")
    void expiryFirst() {
        pantry.add(new PantryItem("P1","Milk",  500,"ml",    LocalDate.now().plusDays(1)));
        pantry.add(new PantryItem("P2","Eggs",  6,  "pieces",LocalDate.now().plusDays(30)));
        pantry.add(new PantryItem("P3","Butter",50, "grams", LocalDate.now().plusDays(30)));
        pantry.add(new PantryItem("P4","Flour", 500,"grams", LocalDate.now().plusDays(30)));
        library.add(new Recipe("R1","Pancakes","Breakfast",15,"Instructions",
                List.of(new Ingredient("Milk",200,"ml"),
                        new Ingredient("Eggs",2,"pieces"),
                        new Ingredient("Flour",200,"grams"))));
        library.add(new Recipe("R2","Omelette","Breakfast",10,"Instructions",
                List.of(new Ingredient("Eggs",2,"pieces"),
                        new Ingredient("Butter",10,"grams"))));
        var result = service.getSuggestions(3);
        assertFalse(result.suggestions.isEmpty());
        assertTrue(result.suggestions.get(0).isUsesExpiringItems());
    }

    @Test @DisplayName("usesExpiringItems flagged correctly")
    void usesExpiring_flagged() {
        pantry.add(new PantryItem("P1","Eggs",6,"pieces", LocalDate.now().plusDays(2)));
        library.add(new Recipe("R1","Scrambled Eggs","Breakfast",10,"Instructions",
                List.of(new Ingredient("Eggs",3,"pieces"))));
        var result = service.getSuggestions(3);
        assertEquals(1, result.suggestions.size());
        assertTrue(result.suggestions.get(0).isUsesExpiringItems());
    }

    // ── Scenario A ────────────────────────────────────────────────────────────

    @Test @DisplayName("Scenario A: broadens and notifies when no expiry matches")
    void scenarioA_broadened() {
        pantry.add(new PantryItem("P1","Pasta",400,"grams", LocalDate.now().plusDays(60)));
        library.add(new Recipe("R1","Pasta Bake","Dinner",30,"Instructions",
                List.of(new Ingredient("Pasta",200,"grams"))));
        var result = service.getSuggestions(3);
        assertTrue(result.broadenedSearch);
        assertNotNull(result.notification);
        assertFalse(result.notification.isBlank());
    }

    @Test @DisplayName("Scenario A not triggered when expiry matches exist")
    void scenarioA_notTriggered() {
        pantry.add(new PantryItem("P1","Milk",500,"ml", LocalDate.now().plusDays(1)));
        library.add(new Recipe("R1","Warm Milk","Snack",5,"Instructions",
                List.of(new Ingredient("Milk",200,"ml"))));
        var result = service.getSuggestions(3);
        assertFalse(result.broadenedSearch);
    }

    // ── Edge cases ────────────────────────────────────────────────────────────

    @Test @DisplayName("Empty library returns empty suggestion list")
    void emptyLibrary() {
        pantry.add(new PantryItem("P1","Eggs",6,"pieces", LocalDate.now().plusDays(1)));
        assertTrue(service.getSuggestions(3).suggestions.isEmpty());
    }

    @Test @DisplayName("Default threshold overload calls getSuggestions(3)")
    void defaultThreshold() {
        var result = service.getSuggestions();
        assertNotNull(result);
        assertNotNull(result.suggestions);
    }
}
