package interface_adapter.add_item;

import data_access.pantry_access.PantryDataAccessObject;
import entity.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.LocalDate;
import use_case.add_item.AddItemInteractor;
import use_case.history.InMemoryHistoryDataAccessObject;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AddItemFlowTest {
    @TempDir
    Path directory;

    private final PantryItemFactory factory = new PantryItemFactory();
    private final LocalDate purchased = LocalDate.of(2026, 11, 28);

    private PantryDataAccessObject openPantry() {
        return new PantryDataAccessObject(directory.resolve("pantry.csv").toString(), factory);
    }

    @Test
    void sendsErrorsAndRefreshesAfterValidAction() {
        PantryDataAccessObject pantry = openPantry();
        InMemoryHistoryDataAccessObject history = new InMemoryHistoryDataAccessObject();
        List<String> callbacks = new ArrayList<>();
        AddItemViewModel model = new AddItemViewModel();
        model.addListener(new AddItemViewModelListener() {
            @Override
            public void itemSaved() {
                callbacks.add("saved");
            }

            @Override
            public void saveFailed(String message) {
                callbacks.add(message);
            }
        });
        AddItemPresenter presenter = new AddItemPresenter(model, () -> callbacks.add("refresh"));
        AddItemController controller =
                new AddItemController(new AddItemInteractor(pantry, presenter, factory, history));

        controller.execute("Rice", "500", null, "");
        assertEquals(List.of("Select a unit."), callbacks);
        assertTrue(pantry.getItemsInPantry().isEmpty());
        assertTrue(history.getEvents(null, null).isEmpty());

        controller.execute(" Rice ", "500", Unit.GRAM, "");
        PantryItem item = openPantry().getItemsInPantry().get(0);
        assertEquals("Rice", item.getName());
        assertEquals(500, item.getQuantity().getAmount());
        assertNull(item.getExpiryDate());
        PantryEvent event = history.getEvents(null, null).get(0);
        assertEquals(EventType.PURCHASED, event.getType());
        assertEquals(item.getId(), event.getItemId());
        assertEquals(List.of("Select a unit.", "saved", "refresh"), callbacks);
    }
}
