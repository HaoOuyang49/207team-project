package interface_adapter.shopping_list.create_list;

import use_case.shopping_list.create_list.CreateListInputBoundary;
import use_case.shopping_list.create_list.CreateListInputData;

public class CreateListController {
    private final CreateListInputBoundary interactor;

    public CreateListController(CreateListInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String listName) {
        interactor.execute(new CreateListInputData(listName));
    }
}
