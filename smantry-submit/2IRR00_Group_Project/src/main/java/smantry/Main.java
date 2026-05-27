package smantry;

import java.io.File;
import smantry.repository.PantryRepository;
import smantry.repository.RecipeLibrary;
import smantry.repository.ShoppingListRepository;
import smantry.server.ApiServer;
import smantry.service.PantryService;
import smantry.service.RecipeMatchingService;
import smantry.service.RecipeService;
import smantry.service.ShoppingListService;

/**
 * Application entry point for SMANTRY.
 *
 * <p>Wires all repositories, services, and the HTTP server together.
 * On first run the bundled recipe databank is loaded automatically.
 * All data is persisted in a smantry-data/ folder next to the JAR.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class Main {

    /** Default HTTP port if no argument is provided. */
    private static final int DEFAULT_PORT = 7070;

    /**
     * Starts the SMANTRY application.
     *
     * @param args optional: first argument overrides the default port 7070
     */
    public static void main(String[] args) {
        File dataDir = new File("smantry-data");
        dataDir.mkdirs();

        PantryRepository pantryRepo = new PantryRepository(
            new File(dataDir, "pantry.json")
        );
        RecipeLibrary recipeLib = new RecipeLibrary(
            new File(dataDir, "recipes.json")
        );
        ShoppingListRepository shopRepo = new ShoppingListRepository(
            new File(dataDir, "shopping.json")
        );

        if (recipeLib.count() == 0) {
            recipeLib.loadBundledDatabank();
        }

        int purged = pantryRepo.purgeZeroQuantityItems();
        if (purged > 0) {
            System.out.println("[Startup] Purged " + purged + " zero-quantity item(s).");
        }

        PantryService pantryService = new PantryService(pantryRepo);
        RecipeService recipeService = new RecipeService(recipeLib);
        RecipeMatchingService matchingService = new RecipeMatchingService(
            pantryRepo, recipeLib
        );
        ShoppingListService shoppingService = new ShoppingListService(shopRepo);

        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port argument, using " + DEFAULT_PORT);
            }
        }

        try {
            new ApiServer(
                pantryService, recipeService, matchingService, shoppingService
            ).start(port);
        } catch (Exception e) {
            System.err.println("Failed to start server: " + e.getMessage());
            System.exit(1);
        }
    }

}
