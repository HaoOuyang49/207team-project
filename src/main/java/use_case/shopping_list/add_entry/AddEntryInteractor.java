package use_case.shopping_list.add_entry;

import entity.Quantity;
import entity.ShoppingList;
import entity.ShoppingListEntry;
import use_case.shopping_list.ShoppingListDataAccessInterface;

import java.io.IOException;

public class AddEntryInteractor implements AddEntryInputBoundary {
    private final ShoppingListDataAccessInterface dataAccess;
    private final AddEntryOutputBoundary presenter;

    public AddEntryInteractor(
            ShoppingListDataAccessInterface dataAccess,
            AddEntryOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(AddEntryInputData inputData) {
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
        final String itemName = inputData.getItemName();
        if (itemName.contains(",") || itemName.contains("\"")
                || itemName.contains("\n") || itemName.contains("\r")) {
            presenter.prepareFailView(
                    "Item names cannot contain commas, double quotes, or line breaks.");
            return;
        }

        if (inputData.getAmount() <= 0 || inputData.getUnit() == null) {
            presenter.prepareFailView(
                    "Quantity must have a positive amount and a unit.");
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
                list.addEntry(new ShoppingListEntry(
                        inputData.getItemName(),
                        new Quantity(
                                inputData.getAmount(),
                                inputData.getUnit())));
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

        presenter.prepareSuccessView(new AddEntryOutputData(
                list.getName(),
                inputData.getItemName().trim()));
    }
}
