package data_access.history;

import entity.EventType;
import entity.PantryEvent;
import entity.Quantity;
import entity.Unit;
import use_case.HistoryDataAccessInterface;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores pantry history in a CSV file so records survive app restarts.
 */
public class FileHistoryDataAccessObject
        implements HistoryDataAccessInterface {

  private static final String HEADER = "eventId,itemId,itemName,amount,unit,type,occurredAt";

  private final Path csvFile;

  /**
   * Opens the history CSV file or creates one if needed.
   *
   * @param csvPath path to the history file
   * @throws UncheckedIOException if the file cannot be initialized
   */
  public FileHistoryDataAccessObject(String csvPath) {
    csvFile = Path.of(csvPath);

    try {
      Path parent = csvFile.getParent();

      if (parent != null) {
        Files.createDirectories(parent);
      }

      // Only initialize the file if it is missing or empty.
      if (Files.notExists(csvFile)
              || Files.size(csvFile) == 0) {

        try (BufferedWriter writer =
                     Files.newBufferedWriter(csvFile)) {
          writer.write(HEADER);
          writer.newLine();
        }
      }

    } catch (IOException exception) {
      throw new UncheckedIOException("Could not initialize history CSV", exception);
    }
  }

  @Override
  public void record(PantryEvent event) {

    String row = toCsvRow(event);

    // Avoid recording the same event twice.
    for (PantryEvent existing : readEvents()) {
      if (existing.getEventId().equals(event.getEventId())) {
        throw new IllegalArgumentException("Duplicate history event ID");
      }
    }

    try (BufferedWriter writer =
                 Files.newBufferedWriter(
                         csvFile,
                         StandardOpenOption.APPEND)) {

      writer.write(row);
      writer.newLine();

    } catch (IOException exception) {
      throw new UncheckedIOException("Could not write history CSV", exception);
    }
  }

  @Override
  public List<PantryEvent> getEvents(
          LocalDate from, LocalDate to) {

    List<PantryEvent> result = new ArrayList<>();

    for (PantryEvent event : readEvents()) {

      LocalDate date = event.getOccurredAt();

      boolean afterStart =
              from == null || !date.isBefore(from);

      boolean beforeEnd =
              to == null || !date.isAfter(to);

      if (afterStart && beforeEnd) {
        result.add(event);
      }
    }

    return result;
  }

  private List<PantryEvent> readEvents() {

    List<PantryEvent> events = new ArrayList<>();

    try (BufferedReader reader =
                 Files.newBufferedReader(csvFile)) {

      if (!HEADER.equals(reader.readLine())) {
        throw new IllegalStateException("Unexpected history CSV header");
      }

      String row;

      while ((row = reader.readLine()) != null) {

        String[] columns = row.split(",", -1);

        if (columns.length != 7) {
          throw new IllegalStateException("Invalid history CSV row: " + row);
        }

        Quantity quantity = new Quantity(
                Integer.parseInt(columns[3]),
                Unit.valueOf(columns[4])
        );

        PantryEvent event = new PantryEvent(
                columns[0],
                columns[1],
                columns[2],
                quantity,
                EventType.valueOf(columns[5]),
                LocalDate.parse(columns[6])
        );

        events.add(event);
      }

    } catch (IOException exception) {
      throw new UncheckedIOException("Could not read history CSV", exception);
    }

    return events;
  }

  private String toCsvRow(PantryEvent event) {

    validateCsvField(event.getEventId());
    validateCsvField(event.getItemId());
    validateCsvField(event.getItemName());

    return String.join(",",
            event.getEventId(),
            event.getItemId(),
            event.getItemName(),
            Integer.toString(event.getQuantity().getAmount()),
            event.getQuantity().getUnit().name(),
            event.getType().name(),
            event.getOccurredAt().toString()
    );
  }

  // Keep fields compatible with our simple CSV format.
  private void validateCsvField(String value) {

    if (value.contains(",")
            || value.contains("\"")
            || value.contains("\n")
            || value.contains("\r")) {

      throw new IllegalArgumentException("History fields cannot contain commas, "
              + "double quotes, or line breaks"
      );
    }
  }
}
