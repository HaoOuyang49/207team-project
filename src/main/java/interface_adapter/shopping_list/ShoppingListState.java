package interface_adapter.shopping_list;

import java.util.List;

/** Display data for the currently opened shopping list. */
public class ShoppingListState {
    private final String listName;
    private final List<EntryRow> entries;
    private final String errorMessage;

    public ShoppingListState() {
        this("", List.of(), "");
    }

    public ShoppingListState(String listName, List<EntryRow> entries, String errorMessage) {
        this.listName = listName;
        this.entries = List.copyOf(entries);
        this.errorMessage = errorMessage;
    }

    public String getListName() {
        return listName;
    }

    public List<EntryRow> getEntries() {
        return entries;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public static final class EntryRow {
        private final String itemName;
        private final int amount;
        private final String unit;
        private final boolean purchased;

        public EntryRow(String itemName, int amount, String unit, boolean purchased) {
            this.itemName = itemName;
            this.amount = amount;
            this.unit = unit;
            this.purchased = purchased;
        }

        public String getItemName() {
            return itemName;
        }

        public int getAmount() {
            return amount;
        }

        public String getUnit() {
            return unit;
        }

        public boolean isPurchased() {
            return purchased;
        }
    }
}
