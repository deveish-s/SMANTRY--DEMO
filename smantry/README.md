# SMANTRY – Smart Pantry Manager

**Group 5** | Software Design Q4

---

## How to Run

**Requirements:** Java 17+ and Maven ([maven.apache.org](https://maven.apache.org))

### Build
```
mvn package
```

### Run
```
cd target
java -jar smantry.jar
```

Then open **http://localhost:7070** in your browser.

> The PowerShell/terminal window must stay open while the app is running.
> Press **Ctrl + C** to stop it.

---

## Project Structure

```
smantry/
├── pom.xml                             # Maven build (Java 17, Gson, JUnit 5)
├── README.md
└── src/
    ├── main/
    │   ├── java/smantry/
    │   │   ├── Main.java               # Entry point
    │   │   ├── model/                  # PantryItem, Recipe, Ingredient,
    │   │   │                           #   RecipeSuggestion, ShoppingListItem
    │   │   ├── repository/             # PantryRepository, RecipeLibrary,
    │   │   │                           #   ShoppingListRepository, LocalDateAdapter
    │   │   ├── service/                # PantryService, RecipeMatchingService,
    │   │   │                           #   RecipeService, ShoppingListService
    │   │   └── server/                 # ApiServer (pure JDK HttpServer, no framework)
    │   └── resources/
    │       ├── recipes.json            # 30 bundled starter recipes
    │       └── public/index.html       # Browser GUI
    └── test/
        └── java/smantry/
            ├── PantryItemTest.java
            ├── RecipeTest.java
            ├── RecipeSuggestionTest.java
            ├── PantryServiceTest.java
            └── RecipeMatchingServiceTest.java
```

Data is saved automatically to `smantry-data/` next to the JAR (created on first run).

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
| Manage Pantry Items (Add / Edit / Remove) | ✅ |
| View Pantry Items | ✅ |
| Get Recipe Suggestions | ✅ |
| Match with available ingredients | ✅ RecipeMatchingService |
| Prioritise by expiration date | ✅ RecipeSuggestion.compareTo |
| Search Recipes | ✅ |
| View Recipe Details | ✅ |
| **Scenario A** – No expiry matches → broaden + notify | ✅ |
| **Scenario B** – Flag missing → add to shopping list | ✅ |

---

## Running the Tests

```
mvn test
```

**Results: 50 tests, 0 failures** across 5 test classes:

| Test Class | Tests | What is covered |
|---|---|---|
| PantryItemTest | 13 | isNearExpiry, isExpired, daysUntilExpiry, boundary + robustness |
| RecipeTest | 7 | requiresIngredient, null safety, unmodifiable list |
| RecipeSuggestionTest | 10 | matchPercent, compareTo sorting, null robustness |
| PantryServiceTest | 10 | Full CRUD, purge, findByName, exception paths |
| RecipeMatchingServiceTest | 10 | Scenario A & B, expiry sorting, quantity check, edge cases |

---

## Design Patterns

### 1. Repository Pattern
`PantryRepository`, `RecipeLibrary`, and `ShoppingListRepository` abstract all
data access. Services call `findAll()`, `add()`, `remove()` with no knowledge
of whether data lives in JSON, a database, or memory. Storage is swappable
with zero changes to service code.

### 2. Facade Pattern
`PantryService`, `RecipeService`, and `ShoppingListService` each act as a Facade,
exposing a simple high-level API to `ApiServer` while hiding repository detail,
ID generation, and input normalisation.

### 3. Strategy Pattern (via Comparable)
The suggestion-sorting strategy ("expiring items first, then descending match score")
is encapsulated in `RecipeSuggestion.compareTo()`. `RecipeMatchingService` simply
calls `Collections.sort()` — changing the sort order requires no changes to the service.

### 4. Template Method Pattern
`RecipeMatchingService.getSuggestions()` defines a fixed algorithm skeleton:
collect pantry → find expiry candidates → (optionally broaden) → score →
sort and return. The `evaluate()` helper is the variable step, overridable
in a subclass to change scoring behaviour without touching the top-level flow.

---

## Non-Functional Requirements

| Requirement | How it is met |
|---|---|
| Suggestions within 2 seconds | In-memory matching on local JSON; well under 2s |
| Recipe details in ≤ 2 clicks | Click suggestion → detail panel (1 click) |
| Zero-quantity purge ≤ 24 hours | Runs on every startup in `Main.java` |
| Inventory consistent across views | File re-read on every API call |

---

## Intermediate Assignment Documents

Place the following in this folder before submission:
- `Intermediate_Assignment_1.pdf`
- `Intermediate_Assignment_2.pdf`
- `Intermediate_Assignment_3.pdf`
- `Personal_Reflections.pdf`
   


 # test
