package interface_adapter.shopping_list.load_list;

import interface_adapter.shopping_list.ShoppingListState;
import interface_adapter.shopping_list.ShoppingListViewModel;
import use_case.shopping_list.load_list.LoadListOutputBoundary;
import use_case.shopping_list.load_list.LoadListOutputData;

import java.util.ArrayList;
import java.util.List;

public class LoadListPresenter implements LoadListOutputBoundary {
    private final ShoppingListViewModel viewModel;

    public LoadListPresenter(ShoppingListViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(LoadListOutputData outputData) {
        List<ShoppingListState.EntryRow> rows = new ArrayList<>();
        for (LoadListOutputData.EntryData entry : outputData.getEntries()) {
            rows.add(new ShoppingListState.EntryRow(entry.getItemName(), entry.getAmount(),
                    entry.getUnit().name(), entry.isPurchased()));
        }
        viewModel.setState(new ShoppingListState(outputData.getListName(), rows, ""));
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.showError(errorMessage);
    }
}
