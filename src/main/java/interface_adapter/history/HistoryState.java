package interface_adapter.history;

import java.util.List;

/**
 * Holds the table data and error message for the history view.
 */
public class HistoryState {

  private List<HistoryRow> historyRows = List.of();
  private List<WasteRow> wasteRows = List.of();
  private String errorMessage = "";

  public List<HistoryRow> getHistoryRows() {
    return historyRows;
  }

  public void setHistoryRows(List<HistoryRow> historyRows) {
    this.historyRows = List.copyOf(historyRows);
  }

  public List<WasteRow> getWasteRows() {
    return wasteRows;
  }

  public void setWasteRows(List<WasteRow> wasteRows) {
    this.wasteRows = List.copyOf(wasteRows);
  }

  public String getErrorMessage() {
    return errorMessage;
  }

  public void setErrorMessage(String errorMessage) {
    this.errorMessage = errorMessage;
  }

  /**
   * A single row in the history log.
   */
  public static final class HistoryRow {

    private final String date;
    private final String itemName;
    private final String quantity;
    private final String eventType;

    /**
     * Creates a row for the history log.
     *
     * @param date date of the event
     * @param itemName name of the item
     * @param quantity displayed quantity
     * @param eventType type of event
     */
    public HistoryRow(String date, String itemName,
                      String quantity, String eventType) {
      this.date = date;
      this.itemName = itemName;
      this.quantity = quantity;
      this.eventType = eventType;
    }

    public String getDate() {
      return date;
    }

    public String getItemName() {
      return itemName;
    }

    public String getQuantity() {
      return quantity;
    }

    public String getEventType() {
      return eventType;
    }
  }

  /**
   * A summary of purchase and waste counts for one food.
   */
  public static final class WasteRow {

    private final String food;
    private final int timesPurchased;
    private final int timesUsed;
    private final int timesDiscarded;
    private final String wasteRate;
    private final boolean frequentlyWasted;

    /**
     * Creates a row for the waste statistics table.
     *
     * @param food name of the food
     * @param timesPurchased number of purchases
     * @param timesUsed number of times used
     * @param timesDiscarded number of times discarded
     * @param wasteRate formatted waste percentage
     * @param frequentlyWasted whether the food is frequently wasted
     */
    public WasteRow(String food, int timesPurchased,
                    int timesUsed, int timesDiscarded,
                    String wasteRate, boolean frequentlyWasted) {
      this.food = food;
      this.timesPurchased = timesPurchased;
      this.timesUsed = timesUsed;
      this.timesDiscarded = timesDiscarded;
      this.wasteRate = wasteRate;
      this.frequentlyWasted = frequentlyWasted;
    }

    public String getFood() {
      return food;
    }

    public int getTimesPurchased() {
      return timesPurchased;
    }

    public int getTimesUsed() {
      return timesUsed;
    }

    public int getTimesDiscarded() {
      return timesDiscarded;
    }

    public String getWasteRate() {
      return wasteRate;
    }

    public boolean isFrequentlyWasted() {
      return frequentlyWasted;
    }
  }
}
