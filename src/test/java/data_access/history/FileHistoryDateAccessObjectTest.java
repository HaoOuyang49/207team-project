package data_access.history;

import entity.EventType;
import entity.PantryEvent;
import entity.Quantity;
import entity.Unit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileHistoryDataAccessObjectTest {

  @TempDir
  Path tempDir;

  private FileHistoryDataAccessObject createDao() {
    return new FileHistoryDataAccessObject(
            tempDir.resolve("history.csv").toString()
    );
  }

  private PantryEvent createEvent(
          String eventId, String itemId,
          EventType type, LocalDate date) {

    return new PantryEvent(
            eventId,
            itemId,
            "Apple",
            new Quantity(3, Unit.COUNT),
            type,
            date
    );
  }

  @Test
  void testCreatesNewFile() {

    FileHistoryDataAccessObject dao = createDao();

    assertTrue(
            Files.exists(tempDir.resolve("history.csv"))
    );

    assertTrue(dao.getEvents(null, null).isEmpty());
  }

  @Test
  void testRecordAndReadEvent() {

    FileHistoryDataAccessObject dao = createDao();

    LocalDate date = LocalDate.of(2026, 11, 30);

    dao.record(createEvent(
            "E1", "I1", EventType.PURCHASED, date
    ));

    List<PantryEvent> events =
            dao.getEvents(null, null);

    assertEquals(1, events.size());

    PantryEvent event = events.get(0);

    assertEquals("E1", event.getEventId());
    assertEquals("I1", event.getItemId());
    assertEquals("Apple", event.getItemName());
    assertEquals(3, event.getQuantity().getAmount());
    assertEquals(Unit.COUNT, event.getQuantity().getUnit());
    assertEquals(EventType.PURCHASED, event.getType());
    assertEquals(date, event.getOccurredAt());
  }

  @Test
  void testPersistenceAfterReopening() {

    FileHistoryDataAccessObject dao = createDao();

    dao.record(createEvent(
            "E1", "I1",
            EventType.PURCHASED,
            LocalDate.of(2026, 11, 28)
    ));

    dao.record(createEvent(
            "E2", "I1",
            EventType.USED,
            LocalDate.of(2026, 11, 30)
    ));

    FileHistoryDataAccessObject reopenedDao =
            createDao();

    List<PantryEvent> events =
            reopenedDao.getEvents(null, null);

    assertEquals(2, events.size());

    assertEquals(
            EventType.PURCHASED,
            events.get(0).getType()
    );

    assertEquals(
            EventType.USED,
            events.get(1).getType()
    );
  }

  @Test
  void testDateRangeFiltering() {

    FileHistoryDataAccessObject dao = createDao();

    LocalDate first = LocalDate.of(2026, 11, 27);
    LocalDate second = LocalDate.of(2026, 11, 28);
    LocalDate third = LocalDate.of(2026, 11, 29);

    dao.record(createEvent(
            "E1", "I1", EventType.PURCHASED, first
    ));

    dao.record(createEvent(
            "E2", "I2", EventType.PURCHASED, second
    ));

    dao.record(createEvent(
            "E3", "I3", EventType.PURCHASED, third
    ));

    assertEquals(2, dao.getEvents(first, second).size());
    assertEquals(1, dao.getEvents(second, second).size());
    assertEquals(2, dao.getEvents(second, null).size());
    assertEquals(2, dao.getEvents(null, second).size());
    assertEquals(3, dao.getEvents(null, null).size());
  }

  @Test
  void testDuplicateEventIdRejected() {

    FileHistoryDataAccessObject dao = createDao();

    PantryEvent event = createEvent(
            "E1", "I1",
            EventType.PURCHASED,
            LocalDate.of(2026, 11, 30)
    );

    dao.record(event);

    assertThrows(
            IllegalArgumentException.class,
            () -> dao.record(event)
    );

    assertEquals(1, dao.getEvents(null, null).size());
  }

  @Test
  void testInvalidCsvFieldRejected() {

    FileHistoryDataAccessObject dao = createDao();

    PantryEvent event = new PantryEvent(
            "E1",
            "I1",
            "Apple, Banana",
            new Quantity(3, Unit.COUNT),
            EventType.PURCHASED,
            LocalDate.of(2026, 11, 30)
    );

    assertThrows(
            IllegalArgumentException.class,
            () -> dao.record(event)
    );

    assertTrue(dao.getEvents(null, null).isEmpty());
  }
}
