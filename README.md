# [insert project name]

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
As someone who shops weekly, I want to be able to create my own shopping lists and add items to shopping lists, so that I know what to buy when I get to the store. 

### User Story 4
As someone deciding what to make for dinner, I want recipe suggestions that use what’s actually in my pantry right now, with the things expiring soonest used first, so that I can cook without shopping.

### User Story 5
As someone who wants accurate inventory records, I want to see what I bought, what I used, what I wasted over time so that I can stop repurchasing the items I consistently waste.

---

## Use Cases

### Use Case 1


### Use Case 5: History and Waste Tracking

**Lead:** Cayden

**MVP:** Yes

**Primary Actor:** Pantry user

**Preconditions:** The application is running.

**Main Success Scenario:**
1. The user opens View Pantry History.
2. The system displays past pantry events, with the newest records first.
3. The user can enter a date range to filter the history log.
4. The system displays all-time purchase, usage, and waste statistics for each food.
5. The system identifies frequently wasted foods.

**Alternative Flows:**
- If no history exists, the tables remain empty.
- If the date range is invalid, an error message is displayed.
- If the user selects Show All, the date filter is cleared.

**Postconditions:** The user can review their pantry history and identify waste patterns.

**Waste Tracking Rules:**
- Statistics are based on purchase events rather than individual quantities.
- Deleted items remain in the history log but are excluded from waste statistics.
- Waste rate is calculated as discarded purchases divided by total valid purchases.
- A food is considered frequently wasted if it has been purchased at least three times and its waste rate is greater than 50%.
- Date filtering only affects the history log, not the all-time waste statistics.


## Entities

### PantryEvent

Represents a recorded pantry event.

- Fields: eventId, itemId, itemName, quantity, type, occurredAt.
- Methods: getters for the event details.
- Event types: PURCHASED, USED, DISCARDED, DELETED.

### WasteStats

Stores all-time purchase, usage, and waste statistics for a food.

- Fields: food, timesPurchased, timesUsed, timesDiscarded.
- Methods: getters, wasteRate(), isFrequentlyWasted().
