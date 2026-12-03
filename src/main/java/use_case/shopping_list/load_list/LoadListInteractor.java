package use_case.shopping_list.load_list;

import use_case.shopping_list.ShoppingListDataAccessInterface;

import entity.ShoppingList;
import entity.ShoppingListEntry;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LoadListInteractor implements LoadListInputBoundary {
    private final ShoppingListDataAccessInterface dataAccess;
    private final LoadListOutputBoundary presenter;

    public LoadListInteractor(
            ShoppingListDataAccessInterface dataAccess,
            LoadListOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(LoadListInputData inputData) {
        if (inputData == null || inputData.getListName() == null
                || inputData.getListName().trim().isEmpty()) {
            presenter.prepareFailView("List name must not be blank.");
            return;
        }

        ShoppingList list;

        try {
            list = dataAccess.getList(inputData.getListName().trim());
        }
        catch (IOException exception) {
            presenter.prepareFailView(
                    "Unable to load the shopping list. Please try again.");
            return;
        }

        if (list == null) {
            presenter.prepareFailView("Shopping list was not found.");
            return;
        }

        List<LoadListOutputData.EntryData> entries = new ArrayList<>();

        for (ShoppingListEntry entry : list.getEntries()) {
            entries.add(new LoadListOutputData.EntryData(
                    entry.getItemName(),
                    entry.getQuantity().getAmount(),
                    entry.getQuantity().getUnit(),
                    entry.isPurchased()));
        }

        presenter.prepareSuccessView(
                new LoadListOutputData(list.getName(), entries));
    }

}
