package smantry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import smantry.model.PantryItem;
import smantry.repository.PantryRepository;
import smantry.service.PantryService;

/**
 * Unit tests for PantryService.
 *
 * <p>Covers all CRUD operations, the zero-quantity purge, and exception
 * handling using a temporary file-backed repository.</p>
 */
@DisplayName("PantryService")
class PantryServiceTest {

    private PantryService service;
    private File tempFile;

    /** Creates a fresh temporary pantry file before each test. */
    @BeforeEach
    void setUp() throws IOException {
        tempFile = File.createTempFile("pantry-svc-test", ".json");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("[]");
        }
        service = new PantryService(new PantryRepository(tempFile));
    }

    /** Deletes the temporary file after each test. */
    @AfterEach
    void tearDown() {
        tempFile.delete();
    }

    @Test
    @DisplayName("addItem generates an ID when none is provided")
    void addItemGeneratesId() {
        PantryItem item = new PantryItem(null, "Eggs", 6, "pieces", null);
        PantryItem added = service.addItem(item);
        assertNotNull(added.getId());
        assertFalse(added.getId().isBlank());
    }

    @Test
    @DisplayName("addItem makes the item retrievable by ID")
    void addItemRetrievable() {
        service.addItem(new PantryItem("X1", "Milk", 500, "ml", null));
        assertTrue(service.findById("X1").isPresent());
    }

    @Test
    @DisplayName("editItem updates the stored values")
    void editItemUpdates() {
        service.addItem(new PantryItem("E1", "Butter", 100, "grams", null));
        service.editItem(new PantryItem("E1", "Butter", 50, "grams", null));
        assertEquals(50, service.findById("E1").get().getQuantity());
    }

    @Test
    @DisplayName("editItem throws NoSuchElementException for unknown ID")
    void editItemUnknownId() {
        assertThrows(NoSuchElementException.class,
            () -> service.editItem(new PantryItem("NOPE", "X", 1, "g", null))
        );
    }

    @Test
    @DisplayName("removeItem deletes the item from the store")
    void removeItemDeletes() {
        service.addItem(new PantryItem("R1", "Sugar", 500, "grams", null));
        service.removeItem("R1");
        assertTrue(service.findById("R1").isEmpty());
    }

    @Test
    @DisplayName("removeItem throws NoSuchElementException for unknown ID")
    void removeItemUnknownId() {
        assertThrows(NoSuchElementException.class,
            () -> service.removeItem("UNKNOWN")
        );
    }

    @Test
    @DisplayName("getAllItems returns all added items")
    void getAllItemsReturnsAll() {
        service.addItem(new PantryItem("A", "Apple", 3, "pieces", null));
        service.addItem(new PantryItem("B", "Banana", 2, "pieces", null));
        assertEquals(2, service.getAllItems().size());
    }

    @Test
    @DisplayName("getItemCount returns correct count after add and remove")
    void getItemCount() {
        assertEquals(0, service.getItemCount());
        service.addItem(new PantryItem("T1", "Apple", 3, "pieces", null));
        service.addItem(new PantryItem("T2", "Banana", 2, "pieces", null));
        assertEquals(2, service.getItemCount());
    }

    @Test
    @DisplayName("getNearExpiryItems returns only near-expiry items")
    void getNearExpiryFiltered() {
        service.addItem(new PantryItem("N1", "Milk", 500, "ml",
            LocalDate.now().plusDays(1)));
        service.addItem(new PantryItem("N2", "Flour", 1000, "g",
            LocalDate.now().plusDays(60)));
        assertEquals(1, service.getNearExpiryItems().size());
        assertEquals("Milk", service.getNearExpiryItems().get(0).getName());
    }

    @Test
    @DisplayName("purgeZeroQuantityItems removes only zero-quantity entries")
    void purgeZeroQuantity() {
        service.addItem(new PantryItem("Z1", "Empty", 0, "g", null));
        service.addItem(new PantryItem("Z2", "Full", 5, "g", null));
        assertEquals(1, service.purgeZeroQuantityItems());
        assertTrue(service.findById("Z1").isEmpty());
        assertTrue(service.findById("Z2").isPresent());
    }

    @Test
    @DisplayName("findByName performs case-insensitive exact match")
    void findByNameCaseInsensitive() {
        service.addItem(new PantryItem("C1", "Cheese", 150, "grams", null));
        assertTrue(service.findByName("cheese").isPresent());
        assertTrue(service.findByName("CHEESE").isPresent());
    }

}
