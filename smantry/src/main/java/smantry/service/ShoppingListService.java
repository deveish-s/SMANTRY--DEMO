package smantry.service;

import smantry.model.Ingredient;
import smantry.model.ShoppingListItem;
import smantry.repository.ShoppingListRepository;

import java.util.List;
import java.util.UUID;

/**
 * Service for shopping list use-cases.
 *
 * <p>Supports adding missing ingredients from recipe suggestions (Scenario B),
 * toggling items as purchased, and clearing the list.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class ShoppingListService {

    private final ShoppingListRepository repository;

    /**
     * @param repository shopping list data store; must not be {@code null}
     */
    public ShoppingListService(ShoppingListRepository repository) {
        this.repository = repository;
    }

    /**
     * Adds all missing ingredients from a recipe to the shopping list.
     *
     * @param ingredients list of missing ingredients; must not be {@code null}
     */
    public void addFromMissingIngredients(List<Ingredient> ingredients) {
        for (Ingredient ing : ingredients) {
            ShoppingListItem item = new ShoppingListItem(
                    UUID.randomUUID().toString().substring(0, 8),
                    ing.getName(), ing.getRequiredQuantity(), ing.getUnit());
            repository.add(item);
        }
    }

    /**
     * Adds a single shopping list item, generating an ID if not set.
     *
     * @param item item to add; must not be {@code null}
     */
    public void addItem(ShoppingListItem item) {
        if (item.getId() == null || item.getId().isBlank())
            item.setId(UUID.randomUUID().toString().substring(0, 8));
        repository.add(item);
    }

    /**
     * Removes an item by ID.
     *
     * @param id item ID to remove
     */
    public void removeItem(String id)    { repository.remove(id); }

    /**
     * Toggles the checked state of an item.
     *
     * @param id item ID to toggle
     */
    public void toggleChecked(String id) { repository.toggleChecked(id); }

    /** Removes all items from the list. */
    public void clearAll()               { repository.clear(); }

    /** @return all shopping list items */
    public List<ShoppingListItem> getAll() { return repository.findAll(); }
}
