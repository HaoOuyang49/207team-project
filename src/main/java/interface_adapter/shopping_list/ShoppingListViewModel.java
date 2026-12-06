package interface_adapter.shopping_list;

import java.util.ArrayList;
import java.util.List;

public class ShoppingListViewModel {
    public static final String VIEW_NAME = "shopping lists";
    private final List<ShoppingListViewModelListener> listeners = new ArrayList<>();
    private ShoppingListState state = new ShoppingListState();

    public ShoppingListState getState() {
        return state;
    }

    public void setState(ShoppingListState state) {
        this.state = state;
        for (ShoppingListViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

    public void addListener(ShoppingListViewModelListener listener) {
        listeners.add(listener);
    }

    public void showError(String errorMessage) {
        setState(new ShoppingListState(state.getListName(), state.getEntries(), errorMessage));
    }
}
