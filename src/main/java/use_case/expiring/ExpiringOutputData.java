package use_case.expiring;

import java.util.Collections;
import java.util.List;

public class ExpiringOutputData {
    private final List<ExpiringAlertData> alerts;

    public ExpiringOutputData(List<ExpiringAlertData> alerts) {
        this.alerts = Collections.unmodifiableList(alerts);
    }

    public List<ExpiringAlertData> getAlerts() {
        return alerts;
    }
}
