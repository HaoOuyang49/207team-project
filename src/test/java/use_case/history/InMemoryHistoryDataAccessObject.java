package use_case.history;

import entity.EventType;
import entity.PantryEvent;
import use_case.HistoryDataAccessInterface;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

//Stores pantry history events in memory for testing.
public class InMemoryHistoryDataAccessObject
        implements HistoryDataAccessInterface {

  private final List<PantryEvent> events = new ArrayList<>();

  @Override
  public void record(PantryEvent event) {
    validateEvent(event);
    events.add(event);
  }

  @Override
  public List<PantryEvent> getEvents(LocalDate from,
                                     LocalDate to) {
    List<PantryEvent> result = new ArrayList<>();

    for (PantryEvent event : events) {
      LocalDate date = event.getOccurredAt();

      boolean afterFrom =
              from == null || !date.isBefore(from);

      boolean beforeTo =
              to == null || !date.isAfter(to);

      if (afterFrom && beforeTo) {
        result.add(event);
      }
    }

    return List.copyOf(result);
  }

  private void validateEvent(PantryEvent event) {
    boolean hasPurchase = false;
    boolean hasResolution = false;

    for (PantryEvent existing : events) {
      if (existing.getEventId().equals(event.getEventId())) {
        throw new IllegalArgumentException("Duplicate event ID.");
      }

      if (existing.getItemId().equals(event.getItemId())) {
        if (existing.getType() == EventType.PURCHASED) {
          hasPurchase = true;
        } else {
          hasResolution = true;
        }
      }
    }

    if (event.getType() == EventType.PURCHASED) {
      if (hasPurchase) {
        throw new IllegalArgumentException("Item has already been purchased.");
      }
    } else if (!hasPurchase || hasResolution) {
      throw new IllegalArgumentException("Invalid history event.");
    }
  }
}
