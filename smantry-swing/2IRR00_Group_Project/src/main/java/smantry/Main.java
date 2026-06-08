package smantry;

import java.io.File;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import smantry.gui.MainFrame;
import smantry.repository.PantryRepository;
import smantry.repository.RecipeLibrary;
import smantry.repository.ShoppingListRepository;
import smantry.service.PantryService;
import smantry.service.RecipeMatchingService;
import smantry.service.RecipeService;
import smantry.service.ShoppingListService;

/**
 * Application entry point for SMANTRY.
 *
 * <p>Wires all repositories and services together, then launches the
 * Java Swing graphical user interface on the Event Dispatch Thread.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class Main {

    /** Default data directory name. */
    private static final String DATA_DIR = "smantry-data";

    /**
     * Starts the SMANTRY application.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        File dataDir = new File(DATA_DIR);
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

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(
                    "javax.swing.plaf.nimbus.NimbusLookAndFeel"
                );
            } catch (Exception e) {
                System.err.println("Could not set Nimbus L&F: " + e.getMessage());
            }
            MainFrame frame = new MainFrame(
                pantryService, recipeService, matchingService, shoppingService
            );
            frame.setVisible(true);
        });
    }

}
