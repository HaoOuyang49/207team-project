package use_case.shopping_list.create_list;

public class CreateListOutputData {
    private final String listName;

    public CreateListOutputData(String listName) {
        this.listName = listName;
    }

    public String getListName() {
        return listName;
    }
}
