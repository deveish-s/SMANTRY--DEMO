[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/avRrCurx)

# SMANTRY – Smart Pantry Manager

**Group 5** | Software Design Q4 | 2IRR00

---

## How to Run

**Requirements:** Java 21 and Maven

```
cd 2IRR00_Group_Project
mvn package
java -jar target/smantry.jar
```

The application opens as a desktop window. No browser required.

---

## Project Structure

```
2IRR00_Group_Project/
├── checkstyle.xml
├── pom.xml
└── src/
    ├── main/
    │   ├── java/smantry/
    │   │   ├── Main.java               Entry point — wires services, launches Swing GUI
    │   │   ├── model/                  PantryItem, Recipe, Ingredient,
    │   │   │                           RecipeSuggestion, ShoppingListItem
    │   │   ├── repository/             PantryRepository, RecipeLibrary,
    │   │   │                           ShoppingListRepository, LocalDateAdapter
    │   │   ├── service/                PantryService, RecipeMatchingService,
    │   │   │                           RecipeService, ShoppingListService
    │   │   └── gui/                    Java Swing GUI (checkstyle suppressed)
    │   │       ├── MainFrame           Main window with sidebar + CardLayout
    │   │       ├── DashboardPanel      Stats, expiring items, top suggestions
    │   │       ├── PantryPanel         Pantry table with add/edit/delete
    │   │       ├── PantryItemDialog    Add/edit pantry item form
    │   │       ├── SuggestionsPanel    Scrollable suggestion cards
    │   │       ├── RecipeDetailDialog  Recipe detail with shopping list button
    │   │       ├── RecipesPanel        Recipe library with search and categories
    │   │       ├── AddRecipeDialog     Add recipe form with dynamic ingredients
    │   │       ├── ShoppingPanel       Shopping list with checkboxes
    │   │       ├── AppColors           Shared colour palette
    │   │       ├── GuiUtils            Shared UI factory methods
    │   │       └── Refreshable         Interface for panel data refresh
    │   └── resources/
    │       └── recipes.json            30 bundled starter recipes
    └── test/
        └── java/smantry/
            ├── PantryItemTest.java
            ├── RecipeTest.java
            ├── RecipeSuggestionTest.java
            ├── PantryServiceTest.java
            └── RecipeMatchingServiceTest.java
```

Data is saved to `smantry-data/` in the working directory on first run.

---

## Features

- **Dashboard** — Live stats: total pantry items, expiring soon, ready-to-cook count.
  Shows expiring items and top suggestions at a glance.
- **My Pantry** — Sortable table of all pantry items with colour-coded status
  (OK / NEAR EXPIRY / EXPIRED). Add, edit, and delete items with form dialogs.
  Supports search filtering.
- **Recipe Suggestions** — Scrollable suggestion cards ranked by match percentage
  with a progress bar. Expiring-item recipes are prioritised at the top. Clicking
  a card opens the detail dialog.
- **Recipe Library** — Full searchable recipe table with category tab filters.
  Add custom recipes with a dynamic ingredient-row form. View any recipe's match
  details with the current pantry.
- **Shopping List** — Check off purchased items (strikethrough display), remove
  individual items, or clear the list. Missing ingredients are added directly from
  the recipe detail dialog (Scenario B).

---

## Use-Case Coverage

| Use-Case | Status |
|---|---|
| Manage Pantry Items (Add / Edit / Remove) | Done — PantryPanel + PantryItemDialog |
| View Pantry Items | Done — sortable JTable with status colours |
| Get Recipe Suggestions | Done — SuggestionsPanel |
| Match with available ingredients | Done — RecipeMatchingService |
| Prioritise by expiration date | Done — RecipeSuggestion.compareTo |
| Search Recipes | Done — keyword search + category tabs |
| View Recipe Details | Done — RecipeDetailDialog |
| Scenario A — broaden + notify when no expiry matches | Done |
| Scenario B — flag missing, add to shopping list | Done — button in detail dialog |

---

## Running the Tests

```
cd 2IRR00_Group_Project
mvn test
```

**Results: 56 tests, 0 failures** across 5 test classes.

| Test Class | Tests | Coverage |
|---|---|---|
| PantryItemTest | 14 | isNearExpiry, isExpired, daysUntilExpiry, getStatus |
| RecipeTest | 9 | requiresIngredient, getSummary, null safety |
| RecipeSuggestionTest | 11 | matchPercent, sort order, isReadyToCook |
| PantryServiceTest | 11 | Full CRUD, getItemCount, purge, exceptions |
| RecipeMatchingServiceTest | 11 | Scenario A and B, expiry sorting, edge cases |

---

## Design Patterns

### 1. Repository Pattern
`PantryRepository`, `RecipeLibrary`, and `ShoppingListRepository` abstract all
data access. Services call `findAll()`, `add()`, `remove()` with no knowledge of
how data is stored. Storage backend is swappable with zero service changes.

### 2. Facade Pattern
`PantryService`, `RecipeService`, and `ShoppingListService` expose a simple
high-level API to the GUI layer, hiding repository detail and ID generation.

### 3. Strategy Pattern (via Comparable)
Suggestion sorting (expiring items first, then descending match score) is
encapsulated in `RecipeSuggestion.compareTo()`. `RecipeMatchingService` simply
calls `Collections.sort()` with no ordering knowledge.

### 4. Template Method Pattern
`RecipeMatchingService.getSuggestions()` defines a fixed algorithm skeleton;
the private `evaluate()` method is the variable step.

### 5. Observer Pattern (Refreshable interface)
Every content panel implements `Refreshable`. `MainFrame` calls `refresh()` on
the newly shown panel whenever navigation occurs, keeping data always current
without coupling panels to each other.

---

## Intermediate Assignment Documents

Place the following in the root folder before final submission:

- `Intermediate_Assignment_1.pdf`
- `Intermediate_Assignment_2.pdf`
- `Intermediate_Assignment_3.pdf`
- `Personal_Reflections.pdf`
