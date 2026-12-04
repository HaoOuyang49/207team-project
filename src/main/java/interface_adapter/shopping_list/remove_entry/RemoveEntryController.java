package interface_adapter.shopping_list.remove_entry;

import use_case.shopping_list.remove_entry.RemoveEntryInputBoundary;
import use_case.shopping_list.remove_entry.RemoveEntryInputData;

public class RemoveEntryController {
    private final RemoveEntryInputBoundary interactor;

    public RemoveEntryController(RemoveEntryInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String listName, String itemName) {
        interactor.execute(new RemoveEntryInputData(listName, itemName));
    }
}
