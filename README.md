# Pantry Tracker

## Team Information

### Team Members
- Platon
- Selena
- Matthew
- Ouyang
- Cayden

---

## Project Description

### Domain
Home food inventory and meal planning: tracking the ingredients a household already has on hand and using them to decide what to cook.

---

## User Stories

### User Story 1
As someone who keeps a kitchen, I want to record what I have, how much of it, and when it goes off, so that I can see everything in my pantry in one place.

### User Story 2
As someone who hates wasting food, I want to see what’s about to expire and be able to mark each item as used or thrown out, so that I can deal with food before it spoils.

### User Story 3
As someone who shops weekly, I want to create my own shopping lists and add items to them, and then add everything I bought to my pantry at once, so that I know what to buy when I get to the store and don’t have to type it all in again when I get home.

### User Story 4
As someone deciding what to make for dinner, I want recipe suggestions that use what’s actually in my pantry right now, with the things expiring soonest used first, so that I can cook without shopping.

### User Story 5
As someone who wants accurate inventory records, I want to see what I bought, what I used, what I wasted over time, so that I can stop repurchasing the items I consistently waste.

---

## Use Cases

Use cases are grouped by the user story they serve. Each one corresponds to an
interactor under `src/main/java/use_case/`.

### User Story 1 — Pantry Inventory

**Lead:** Matthew &nbsp;&nbsp; **MVP:** Yes

#### Use Case: View the Pantry

**Primary actor:** Pantry user

**Preconditions:**
- The application is running.

**Trigger:** The user opens the Dashboard.

**Success outcome:** Everything currently in the pantry is listed with its quantity and expiry date.

**Main success scenario:**
1. The user opens the Dashboard.
2. The system reads the saved pantry.
3. The system lists each item with its name, amount, unit, and expiry date.

**Extensions:**
- 2a. The pantry holds no items.
  1. The system shows an empty list, and the use case ends.

#### Use Case: Add an Item

**Primary actor:** Pantry user

**Preconditions:**
- The application is running.
- The user is viewing the Dashboard.

**Trigger:** The user confirms the Add Item dialog.

**Success outcome:** The item is saved to the pantry and recorded as a purchase.

**Main success scenario:**
1. The user gives an item name, a whole-number amount, a unit, and optionally an expiry date.
2. The system checks that the details can be stored.
3. The system saves the item to the pantry.
4. The system records the item as a purchase in the history.
5. The system refreshes the Dashboard.

**Extensions:**
- 2a. The name is blank, or contains a comma, double quote, or line break.
  1. The system explains what a name may contain, since the pantry is stored as CSV.
  2. No item is created, and the use case ends.
- 2b. The amount is not a whole number greater than zero.
  1. The system asks for a valid quantity.
  2. No item is created, and the use case ends.
- 2c. No unit is chosen.
  1. The system asks for a unit.
  2. No item is created, and the use case ends.
- 2d. The expiry date is neither blank nor written as YYYY-MM-DD.
  1. The system asks for a valid date, or none at all.
  2. No item is created, and the use case ends.
- 3a. The pantry file cannot be written.
  1. The system explains that the item was not saved.
  2. Nothing is recorded in the history, and the use case ends.

#### Use Case: Edit an Item

**Primary actor:** Pantry user

**Preconditions:**
- The application is running.
- The item being edited is in the pantry.

**Trigger:** The user confirms the Edit Item dialog.

**Success outcome:** The item's details are updated in the pantry.

**Main success scenario:**
1. The user chooses an item and changes its name, quantity, or expiry date.
2. The system checks that the item is still in the pantry and that the new details can be stored.
3. The system saves the changed item.
4. The system refreshes the Dashboard.

**Extensions:**
- 2a. The item has already been removed.
  1. The system explains that it is no longer in the pantry.
  2. Nothing is changed, and the use case ends.
- 2b. The new details fail any of the checks made when adding an item.
  1. The system explains which detail cannot be stored.
  2. Nothing is changed, and the use case ends.
- 3a. The pantry file cannot be written.
  1. The system explains that the changes were not saved, and the use case ends.

Editing records no history event, so an edit does not count towards the waste statistics either way.

#### Use Case: Delete an Item

**Primary actor:** Pantry user

**Preconditions:**
- The application is running.
- The item being deleted is in the pantry.

**Trigger:** The user deletes an item from the Dashboard.

**Success outcome:** The item leaves the pantry, recorded as deleted rather than wasted.

**Main success scenario:**
1. The user deletes a chosen item.
2. The system checks that the item is still in the pantry.
3. The system removes it from the pantry.
4. The system records the removal as a deletion, which the waste statistics ignore.
5. The system refreshes the Dashboard.

**Extensions:**
- 2a. The item has already been removed.
  1. The system explains that it is no longer in the pantry, and the use case ends.
- 3a. The pantry file cannot be written.
  1. The system explains that the deletion was not saved.
  2. Nothing is recorded in the history, and the use case ends.
- 4a. The history cannot be written.
  1. The system explains that the item was deleted but the history was not saved.
  2. The use case ends with the item already gone from the pantry.

### User Story 2 — Expired and Expiring Food

**Lead:** Platon &nbsp;&nbsp; **MVP:** Yes

#### Use Case: Review Expiring and Expired Items

**Primary actor:** Pantry user

**Preconditions:**
- The application is running.
- The pantry holds at least one item.

**Trigger:** The user opens Expired and Expiring.

**Success outcome:** Food that has expired or is close to expiring is listed, soonest first.

**Main success scenario:**
1. The user opens Expired and Expiring.
2. The system reads the pantry.
3. The system builds the alert queue over a warning window, five days by default.
4. The system lists the items in that queue, soonest first.

**Extensions:**
- 2a. The pantry cannot be read.
  1. The system explains that the items could not be loaded, and the use case ends.
- 3a. Nothing has expired and nothing falls inside the window.
  1. The system shows an empty list, and the use case ends.

An item saved without an expiry date never expires and never enters the queue.

#### Use Case: Mark an Item Used or Discarded

**Primary actor:** Pantry user

**Preconditions:**
- The application is running.
- The item is in the pantry.

**Trigger:** The user marks an item as Used or Discarded.

**Success outcome:** The item leaves the pantry and the choice is recorded for the waste statistics.

**Main success scenario:**
1. The user marks a chosen item as Used or as Discarded.
2. The system checks that the item is still in the pantry.
3. The system removes it from the pantry.
4. The system records the choice against that food.
5. The system refreshes the Dashboard.

**Extensions:**
- 2a. The item has already been removed.
  1. The system explains that it is no longer in the pantry, and the use case ends.
- 3a. The pantry file cannot be written.
  1. The system explains that the change was not saved.
  2. Nothing is recorded in the history, and the use case ends.

### User Story 3 — Shopping Lists

**Lead:** Ouyang &nbsp;&nbsp; **MVP:** Yes

#### Use Case: Create a Shopping List

**Primary actor:** Pantry user

**Preconditions:**
- The application is running.

**Trigger:** The user names a new shopping list.

**Success outcome:** An empty list is saved under that name and opened.

**Main success scenario:**
1. The user gives a name for a new list.
2. The system checks that the name is neither blank nor already taken.
3. The system saves an empty list under that name.
4. The system opens the new list.

**Extensions:**
- 2a. The name is blank.
  1. The system asks for a name, and the use case ends.
- 2b. A list of that name already exists.
  1. The system says so, and no list is created.
- 3a. The shopping list file cannot be written.
  1. The system explains that the list was not saved, and the use case ends.

#### Use Case: Add an Entry to a Shopping List

**Primary actor:** Pantry user

**Preconditions:**
- The application is running.
- The list being added to exists.

**Trigger:** The user adds an item to the open list.

**Success outcome:** The entry is saved on the list, not yet marked purchased.

**Main success scenario:**
1. The user gives an item name, an amount greater than zero, and a unit.
2. The system finds the named list and checks the details.
3. The system adds the entry to the list.
4. The system saves the list and shows its entries.

**Extensions:**
- 2a. The list name or the item name is blank.
  1. The system asks for the missing name, and no entry is added.
- 2b. The amount is not greater than zero, or no unit is given.
  1. The system asks for a positive amount and a unit, and no entry is added.
- 2c. The named list does not exist.
  1. The system says the list was not found, and the use case ends.
- 3a. The list refuses the entry.
  1. The system passes on the reason, and no entry is added.
- 4a. The shopping list file cannot be written.
  1. The system explains that the list was not saved, and the use case ends.

#### Use Case: Remove an Entry from a Shopping List

**Primary actor:** Pantry user

**Preconditions:**
- The application is running.
- The list exists and holds the entry being removed.

**Trigger:** The user removes an item from the open list.

**Success outcome:** The entry is gone from the saved list.

**Main success scenario:**
1. The user chooses an item to remove.
2. The system finds the named list and the entry on it.
3. The system removes the entry.
4. The system saves the list and shows what is left.

**Extensions:**
- 2a. The list name or the item name is blank.
  1. The system asks for the missing name, and nothing is removed.
- 2b. The named list does not exist.
  1. The system says the list was not found, and the use case ends.
- 3a. The list holds no such entry.
  1. The system passes on the reason, and nothing is removed.
- 4a. The shopping list file cannot be written.
  1. The system explains that the change was not saved, and the use case ends.

#### Use Case: Open a Shopping List

**Primary actor:** Pantry user

**Preconditions:**
- The application is running.

**Trigger:** The user opens a list by name.

**Success outcome:** The list's entries are shown, each marked purchased or not.

**Main success scenario:**
1. The user names the list to open.
2. The system reads the list.
3. The system shows each entry with its amount, unit, and whether it has been purchased.

**Extensions:**
- 1a. The name is blank.
  1. The system asks for a name, and the use case ends.
- 2a. The shopping list file cannot be read.
  1. The system explains that the list could not be loaded, and the use case ends.
- 2b. No list of that name exists.
  1. The system says the list was not found, and the use case ends.

#### Use Case: Purchase a Whole Shopping List

**Primary actor:** Pantry user

**Preconditions:**
- The application is running.
- The list exists and holds at least one entry.

**Trigger:** The user chooses Purchase Entire List.

**Success outcome:** Every entry becomes a pantry item recorded as a purchase, and the list is emptied.

**Main success scenario:**
1. The user chooses Purchase Entire List.
2. The system finds the list and checks that it holds entries.
3. The system checks that every entry can be stored as a pantry item.
4. The system adds each entry to the pantry as a new item with no expiry date.
5. The system records each one as a purchase in the history.
6. The system empties the list and saves it.

**Extensions:**
- 2a. The named list does not exist, or holds no entries.
  1. The system says so, and nothing is purchased.
- 3a. An item name contains a comma, double quote, or line break.
  1. The system explains what a name may contain, and nothing is purchased.
- 3b. An entry has no positive amount, or no unit.
  1. The system asks for both, and nothing is purchased.
- 4a. The pantry or the shopping list file cannot be written partway through.
  1. The system explains that the purchase did not finish and asks the user to check the pantry and the list.
  2. The use case ends with some items possibly already added.

Every entry is checked before anything is written, so a list that fails these checks
changes neither the pantry nor the history. Each purchased entry is given a fresh
identity, which keeps it separate from older stock of the same food, and no expiry
date, which the user can supply later by editing the item.

### User Story 4 — Recipe Suggestions

**Lead:** Selena &nbsp;&nbsp; **MVP:** Yes

#### Use Case: Suggest Recipes

**Primary actor:** Pantry user

**Preconditions:**
- The application is running.
- The pantry holds at least one item.
- A Spoonacular API key is configured.

**Trigger:** The user opens Suggest Recipes, or chooses Suggest Again.

**Success outcome:** Recipes built around what the pantry holds are listed, each showing what is covered and what is still needed.

**Main success scenario:**
1. The user opens Suggest Recipes.
2. The system reads the pantry and orders the ingredient names by expiry, soonest first, dropping duplicates.
3. The system asks the recipe service for recipes built around those ingredients, ranked to use as many of them as possible.
4. The system lists each recipe with what the pantry covers, what is still needed, and a link to the full recipe.
5. The system highlights the recipes that need nothing further.

**Extensions:**
- 2a. The pantry cannot be read.
  1. The system says so, and no recipes are shown.
- 2b. The pantry is empty.
  1. The system asks the user to add items first, and the use case ends.
- 3a. The recipe service is unreachable, out of its daily quota, or no API key is configured.
  1. The system reports suggestions as unavailable, and the use case ends.
- 3b. The service returns no recipes.
  1. The system says nothing matched what is in the pantry, and the use case ends.

**Matching rules:**
- Ingredients are sent soonest-expiring first, so the service ranks recipes around the food that most needs using up.
- What the pantry covers is reported in the pantry's own wording, so a pantry holding "milk" is not told it has "carnation milk".
- Where the service's name shares no words with anything in the pantry, it is attributed to the one pantry item no other match accounts for; where more than one is left over, the service's wording is kept.
- Identical requests are served from a cache, so repeated lookups cost no API quota.

Suggesting recipes only reads the pantry. Nothing is saved, and the history is untouched.

### User Story 5 — History and Waste Tracking

**Lead:** Cayden &nbsp;&nbsp; **MVP:** Yes

#### Use Case: Review Pantry History and Waste

**Primary actor:** Pantry user

**Preconditions:**
- The application is running.

**Trigger:** The user opens View Pantry History.

**Success outcome:** Past pantry events and all-time waste statistics are shown, with frequently wasted foods identified.

**Main success scenario:**
1. The user opens View Pantry History.
2. The system displays past pantry events, with the newest records first.
3. The user enters a date range to filter the history log.
4. The system displays all-time purchase, usage, and waste statistics for each food.
5. The system identifies frequently wasted foods.

**Extensions:**
- 2a. The history cannot be read.
  1. The system says so, and no records are shown.
- 2b. No history exists.
  1. The tables remain empty, and the use case ends.
- 3a. The date range is invalid.
  1. The system displays an error message, and the log is left as it was.
- 3b. The user selects Show All.
  1. The system clears the date filter and shows the whole log.

**Waste tracking rules:**
- Statistics are based on purchase events rather than individual quantities.
- Deleted items remain in the history log but are excluded from waste statistics.
- Waste rate is calculated as discarded purchases divided by total valid purchases.
- A food is considered frequently wasted if it has been purchased at least three times and its waste rate is greater than 50%.
- Date filtering only affects the history log, not the all-time waste statistics.

## Entities

### PantryItem

A single piece of food in the pantry.

- Fields: itemId, name, quantity, purchasedDate, expiryDate.
- Methods: getters, editPantryItem(), daysUntilExpiry(), isExpired().
- An item with no expiry date never expires and is never treated as expiring.

### Quantity

An amount paired with the unit it is measured in. Immutable.

- Fields: amount, unit.
- Methods: getters.

### Unit

The units a quantity may be measured in.

- Values: COUNT, GRAM, MILLILITRE.

### PantryItemFactory

Creates pantry items, so nothing outside the entities decides how an item is identified.

- Methods: create() for a new item, which assigns its id; restore() for an item read back from storage, which keeps the id it was saved with.

### ShoppingList

A named list of things to buy.

- Fields: name, entries.
- Methods: getters, addEntry(), removeEntry(), markPurchased(), clearList().

### ShoppingListEntry

One line of a shopping list.

- Fields: itemName, quantity, purchased.
- Methods: getters, isPurchased(), markPurchased().

### Recipe

A recipe suggested for what is currently in the pantry.

- Fields: recipeId, title, imageUrl, sourceUrl, usedIngredients, missingIngredients.
- Methods: getters, getUsedCount(), getMissingCount(), isFullyCovered(), matchRatio().
- A recipe is fully covered when it uses something in the pantry and needs nothing that is not there.

### PantryEvent

Represents a recorded pantry event.

- Fields: eventId, itemId, itemName, quantity, type, occurredAt.
- Methods: getters for the event details.
- Event types: PURCHASED, USED, DISCARDED, DELETED.

### EventType

What a recorded event was.

- Values: PURCHASED, USED, DISCARDED, DELETED.
- DELETED removes an incorrect entry without counting it as waste.

### WasteStats

Stores all-time purchase, usage, and waste statistics for a food.

- Fields: food, timesPurchased, timesUsed, timesDiscarded.
- Methods: getters, wasteRate(), isFrequentlyWasted().

---

## API Usage

**API Name:** Spoonacular Food API

**Documentation:** https://spoonacular.com/food-api/docs

**How it is used in the program:**

When the user asks for recipe suggestions, the program sends what is in the pantry to
`/recipes/findByIngredients`, soonest-expiring first, and the API answers with recipes
built around those ingredients, each listing what the pantry already covers and what is
still missing. The search is set to use as much of the pantry as possible, rather than
to keep the shopping list short.

---

## Design Diagrams

The PlantUML source for every diagram below is in `docs/diagrams/`.

### UML Class Diagram

#### Entities

![Class diagram of the entity layer](docs/diagrams/entities.png)

#### Layers

Every use case is built the same way, so Suggest Recipes stands in for all of them.
Note that each arrow crossing a package boundary points inward: the outer layers
depend on the interfaces the use case layer declares, never the other way round.

![Class diagram showing the Clean Architecture layers for Suggest Recipes](docs/diagrams/layers.png)

### Sequence Diagrams

#### Add an Item

![Sequence diagram for adding an item to the pantry](docs/diagrams/add-item.png)

#### Suggest Recipes

![Sequence diagram for suggesting recipes](docs/diagrams/suggest-recipes.png)

#### Purchase a Whole Shopping List

![Sequence diagram for purchasing a whole shopping list](docs/diagrams/purchase-list.png)

---

## How to Run

You need **Java 11 or later**.

1. Open the project in IntelliJ and let Maven download the dependencies.
2. Run `app.Main`.

---

## Notes

### Spoonacular API Key

Suggest Recipes needs a free Spoonacular key. Everything else in the app works without
one.

**For developers.** Copy `.env.example` to `.env` in the project root, and paste the API key after
`SPOONACULAR_API_KEY=`. Never put the key in the repository or in a pull request.

**For new users.** Make your own key:

1. Sign up at <https://spoonacular.com/food-api>. The free tier is enough.
2. Copy `.env.example` to `.env` in the project root.
3. Paste your key after `SPOONACULAR_API_KEY=`.