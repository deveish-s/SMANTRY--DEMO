package smantry.model;

import java.util.Collections;
import java.util.List;

/**
 * Wraps a Recipe with pantry-matching metadata from RecipeMatchingService.
 *
 * <p>Carries match score, missing ingredients (Scenario B), and whether any
 * near-expiry items are used. Natural ordering prioritises expiring-item
 * recipes, then sorts by descending match score.</p>
 *
 * <p><b>Design pattern (Strategy via Comparable):</b> The sort strategy
 * is encapsulated here so RecipeMatchingService simply calls
 * Collections.sort() with no knowledge of ordering logic.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class RecipeSuggestion implements Comparable<RecipeSuggestion> {

    private final Recipe recipe;
    private final double matchScore;
    private final List<Ingredient> missingIngredients;
    private final boolean usesExpiringItems;

    /**
     * Constructs a RecipeSuggestion.
     *
     * <p><b>Pre-condition:</b> recipe must not be null.
     * matchScore must be in range [0.0, 1.0].</p>
     *
     * @param recipe             matched recipe
     * @param matchScore         fraction of owned ingredients (0.0 to 1.0)
     * @param missingIngredients ingredients not in the pantry; may be empty
     * @param usesExpiringItems  true if at least one expiring item is used
     */
    public RecipeSuggestion(Recipe recipe, double matchScore,
            List<Ingredient> missingIngredients, boolean usesExpiringItems) {
        this.recipe = recipe;
        this.matchScore = matchScore;
        this.missingIngredients = missingIngredients != null
            ? Collections.unmodifiableList(missingIngredients)
            : Collections.emptyList();
        this.usesExpiringItems = usesExpiringItems;
    }

    /**
     * Returns the match score as a rounded integer percentage (0 to 100).
     *
     * @return integer match percentage
     */
    public int getMatchPercent() {
        return (int) Math.round(matchScore * 100);
    }

    /**
     * Returns true if any ingredients are missing from the pantry.
     *
     * @return true when missingIngredients is non-empty
     */
    public boolean hasMissingIngredients() {
        return !missingIngredients.isEmpty();
    }

    /**
     * Returns true if this recipe can be cooked with current pantry stock.
     *
     * @return true when match is 100% and no ingredients are missing
     */
    public boolean isReadyToCook() {
        return getMatchPercent() == 100 && !hasMissingIngredients();
    }

    /**
     * Defines natural ordering for suggestions.
     *
     * <p>Expiring-item recipes sort first, then by descending match score.</p>
     *
     * @param other the other suggestion to compare
     * @return negative, zero, or positive per Comparable contract
     */
    @Override
    public int compareTo(RecipeSuggestion other) {
        if (this.usesExpiringItems && !other.usesExpiringItems) {
            return -1;
        }
        if (!this.usesExpiringItems && other.usesExpiringItems) {
            return 1;
        }
        return Double.compare(other.matchScore, this.matchScore);
    }

    /**
     * Returns the matched recipe.
     *
     * @return recipe
     */
    public Recipe getRecipe() {
        return recipe;
    }

    /**
     * Returns the match score in range [0.0, 1.0].
     *
     * @return match score
     */
    public double getMatchScore() {
        return matchScore;
    }

    /**
     * Returns an unmodifiable list of missing ingredients.
     *
     * @return missing ingredients
     */
    public List<Ingredient> getMissingIngredients() {
        return missingIngredients;
    }

    /**
     * Returns true if at least one expiring pantry item is used by this recipe.
     *
     * @return true if uses expiring items
     */
    public boolean isUsesExpiringItems() {
        return usesExpiringItems;
    }

    @Override
    public String toString() {
        return String.format(
            "RecipeSuggestion{recipe='%s', match=%d%%, missing=%d, expiring=%b}",
            recipe.getName(), getMatchPercent(),
            missingIngredients.size(), usesExpiringItems
        );
    }

}
