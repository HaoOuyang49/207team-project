package interface_adapter.expiring;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ExpiringState {
    private List<AlertRow> alerts = new ArrayList<>();
    private String errorMessage = "";

    public List<AlertRow> getAlerts() {
        return Collections.unmodifiableList(alerts);
    }

    public void setAlerts(List<AlertRow> alerts) {
        this.alerts = new ArrayList<>(alerts);
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage == null ? "" : errorMessage;
    }

    /**
     * View-ready representation of a single expiry alert, analogous to
     * DashboardState.PantryRow and ShoppingListState.EntryRow.
     */
    public static class AlertRow {
        private final String itemId;
        private final String name;
        private final String expiryText;
        private final boolean expired;

        public AlertRow(String itemId, String name, String expiryText, boolean expired) {
            this.itemId = itemId;
            this.name = name;
            this.expiryText = expiryText;
            this.expired = expired;
        }

        public String getItemId() {
            return itemId;
        }

        public String getName() {
            return name;
        }

        public String getExpiryText() {
            return expiryText;
        }

        public boolean isExpired() {
            return expired;
        }
    }
}
