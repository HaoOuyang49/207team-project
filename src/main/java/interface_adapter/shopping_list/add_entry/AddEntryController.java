package interface_adapter.shopping_list.add_entry;

import entity.Unit;
import use_case.shopping_list.add_entry.AddEntryInputBoundary;
import use_case.shopping_list.add_entry.AddEntryInputData;

public class AddEntryController {
    private final AddEntryInputBoundary interactor;

    public AddEntryController(AddEntryInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String listName, String itemName, int amount, Unit unit) {
        interactor.execute(new AddEntryInputData(listName, itemName, amount, unit));
    }
}
