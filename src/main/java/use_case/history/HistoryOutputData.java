package use_case.history;

import entity.PantryEvent;
import entity.WasteStats;

import java.util.List;

/**
 * Contains the filtered history log and all-time waste statistics.
 */
public class HistoryOutputData {

  private final List<PantryEvent> events;
  private final List<WasteStats> wasteStats;

  public HistoryOutputData(List<PantryEvent> events, List<WasteStats> wasteStats) {
    this.events = List.copyOf(events);
    this.wasteStats = List.copyOf(wasteStats);
  }

  public List<PantryEvent> getEvents() {
    return events;
  }

  public List<WasteStats> getWasteStats() {
    return wasteStats;
  }
}
