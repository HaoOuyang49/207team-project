package use_case.shopping_list.purchase_list;

public interface PurchaseListOutputBoundary {
    void prepareSuccessView(PurchaseListOutputData outputData);

    void prepareFailView(String errorMessage);
}
