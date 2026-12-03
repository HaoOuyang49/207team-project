package use_case.shopping_list.load_list;

import entity.Unit;

import java.util.List;

public class LoadListOutputData {
    private final String listName;
    private final List<EntryData> entries;

    public LoadListOutputData(String listName, List<EntryData> entries) {
        this.listName = listName;
        this.entries = List.copyOf(entries);
    }

    public String getListName() {
        return listName;
    }

    public List<EntryData> getEntries() {
        return entries;
    }

    public static final class EntryData {
        private final String itemName;
        private final int amount;
        private final Unit unit;
        private final boolean purchased;

        public EntryData(
                String itemName, int amount, Unit unit, boolean purchased) {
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

        public Unit getUnit() {
            return unit;
        }

        public boolean isPurchased() {
            return purchased;
        }
    }
}
