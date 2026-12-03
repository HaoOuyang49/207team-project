package use_case.shopping_list.add_entry;

public class AddEntryOutputData {
    private final String listName;
    private final String itemName;

    public AddEntryOutputData(String listName, String itemName) {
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
