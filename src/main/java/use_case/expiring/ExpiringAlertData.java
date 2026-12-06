package use_case.expiring;

/**
 * Immutable display snapshot of an alerted item so interface adapters and views
 * do not depend directly on PantryItem entities.
 */
public class ExpiringAlertData {
    private final String itemId;
    private final String itemName;
    private final long daysUntilExpiry;
    private final boolean expired;

    public ExpiringAlertData(String itemId, String itemName, long daysUntilExpiry) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.daysUntilExpiry = daysUntilExpiry;
        this.expired = daysUntilExpiry <= 0;
    }

    public String getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public long getDaysUntilExpiry() {
        return daysUntilExpiry;
    }

    public boolean isExpired() {
        return expired;
    }
}
