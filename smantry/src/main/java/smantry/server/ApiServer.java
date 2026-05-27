package smantry.server;

import com.google.gson.*;
import com.sun.net.httpserver.*;
import smantry.model.*;
import smantry.repository.LocalDateAdapter;
import smantry.service.*;

import java.io.*;
import java.lang.reflect.Type;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.Executors;

/**
 * Embedded HTTP server built on the JDK's built-in {@link com.sun.net.httpserver.HttpServer}.
 *
 * <p>Serves the browser GUI from the classpath ({@code /public/index.html}) and exposes
 * a REST API under {@code /api/}. No external HTTP framework is required — the only
 * external dependency is Gson for JSON serialisation.</p>
 *
 * <p><b>Design pattern (Facade):</b> Provides a single {@link #start(int)} method
 * that wires all routes and starts the server, hiding handler complexity.</p>
 *
 * @author Group 5
 * @version 2.0
 */
public class ApiServer {

    private final PantryService         pantryService;
    private final RecipeService         recipeService;
    private final RecipeMatchingService matchingService;
    private final ShoppingListService   shoppingService;
    private final Gson gson;

    /**
     * Constructs the server with all required services.
     *
     * @param pantryService   pantry management service
     * @param recipeService   recipe library service
     * @param matchingService recipe matching/suggestion service
     * @param shoppingService shopping list service
     */
    public ApiServer(PantryService pantryService,
                     RecipeService recipeService,
                     RecipeMatchingService matchingService,
                     ShoppingListService shoppingService) {
        this.pantryService   = pantryService;
        this.recipeService   = recipeService;
        this.matchingService = matchingService;
        this.shoppingService = shoppingService;
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .create();
    }

    /**
     * Starts the HTTP server on the given port, registering all routes.
     *
     * <p><b>Pre-condition:</b> {@code port} must be a valid TCP port (1–65535).</p>
     * <p><b>Post-condition:</b> server is listening and the browser UI is accessible.</p>
     *
     * @param port TCP port to listen on
     * @throws IOException if the server cannot bind to the port
     */
    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Static files (the browser UI)
        server.createContext("/", this::handleStatic);

        // Pantry API
        server.createContext("/api/pantry/near-expiry", this::handleNearExpiry);
        server.createContext("/api/pantry",             this::handlePantry);

        // Recipes API
        server.createContext("/api/recipes/categories", this::handleCategories);
        server.createContext("/api/recipes",            this::handleRecipes);

        // Suggestions API
        server.createContext("/api/suggestions",        this::handleSuggestions);

        // Shopping list API
        server.createContext("/api/shopping/from-recipe", this::handleShoppingFromRecipe);
        server.createContext("/api/shopping",             this::handleShopping);

        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();

        System.out.println("\n╔══════════════════════════════╗");
        System.out.println("║   SMANTRY – Smart Pantry     ║");
        System.out.println("╚══════════════════════════════╝");
        System.out.println("\n→ Open http://localhost:" + port + "\n");
    }

    // ── Static file handler ───────────────────────────────────────────────────

    private void handleStatic(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/") || path.equals("/index.html")) path = "/public/index.html";
        else path = "/public" + path;

        InputStream is = getClass().getResourceAsStream(path);
        if (is == null) {
            sendResponse(ex, 404, "text/plain", "Not found");
            return;
        }
        byte[] bytes = is.readAllBytes();
        String mime = path.endsWith(".html") ? "text/html; charset=utf-8"
                    : path.endsWith(".css")  ? "text/css"
                    : path.endsWith(".js")   ? "application/javascript"
                    : "application/octet-stream";
        ex.getResponseHeaders().set("Content-Type", mime);
        ex.sendResponseHeaders(200, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.getResponseBody().close();
    }

    // ── Pantry handlers ───────────────────────────────────────────────────────

    private void handlePantry(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path   = ex.getRequestURI().getPath(); // /api/pantry or /api/pantry/{id}
        String[] parts = path.split("/");
        String id = parts.length >= 4 ? parts[3] : null;

        try {
            if ("GET".equals(method) && id == null) {
                sendJson(ex, 200, pantryService.getAllItems());

            } else if ("POST".equals(method)) {
                PantryItem item = gson.fromJson(readBody(ex), PantryItem.class);
                if (item.getName() == null || item.getName().isBlank())
                    throw new IllegalArgumentException("Name is required.");
                sendJson(ex, 201, pantryService.addItem(item));

            } else if ("PUT".equals(method) && id != null) {
                PantryItem item = gson.fromJson(readBody(ex), PantryItem.class);
                item.setId(id);
                if (item.getName() == null || item.getName().isBlank())
                    throw new IllegalArgumentException("Name is required.");
                sendJson(ex, 200, pantryService.editItem(item));

            } else if ("DELETE".equals(method) && id != null) {
                pantryService.removeItem(id);
                sendJson(ex, 200, Map.of("deleted", true));

            } else {
                sendResponse(ex, 405, "text/plain", "Method not allowed");
            }
        } catch (IllegalArgumentException e) {
            sendJson(ex, 400, Map.of("error", e.getMessage()));
        } catch (NoSuchElementException e) {
            sendJson(ex, 404, Map.of("error", e.getMessage()));
        }
    }

    private void handleNearExpiry(HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod())) {
            sendResponse(ex, 405, "text/plain", "Method not allowed"); return;
        }
        int days = queryParam(ex, "days", PantryItem.DEFAULT_NEAR_EXPIRY_DAYS);
        sendJson(ex, 200, pantryService.getNearExpiryItems(days));
    }

    // ── Recipe handlers ───────────────────────────────────────────────────────

    private void handleRecipes(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path   = ex.getRequestURI().getPath();
        String[] parts = path.split("/");
        String id = parts.length >= 4 ? parts[3] : null;

        try {
            if ("GET".equals(method) && id == null) {
                String kw = queryParamStr(ex, "search");
                List<Recipe> results = (kw != null && !kw.isBlank())
                        ? recipeService.searchByKeyword(kw)
                        : recipeService.getAllRecipes();
                sendJson(ex, 200, results);

            } else if ("GET".equals(method) && id != null) {
                recipeService.findById(id)
                        .ifPresentOrElse(
                                r -> sendJsonUnchecked(ex, 200, r),
                                () -> sendJsonUnchecked(ex, 404, Map.of("error", "Recipe not found")));

            } else if ("POST".equals(method)) {
                Recipe recipe = gson.fromJson(readBody(ex), Recipe.class);
                if (recipe.getName() == null || recipe.getName().isBlank())
                    throw new IllegalArgumentException("Recipe name is required.");
                sendJson(ex, 201, recipeService.addRecipe(recipe));

            } else if ("DELETE".equals(method) && id != null) {
                recipeService.removeRecipe(id);
                sendJson(ex, 200, Map.of("deleted", true));

            } else {
                sendResponse(ex, 405, "text/plain", "Method not allowed");
            }
        } catch (IllegalArgumentException e) {
            sendJson(ex, 400, Map.of("error", e.getMessage()));
        } catch (NoSuchElementException e) {
            sendJson(ex, 404, Map.of("error", e.getMessage()));
        }
    }

    private void handleCategories(HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod())) {
            sendResponse(ex, 405, "text/plain", "Method not allowed"); return;
        }
        sendJson(ex, 200, recipeService.allCategories());
    }

    // ── Suggestion handler ────────────────────────────────────────────────────

    private void handleSuggestions(HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod())) {
            sendResponse(ex, 405, "text/plain", "Method not allowed"); return;
        }
        int days = queryParam(ex, "days", PantryItem.DEFAULT_NEAR_EXPIRY_DAYS);
        RecipeMatchingService.SuggestionResult result = matchingService.getSuggestions(days);

        List<Map<String, Object>> items = new ArrayList<>();
        for (RecipeSuggestion s : result.suggestions) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("recipe",            s.getRecipe());
            m.put("matchPercent",      s.getMatchPercent());
            m.put("usesExpiringItems", s.isUsesExpiringItems());
            m.put("missingIngredients", s.getMissingIngredients());
            items.add(m);
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("suggestions",  items);
        response.put("broadened",    result.broadenedSearch);
        response.put("notification", result.notification != null ? result.notification : "");
        sendJson(ex, 200, response);
    }

    // ── Shopping list handlers ────────────────────────────────────────────────

    private void handleShopping(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path   = ex.getRequestURI().getPath();
        String[] parts = path.split("/");
        // /api/shopping/{id}/toggle  OR  /api/shopping/{id}
        String id     = parts.length >= 4 ? parts[3] : null;
        boolean toggle = parts.length >= 5 && "toggle".equals(parts[4]);

        try {
            if ("GET".equals(method)) {
                sendJson(ex, 200, shoppingService.getAll());

            } else if ("POST".equals(method)) {
                ShoppingListItem item = gson.fromJson(readBody(ex), ShoppingListItem.class);
                shoppingService.addItem(item);
                sendJson(ex, 201, shoppingService.getAll());

            } else if ("PUT".equals(method) && toggle && id != null) {
                shoppingService.toggleChecked(id);
                sendJson(ex, 200, shoppingService.getAll());

            } else if ("DELETE".equals(method) && id != null) {
                shoppingService.removeItem(id);
                sendJson(ex, 200, Map.of("deleted", true));

            } else if ("DELETE".equals(method)) {
                shoppingService.clearAll();
                sendJson(ex, 200, Map.of("cleared", true));

            } else {
                sendResponse(ex, 405, "text/plain", "Method not allowed");
            }
        } catch (Exception e) {
            sendJson(ex, 400, Map.of("error", e.getMessage()));
        }
    }

    private void handleShoppingFromRecipe(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) {
            sendResponse(ex, 405, "text/plain", "Method not allowed"); return;
        }
        // path: /api/shopping/from-recipe/{recipeId}
        String path = ex.getRequestURI().getPath();
        String[] parts = path.split("/");
        String recipeId = parts.length >= 5 ? parts[4] : null;

        if (recipeId == null) {
            sendJson(ex, 400, Map.of("error", "Recipe ID required")); return;
        }
        recipeService.findById(recipeId).ifPresent(recipe -> {
            RecipeMatchingService.SuggestionResult result = matchingService.getSuggestions();
            result.suggestions.stream()
                    .filter(s -> s.getRecipe().getId().equals(recipeId))
                    .findFirst()
                    .ifPresent(s -> shoppingService.addFromMissingIngredients(s.getMissingIngredients()));
        });
        sendJson(ex, 200, shoppingService.getAll());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String readBody(HttpExchange ex) throws IOException {
        return new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private void sendJson(HttpExchange ex, int code, Object obj) throws IOException {
        String json = gson.toJson(obj);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(code, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.getResponseBody().close();
    }

    private void sendJsonUnchecked(HttpExchange ex, int code, Object obj) {
        try { sendJson(ex, code, obj); } catch (IOException ignored) {}
    }

    private void sendResponse(HttpExchange ex, int code, String mime, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", mime);
        ex.sendResponseHeaders(code, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.getResponseBody().close();
    }

    private int queryParam(HttpExchange ex, String name, int defaultVal) {
        String q = ex.getRequestURI().getQuery();
        if (q == null) return defaultVal;
        for (String pair : q.split("&")) {
            String[] kv = pair.split("=");
            if (kv.length == 2 && kv[0].equals(name)) {
                try { return Integer.parseInt(kv[1]); } catch (NumberFormatException ignored) {}
            }
        }
        return defaultVal;
    }

    private String queryParamStr(HttpExchange ex, String name) {
        String q = ex.getRequestURI().getQuery();
        if (q == null) return null;
        for (String pair : q.split("&")) {
            String[] kv = pair.split("=");
            if (kv.length == 2 && kv[0].equals(name)) return kv[1];
        }
        return null;
    }
}
