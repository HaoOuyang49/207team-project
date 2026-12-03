package interface_adapter.history;

import entity.PantryEvent;
import entity.WasteStats;
import use_case.history.HistoryOutputBoundary;
import use_case.history.HistoryOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Collections;

/**
 * Prepares history and waste statistics for display.
 */
public class HistoryPresenter implements HistoryOutputBoundary {

  private final HistoryViewModel historyViewModel;

  public HistoryPresenter(HistoryViewModel historyViewModel) {
    this.historyViewModel = historyViewModel;
  }

  /**
   * Converts the use case results into table rows for the history view.
   *
   * @param outputData history events and waste statistics
   */
  @Override
  public void prepareSuccessView(HistoryOutputData outputData) {

    List<HistoryState.HistoryRow> historyRows =
            new ArrayList<>();

    // Show the most recently recorded events first.
    List<PantryEvent> events = new ArrayList<>(outputData.getEvents());
    Collections.reverse(events);

    for (PantryEvent event : events) {

      String quantity = event.getQuantity().getAmount()
              + " " + event.getQuantity().getUnit();

      HistoryState.HistoryRow row =
              new HistoryState.HistoryRow(
                      event.getOccurredAt().toString(),
                      event.getItemName(),
                      quantity,
                      event.getType().name()
              );

      historyRows.add(row);
    }

    List<HistoryState.WasteRow> wasteRows =
            new ArrayList<>();

    for (WasteStats stats : outputData.getWasteStats()) {

      String wasteRate = String.format(Locale.ROOT, "%.1f%%", stats.wasteRate() * 100);

      HistoryState.WasteRow row =
              new HistoryState.WasteRow(
                      stats.getFood(),
                      stats.getTimesPurchased(),
                      stats.getTimesUsed(),
                      stats.getTimesDiscarded(),
                      wasteRate,
                      stats.isFrequentlyWasted()
              );

      wasteRows.add(row);
    }

    HistoryState state = new HistoryState();

    state.setHistoryRows(historyRows);
    state.setWasteRows(wasteRows);
    state.setErrorMessage("");

    historyViewModel.setState(state);
    historyViewModel.notifyStateChanged();
  }

  @Override
  public void prepareFailView(String errorMessage) {

    // Keep the previous results if the new request fails.
    HistoryState state = historyViewModel.getState();

    state.setErrorMessage(errorMessage);

    historyViewModel.setState(state);
    historyViewModel.notifyStateChanged();
  }
}
