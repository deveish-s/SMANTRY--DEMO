package smantry.service;

import smantry.model.*;
import smantry.repository.PantryRepository;
import smantry.repository.RecipeLibrary;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Core service implementing the "Get Recipe Suggestions" use-case.
 *
 * <p>Follows the Activity Diagram flow:</p>
 * <ol>
 *   <li>Collect pantry ingredients and identify expiring items.</li>
 *   <li>Find recipes using expiring items (prioritise by expiration date).</li>
 *   <li><b>Scenario A:</b> If no matches, broaden to full pantry and notify user.</li>
 *   <li>Score each candidate by percentage of owned ingredients.</li>
 *   <li><b>Scenario B:</b> Flag missing ingredients per recipe.</li>
 *   <li>Sort and return results.</li>
 * </ol>
 *
 * <p><b>Design pattern (Strategy via Comparable):</b> Sorting is delegated to
 * {@link RecipeSuggestion#compareTo}, keeping this service free of ordering logic.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class RecipeMatchingService {

    private final PantryRepository pantryRepository;
    private final RecipeLibrary    recipeLibrary;

    /**
     * Immutable result returned to the caller.
     */
    public static class SuggestionResult {
        /** Ranked list of recipe suggestions. */
        public final List<RecipeSuggestion> suggestions;
        /** {@code true} when Scenario A triggered (search was broadened). */
        public final boolean broadenedSearch;
        /** User-facing notification, or {@code null}. */
        public final String notification;

        /**
         * @param suggestions     ranked suggestion list
         * @param broadenedSearch {@code true} if Scenario A was triggered
         * @param notification    user message, or {@code null}
         */
        public SuggestionResult(List<RecipeSuggestion> suggestions,
                                boolean broadenedSearch, String notification) {
            this.suggestions     = Collections.unmodifiableList(suggestions);
            this.broadenedSearch = broadenedSearch;
            this.notification    = notification;
        }
    }

    /**
     * Constructs the service.
     *
     * @param pantry  pantry data store; must not be {@code null}
     * @param library recipe library; must not be {@code null}
     */
    public RecipeMatchingService(PantryRepository pantry, RecipeLibrary library) {
        this.pantryRepository = pantry;
        this.recipeLibrary    = library;
    }

    /**
     * Generates ranked recipe suggestions.
     *
     * <p><b>Pre-condition:</b> {@code nearExpiryDays} &ge; 0.</p>
     * <p><b>Post-condition:</b> result is never {@code null}; list may be empty.</p>
     *
     * @param nearExpiryDays days within which pantry items are considered expiring
     * @return ranked suggestions with notification if search was broadened
     */
    public SuggestionResult getSuggestions(int nearExpiryDays) {
        List<PantryItem> allItems      = pantryRepository.findAll();
        List<PantryItem> expiringItems = pantryRepository.findNearExpiry(nearExpiryDays);

        Set<String> expiringNames = expiringItems.stream()
                .map(i -> i.getName().toLowerCase())
                .collect(Collectors.toSet());

        List<Recipe> candidates = recipeLibrary.findByAnyIngredient(expiringNames);

        boolean broadened    = false;
        String  notification = null;

        // Scenario A: no expiry-item matches — broaden to full pantry
        if (candidates.isEmpty()) {
            broadened    = true;
            notification = "No recipes found for your expiring items. "
                         + "Showing suggestions based on your full pantry instead.";
            Set<String> allNames = allItems.stream()
                    .map(i -> i.getName().toLowerCase())
                    .collect(Collectors.toSet());
            candidates = recipeLibrary.findByAnyIngredient(allNames);
        }

        List<RecipeSuggestion> suggestions = candidates.stream()
                .map(r -> evaluate(r, allItems, expiringNames))
                .sorted()
                .collect(Collectors.toList());

        return new SuggestionResult(suggestions, broadened, notification);
    }

    /**
     * Calls {@link #getSuggestions(int)} with the default near-expiry threshold.
     *
     * @return suggestion result using {@link PantryItem#DEFAULT_NEAR_EXPIRY_DAYS}
     */
    public SuggestionResult getSuggestions() {
        return getSuggestions(PantryItem.DEFAULT_NEAR_EXPIRY_DAYS);
    }

    /**
     * Scores a single recipe against the current pantry.
     *
     * <p><b>Pre-condition:</b> all parameters must not be {@code null}.</p>
     *
     * @param recipe        recipe to evaluate
     * @param pantry        current pantry items
     * @param expiringNames lowercase names of near-expiry items
     * @return a {@link RecipeSuggestion} with score and missing-ingredient data
     */
    private RecipeSuggestion evaluate(Recipe recipe,
                                      List<PantryItem> pantry,
                                      Set<String> expiringNames) {
        List<Ingredient> required = recipe.getIngredients();
        if (required.isEmpty())
            return new RecipeSuggestion(recipe, 1.0, Collections.emptyList(), false);

        List<Ingredient> missing      = new ArrayList<>();
        boolean          usesExpiring = false;
        int              owned        = 0;

        for (Ingredient ing : required) {
            boolean inPantry = pantry.stream().anyMatch(p ->
                    p.getName().equalsIgnoreCase(ing.getName()) &&
                    p.getQuantity() >= ing.getRequiredQuantity());
            if (inPantry) {
                owned++;
                if (expiringNames.contains(ing.getName().toLowerCase()))
                    usesExpiring = true;
            } else {
                missing.add(ing);
            }
        }

        double score = (double) owned / required.size();
        return new RecipeSuggestion(recipe, score, missing, usesExpiring);
    }
}
