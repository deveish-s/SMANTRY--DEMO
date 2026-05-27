package smantry.model;

/**
 * Represents a required ingredient within a {@link Recipe}.
 *
 * <p>Value object that captures name, required quantity, and unit. Compared
 * against {@link PantryItem} entries during matching in
 * {@link smantry.service.RecipeMatchingService}.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class Ingredient {

    private String name;
    private double requiredQuantity;
    private String unit;

    /** No-arg constructor required for Gson deserialisation. */
    public Ingredient() {}

    /**
     * Constructs an {@code Ingredient}.
     *
     * @param name             ingredient name; must not be blank
     * @param requiredQuantity amount needed; must be &ge; 0
     * @param unit             unit of measurement
     */
    public Ingredient(String name, double requiredQuantity, String unit) {
        this.name             = name;
        this.requiredQuantity = requiredQuantity;
        this.unit             = unit;
    }

    /** @return ingredient name */
    public String getName()             { return name; }
    /** @return required quantity */
    public double getRequiredQuantity() { return requiredQuantity; }
    /** @return unit of measurement */
    public String getUnit()             { return unit; }

    /** @param name ingredient name */
    public void setName(String name)                         { this.name = name; }
    /** @param requiredQuantity amount needed; must be &ge; 0 */
    public void setRequiredQuantity(double requiredQuantity) { this.requiredQuantity = requiredQuantity; }
    /** @param unit unit of measurement */
    public void setUnit(String unit)                         { this.unit = unit; }

    @Override
    public String toString() {
        return String.format("%s (%.2f %s)", name, requiredQuantity, unit);
    }
}
