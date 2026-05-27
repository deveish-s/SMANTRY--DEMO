[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/avRrCurx)

# SMANTRY – Smart Pantry Manager

**Group 5** | Software Design Q4 | 2IRR00

---

## How to Run

**Requirements:** Java 21 and Maven

```
cd 2IRR00_Group_Project
mvn package
cd target
java -jar smantry.jar
```

Then open **http://localhost:7070** in your browser.

Keep the terminal window open while the app is running. Press **Ctrl + C** to stop.

---

## Project Structure

```
2IRR00_Group_Project/
├── checkstyle.xml
├── pom.xml
└── src/
    ├── main/
    │   ├── java/smantry/
    │   │   ├── Main.java
    │   │   ├── model/          PantryItem, Recipe, Ingredient,
    │   │   │                   RecipeSuggestion, ShoppingListItem
    │   │   ├── repository/     PantryRepository, RecipeLibrary,
    │   │   │                   ShoppingListRepository, LocalDateAdapter
    │   │   ├── service/        PantryService, RecipeMatchingService,
    │   │   │                   RecipeService, ShoppingListService
    │   │   └── server/         ApiServer (JDK HttpServer, no framework)
    │   └── resources/
    │       ├── recipes.json    30 bundled starter recipes
    │       └── public/
    │           └── index.html  Browser GUI
    └── test/
        └── java/smantry/
            ├── PantryItemTest.java
            ├── RecipeTest.java
            ├── RecipeSuggestionTest.java
            ├── PantryServiceTest.java
            └── RecipeMatchingServiceTest.java
```

Data is saved to `smantry-data/` next to the JAR on first run.

---

## Features

- **My Pantry** — Add, edit, remove items with name, quantity, unit, and expiry date
- **Recipe Suggestions** — Ranked by match %, expiring-item recipes prioritised first
- **Recipe Library** — 30 bundled recipes loaded on first run; add your own
- **Shopping List** — Auto-populated from missing recipe ingredients (Scenario B)
- **Dashboard** — Live stats: pantry count, expiring soon, recipes ready to cook

---

## Use-Case Coverage

| Use-Case | Status |
|---|---|
| Manage Pantry Items (Add / Edit / Remove) | Done |
| View Pantry Items | Done |
| Get Recipe Suggestions | Done |
| Match with available ingredients | Done — RecipeMatchingService |
| Prioritise by expiration date | Done — RecipeSuggestion.compareTo |
| Search Recipes | Done |
| View Recipe Details | Done |
| Scenario A — No expiry matches, broaden and notify | Done |
| Scenario B — Flag missing, add to shopping list | Done |

---

## Running the Tests

```
cd 2IRR00_Group_Project
mvn test
```

**Results: 56 tests, 0 failures** across 5 test classes:

| Test Class | Tests | Coverage |
|---|---|---|
| PantryItemTest | 14 | isNearExpiry, isExpired, daysUntilExpiry, getStatus, boundary + robustness |
| RecipeTest | 9 | requiresIngredient, getSummary, null safety, unmodifiable list |
| RecipeSuggestionTest | 11 | matchPercent, compareTo sorting, isReadyToCook, null robustness |
| PantryServiceTest | 11 | Full CRUD, getItemCount, purge, findByName, exception paths |
| RecipeMatchingServiceTest | 11 | Scenario A and B, expiry sorting, quantity check, edge cases |

---

## Design Patterns

### 1. Repository Pattern
`PantryRepository`, `RecipeLibrary`, and `ShoppingListRepository` abstract all
data access. Services call `findAll()`, `add()`, and `remove()` with no knowledge
of whether data lives in JSON files, a database, or memory. The storage backend
is swappable with zero changes to service code.

### 2. Facade Pattern
`PantryService`, `RecipeService`, and `ShoppingListService` each act as a Facade,
exposing a simple high-level API to `ApiServer` while hiding repository detail,
ID generation, and input normalisation.

### 3. Strategy Pattern (via Comparable)
The suggestion-sorting strategy — expiring items first, then descending match score
— is encapsulated in `RecipeSuggestion.compareTo()`. `RecipeMatchingService` simply
calls `Collections.sort()` with no knowledge of the ordering logic. Changing the
sort strategy requires no changes to the service.

### 4. Template Method Pattern
`RecipeMatchingService.getSuggestions()` defines a fixed algorithm skeleton:
collect pantry, find expiry candidates, optionally broaden (Scenario A), score
each candidate, sort and return. The private `evaluate()` method is the variable
step and can be overridden in a subclass to change scoring behaviour.

---

## Non-Functional Requirements

| Requirement | How it is met |
|---|---|
| Suggestions within 2 seconds | In-memory matching on local JSON |
| Recipe details in 2 clicks or fewer | Click suggestion, detail panel opens |
| Zero-quantity purge within 24 hours | Runs on every application startup |
| Inventory consistent across all views | File re-read on every API request |

---

## Notes on Technology

The HTTP server uses the JDK built-in `com.sun.net.httpserver.HttpServer`. The
only external runtime dependency is Gson for JSON serialisation. The browser GUI
(index.html) uses standard HTML, CSS, and browser-side JavaScript to render the
interface and communicate with the Java server over REST — this is the standard
architecture for any web-based GUI and does not constitute a JavaScript backend.

---

## Intermediate Assignment Documents

Place the following files in the root folder before final submission:

- `Intermediate_Assignment_1.pdf`
- `Intermediate_Assignment_2.pdf`
- `Intermediate_Assignment_3.pdf`
- `Personal_Reflections.pdf`
