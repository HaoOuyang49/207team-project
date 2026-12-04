package interface_adapter.mark_item;

import data_access.pantry_access.PantryDataAccessObject;
import entity.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.LocalDate;
import use_case.mark_item.MarkItemInteractor;
import use_case.history.InMemoryHistoryDataAccessObject;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MarkItemFlowTest {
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
        MarkItemPresenter presenter = new MarkItemPresenter(
                () -> callbacks.add("refresh"), type -> callbacks.add(type.name()), callbacks::add);
        MarkItemController controller = new MarkItemController(
                new MarkItemInteractor(pantry, presenter, history));

        controller.execute("missing", EventType.USED);
        assertEquals(List.of("This item is no longer in the pantry."), callbacks);
        assertTrue(history.getEvents(null, null).isEmpty());

        PantryItem item = factory.create("Milk", new Quantity(750, Unit.MILLILITRE), purchased);
        pantry.save(item);
        history.record(new PantryEvent("purchase", item.getId(), item.getName(), item.getQuantity(),
                EventType.PURCHASED, purchased));
        controller.execute(item.getId(), EventType.USED);

        assertFalse(openPantry().existsById(item.getId()));
        PantryEvent event = history.getEvents(null, null).get(1);
        assertEquals(EventType.USED, event.getType());
        assertEquals(item.getId(), event.getItemId());
        assertEquals(List.of("This item is no longer in the pantry.", "refresh", "USED"), callbacks);

        PantryItem second = factory.create("Rice", new Quantity(500, Unit.GRAM), purchased);
        pantry.save(second);
        history.record(new PantryEvent("second-purchase", second.getId(), second.getName(),
                second.getQuantity(), EventType.PURCHASED, purchased));
        controller.execute(second.getId(), EventType.DISCARDED);

        assertFalse(openPantry().existsById(second.getId()));
        assertEquals(EventType.DISCARDED, history.getEvents(null, null).get(3).getType());
        assertEquals(List.of("refresh", "DISCARDED"), callbacks.subList(3, 5));
    }
}
