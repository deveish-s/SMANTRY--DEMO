package smantry;

import smantry.repository.*;
import smantry.server.ApiServer;
import smantry.service.*;

import java.io.File;

/**
 * Application entry point for SMANTRY.
 *
 * <p>Wires together all repositories, services, and the HTTP server.
 * On first run the bundled recipe databank is loaded automatically.
 * Data is persisted in a {@code smantry-data/} folder next to the JAR.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class Main {

    /**
     * Starts the SMANTRY application.
     *
     * @param args optional: first argument overrides the default port (7070)
     */
    public static void main(String[] args) {
        // ── Data directory ────────────────────────────────────────────────────
        File dataDir = new File("smantry-data");
        dataDir.mkdirs();

        // ── Repositories ──────────────────────────────────────────────────────
        PantryRepository       pantryRepo  = new PantryRepository(new File(dataDir, "pantry.json"));
        RecipeLibrary          recipeLib   = new RecipeLibrary(new File(dataDir, "recipes.json"));
        ShoppingListRepository shopRepo    = new ShoppingListRepository(new File(dataDir, "shopping.json"));

        // Seed bundled databank on first run (only when library is empty)
        if (recipeLib.count() == 0) {
            recipeLib.loadBundledDatabank();
        }

        // Purge zero-quantity items on startup
        int purged = pantryRepo.purgeZeroQuantityItems();
        if (purged > 0) System.out.println("[Startup] Purged " + purged + " zero-quantity item(s).");

        // ── Services ──────────────────────────────────────────────────────────
        PantryService         pantryService   = new PantryService(pantryRepo);
        RecipeService         recipeService   = new RecipeService(recipeLib);
        RecipeMatchingService matchingService = new RecipeMatchingService(pantryRepo, recipeLib);
        ShoppingListService   shoppingService = new ShoppingListService(shopRepo);

        // ── Start server ──────────────────────────────────────────────────────
        int port = 7070;
        if (args.length > 0) {
            try { port = Integer.parseInt(args[0]); }
            catch (NumberFormatException e) { System.err.println("Invalid port, using 7070."); }
        }

        try {
            new ApiServer(pantryService, recipeService, matchingService, shoppingService).start(port);
        } catch (Exception e) {
            System.err.println("Failed to start server: " + e.getMessage());
            System.exit(1);
        }
    }
}
