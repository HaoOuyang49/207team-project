package use_case.expiring;

public class ExpiringInputData {
    private final int warningWindowDays;

    public ExpiringInputData() {
        this(AlertQueue.DEFAULT_WARNING_DAYS);
    }

    public ExpiringInputData(int warningWindowDays) {
        this.warningWindowDays = warningWindowDays;
    }

    public int getWarningWindowDays() {
        return warningWindowDays;
    }
}
