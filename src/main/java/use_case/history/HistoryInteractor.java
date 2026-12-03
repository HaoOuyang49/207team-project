package use_case.history;

import entity.EventType;
import entity.PantryEvent;
import entity.WasteStats;
import use_case.HistoryDataAccessInterface;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Loads pantry history and calculates waste statistics.
 */
public class HistoryInteractor implements HistoryInputBoundary {

  private final HistoryDataAccessInterface historyDataAccess;
  private final HistoryOutputBoundary presenter;

  public HistoryInteractor(
          HistoryDataAccessInterface historyDataAccess,
          HistoryOutputBoundary presenter) {
    this.historyDataAccess = historyDataAccess;
    this.presenter = presenter;
  }

  /**
   * Filters the history log by date but keeps waste statistics all-time.
   *
   * @param inputData the selected date range
   */
  @Override
  public void execute(HistoryInputData inputData) {
    LocalDate from = inputData.getFromDate();
    LocalDate to = inputData.getToDate();

    if (from != null && to != null && from.isAfter(to)) {
      presenter.prepareFailView("Invalid date range.");
      return;
    }

    List<PantryEvent> events;
    List<PantryEvent> allEvents;

    try {
      events = historyDataAccess.getEvents(from, to);
      allEvents = historyDataAccess.getEvents(null, null);
    }
    catch (RuntimeException exception) {
      presenter.prepareFailView("Unable to load history.");
      return;
    }

    List<WasteStats> stats = calculateWasteStats(allEvents);

    HistoryOutputData outputData =
            new HistoryOutputData(events, stats);

    presenter.prepareSuccessView(outputData);
  }

  /**
   * Groups purchases by food name and counts used and discarded items.
   * Deleted entries are excluded from the statistics.
   */
  private List<WasteStats> calculateWasteStats(
          List<PantryEvent> events) {

    Map<String, String> purchasedItems = new HashMap<>();
    Set<String> deletedItems = new HashSet<>();
    Set<String> usedItems = new HashSet<>();
    Set<String> discardedItems = new HashSet<>();

    for (PantryEvent event : events) {
      String itemId = event.getItemId();
      EventType type = event.getType();

      if (type == EventType.PURCHASED) {
        purchasedItems.put(itemId, event.getItemName());
      }
      else if (type == EventType.USED) {
        usedItems.add(itemId);
      }
      else if (type == EventType.DISCARDED) {
        discardedItems.add(itemId);
      }
      else if (type == EventType.DELETED) {
        deletedItems.add(itemId);
      }
    }

    Map<String, List<String>> itemsByFood = new TreeMap<>();

    for (Map.Entry<String, String> entry
            : purchasedItems.entrySet()) {

      String itemId = entry.getKey();

      // Deleted items are corrections, not actual purchases.
      if (!deletedItems.contains(itemId)) {
        String food = normalizeName(entry.getValue());

        itemsByFood.computeIfAbsent(food,
                key -> new ArrayList<>()).add(itemId);
      }
    }

    List<WasteStats> stats = new ArrayList<>();

    for (Map.Entry<String, List<String>> entry
            : itemsByFood.entrySet()) {

      String food = entry.getKey();
      List<String> itemIds = entry.getValue();

      int timesPurchased = itemIds.size();
      int timesUsed = 0;
      int timesDiscarded = 0;

      for (String itemId : itemIds) {
        if (usedItems.contains(itemId)) {
          timesUsed++;
        }
        if (discardedItems.contains(itemId)) {
          timesDiscarded++;
        }
      }

      stats.add(new WasteStats(food, timesPurchased,
              timesUsed, timesDiscarded));
    }

    return stats;
  }

  // Treat names like "Apple" and "apple" as the same food.
  private String normalizeName(String name) {
    return name.trim()
            .replaceAll("\\s+", " ")
            .toLowerCase(Locale.ROOT);
  }
}