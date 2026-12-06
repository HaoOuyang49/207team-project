package use_case.shopping_list.purchase_list;

public class PurchaseListOutputData {
    private final String listName;
    private final int purchasedEntryCount;

    public PurchaseListOutputData(String listName, int purchasedEntryCount) {
        this.listName = listName;
        this.purchasedEntryCount = purchasedEntryCount;
    }

    public String getListName() {
        return listName;
    }

    public int getPurchasedEntryCount() {
        return purchasedEntryCount;
    }
}
