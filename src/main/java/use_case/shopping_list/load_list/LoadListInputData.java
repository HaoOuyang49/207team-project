package use_case.shopping_list.load_list;

public class LoadListInputData {
    private final String listName;

    public LoadListInputData(String listName) {
        this.listName = listName;
    }

    public String getListName() {
        return listName;
    }
}
