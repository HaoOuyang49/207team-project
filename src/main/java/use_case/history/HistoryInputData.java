package use_case.history;

import java.time.LocalDate;

/**
 * The requested date range for pantry history.
 * Either date can be null if there is no limit.
 */
public class HistoryInputData {

  private final LocalDate fromDate;
  private final LocalDate toDate;

  public HistoryInputData(LocalDate fromDate, LocalDate toDate) {
    this.fromDate = fromDate;
    this.toDate = toDate;
  }

  public LocalDate getFromDate() {
    return fromDate;
  }

  public LocalDate getToDate() {
    return toDate;
  }
}
