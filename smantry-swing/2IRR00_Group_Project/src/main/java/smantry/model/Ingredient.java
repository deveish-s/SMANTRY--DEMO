package smantry.model;

/**
 * Represents a required ingredient within a Recipe.
 *
 * <p>Value object capturing name, required quantity, and unit of measurement.
 * Compared against PantryItem entries during matching in
 * RecipeMatchingService.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class Ingredient {

    private String name;
    private double requiredQuantity;
    private String unit;

    /** No-arg constructor required for Gson deserialisation. */
    public Ingredient() {
    }

    /**
     * Constructs an Ingredient with all fields.
     *
     * @param name             ingredient name; must not be blank
     * @param requiredQuantity amount needed; must be >= 0
     * @param unit             unit of measurement
     */
    public Ingredient(String name, double requiredQuantity, String unit) {
        this.name = name;
        this.requiredQuantity = requiredQuantity;
        this.unit = unit;
    }

    /**
     * Returns the ingredient name.
     *
     * @return name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the required quantity for this recipe.
     *
     * @return required quantity
     */
    public double getRequiredQuantity() {
        return requiredQuantity;
    }

    /**
     * Returns the unit of measurement.
     *
     * @return unit
     */
    public String getUnit() {
        return unit;
    }

    /**
     * Sets the ingredient name.
     *
     * @param name ingredient name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Sets the required quantity.
     *
     * @param requiredQuantity amount needed; must be >= 0
     */
    public void setRequiredQuantity(double requiredQuantity) {
        this.requiredQuantity = requiredQuantity;
    }

    /**
     * Sets the unit of measurement.
     *
     * @param unit unit string
     */
    public void setUnit(String unit) {
        this.unit = unit;
    }

    @Override
    public String toString() {
        return String.format("%s (%.2f %s)", name, requiredQuantity, unit);
    }

}
