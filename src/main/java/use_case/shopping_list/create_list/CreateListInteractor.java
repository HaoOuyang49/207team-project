package use_case.shopping_list.create_list;

import entity.ShoppingList;
import use_case.shopping_list.ShoppingListDataAccessInterface;

import java.io.IOException;

public class CreateListInteractor implements CreateListInputBoundary{
    private final ShoppingListDataAccessInterface dataAccess;
    private final CreateListOutputBoundary presenter;

    public CreateListInteractor(
            ShoppingListDataAccessInterface dataAccess,
            CreateListOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(CreateListInputData inputData) {
        if (inputData == null || inputData.getListName() == null
                || inputData.getListName().trim().isEmpty()) {
            presenter.prepareFailView("List name must not be blank.");
            return;
        }

        String listName = inputData.getListName().trim();

        try {
            if (dataAccess.existsByName(listName)) {
                presenter.prepareFailView(
                        "A shopping list with this name already exists.");
                return;
            }

            dataAccess.saveList(new ShoppingList(listName));
        }
        catch (IOException exception) {
            presenter.prepareFailView(
                    "Unable to save the shopping list. Please try again.");
            return;
        }

        presenter.prepareSuccessView(new CreateListOutputData(listName));
    }
}
