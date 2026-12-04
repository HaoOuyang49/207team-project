package use_case.edit_item;

import data_access.pantry_access.PantryDataAccessObject;
import entity.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.history.InMemoryHistoryDataAccessObject;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class EditItemInteractorTest {
    @TempDir
    Path directory;

    private final PantryItemFactory factory = new PantryItemFactory();
    private final LocalDate purchased = LocalDate.of(2026, 11, 28);

    private final TestPresenter presenter = new TestPresenter();

    private static class TestPresenter implements EditItemOutputBoundary {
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
    void rejectsMissingItemAndSavesEditUnderOriginalId() {
        PantryDataAccessObject pantry = openPantry();
        InMemoryHistoryDataAccessObject history = new InMemoryHistoryDataAccessObject();
        EditItemInteractor interactor = new EditItemInteractor(pantry, presenter, history);
        PantryItem item = factory.create("Rice", new Quantity(500, Unit.GRAM),
                purchased, purchased.plusDays(5));
        pantry.save(item);

        interactor.execute(new EditItemInputData("missing", "Brown rice", "750", Unit.GRAM, ""));
        assertEquals("This item is no longer in the pantry.", presenter.error);
        assertEquals(0, presenter.successes);

        interactor.execute(new EditItemInputData(item.getId(), "Brown rice", "750", Unit.GRAM, ""));

        PantryDataAccessObject reopened = openPantry();
        assertEquals(1, reopened.getItemsInPantry().size());
        PantryItem updated = reopened.getById(item.getId());
        assertEquals("Brown rice", updated.getName());
        assertEquals(750, updated.getQuantity().getAmount());
        assertEquals(purchased, updated.getPurchasedDate());
        assertNull(updated.getExpiryDate());
        assertTrue(history.getEvents(null, null).isEmpty());
        assertEquals(1, presenter.successes);
    }

    private PantryDataAccessObject openPantry() {
        return new PantryDataAccessObject(csvPath().toString(), factory);
    }

    private Path csvPath() {
        return directory.resolve("pantry.csv");
    }
}
