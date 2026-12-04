package interface_adapter.delete_item;

import data_access.pantry_access.PantryDataAccessObject;
import entity.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.LocalDate;
import use_case.delete_item.DeleteItemInteractor;
import use_case.history.InMemoryHistoryDataAccessObject;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DeleteItemFlowTest {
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
        DeleteItemPresenter presenter = new DeleteItemPresenter(
                () -> callbacks.add("refresh"), () -> callbacks.add("deleted"), callbacks::add);
        DeleteItemController controller = new DeleteItemController(
                new DeleteItemInteractor(pantry, presenter, history));

        controller.execute("missing");
        assertEquals(List.of("This item is no longer in the pantry."), callbacks);
        assertTrue(history.getEvents(null, null).isEmpty());

        PantryItem item = factory.create("Milk", new Quantity(750, Unit.MILLILITRE), purchased);
        pantry.save(item);
        history.record(new PantryEvent("purchase", item.getId(), item.getName(), item.getQuantity(),
                EventType.PURCHASED, purchased));
        controller.execute(item.getId());

        assertFalse(openPantry().existsById(item.getId()));
        PantryEvent event = history.getEvents(null, null).get(1);
        assertEquals(EventType.DELETED, event.getType());
        assertEquals(item.getId(), event.getItemId());
        assertEquals(List.of("This item is no longer in the pantry.", "refresh", "deleted"), callbacks);
    }
}
