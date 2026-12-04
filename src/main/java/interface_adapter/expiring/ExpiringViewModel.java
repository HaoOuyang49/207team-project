package interface_adapter.expiring;

import java.util.ArrayList;
import java.util.List;

public class ExpiringViewModel {
    public static final String VIEW_NAME = "expiring";
    public static final String TITLE_LABEL = "Expiry Notifications";
    public static final String REFRESH_BUTTON_LABEL = "Refresh";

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

    public void notifyAlertsUpdated() {
        for (ExpiringViewModelListener listener : listeners) {
            listener.alertsUpdated(state);
        }
    }

    public void notifyLoadFailed(String errorMessage) {
        for (ExpiringViewModelListener listener : listeners) {
            listener.loadFailed(errorMessage);
        }
    }
}