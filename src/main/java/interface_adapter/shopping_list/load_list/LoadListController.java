package interface_adapter.shopping_list.load_list;

import use_case.shopping_list.load_list.LoadListInputBoundary;
import use_case.shopping_list.load_list.LoadListInputData;

public class LoadListController {
    private final LoadListInputBoundary interactor;

    public LoadListController(LoadListInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String listName) {
        interactor.execute(new LoadListInputData(listName));
    }
}
