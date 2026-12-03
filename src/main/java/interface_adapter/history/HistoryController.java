package interface_adapter.history;

import use_case.history.HistoryInputBoundary;
import use_case.history.HistoryInputData;

import java.time.LocalDate;

/**
 * Passes the selected date range to the history use case.
 */
public class HistoryController {

  private final HistoryInputBoundary historyInteractor;

  public HistoryController(HistoryInputBoundary historyInteractor) {
    this.historyInteractor = historyInteractor;
  }

  /**
   * Requests history for the selected dates.
   *
   * @param fromDate start date, or null
   * @param toDate end date, or null
   */
  public void execute(LocalDate fromDate, LocalDate toDate) {
    final HistoryInputData inputData =
            new HistoryInputData(fromDate, toDate);

    historyInteractor.execute(inputData);
  }
}
