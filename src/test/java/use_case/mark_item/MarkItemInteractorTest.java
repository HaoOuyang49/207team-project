package use_case.mark_item;

import data_access.pantry_access.PantryDataAccessObject;
import entity.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.history.InMemoryHistoryDataAccessObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class MarkItemInteractorTest {
    @TempDir
    Path directory;

    private final PantryItemFactory factory = new PantryItemFactory();
    private final LocalDate purchased = LocalDate.of(2026, 11, 28);

    private final TestPresenter presenter = new TestPresenter();

    private static class TestPresenter implements MarkItemOutputBoundary {
        private int successes;
        private String error;

        @Override
        public void prepareSuccessView(EventType type) {
            successes++;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    @Test
    void reportsWriteFailureWithoutRecordingRemoval() throws IOException {
        PantryDataAccessObject pantry = openPantry();
        InMemoryHistoryDataAccessObject history = new InMemoryHistoryDataAccessObject();
        MarkItemInteractor interactor = new MarkItemInteractor(pantry, presenter, history);
        PantryItem item = factory.create("Rice", new Quantity(500, Unit.GRAM), purchased);
        pantry.save(item);
        history.record(new PantryEvent("purchase", item.getId(), item.getName(),
                item.getQuantity(), EventType.PURCHASED, purchased));
        Files.delete(csvPath());
        Files.createDirectory(csvPath());

        interactor.execute(new MarkItemInputData(item.getId(), EventType.DISCARDED));

        assertEquals("Could not save the change to the pantry file.", presenter.error);
        assertEquals(0, presenter.successes);
        assertEquals(1, history.getEvents(null, null).size());
    }

    private PantryDataAccessObject openPantry() {
        return new PantryDataAccessObject(csvPath().toString(), factory);
    }

    private Path csvPath() {
        return directory.resolve("pantry.csv");
    }
}
