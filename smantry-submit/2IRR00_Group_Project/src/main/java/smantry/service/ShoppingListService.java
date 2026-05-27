package smantry.service;

import java.util.List;
import java.util.UUID;
import smantry.model.Ingredient;
import smantry.model.ShoppingListItem;
import smantry.repository.ShoppingListRepository;

/**
 * Service for shopping list use-cases.
 *
 * <p>Supports adding missing recipe ingredients (Scenario B), toggling
 * items as purchased, and clearing the list.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class ShoppingListService {

    private final ShoppingListRepository repository;

    /**
     * Constructs a ShoppingListService backed by the given repository.
     *
     * @param repository shopping list data store; must not be null
     */
    public ShoppingListService(ShoppingListRepository repository) {
        this.repository = repository;
    }

    /**
     * Adds all given ingredients to the shopping list as new items.
     *
     * <p>Used to populate the list from Scenario B missing ingredients.</p>
     *
     * @param ingredients list of missing ingredients; must not be null
     */
    public void addFromMissingIngredients(List<Ingredient> ingredients) {
        for (Ingredient ingredient : ingredients) {
            ShoppingListItem item = new ShoppingListItem(
                UUID.randomUUID().toString().substring(0, 8),
                ingredient.getName(),
                ingredient.getRequiredQuantity(),
                ingredient.getUnit()
            );
            repository.add(item);
        }
    }

    /**
     * Adds a single shopping list item, generating an ID if not set.
     *
     * @param item item to add; must not be null
     */
    public void addItem(ShoppingListItem item) {
        if (item.getId() == null || item.getId().isBlank()) {
            item.setId(UUID.randomUUID().toString().substring(0, 8));
        }
        repository.add(item);
    }

    /**
     * Removes an item from the shopping list by ID.
     *
     * @param id item ID to remove
     */
    public void removeItem(String id) {
        repository.remove(id);
    }

    /**
     * Toggles the checked state of a shopping list item.
     *
     * @param id item ID to toggle
     */
    public void toggleChecked(String id) {
        repository.toggleChecked(id);
    }

    /** Removes all items from the shopping list. */
    public void clearAll() {
        repository.clear();
    }

    /**
     * Returns all items currently on the shopping list.
     *
     * @return all shopping list items
     */
    public List<ShoppingListItem> getAll() {
        return repository.findAll();
    }

}
