package interface_adapter.suggest_recipes;

import java.util.ArrayList;
import java.util.List;

public class SuggestRecipesViewModel {

    public static final String VIEW_NAME = "recipes";

    private final List<SuggestRecipesViewModelListener> listeners = new ArrayList<>();

    private SuggestRecipesState state = new SuggestRecipesState();

    public SuggestRecipesState getState() {
        return state;
    }

    public void setState(SuggestRecipesState state) {
        this.state = state;
    }

    public void addListener(SuggestRecipesViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (SuggestRecipesViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
