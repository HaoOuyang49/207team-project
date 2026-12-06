package interface_adapter.expiring;

import java.util.ArrayList;
import java.util.List;

public class ExpiringViewModel {
    private final List<ExpiringViewModelListener> listeners = new ArrayList<>();
    private ExpiringState state = new ExpiringState();

    public void addListener(ExpiringViewModelListener listener) {
        listeners.add(listener);
    }

    public ExpiringState getState() {
        return state;
    }

    public void setState(ExpiringState state) {
        this.state = state;
    }

    public void notifyStateChanged() {
        for (ExpiringViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
