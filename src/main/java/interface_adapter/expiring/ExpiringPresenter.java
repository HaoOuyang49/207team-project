package interface_adapter.expiring;

import use_case.expiring.ExpiringOutputBoundary;
import use_case.expiring.ExpiringOutputData;

public class ExpiringPresenter implements ExpiringOutputBoundary {
    private final ExpiringViewModel expiringViewModel;

    public ExpiringPresenter(ExpiringViewModel expiringViewModel) {
        this.expiringViewModel = expiringViewModel;
    }

    @Override
    public void prepareSuccessView(ExpiringOutputData outputData) {
        ExpiringState state = expiringViewModel.getState();
        state.setAlerts(outputData.getAlerts());
        state.setErrorMessage(null);
        state.setStatusMessage(outputData.getAlerts().isEmpty()
                ? "No items expiring within 5 days."
                : outputData.getAlerts().size() + " alert(s) active.");

        expiringViewModel.setState(state);
        expiringViewModel.notifyAlertsUpdated();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        ExpiringState state = expiringViewModel.getState();
        state.setErrorMessage(errorMessage);
        expiringViewModel.setState(state);
        expiringViewModel.notifyLoadFailed(errorMessage);
    }
}