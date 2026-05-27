package smantry.model;

/**
 * Represents a single item on the user's shopping list.
 *
 * <p>Created automatically when the user adds missing recipe ingredients
 * (Use-Case Scenario B). Items can be checked off once purchased.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class ShoppingListItem {

    private String id;
    private String name;
    private double quantity;
    private String unit;
    private boolean checked;

    /** No-arg constructor required for Gson deserialisation. */
    public ShoppingListItem() {
    }

    /**
     * Constructs an unchecked ShoppingListItem.
     *
     * @param id       unique identifier
     * @param name     ingredient name; must not be blank
     * @param quantity amount needed; must be >= 0
     * @param unit     unit of measurement
     */
    public ShoppingListItem(String id, String name, double quantity, String unit) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.checked = false;
    }

    /**
     * Returns the unique identifier.
     *
     * @return item ID
     */
    public String getId() {
        return id;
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
     * Returns the quantity needed.
     *
     * @return quantity
     */
    public double getQuantity() {
        return quantity;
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
     * Returns true if this item has been purchased and checked off.
     *
     * @return true if checked
     */
    public boolean isChecked() {
        return checked;
    }

    /**
     * Sets the unique identifier.
     *
     * @param id unique identifier
     */
    public void setId(String id) {
        this.id = id;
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
     * Sets the quantity needed.
     *
     * @param quantity amount needed; must be >= 0
     */
    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    /**
     * Sets the unit of measurement.
     *
     * @param unit unit string
     */
    public void setUnit(String unit) {
        this.unit = unit;
    }

    /**
     * Sets the checked state of this item.
     *
     * @param checked true to mark as purchased
     */
    public void setChecked(boolean checked) {
        this.checked = checked;
    }

}
