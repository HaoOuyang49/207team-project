package interface_adapter.shopping_list.purchase_list;

import interface_adapter.shopping_list.ShoppingListViewModel;
import use_case.shopping_list.purchase_list.PurchaseListOutputBoundary;
import use_case.shopping_list.purchase_list.PurchaseListOutputData;

import java.util.function.Consumer;

public class PurchaseListPresenter implements PurchaseListOutputBoundary {
    private final ShoppingListViewModel viewModel;
    private final Consumer<String> reloadList;
    private final Runnable refreshPantry;

    public PurchaseListPresenter(ShoppingListViewModel viewModel,
                                 Consumer<String> reloadList,
                                 Runnable refreshPantry) {
        this.viewModel = viewModel;
        this.reloadList = reloadList;
        this.refreshPantry = refreshPantry;
    }

    @Override
    public void prepareSuccessView(PurchaseListOutputData outputData) {
        reloadList.accept(outputData.getListName());
        refreshPantry.run();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.showError(errorMessage);
    }
}
