package smantry.model;

import java.util.Collections;
import java.util.List;

/**
 * Wraps a {@link Recipe} with pantry-matching metadata produced by
 * {@link smantry.service.RecipeMatchingService}.
 *
 * <p>Carries match score, missing ingredients (Scenario B), and whether any
 * near-expiry items are used. The natural ordering prioritises expiring-item
 * recipes, then sorts by descending match score.</p>
 *
 * <p><b>Design pattern (Strategy via Comparable):</b> The sort strategy
 * ("expiring first, then by score") is encapsulated here so
 * {@link smantry.service.RecipeMatchingService} simply calls
 * {@code Collections.sort()} with no knowledge of ordering logic.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class RecipeSuggestion implements Comparable<RecipeSuggestion> {

    private final Recipe          recipe;
    private final double          matchScore;
    private final List<Ingredient> missingIngredients;
    private final boolean         usesExpiringItems;

    /**
     * Constructs a {@code RecipeSuggestion}.
     *
     * <p><b>Pre-condition:</b> {@code recipe} must not be {@code null}.
     * {@code matchScore} must be in range [0.0, 1.0].</p>
     *
     * @param recipe             matched recipe
     * @param matchScore         fraction of owned ingredients (0.0–1.0)
     * @param missingIngredients ingredients not in the pantry; may be empty
     * @param usesExpiringItems  {@code true} if at least one expiring item is used
     */
    public RecipeSuggestion(Recipe recipe, double matchScore,
                            List<Ingredient> missingIngredients, boolean usesExpiringItems) {
        this.recipe             = recipe;
        this.matchScore         = matchScore;
        this.missingIngredients = missingIngredients != null
                ? Collections.unmodifiableList(missingIngredients)
                : Collections.emptyList();
        this.usesExpiringItems  = usesExpiringItems;
    }

    // ── Business logic ────────────────────────────────────────────────────────

    /**
     * Returns the match score as a rounded integer percentage (0–100).
     *
     * @return integer match percentage
     */
    public int getMatchPercent() { return (int) Math.round(matchScore * 100); }

    /**
     * Returns {@code true} if any ingredients are missing from the pantry.
     *
     * @return {@code true} when {@code missingIngredients} is non-empty
     */
    public boolean hasMissingIngredients() { return !missingIngredients.isEmpty(); }

    /**
     * Natural ordering: expiring-item recipes sort first, then descending match score.
     *
     * @param other the other suggestion to compare
     * @return negative, zero, or positive per {@link Comparable} contract
     */
    @Override
    public int compareTo(RecipeSuggestion other) {
        if (this.usesExpiringItems && !other.usesExpiringItems) return -1;
        if (!this.usesExpiringItems && other.usesExpiringItems)  return  1;
        return Double.compare(other.matchScore, this.matchScore);
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    /** @return the matched recipe */
    public Recipe           getRecipe()                { return recipe; }
    /** @return match score in [0.0, 1.0] */
    public double           getMatchScore()            { return matchScore; }
    /** @return unmodifiable list of missing ingredients */
    public List<Ingredient> getMissingIngredients()    { return missingIngredients; }
    /** @return {@code true} if at least one expiring item is used */
    public boolean          isUsesExpiringItems()      { return usesExpiringItems; }

    @Override
    public String toString() {
        return String.format("RecipeSuggestion{recipe='%s', match=%d%%, missing=%d, expiring=%b}",
                recipe.getName(), getMatchPercent(), missingIngredients.size(), usesExpiringItems);
    }
}
