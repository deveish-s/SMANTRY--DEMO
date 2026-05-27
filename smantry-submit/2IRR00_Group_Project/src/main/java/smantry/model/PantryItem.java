package smantry.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a single item stored in the user's pantry inventory.
 *
 * <p>Tracks name, quantity, unit of measurement, and optional expiration date.
 * Provides business-logic helpers used by the matching and suggestion services.</p>
 *
 * <p><b>Design pattern:</b> Domain entity in the Repository pattern.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class PantryItem {

    /** Default number of days within which an item is considered near expiry. */
    public static final int DEFAULT_NEAR_EXPIRY_DAYS = 3;

    private String id;
    private String name;
    private double quantity;
    private String unit;
    private LocalDate expirationDate;

    /** No-arg constructor required for Gson deserialisation. */
    public PantryItem() {
    }

    /**
     * Constructs a fully initialised PantryItem.
     *
     * @param id             unique identifier
     * @param name           display name; must not be blank
     * @param quantity       amount in stock; must be >= 0
     * @param unit           unit of measurement (e.g. grams, ml, pieces)
     * @param expirationDate expiry date, or null if none
     */
    public PantryItem(String id, String name, double quantity,
            String unit, LocalDate expirationDate) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.expirationDate = expirationDate;
    }

    /**
     * Returns true if this item expires within the given number of days.
     *
     * <p><b>Pre-condition:</b> thresholdDays >= 0.</p>
     * <p><b>Post-condition:</b> returns false when expirationDate is null.</p>
     *
     * @param thresholdDays near-expiry window in days
     * @return true if expiry falls within the window
     */
    public boolean isNearExpiry(int thresholdDays) {
        if (expirationDate == null) {
            return false;
        }
        long days = ChronoUnit.DAYS.between(LocalDate.now(), expirationDate);
        return days >= 0 && days <= thresholdDays;
    }

    /**
     * Returns true if this item expires within DEFAULT_NEAR_EXPIRY_DAYS days.
     *
     * @return true when near expiry using the default threshold
     */
    public boolean isNearExpiry() {
        return isNearExpiry(DEFAULT_NEAR_EXPIRY_DAYS);
    }

    /**
     * Returns true if the expiration date is in the past.
     *
     * <p><b>Post-condition:</b> returns false when expirationDate is null.</p>
     *
     * @return true if the item is expired
     */
    public boolean isExpired() {
        return expirationDate != null && expirationDate.isBefore(LocalDate.now());
    }

    /**
     * Returns the number of days until this item expires.
     *
     * <p><b>Post-condition:</b> returns Long.MAX_VALUE when no expiry date is set.
     * Negative values indicate the item is already expired.</p>
     *
     * @return days until expiry, or Long.MAX_VALUE if no expiry date
     */
    public long daysUntilExpiry() {
        if (expirationDate == null) {
            return Long.MAX_VALUE;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), expirationDate);
    }

    /**
     * Returns a short status label for display purposes.
     *
     * @return EXPIRED, NEAR EXPIRY, or OK
     */
    public String getStatus() {
        if (isExpired()) {
            return "EXPIRED";
        }
        if (isNearExpiry()) {
            return "NEAR EXPIRY";
        }
        return "OK";
    }

    /**
     * Returns the unique identifier of this item.
     *
     * @return item ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the display name of this item.
     *
     * @return item name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the current quantity in stock.
     *
     * @return quantity
     */
    public double getQuantity() {
        return quantity;
    }

    /**
     * Returns the unit of measurement.
     *
     * @return unit (e.g. grams)
     */
    public String getUnit() {
        return unit;
    }

    /**
     * Returns the expiration date, or null if not set.
     *
     * @return expiration date or null
     */
    public LocalDate getExpirationDate() {
        return expirationDate;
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
     * Sets the display name.
     *
     * @param name new name; must not be blank
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Sets the quantity in stock.
     *
     * @param quantity new quantity; must be >= 0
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
     * Sets the expiration date.
     *
     * @param expirationDate expiry date, or null to clear
     */
    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }

    @Override
    public String toString() {
        return String.format(
            "PantryItem{id=%s, name=%s, qty=%.2f %s, expires=%s}",
            id, name, quantity, unit, expirationDate
        );
    }

}
