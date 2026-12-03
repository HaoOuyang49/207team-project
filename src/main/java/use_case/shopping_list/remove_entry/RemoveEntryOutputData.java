package use_case.shopping_list.remove_entry;

public class RemoveEntryOutputData {
    private final String listName;
    private final String itemName;

    public RemoveEntryOutputData(String listName, String itemName) {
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
