package use_case.shopping_list.purchase_list;

import entity.EventType;
import entity.PantryEvent;
import entity.PantryItem;
import entity.PantryItemFactory;
import entity.Quantity;
import entity.ShoppingList;
import entity.ShoppingListEntry;
import use_case.HistoryDataAccessInterface;
import use_case.PantryDataAccessInterface;
import use_case.shopping_list.ShoppingListDataAccessInterface;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Purchases the entire list, records its items, and saves the emptied list. */
public class PurchaseListInteractor implements PurchaseListInputBoundary {
    private final ShoppingListDataAccessInterface shoppingDataAccess;
    private final PantryDataAccessInterface pantryDataAccess;
    private final HistoryDataAccessInterface historyDataAccess;
    private final PantryItemFactory itemFactory;
    private final PurchaseListOutputBoundary presenter;

    public PurchaseListInteractor(
            ShoppingListDataAccessInterface shoppingDataAccess,
            PantryDataAccessInterface pantryDataAccess,
            HistoryDataAccessInterface historyDataAccess,
            PantryItemFactory itemFactory,
            PurchaseListOutputBoundary presenter) {
        this.shoppingDataAccess = shoppingDataAccess;
        this.pantryDataAccess = pantryDataAccess;
        this.historyDataAccess = historyDataAccess;
        this.itemFactory = itemFactory;
        this.presenter = presenter;
    }

    @Override
    public void execute(PurchaseListInputData inputData) {
        if (inputData == null || inputData.getListName() == null
                || inputData.getListName().trim().isEmpty()) {
            presenter.prepareFailView("List name must not be blank.");
            return;
        }

        final ShoppingList list;
        try {
            list = shoppingDataAccess.getList(inputData.getListName().trim());
        }
        catch (IOException exception) {
            presenter.prepareFailView("Unable to load the shopping list.");
            return;
        }

        if (list == null) {
            presenter.prepareFailView("Shopping list was not found.");
            return;
        }

        if (list.getEntries().isEmpty()) {
            presenter.prepareFailView("The shopping list is empty.");
            return;
        }

        // Validate and prepare every item before writing any inventory or history.
        final LocalDate purchaseDate = LocalDate.now();
        final List<PantryItem> purchasedItems = new ArrayList<>();

        for (ShoppingListEntry entry : list.getEntries()) {
            final String name = entry.getItemName();

            if (name.contains(",") || name.contains("\"")
                    || name.contains("\n") || name.contains("\r")) {
                presenter.prepareFailView(
                        "Item names cannot contain commas, double quotes, or line breaks.");
                return;
            }

            final Quantity quantity = entry.getQuantity();

            if (quantity.getAmount() <= 0 || quantity.getUnit() == null) {
                presenter.prepareFailView(
                        "Every item must have a positive amount and a unit.");
                return;
            }

            // A new ID keeps this purchase separate from older stock of the same food.
            // Expiry is unknown until the user supplies it through inventory editing.
            purchasedItems.add(
                    itemFactory.create(name, quantity, purchaseDate, null));
        }

        try {
            for (PantryItem item : purchasedItems) {
                pantryDataAccess.save(item);

                historyDataAccess.record(new PantryEvent(
                        UUID.randomUUID().toString(),
                        item.getId(),
                        item.getName(),
                        item.getQuantity(),
                        EventType.PURCHASED,
                        purchaseDate));
            }

            list.clearList();
            shoppingDataAccess.saveList(list);
        }
        catch (IOException | UncheckedIOException exception) {
            presenter.prepareFailView(
                    "Could not finish saving the purchase. Check the pantry and list before trying again.");
            return;
        }

        presenter.prepareSuccessView(
                new PurchaseListOutputData(list.getName(), purchasedItems.size()));
    }
}