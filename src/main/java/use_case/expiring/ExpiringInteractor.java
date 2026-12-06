package use_case.expiring;

import entity.PantryItem;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExpiringInteractor implements ExpiringInputBoundary {
    private final ExpiringDataAccessInterface dataAccess;
    private final ExpiringOutputBoundary presenter;
    private final AlertQueue alertQueue;

    public ExpiringInteractor(ExpiringDataAccessInterface dataAccess,
                              ExpiringOutputBoundary presenter,
                              AlertQueue alertQueue) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.alertQueue = alertQueue;
    }

    @Override
    public void execute(ExpiringInputData inputData) {
        final List<PantryItem> pantryItems = dataAccess.getItemsInPantry();
        if (pantryItems == null) {
            presenter.prepareFailView("Could not load items from pantry.");
            return;
        }

        alertQueue.rebuild(pantryItems, inputData.getWarningWindowDays());

        final List<ExpiringAlertData> alertSnapshots =
                toAlertSnapshots(alertQueue.getOrderedAlerts());
        presenter.prepareSuccessView(new ExpiringOutputData(alertSnapshots));
    }

    public static List<ExpiringAlertData> toAlertSnapshots(List<PantryItem> items) {
        final List<ExpiringAlertData> result = new ArrayList<>();
        for (PantryItem item : items) {
            result.add(new ExpiringAlertData(
                    item.getId(),
                    item.getName(),
                    item.daysUntilExpiry(LocalDate.now())
            ));
        }
        return result;
    }
}
