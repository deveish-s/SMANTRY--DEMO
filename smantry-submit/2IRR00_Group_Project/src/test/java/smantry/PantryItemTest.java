package smantry;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import smantry.model.PantryItem;

/**
 * Unit tests for PantryItem.
 *
 * <p>Covers normal behaviour, boundary conditions, and robustness tests
 * including null expiry date and zero quantity.</p>
 */
@DisplayName("PantryItem")
class PantryItemTest {

    @Test
    @DisplayName("isNearExpiry returns true when item expires today")
    void nearExpiryToday() {
        PantryItem item = new PantryItem("1", "Milk", 500, "ml", LocalDate.now());
        assertTrue(item.isNearExpiry(3));
    }

    @Test
    @DisplayName("isNearExpiry returns true on exact threshold day")
    void nearExpiryExactThreshold() {
        PantryItem item = new PantryItem("1", "Eggs", 6, "pieces",
            LocalDate.now().plusDays(3));
        assertTrue(item.isNearExpiry(3));
    }

    @Test
    @DisplayName("isNearExpiry returns false beyond threshold")
    void nearExpiryBeyondThreshold() {
        PantryItem item = new PantryItem("1", "Flour", 1000, "g",
            LocalDate.now().plusDays(60));
        assertFalse(item.isNearExpiry(3));
    }

    @Test
    @DisplayName("isNearExpiry returns false when no expiry date set")
    void nearExpiryNullDate() {
        PantryItem item = new PantryItem("1", "Salt", 500, "g", null);
        assertFalse(item.isNearExpiry());
    }

    @Test
    @DisplayName("isNearExpiry returns false for already expired item")
    void nearExpiryAlreadyExpired() {
        PantryItem item = new PantryItem("1", "Yogurt", 200, "g",
            LocalDate.now().minusDays(1));
        assertFalse(item.isNearExpiry(3));
    }

    @Test
    @DisplayName("isExpired returns true for past expiry date")
    void expiredPastDate() {
        PantryItem item = new PantryItem("1", "Cheese", 100, "g",
            LocalDate.now().minusDays(1));
        assertTrue(item.isExpired());
    }

    @Test
    @DisplayName("isExpired returns false when expiry is today")
    void expiredToday() {
        PantryItem item = new PantryItem("1", "Butter", 250, "g", LocalDate.now());
        assertFalse(item.isExpired());
    }

    @Test
    @DisplayName("isExpired returns false when no expiry date set")
    void expiredNullDate() {
        PantryItem item = new PantryItem("1", "Rice", 1000, "g", null);
        assertFalse(item.isExpired());
    }

    @Test
    @DisplayName("daysUntilExpiry returns correct positive value")
    void daysUntilExpiryFuture() {
        PantryItem item = new PantryItem("1", "Pasta", 400, "g",
            LocalDate.now().plusDays(5));
        assertEquals(5, item.daysUntilExpiry());
    }

    @Test
    @DisplayName("daysUntilExpiry returns MAX_VALUE when no expiry date")
    void daysUntilExpiryNoDate() {
        PantryItem item = new PantryItem("1", "Honey", 300, "ml", null);
        assertEquals(Long.MAX_VALUE, item.daysUntilExpiry());
    }

    @Test
    @DisplayName("daysUntilExpiry returns negative for expired item")
    void daysUntilExpiryNegative() {
        PantryItem item = new PantryItem("1", "Milk", 200, "ml",
            LocalDate.now().minusDays(2));
        assertTrue(item.daysUntilExpiry() < 0);
    }

    @Test
    @DisplayName("getStatus returns correct labels for all states")
    void getStatusLabels() {
        PantryItem expired = new PantryItem("1", "A", 1, "g",
            LocalDate.now().minusDays(1));
        PantryItem expiring = new PantryItem("2", "B", 1, "g",
            LocalDate.now().plusDays(1));
        PantryItem fresh = new PantryItem("3", "C", 1, "g",
            LocalDate.now().plusDays(30));
        assertAll(
            () -> assertEquals("EXPIRED", expired.getStatus()),
            () -> assertEquals("NEAR EXPIRY", expiring.getStatus()),
            () -> assertEquals("OK", fresh.getStatus())
        );
    }

    @Test
    @DisplayName("setQuantity accepts zero as boundary value")
    void setQuantityZero() {
        PantryItem item = new PantryItem("1", "Eggs", 6, "pieces", null);
        item.setQuantity(0);
        assertEquals(0, item.getQuantity());
    }

    @Test
    @DisplayName("Constructor stores all fields correctly")
    void constructorStoresAllFields() {
        LocalDate expiry = LocalDate.now().plusDays(10);
        PantryItem item = new PantryItem("ID1", "Tomatoes", 3.0, "pieces", expiry);
        assertAll(
            () -> assertEquals("ID1", item.getId()),
            () -> assertEquals("Tomatoes", item.getName()),
            () -> assertEquals(3.0, item.getQuantity()),
            () -> assertEquals("pieces", item.getUnit()),
            () -> assertEquals(expiry, item.getExpirationDate())
        );
    }

}
