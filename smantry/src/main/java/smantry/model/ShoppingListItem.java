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

    private String  id;
    private String  name;
    private double  quantity;
    private String  unit;
    private boolean checked;

    /** No-arg constructor required for Gson deserialisation. */
    public ShoppingListItem() {}

    /**
     * Constructs an unchecked {@code ShoppingListItem}.
     *
     * @param id       unique identifier
     * @param name     ingredient name; must not be blank
     * @param quantity amount needed; must be &ge; 0
     * @param unit     unit of measurement
     */
    public ShoppingListItem(String id, String name, double quantity, String unit) {
        this.id       = id;
        this.name     = name;
        this.quantity = quantity;
        this.unit     = unit;
        this.checked  = false;
    }

    /** @return unique identifier */
    public String  getId()       { return id; }
    /** @return ingredient name */
    public String  getName()     { return name; }
    /** @return quantity needed */
    public double  getQuantity() { return quantity; }
    /** @return unit of measurement */
    public String  getUnit()     { return unit; }
    /** @return {@code true} if purchased/checked off */
    public boolean isChecked()   { return checked; }

    /** @param id unique identifier */
    public void setId(String id)            { this.id = id; }
    /** @param name ingredient name */
    public void setName(String name)        { this.name = name; }
    /** @param quantity amount needed; must be &ge; 0 */
    public void setQuantity(double q)       { this.quantity = q; }
    /** @param unit unit of measurement */
    public void setUnit(String unit)        { this.unit = unit; }
    /** @param checked {@code true} to mark as purchased */
    public void setChecked(boolean checked) { this.checked = checked; }
}
