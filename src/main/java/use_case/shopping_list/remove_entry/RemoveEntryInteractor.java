package use_case.shopping_list.remove_entry;

import use_case.shopping_list.ShoppingListDataAccessInterface;

import entity.ShoppingList;

import java.io.IOException;

public class RemoveEntryInteractor implements RemoveEntryInputBoundary {
    private final ShoppingListDataAccessInterface dataAccess;
    private final RemoveEntryOutputBoundary presenter;

    public RemoveEntryInteractor(
            ShoppingListDataAccessInterface dataAccess,
            RemoveEntryOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(RemoveEntryInputData inputData) {
        if (inputData == null || inputData.getListName() == null
                || inputData.getListName().trim().isEmpty()) {
            presenter.prepareFailView("List name must not be blank.");
            return;
        }

        if (inputData.getItemName() == null
                || inputData.getItemName().trim().isEmpty()) {
            presenter.prepareFailView("Item name must not be blank.");
            return;
        }

        ShoppingList list;

        try {
            list = dataAccess.getList(inputData.getListName().trim());

            if (list == null) {
                presenter.prepareFailView("Shopping list was not found.");
                return;
            }

            try {
                list.removeEntry(inputData.getItemName().trim());
            }
            catch (IllegalArgumentException exception) {
                presenter.prepareFailView(exception.getMessage());
                return;
            }

            dataAccess.saveList(list);
        }
        catch (IOException exception) {
            presenter.prepareFailView(
                    "Unable to load or save the shopping list. Please try again.");
            return;
        }

        presenter.prepareSuccessView(new RemoveEntryOutputData(
                list.getName(), inputData.getItemName().trim()));
    }
}
