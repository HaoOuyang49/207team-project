package use_case.shopping_list.remove_entry;

public class RemoveEntryInputData {
    private final String listName;
    private final String itemName;

    public RemoveEntryInputData(String listName, String itemName) {
        this.listName = listName;
        this.itemName = itemName;
    }

    public String getListName() {
        return listName;
    }

    public String getItemName() {
        return itemName;
    }
}
