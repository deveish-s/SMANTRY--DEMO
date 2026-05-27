package smantry.service;

import smantry.model.PantryItem;
import smantry.repository.PantryRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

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
     * Constructs a {@code PantryService}.
     *
     * @param repository pantry data store; must not be {@code null}
     */
    public PantryService(PantryRepository repository) {
        this.repository = repository;
    }

    /**
     * Adds a new pantry item, generating an ID if one is not set.
     *
     * <p><b>Pre-condition:</b> {@code item.getName()} must not be blank.
     * {@code item.getQuantity()} must be &ge; 0.</p>
     * <p><b>Post-condition:</b> item is persisted with a non-blank ID.</p>
     *
     * @param item item to add; must not be {@code null}
     * @return the added item with its assigned ID
     */
    public PantryItem addItem(PantryItem item) {
        if (item.getId() == null || item.getId().isBlank())
            item.setId(UUID.randomUUID().toString().substring(0, 8));
        repository.add(item);
        return item;
    }

    /**
     * Updates an existing pantry item.
     *
     * <p><b>Pre-condition:</b> an item with the same ID must already exist.</p>
     *
     * @param item updated item; must not be {@code null}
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
     * <p><b>Pre-condition:</b> an item with {@code id} must exist.</p>
     *
     * @param id item ID to remove
     * @throws java.util.NoSuchElementException if not found
     */
    public void removeItem(String id) { repository.remove(id); }

    /** @return all pantry items */
    public List<PantryItem> getAllItems()              { return repository.findAll(); }

    /** @return items near expiry using the default threshold */
    public List<PantryItem> getNearExpiryItems()       { return repository.findNearExpiry(); }

    /**
     * @param days custom near-expiry threshold
     * @return items near expiry within {@code days} days
     */
    public List<PantryItem> getNearExpiryItems(int days) { return repository.findNearExpiry(days); }

    /** @param id item ID
     *  @return Optional containing the item, or empty */
    public Optional<PantryItem> findById(String id)    { return repository.findById(id); }

    /** @param name item name (case-insensitive)
     *  @return Optional containing the item, or empty */
    public Optional<PantryItem> findByName(String name){ return repository.findByName(name); }

    /**
     * Purges zero-quantity items (constraint: must not persist &gt; 24 hours).
     *
     * @return number of items removed
     */
    public int purgeZeroQuantityItems() { return repository.purgeZeroQuantityItems(); }
}
