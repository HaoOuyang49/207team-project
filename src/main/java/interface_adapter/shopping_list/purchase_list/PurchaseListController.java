package interface_adapter.shopping_list.purchase_list;

import use_case.shopping_list.purchase_list.PurchaseListInputBoundary;
import use_case.shopping_list.purchase_list.PurchaseListInputData;

public class PurchaseListController {
    private final PurchaseListInputBoundary interactor;

    public PurchaseListController(PurchaseListInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String listName) {
        interactor.execute(new PurchaseListInputData(listName));
    }
}
