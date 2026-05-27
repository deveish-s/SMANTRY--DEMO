package smantry.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import smantry.model.Ingredient;
import smantry.model.PantryItem;
import smantry.model.Recipe;
import smantry.model.RecipeSuggestion;
import smantry.repository.PantryRepository;
import smantry.repository.RecipeLibrary;

/**
 * Core service implementing the Get Recipe Suggestions use-case.
 *
 * <p>Follows the Activity Diagram flow:</p>
 * <ol>
 *   <li>Collect pantry ingredients and identify expiring items.</li>
 *   <li>Find recipes using expiring items (prioritise by expiration date).</li>
 *   <li><b>Scenario A:</b> If no matches, broaden to full pantry and notify.</li>
 *   <li>Score each candidate by percentage of owned ingredients.</li>
 *   <li><b>Scenario B:</b> Flag missing ingredients per recipe.</li>
 *   <li>Sort and return results.</li>
 * </ol>
 *
 * <p><b>Design pattern (Strategy via Comparable):</b> Sorting is delegated to
 * RecipeSuggestion.compareTo, keeping this service free of ordering logic.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class RecipeMatchingService {

    private final PantryRepository pantryRepository;
    private final RecipeLibrary recipeLibrary;

    /**
     * Immutable result returned to the caller of getSuggestions.
     */
    public static class SuggestionResult {

        /** Ranked list of recipe suggestions. */
        public final List<RecipeSuggestion> suggestions;

        /** True when Scenario A triggered and search was broadened. */
        public final boolean broadenedSearch;

        /** User-facing notification message, or null. */
        public final String notification;

        /**
         * Constructs a SuggestionResult.
         *
         * @param suggestions     ranked suggestion list
         * @param broadenedSearch true if Scenario A was triggered
         * @param notification    user message, or null
         */
        public SuggestionResult(List<RecipeSuggestion> suggestions,
                boolean broadenedSearch, String notification) {
            this.suggestions = Collections.unmodifiableList(suggestions);
            this.broadenedSearch = broadenedSearch;
            this.notification = notification;
        }

    }

    /**
     * Constructs the service with its required dependencies.
     *
     * @param pantry  pantry data store; must not be null
     * @param library recipe library; must not be null
     */
    public RecipeMatchingService(PantryRepository pantry, RecipeLibrary library) {
        this.pantryRepository = pantry;
        this.recipeLibrary = library;
    }

    /**
     * Generates ranked recipe suggestions based on current pantry contents.
     *
     * <p><b>Pre-condition:</b> nearExpiryDays >= 0.</p>
     * <p><b>Post-condition:</b> result is never null; list may be empty.</p>
     *
     * @param nearExpiryDays days within which pantry items are considered expiring
     * @return ranked suggestions with notification if search was broadened
     */
    public SuggestionResult getSuggestions(int nearExpiryDays) {
        List<PantryItem> allItems = pantryRepository.findAll();
        List<PantryItem> expiringItems = pantryRepository.findNearExpiry(nearExpiryDays);

        Set<String> expiringNames = expiringItems.stream()
            .map(item -> item.getName().toLowerCase())
            .collect(Collectors.toSet());

        List<Recipe> candidates = recipeLibrary.findByAnyIngredient(expiringNames);

        boolean broadened = false;
        String notification = null;

        if (candidates.isEmpty()) {
            broadened = true;
            notification = "No recipes found for your expiring items. "
                + "Showing suggestions based on your full pantry instead.";
            Set<String> allNames = allItems.stream()
                .map(item -> item.getName().toLowerCase())
                .collect(Collectors.toSet());
            candidates = recipeLibrary.findByAnyIngredient(allNames);
        }

        List<RecipeSuggestion> suggestions = candidates.stream()
            .map(recipe -> evaluate(recipe, allItems, expiringNames))
            .sorted()
            .collect(Collectors.toList());

        return new SuggestionResult(suggestions, broadened, notification);
    }

    /**
     * Calls getSuggestions using the default near-expiry threshold.
     *
     * @return suggestion result using PantryItem.DEFAULT_NEAR_EXPIRY_DAYS
     */
    public SuggestionResult getSuggestions() {
        return getSuggestions(PantryItem.DEFAULT_NEAR_EXPIRY_DAYS);
    }

    /**
     * Returns only fully matchable suggestions (100% ingredients available).
     *
     * @return list of recipes that can be cooked immediately
     */
    public List<RecipeSuggestion> getReadyToCook() {
        return getSuggestions().suggestions.stream()
            .filter(suggestion -> suggestion.getMatchPercent() == 100)
            .collect(Collectors.toList());
    }

    /**
     * Scores a single recipe against the current pantry.
     *
     * <p><b>Pre-condition:</b> recipe, pantry, and expiringNames must not be null.</p>
     *
     * @param recipe        recipe to evaluate
     * @param pantry        current pantry items
     * @param expiringNames lowercase names of near-expiry pantry items
     * @return a RecipeSuggestion with score and missing-ingredient data
     */
    private RecipeSuggestion evaluate(Recipe recipe,
            List<PantryItem> pantry, Set<String> expiringNames) {
        List<Ingredient> required = recipe.getIngredients();
        if (required.isEmpty()) {
            return new RecipeSuggestion(recipe, 1.0, Collections.emptyList(), false);
        }

        List<Ingredient> missing = new ArrayList<>();
        boolean usesExpiring = false;
        int owned = 0;

        for (Ingredient ingredient : required) {
            boolean inPantry = pantry.stream().anyMatch(item ->
                item.getName().equalsIgnoreCase(ingredient.getName())
                    && item.getQuantity() >= ingredient.getRequiredQuantity()
            );
            if (inPantry) {
                owned++;
                if (expiringNames.contains(ingredient.getName().toLowerCase())) {
                    usesExpiring = true;
                }
            } else {
                missing.add(ingredient);
            }
        }

        double score = (double) owned / required.size();
        return new RecipeSuggestion(recipe, score, missing, usesExpiring);
    }

}
