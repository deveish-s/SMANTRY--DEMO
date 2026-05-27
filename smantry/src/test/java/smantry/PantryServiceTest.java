package smantry;

import org.junit.jupiter.api.*;
import smantry.model.PantryItem;
import smantry.repository.PantryRepository;
import smantry.service.PantryService;

import java.io.File;
import java.io.FileWriter;
import java.time.LocalDate;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link PantryService}.
 */
@DisplayName("PantryService")
class PantryServiceTest {

    private PantryService service;
    private File tempFile;

    @BeforeEach
    void setUp() throws Exception {
        tempFile = File.createTempFile("pantry-test", ".json");
        try (FileWriter fw = new FileWriter(tempFile)) { fw.write("[]"); }
        service = new PantryService(new PantryRepository(tempFile));
    }

    @AfterEach
    void tearDown() { tempFile.delete(); }

    @Test @DisplayName("addItem generates ID when none provided")
    void add_generatesId() {
        PantryItem item = new PantryItem(null,"Eggs",6,"pieces",null);
        PantryItem added = service.addItem(item);
        assertNotNull(added.getId());
        assertFalse(added.getId().isBlank());
    }

    @Test @DisplayName("addItem makes item retrievable")
    void add_retrievable() {
        service.addItem(new PantryItem("X1","Milk",500,"ml",null));
        assertTrue(service.findById("X1").isPresent());
    }

    @Test @DisplayName("editItem updates stored values")
    void edit_updates() {
        service.addItem(new PantryItem("E1","Butter",100,"grams",null));
        service.editItem(new PantryItem("E1","Butter",50,"grams",null));
        assertEquals(50, service.findById("E1").get().getQuantity());
    }

    @Test @DisplayName("editItem throws for unknown ID")
    void edit_unknownId() {
        assertThrows(NoSuchElementException.class,
                () -> service.editItem(new PantryItem("NOPE","X",1,"g",null)));
    }

    @Test @DisplayName("removeItem deletes the item")
    void remove_deletes() {
        service.addItem(new PantryItem("R1","Sugar",500,"grams",null));
        service.removeItem("R1");
        assertTrue(service.findById("R1").isEmpty());
    }

    @Test @DisplayName("removeItem throws for unknown ID")
    void remove_unknownId() {
        assertThrows(NoSuchElementException.class, () -> service.removeItem("UNKNOWN"));
    }

    @Test @DisplayName("getAllItems returns all added items")
    void getAll_returnsAll() {
        service.addItem(new PantryItem("A","Apple",3,"pieces",null));
        service.addItem(new PantryItem("B","Banana",2,"pieces",null));
        assertEquals(2, service.getAllItems().size());
    }

    @Test @DisplayName("getNearExpiryItems returns only near-expiry items")
    void nearExpiry_filtered() {
        service.addItem(new PantryItem("N1","Milk",500,"ml", LocalDate.now().plusDays(1)));
        service.addItem(new PantryItem("N2","Flour",1000,"g", LocalDate.now().plusDays(60)));
        assertEquals(1, service.getNearExpiryItems().size());
        assertEquals("Milk", service.getNearExpiryItems().get(0).getName());
    }

    @Test @DisplayName("purgeZeroQuantityItems removes only zero-quantity entries")
    void purge_zeroQuantity() {
        service.addItem(new PantryItem("Z1","Empty",0,"g",null));
        service.addItem(new PantryItem("Z2","Full",5,"g",null));
        assertEquals(1, service.purgeZeroQuantityItems());
        assertTrue(service.findById("Z1").isEmpty());
        assertTrue(service.findById("Z2").isPresent());
    }

    @Test @DisplayName("findByName is case-insensitive")
    void findByName_caseInsensitive() {
        service.addItem(new PantryItem("C1","Cheese",150,"grams",null));
        assertTrue(service.findByName("cheese").isPresent());
        assertTrue(service.findByName("CHEESE").isPresent());
    }
}
