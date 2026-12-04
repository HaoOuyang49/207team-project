package interface_adapter.expiring;

import use_case.expiring.ExpiringInputBoundary;
import use_case.expiring.ExpiringInputData;

public class ExpiringController {
    private final ExpiringInputBoundary expiringInteractor;

    public ExpiringController(ExpiringInputBoundary expiringInteractor) {
        this.expiringInteractor = expiringInteractor;
    }

    public void loadExpiringAlerts() {
        expiringInteractor.execute(new ExpiringInputData());
    }

    // Note: Controllers/methods for using or discarding a food item are implemented
    // separately by another teammate and should call alertQueue.dequeueById(itemId)
    // (or trigger loadExpiringAlerts()) once an item is resolved.
}