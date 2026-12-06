package interface_adapter.expiring;

import use_case.expiring.ExpiringAlertData;
import use_case.expiring.ExpiringOutputBoundary;
import use_case.expiring.ExpiringOutputData;

import java.util.ArrayList;
import java.util.List;

public class ExpiringPresenter implements ExpiringOutputBoundary {
    private final ExpiringViewModel expiringViewModel;

    public ExpiringPresenter(ExpiringViewModel expiringViewModel) {
        this.expiringViewModel = expiringViewModel;
    }

    @Override
    public void prepareSuccessView(ExpiringOutputData outputData) {
        final List<ExpiringState.AlertRow> rows = new ArrayList<>();
        for (ExpiringAlertData alert : outputData.getAlerts()) {
            rows.add(new ExpiringState.AlertRow(
                    alert.getItemId(),
                    alert.getItemName(),
                    formatExpiryText(alert.getDaysUntilExpiry()),
                    alert.isExpired()
            ));
        }

        final ExpiringState state = expiringViewModel.getState();
        state.setAlerts(rows);
        state.setErrorMessage("");
        expiringViewModel.setState(state);
        expiringViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ExpiringState state = expiringViewModel.getState();
        state.setErrorMessage(errorMessage);
        expiringViewModel.setState(state);
        expiringViewModel.notifyStateChanged();
    }

    private String formatExpiryText(long daysUntilExpiry) {
        if (daysUntilExpiry < 0) {
            final long overdue = Math.abs(daysUntilExpiry);
            return "EXPIRED " + overdue + (overdue == 1 ? " day ago" : " days ago");
        }
        if (daysUntilExpiry == 0) {
            return "EXPIRES TODAY";
        }
        return "Expires in " + daysUntilExpiry + (daysUntilExpiry == 1 ? " day" : " days");
    }
}
