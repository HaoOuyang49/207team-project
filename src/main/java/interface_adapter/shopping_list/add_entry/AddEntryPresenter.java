package interface_adapter.shopping_list.add_entry;

import interface_adapter.shopping_list.ShoppingListViewModel;
import use_case.shopping_list.add_entry.AddEntryOutputBoundary;
import use_case.shopping_list.add_entry.AddEntryOutputData;

import java.util.function.Consumer;

public class AddEntryPresenter implements AddEntryOutputBoundary {
    private final ShoppingListViewModel viewModel;
    private final Consumer<String> reloadList;

    public AddEntryPresenter(ShoppingListViewModel viewModel, Consumer<String> reloadList) {
        this.viewModel = viewModel;
        this.reloadList = reloadList;
    }

    @Override
    public void prepareSuccessView(AddEntryOutputData outputData) {
        reloadList.accept(outputData.getListName());
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.showError(errorMessage);
    }
}
