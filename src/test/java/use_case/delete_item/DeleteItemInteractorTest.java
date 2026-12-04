package use_case.delete_item;

import data_access.history.FileHistoryDataAccessObject;
import data_access.pantry_access.PantryDataAccessObject;
import entity.EventType;
import entity.PantryEvent;
import entity.PantryItem;
import entity.PantryItemFactory;
import entity.Quantity;
import entity.Unit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class DeleteItemInteractorTest {

  @TempDir
  Path tempDir;

  private PantryDataAccessObject pantryDao;
  private FileHistoryDataAccessObject historyDao;
  private TestPresenter presenter;
  private DeleteItemInteractor interactor;

  @BeforeEach
  void setUp() {

    PantryItemFactory factory = new PantryItemFactory();

    pantryDao = new PantryDataAccessObject(
            tempDir.resolve("pantry.csv").toString(),
            factory
    );

    historyDao = new FileHistoryDataAccessObject(
            tempDir.resolve("history.csv").toString()
    );

    presenter = new TestPresenter();

    interactor = new DeleteItemInteractor(
            pantryDao,
            presenter,
            historyDao
    );

    PantryItem item = factory.restore(
            "I1",
            "apple",
            new Quantity(3, Unit.COUNT),
            LocalDate.of(2026, 11, 30),
            LocalDate.of(2026, 12, 7)
    );

    pantryDao.save(item);
  }

  private static class TestPresenter
          implements DeleteItemOutputBoundary {

    private int successCount;
    private String errorMessage;

    @Override
    public void prepareSuccessView() {
      successCount++;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      this.errorMessage = errorMessage;
    }
  }

  @Test
  void testDeleteRecordsHistory() {

    interactor.execute(
            new DeleteItemInputData("I1")
    );

    assertFalse(pantryDao.existsById("I1"));

    List<PantryEvent> events =
            historyDao.getEvents(null, null);

    assertEquals(1, events.size());

    PantryEvent event = events.get(0);

    assertEquals("I1", event.getItemId());
    assertEquals("apple", event.getItemName());
    assertEquals(3, event.getQuantity().getAmount());
    assertEquals(Unit.COUNT, event.getQuantity().getUnit());
    assertEquals(EventType.DELETED, event.getType());

    assertEquals(1, presenter.successCount);
    assertNull(presenter.errorMessage);
  }

  @Test
  void testDeleteNonexistentItem() {

    interactor.execute(
            new DeleteItemInputData("UNKNOWN")
    );

    assertEquals(0, presenter.successCount);
    assertNotNull(presenter.errorMessage);

    assertTrue(
            historyDao.getEvents(null, null).isEmpty()
    );

    assertTrue(pantryDao.existsById("I1"));
  }

  @Test
  void testRepeatedDeletionDoesNotDuplicateEvent() {

    interactor.execute(
            new DeleteItemInputData("I1")
    );

    interactor.execute(
            new DeleteItemInputData("I1")
    );

    assertEquals(
            1,
            historyDao.getEvents(null, null).size()
    );

    assertEquals(1, presenter.successCount);
    assertNotNull(presenter.errorMessage);
  }

  @Test
  void testPantryWriteFailureDoesNotRecordDeletion() throws IOException {
    Path pantryFile = tempDir.resolve("pantry.csv");
    Files.delete(pantryFile);
    Files.createDirectory(pantryFile);

    interactor.execute(new DeleteItemInputData("I1"));

    assertEquals(0, presenter.successCount);
    assertEquals("Could not save the deletion to the pantry file.", presenter.errorMessage);
    assertTrue(historyDao.getEvents(null, null).isEmpty());
  }

  @Test
  void testHistoryRecordingFailure() throws IOException {

    Files.writeString(
            tempDir.resolve("history.csv"),
            "invalid header"
    );

    interactor.execute(
            new DeleteItemInputData("I1")
    );

    assertEquals(0, presenter.successCount);

    assertEquals(
            "Item deleted, but history could not be saved.",
            presenter.errorMessage
    );

    assertFalse(pantryDao.existsById("I1"));
  }
}
