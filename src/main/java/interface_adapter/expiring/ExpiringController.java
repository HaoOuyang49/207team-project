package interface_adapter.expiring;

import use_case.expiring.ExpiringInputBoundary;
import use_case.expiring.ExpiringInputData;

public class ExpiringController {
    private final ExpiringInputBoundary expiringInteractor;

    public ExpiringController(ExpiringInputBoundary expiringInteractor) {
        this.expiringInteractor = expiringInteractor;
    }

    public void execute() {
        expiringInteractor.execute(new ExpiringInputData());
    }
}
