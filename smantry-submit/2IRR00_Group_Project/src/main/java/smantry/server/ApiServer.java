package smantry.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.Writer;
import java.io.FileWriter;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.Executors;
import smantry.model.PantryItem;
import smantry.model.Recipe;
import smantry.model.RecipeSuggestion;
import smantry.model.ShoppingListItem;
import smantry.repository.LocalDateAdapter;
import smantry.service.PantryService;
import smantry.service.RecipeMatchingService;
import smantry.service.RecipeService;
import smantry.service.ShoppingListService;

/**
 * Embedded HTTP server built on the JDK built-in HttpServer.
 *
 * <p>Serves the browser GUI from the classpath (public/index.html) and exposes
 * a REST API under /api/. No external HTTP framework is required — the only
 * external dependency is Gson for JSON serialisation.</p>
 *
 * <p><b>Design pattern (Facade):</b> Provides a single start(int) method that
 * wires all routes and starts the server.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class ApiServer {

    private final PantryService pantryService;
    private final RecipeService recipeService;
    private final RecipeMatchingService matchingService;
    private final ShoppingListService shoppingService;
    private final Gson gson;

    /**
     * Constructs the server with all required services.
     *
     * @param pantryService   pantry management service
     * @param recipeService   recipe library service
     * @param matchingService recipe suggestion service
     * @param shoppingService shopping list service
     */
    public ApiServer(PantryService pantryService, RecipeService recipeService,
            RecipeMatchingService matchingService, ShoppingListService shoppingService) {
        this.pantryService = pantryService;
        this.recipeService = recipeService;
        this.matchingService = matchingService;
        this.shoppingService = shoppingService;
        this.gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .create();
    }

    /**
     * Starts the HTTP server on the given port and registers all routes.
     *
     * <p><b>Pre-condition:</b> port must be a valid TCP port (1 to 65535).</p>
     * <p><b>Post-condition:</b> server is listening and the GUI is accessible.</p>
     *
     * @param port TCP port to listen on
     * @throws IOException if the server cannot bind to the port
     */
    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", this::handleStatic);
        server.createContext("/api/pantry/near-expiry", this::handleNearExpiry);
        server.createContext("/api/pantry", this::handlePantry);
        server.createContext("/api/recipes/categories", this::handleCategories);
        server.createContext("/api/recipes", this::handleRecipes);
        server.createContext("/api/suggestions", this::handleSuggestions);
        server.createContext("/api/shopping/from-recipe", this::handleShoppingFromRecipe);
        server.createContext("/api/shopping", this::handleShopping);
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        System.out.println("\n╔══════════════════════════════╗");
        System.out.println("║   SMANTRY – Smart Pantry     ║");
        System.out.println("╚══════════════════════════════╝");
        System.out.println("\n→ Open http://localhost:" + port + "\n");
    }

    /** Serves static files from the classpath /public/ directory. */
    private void handleStatic(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/") || path.equals("/index.html")) {
            path = "/public/index.html";
        } else {
            path = "/public" + path;
        }
        InputStream stream = getClass().getResourceAsStream(path);
        if (stream == null) {
            sendText(exchange, 404, "Not found");
            return;
        }
        byte[] bytes = stream.readAllBytes();
        String mime = path.endsWith(".html") ? "text/html; charset=utf-8"
            : path.endsWith(".css") ? "text/css"
            : path.endsWith(".js") ? "application/javascript"
            : "application/octet-stream";
        exchange.getResponseHeaders().set("Content-Type", mime);
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }

    /** Handles all /api/pantry and /api/pantry/{id} requests. */
    private void handlePantry(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String[] parts = exchange.getRequestURI().getPath().split("/");
        String id = parts.length >= 4 ? parts[3] : null;
        try {
            if ("GET".equals(method) && id == null) {
                sendJson(exchange, 200, pantryService.getAllItems());
            } else if ("POST".equals(method)) {
                PantryItem item = gson.fromJson(readBody(exchange), PantryItem.class);
                validatePantryItem(item);
                sendJson(exchange, 201, pantryService.addItem(item));
            } else if ("PUT".equals(method) && id != null) {
                PantryItem item = gson.fromJson(readBody(exchange), PantryItem.class);
                item.setId(id);
                validatePantryItem(item);
                sendJson(exchange, 200, pantryService.editItem(item));
            } else if ("DELETE".equals(method) && id != null) {
                pantryService.removeItem(id);
                sendJson(exchange, 200, Map.of("deleted", true));
            } else {
                sendText(exchange, 405, "Method not allowed");
            }
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, Map.of("error", e.getMessage()));
        } catch (NoSuchElementException e) {
            sendJson(exchange, 404, Map.of("error", e.getMessage()));
        }
    }

    /** Handles GET /api/pantry/near-expiry requests. */
    private void handleNearExpiry(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            sendText(exchange, 405, "Method not allowed");
            return;
        }
        int days = queryInt(exchange, "days", PantryItem.DEFAULT_NEAR_EXPIRY_DAYS);
        sendJson(exchange, 200, pantryService.getNearExpiryItems(days));
    }

    /** Handles all /api/recipes and /api/recipes/{id} requests. */
    private void handleRecipes(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String[] parts = exchange.getRequestURI().getPath().split("/");
        String id = parts.length >= 4 ? parts[3] : null;
        try {
            if ("GET".equals(method) && id == null) {
                String keyword = queryStr(exchange, "search");
                List<Recipe> results = (keyword != null && !keyword.isBlank())
                    ? recipeService.searchByKeyword(keyword)
                    : recipeService.getAllRecipes();
                sendJson(exchange, 200, results);
            } else if ("GET".equals(method) && id != null) {
                recipeService.findById(id)
                    .ifPresentOrElse(
                        recipe -> sendJsonUnchecked(exchange, 200, recipe),
                        () -> sendJsonUnchecked(
                            exchange, 404, Map.of("error", "Recipe not found")
                        )
                    );
            } else if ("POST".equals(method)) {
                Recipe recipe = gson.fromJson(readBody(exchange), Recipe.class);
                if (recipe.getName() == null || recipe.getName().isBlank()) {
                    throw new IllegalArgumentException("Recipe name is required.");
                }
                sendJson(exchange, 201, recipeService.addRecipe(recipe));
            } else if ("DELETE".equals(method) && id != null) {
                recipeService.removeRecipe(id);
                sendJson(exchange, 200, Map.of("deleted", true));
            } else {
                sendText(exchange, 405, "Method not allowed");
            }
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, Map.of("error", e.getMessage()));
        } catch (NoSuchElementException e) {
            sendJson(exchange, 404, Map.of("error", e.getMessage()));
        }
    }

    /** Handles GET /api/recipes/categories requests. */
    private void handleCategories(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            sendText(exchange, 405, "Method not allowed");
            return;
        }
        sendJson(exchange, 200, recipeService.allCategories());
    }

    /** Handles GET /api/suggestions requests. */
    private void handleSuggestions(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            sendText(exchange, 405, "Method not allowed");
            return;
        }
        int days = queryInt(exchange, "days", PantryItem.DEFAULT_NEAR_EXPIRY_DAYS);
        RecipeMatchingService.SuggestionResult result = matchingService.getSuggestions(days);
        List<Map<String, Object>> items = new ArrayList<>();
        for (RecipeSuggestion suggestion : result.suggestions) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("recipe", suggestion.getRecipe());
            entry.put("matchPercent", suggestion.getMatchPercent());
            entry.put("usesExpiringItems", suggestion.isUsesExpiringItems());
            entry.put("missingIngredients", suggestion.getMissingIngredients());
            items.add(entry);
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("suggestions", items);
        response.put("broadened", result.broadenedSearch);
        response.put("notification",
            result.notification != null ? result.notification : "");
        sendJson(exchange, 200, response);
    }

    /** Handles all /api/shopping and /api/shopping/{id}/toggle requests. */
    private void handleShopping(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String[] parts = exchange.getRequestURI().getPath().split("/");
        String id = parts.length >= 4 ? parts[3] : null;
        boolean toggle = parts.length >= 5 && "toggle".equals(parts[4]);
        try {
            if ("GET".equals(method)) {
                sendJson(exchange, 200, shoppingService.getAll());
            } else if ("POST".equals(method)) {
                ShoppingListItem item = gson.fromJson(
                    readBody(exchange), ShoppingListItem.class
                );
                shoppingService.addItem(item);
                sendJson(exchange, 201, shoppingService.getAll());
            } else if ("PUT".equals(method) && toggle && id != null) {
                shoppingService.toggleChecked(id);
                sendJson(exchange, 200, shoppingService.getAll());
            } else if ("DELETE".equals(method) && id != null) {
                shoppingService.removeItem(id);
                sendJson(exchange, 200, Map.of("deleted", true));
            } else if ("DELETE".equals(method)) {
                shoppingService.clearAll();
                sendJson(exchange, 200, Map.of("cleared", true));
            } else {
                sendText(exchange, 405, "Method not allowed");
            }
        } catch (Exception e) {
            sendJson(exchange, 400, Map.of("error", e.getMessage()));
        }
    }

    /** Handles POST /api/shopping/from-recipe/{id} requests. */
    private void handleShoppingFromRecipe(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            sendText(exchange, 405, "Method not allowed");
            return;
        }
        String[] parts = exchange.getRequestURI().getPath().split("/");
        String recipeId = parts.length >= 5 ? parts[4] : null;
        if (recipeId == null) {
            sendJson(exchange, 400, Map.of("error", "Recipe ID required"));
            return;
        }
        recipeService.findById(recipeId).ifPresent(recipe -> {
            RecipeMatchingService.SuggestionResult result = matchingService.getSuggestions();
            result.suggestions.stream()
                .filter(s -> s.getRecipe().getId().equals(recipeId))
                .findFirst()
                .ifPresent(s ->
                    shoppingService.addFromMissingIngredients(s.getMissingIngredients())
                );
        });
        sendJson(exchange, 200, shoppingService.getAll());
    }

    /**
     * Validates that a PantryItem has a non-blank name and non-negative quantity.
     *
     * @param item item to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validatePantryItem(PantryItem item) {
        if (item.getName() == null || item.getName().isBlank()) {
            throw new IllegalArgumentException("Item name is required.");
        }
        if (item.getQuantity() < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
    }

    /**
     * Reads the request body as a UTF-8 string.
     *
     * @param exchange the HTTP exchange to read from
     * @return request body as string
     * @throws IOException if reading fails
     */
    private String readBody(HttpExchange exchange) throws IOException {
        return new String(
            exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8
        );
    }

    /**
     * Sends a JSON response.
     *
     * @param exchange the HTTP exchange
     * @param code     HTTP status code
     * @param obj      object to serialise as JSON
     * @throws IOException if sending fails
     */
    private void sendJson(HttpExchange exchange, int code, Object obj)
            throws IOException {
        String json = gson.toJson(obj);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set(
            "Content-Type", "application/json; charset=utf-8"
        );
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(code, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }

    /**
     * Sends a JSON response, suppressing checked exceptions for use in lambdas.
     *
     * @param exchange the HTTP exchange
     * @param code     HTTP status code
     * @param obj      object to serialise as JSON
     */
    private void sendJsonUnchecked(HttpExchange exchange, int code, Object obj) {
        try {
            sendJson(exchange, code, obj);
        } catch (IOException ignored) {
            // Suppressed intentionally for lambda compatibility
        }
    }

    /**
     * Sends a plain text response.
     *
     * @param exchange the HTTP exchange
     * @param code     HTTP status code
     * @param body     response body text
     * @throws IOException if sending fails
     */
    private void sendText(HttpExchange exchange, int code, String body)
            throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain");
        exchange.sendResponseHeaders(code, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }

    /**
     * Reads an integer query parameter from the request URI.
     *
     * @param exchange     the HTTP exchange
     * @param name         query parameter name
     * @param defaultValue value to return if the parameter is absent or invalid
     * @return parsed integer value, or defaultValue
     */
    private int queryInt(HttpExchange exchange, String name, int defaultValue) {
        String query = exchange.getRequestURI().getQuery();
        if (query == null) {
            return defaultValue;
        }
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=");
            if (kv.length == 2 && kv[0].equals(name)) {
                try {
                    return Integer.parseInt(kv[1]);
                } catch (NumberFormatException ignored) {
                    return defaultValue;
                }
            }
        }
        return defaultValue;
    }

    /**
     * Reads a string query parameter from the request URI.
     *
     * @param exchange the HTTP exchange
     * @param name     query parameter name
     * @return parameter value, or null if absent
     */
    private String queryStr(HttpExchange exchange, String name) {
        String query = exchange.getRequestURI().getQuery();
        if (query == null) {
            return null;
        }
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=");
            if (kv.length == 2 && kv[0].equals(name)) {
                return kv[1];
            }
        }
        return null;
    }

}
