package interface_adapter.expiring;

public interface ExpiringViewModelListener {
    void alertsUpdated(ExpiringState state);

    void loadFailed(String errorMessage);
}