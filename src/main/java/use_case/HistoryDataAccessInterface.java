package use_case;

import entity.PantryEvent;

import java.time.LocalDate;
import java.util.List;

/**
 * Provides access to stored pantry history.
 */
public interface HistoryDataAccessInterface {

  /**
   * Saves a new history event.
   *
   * @param event the event to record
   */
  void record(PantryEvent event);

  /**
   * Returns events within the given date range, inclusive.
   * A null date means there is no limit on that end.
   *
   * @param from start date, or null
   * @param to end date, or null
   * @return matching history events
   */
  List<PantryEvent> getEvents(LocalDate from, LocalDate to);
}
