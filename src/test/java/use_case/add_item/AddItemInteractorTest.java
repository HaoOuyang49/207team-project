package use_case.add_item;

import data_access.pantry_access.PantryDataAccessObject;
import entity.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.history.InMemoryHistoryDataAccessObject;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AddItemInteractorTest {
    @TempDir
    Path directory;

    private final PantryItemFactory factory = new PantryItemFactory();
    private final LocalDate purchased = LocalDate.of(2026, 11, 28);

    private final TestPresenter presenter = new TestPresenter();

    private static class TestPresenter implements AddItemOutputBoundary {
        private int successes;
        private String error;

        @Override
        public void prepareSuccessView() {
            successes++;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    @Test
    void rejectsInvalidExpiryAndRecordsPurchaseForValidInput() {
        PantryDataAccessObject pantry = openPantry();
        InMemoryHistoryDataAccessObject history = new InMemoryHistoryDataAccessObject();
        AddItemInteractor interactor = new AddItemInteractor(pantry, presenter, factory, history);

        interactor.execute(new AddItemInputData("Rice", "500", Unit.GRAM, "2026-02-30"));

        assertEquals("Enter a valid expiry date in YYYY-MM-DD format, or leave it blank.",
                presenter.error);
        assertEquals(0, presenter.successes);
        assertTrue(pantry.getItemsInPantry().isEmpty());
        assertTrue(history.getEvents(null, null).isEmpty());

        interactor.execute(new AddItemInputData("Rice", "500", Unit.GRAM, "2026-12-03"));

        PantryItem item = openPantry().getItemsInPantry().get(0);
        assertEquals(LocalDate.of(2026, 12, 3), item.getExpiryDate());
        PantryEvent purchase = history.getEvents(null, null).get(0);
        assertEquals(item.getId(), purchase.getItemId());
        assertEquals(EventType.PURCHASED, purchase.getType());
        assertEquals(1, presenter.successes);
    }

    private PantryDataAccessObject openPantry() {
        return new PantryDataAccessObject(csvPath().toString(), factory);
    }

    private Path csvPath() {
        return directory.resolve("pantry.csv");
    }
}
