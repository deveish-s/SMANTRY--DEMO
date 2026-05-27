package smantry.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a single item stored in the user's pantry inventory.
 *
 * <p>Tracks name, quantity, unit of measurement, and optional expiration date.
 * Provides business-logic helpers used by the matching and suggestion services.</p>
 *
 * <p><b>Design pattern:</b> Domain entity in the Repository pattern — stored and
 * retrieved by {@link smantry.repository.PantryRepository}.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class PantryItem {

    /** Default number of days within which an item is considered "near expiry". */
    public static final int DEFAULT_NEAR_EXPIRY_DAYS = 3;

    private String    id;
    private String    name;
    private double    quantity;
    private String    unit;
    private LocalDate expirationDate;

    /** No-arg constructor required for Gson deserialisation. */
    public PantryItem() {}

    /**
     * Constructs a fully initialised {@code PantryItem}.
     *
     * @param id             unique identifier
     * @param name           display name; must not be blank
     * @param quantity       amount in stock; must be &ge; 0
     * @param unit           unit of measurement (e.g. "grams", "ml", "pieces")
     * @param expirationDate expiry date, or {@code null} if none
     */
    public PantryItem(String id, String name, double quantity,
                      String unit, LocalDate expirationDate) {
        this.id             = id;
        this.name           = name;
        this.quantity       = quantity;
        this.unit           = unit;
        this.expirationDate = expirationDate;
    }

    // ── Business logic ────────────────────────────────────────────────────────

    /**
     * Returns {@code true} if this item expires within {@code thresholdDays} days.
     *
     * <p><b>Pre-condition:</b> {@code thresholdDays} &ge; 0.</p>
     * <p><b>Post-condition:</b> returns {@code false} when {@code expirationDate} is {@code null}.</p>
     *
     * @param thresholdDays near-expiry window in days
     * @return {@code true} if expiry falls within the window
     */
    public boolean isNearExpiry(int thresholdDays) {
        if (expirationDate == null) return false;
        long d = ChronoUnit.DAYS.between(LocalDate.now(), expirationDate);
        return d >= 0 && d <= thresholdDays;
    }

    /**
     * Returns {@code true} if this item expires within {@link #DEFAULT_NEAR_EXPIRY_DAYS} days.
     *
     * @return {@code true} when near expiry using the default threshold
     */
    public boolean isNearExpiry() { return isNearExpiry(DEFAULT_NEAR_EXPIRY_DAYS); }

    /**
     * Returns {@code true} if the expiration date is in the past.
     *
     * <p><b>Post-condition:</b> returns {@code false} when {@code expirationDate} is {@code null}.</p>
     *
     * @return {@code true} if the item is expired
     */
    public boolean isExpired() {
        return expirationDate != null && expirationDate.isBefore(LocalDate.now());
    }

    /**
     * Returns days until expiry. Negative means already expired.
     *
     * <p><b>Post-condition:</b> returns {@link Long#MAX_VALUE} when no expiry date is set.</p>
     *
     * @return days until expiry, or {@code Long.MAX_VALUE} if no expiry date
     */
    public long daysUntilExpiry() {
        if (expirationDate == null) return Long.MAX_VALUE;
        return ChronoUnit.DAYS.between(LocalDate.now(), expirationDate);
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    /** @return unique identifier */
    public String    getId()                { return id; }
    /** @return display name */
    public String    getName()              { return name; }
    /** @return quantity in stock */
    public double    getQuantity()          { return quantity; }
    /** @return unit of measurement */
    public String    getUnit()              { return unit; }
    /** @return expiration date, or {@code null} */
    public LocalDate getExpirationDate()    { return expirationDate; }

    /** @param id unique identifier */
    public void setId(String id)                             { this.id = id; }
    /** @param name display name */
    public void setName(String name)                         { this.name = name; }
    /** @param quantity amount in stock; must be &ge; 0 */
    public void setQuantity(double quantity)                 { this.quantity = quantity; }
    /** @param unit unit of measurement */
    public void setUnit(String unit)                         { this.unit = unit; }
    /** @param expirationDate expiry date, or {@code null} to clear */
    public void setExpirationDate(LocalDate expirationDate)  { this.expirationDate = expirationDate; }

    @Override
    public String toString() {
        return String.format("PantryItem{id=%s, name=%s, qty=%.2f %s, expires=%s}",
                id, name, quantity, unit, expirationDate);
    }
}
