package interface_adapter.shopping_list.create_list;

import interface_adapter.shopping_list.ShoppingListViewModel;
import use_case.shopping_list.create_list.CreateListOutputBoundary;
import use_case.shopping_list.create_list.CreateListOutputData;

import java.util.function.Consumer;

public class CreateListPresenter implements CreateListOutputBoundary {
    private final ShoppingListViewModel viewModel;
    private final Consumer<String> reloadList;

    public CreateListPresenter(ShoppingListViewModel viewModel, Consumer<String> reloadList) {
        this.viewModel = viewModel;
        this.reloadList = reloadList;
    }

    @Override
    public void prepareSuccessView(CreateListOutputData outputData) {
        reloadList.accept(outputData.getListName());
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.showError(errorMessage);
    }
}
