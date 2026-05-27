package smantry;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import smantry.model.PantryItem;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link PantryItem}.
 * Covers normal behaviour, boundary conditions, and robustness.
 */
@DisplayName("PantryItem")
class PantryItemTest {

    @Test @DisplayName("isNearExpiry true when expires today")
    void nearExpiry_today() {
        PantryItem i = new PantryItem("1","Milk",500,"ml", LocalDate.now());
        assertTrue(i.isNearExpiry(3));
    }

    @Test @DisplayName("isNearExpiry true on exact threshold day")
    void nearExpiry_exactThreshold() {
        PantryItem i = new PantryItem("1","Eggs",6,"pieces", LocalDate.now().plusDays(3));
        assertTrue(i.isNearExpiry(3));
    }

    @Test @DisplayName("isNearExpiry false beyond threshold")
    void nearExpiry_beyond() {
        PantryItem i = new PantryItem("1","Flour",1000,"g", LocalDate.now().plusDays(60));
        assertFalse(i.isNearExpiry(3));
    }

    @Test @DisplayName("isNearExpiry false when no expiry date")
    void nearExpiry_null() {
        PantryItem i = new PantryItem("1","Salt",500,"g", null);
        assertFalse(i.isNearExpiry());
    }

    @Test @DisplayName("isNearExpiry false for already-expired item")
    void nearExpiry_expired() {
        PantryItem i = new PantryItem("1","Yogurt",200,"g", LocalDate.now().minusDays(1));
        assertFalse(i.isNearExpiry(3));
    }

    @Test @DisplayName("isExpired true for past date")
    void expired_past() {
        PantryItem i = new PantryItem("1","Cheese",100,"g", LocalDate.now().minusDays(1));
        assertTrue(i.isExpired());
    }

    @Test @DisplayName("isExpired false for today")
    void expired_today() {
        PantryItem i = new PantryItem("1","Butter",250,"g", LocalDate.now());
        assertFalse(i.isExpired());
    }

    @Test @DisplayName("isExpired false when no expiry date")
    void expired_null() {
        PantryItem i = new PantryItem("1","Rice",1000,"g", null);
        assertFalse(i.isExpired());
    }

    @Test @DisplayName("daysUntilExpiry returns correct positive value")
    void days_future() {
        PantryItem i = new PantryItem("1","Pasta",400,"g", LocalDate.now().plusDays(5));
        assertEquals(5, i.daysUntilExpiry());
    }

    @Test @DisplayName("daysUntilExpiry returns MAX_VALUE when no date")
    void days_noDate() {
        PantryItem i = new PantryItem("1","Honey",300,"ml", null);
        assertEquals(Long.MAX_VALUE, i.daysUntilExpiry());
    }

    @Test @DisplayName("daysUntilExpiry negative when expired")
    void days_negative() {
        PantryItem i = new PantryItem("1","Milk",200,"ml", LocalDate.now().minusDays(2));
        assertTrue(i.daysUntilExpiry() < 0);
    }

    @Test @DisplayName("setQuantity accepts zero boundary")
    void setQuantity_zero() {
        PantryItem i = new PantryItem("1","Eggs",6,"pieces", null);
        i.setQuantity(0);
        assertEquals(0, i.getQuantity());
    }

    @Test @DisplayName("Constructor stores all fields")
    void constructor_fields() {
        LocalDate exp = LocalDate.now().plusDays(10);
        PantryItem i = new PantryItem("ID1","Tomatoes",3.0,"pieces",exp);
        assertAll(
            () -> assertEquals("ID1",      i.getId()),
            () -> assertEquals("Tomatoes", i.getName()),
            () -> assertEquals(3.0,        i.getQuantity()),
            () -> assertEquals("pieces",   i.getUnit()),
            () -> assertEquals(exp,        i.getExpirationDate())
        );
    }
}
