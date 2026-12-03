package use_case.shopping_list.add_entry;

import entity.Unit;

public class AddEntryInputData {
    private final String listName;
    private final String itemName;
    private final int amount;
    private final Unit unit;

    public AddEntryInputData(
            String listName, String itemName, int amount, Unit unit) {
        this.listName = listName;
        this.itemName = itemName;
        this.amount = amount;
        this.unit = unit;
    }

    public String getListName() {
        return listName;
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
}
