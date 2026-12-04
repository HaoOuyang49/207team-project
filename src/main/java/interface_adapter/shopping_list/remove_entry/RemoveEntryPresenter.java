package interface_adapter.shopping_list.remove_entry;

import interface_adapter.shopping_list.ShoppingListViewModel;
import use_case.shopping_list.remove_entry.RemoveEntryOutputBoundary;
import use_case.shopping_list.remove_entry.RemoveEntryOutputData;

import java.util.function.Consumer;

public class RemoveEntryPresenter implements RemoveEntryOutputBoundary {
    private final ShoppingListViewModel viewModel;
    private final Consumer<String> reloadList;

    public RemoveEntryPresenter(ShoppingListViewModel viewModel, Consumer<String> reloadList) {
        this.viewModel = viewModel;
        this.reloadList = reloadList;
    }

    @Override
    public void prepareSuccessView(RemoveEntryOutputData outputData) {
        reloadList.accept(outputData.getListName());
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.showError(errorMessage);
    }
}
