package interface_adapter.expiring;

import use_case.expiring.ExpiringAlertData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ExpiringState {
    private List<ExpiringAlertData> alerts = new ArrayList<>();
    private String statusMessage = "";
    private String errorMessage = null;

    public List<ExpiringAlertData> getAlerts() {
        return Collections.unmodifiableList(alerts);
    }

    public void setAlerts(List<ExpiringAlertData> alerts) {
        this.alerts = new ArrayList<>(alerts);
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}