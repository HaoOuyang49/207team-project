package use_case.shopping_list.purchase_list;

public class PurchaseListInputData {
    private final String listName;

    public PurchaseListInputData(String listName) {
        this.listName = listName;
    }

    public String getListName() {
        return listName;
    }
}
