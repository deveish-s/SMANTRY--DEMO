package smantry.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import smantry.model.PantryItem;
import smantry.repository.PantryRepository;

/**
 * Service layer for all pantry-management use-cases.
 *
 * <p><b>Design pattern (Facade):</b> Provides a single simplified entry point
 * for pantry operations, hiding repository complexity from the REST layer.</p>
 *
 * <p>Covered use-cases: Add Item, Edit Item, Remove Item, View Pantry Items.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class PantryService {

    private final PantryRepository repository;

    /**
     * Constructs a PantryService backed by the given repository.
     *
     * @param repository pantry data store; must not be null
     */
    public PantryService(PantryRepository repository) {
        this.repository = repository;
    }

    /**
     * Adds a new pantry item, generating an ID if one is not provided.
     *
     * <p><b>Pre-condition:</b> item.getName() must not be blank.
     * item.getQuantity() must be >= 0.</p>
     * <p><b>Post-condition:</b> item is persisted with a non-blank ID.</p>
     *
     * @param item item to add; must not be null
     * @return the added item with its assigned ID
     */
    public PantryItem addItem(PantryItem item) {
        if (item.getId() == null || item.getId().isBlank()) {
            item.setId(UUID.randomUUID().toString().substring(0, 8));
        }
        repository.add(item);
        return item;
    }

    /**
     * Updates an existing pantry item.
     *
     * <p><b>Pre-condition:</b> an item with the same ID must already exist.</p>
     * <p><b>Post-condition:</b> updated item is persisted to file.</p>
     *
     * @param item updated item; must not be null
     * @return the updated item
     * @throws java.util.NoSuchElementException if the ID is not found
     */
    public PantryItem editItem(PantryItem item) {
        repository.update(item);
        return item;
    }

    /**
     * Removes a pantry item by ID.
     *
     * <p><b>Pre-condition:</b> an item with the given ID must exist.</p>
     * <p><b>Post-condition:</b> item is no longer in the store.</p>
     *
     * @param id item ID to remove
     * @throws java.util.NoSuchElementException if not found
     */
    public void removeItem(String id) {
        repository.remove(id);
    }

    /**
     * Returns all pantry items.
     *
     * @return unmodifiable list of all items
     */
    public List<PantryItem> getAllItems() {
        return repository.findAll();
    }

    /**
     * Returns items near expiry using the default threshold.
     *
     * @return near-expiry items sorted by earliest expiry
     */
    public List<PantryItem> getNearExpiryItems() {
        return repository.findNearExpiry();
    }

    /**
     * Returns items near expiry within a custom threshold.
     *
     * @param days custom near-expiry threshold in days
     * @return near-expiry items sorted by earliest expiry
     */
    public List<PantryItem> getNearExpiryItems(int days) {
        return repository.findNearExpiry(days);
    }

    /**
     * Returns the total number of items in the pantry.
     *
     * @return item count
     */
    public int getItemCount() {
        return repository.findAll().size();
    }

    /**
     * Finds a pantry item by its unique ID.
     *
     * @param id item ID to look up
     * @return Optional containing the item, or empty if not found
     */
    public Optional<PantryItem> findById(String id) {
        return repository.findById(id);
    }

    /**
     * Finds a pantry item by name (case-insensitive exact match).
     *
     * @param name item name to look up
     * @return Optional containing the item, or empty if not found
     */
    public Optional<PantryItem> findByName(String name) {
        return repository.findByName(name);
    }

    /**
     * Purges zero-quantity items from the pantry.
     *
     * <p>Satisfies the constraint that zero-quantity items must not persist
     * for more than 24 hours. Called on startup and shutdown.</p>
     *
     * @return number of items removed
     */
    public int purgeZeroQuantityItems() {
        return repository.purgeZeroQuantityItems();
    }

}
