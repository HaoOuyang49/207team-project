package interface_adapter.edit_item;

import data_access.pantry_access.PantryDataAccessObject;
import entity.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.LocalDate;
import use_case.edit_item.EditItemInteractor;
import use_case.history.InMemoryHistoryDataAccessObject;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EditItemFlowTest {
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
        EditItemViewModel model = new EditItemViewModel();
        model.addListener(new EditItemViewModelListener() {
            @Override
            public void itemSaved() {
                callbacks.add("saved");
            }

            @Override
            public void saveFailed(String message) {
                callbacks.add(message);
            }
        });
        EditItemPresenter presenter = new EditItemPresenter(model, () -> callbacks.add("refresh"));
        EditItemController controller = new EditItemController(new EditItemInteractor(pantry, presenter, history));

        PantryItem rice = factory.create("Rice", new Quantity(500, Unit.GRAM),
                purchased, purchased.plusDays(5));
        pantry.save(rice);
        controller.execute(rice.getId(), "Brown rice", "0", Unit.GRAM, "");
        assertEquals("Rice", pantry.getById(rice.getId()).getName());
        assertEquals(List.of("Quantity must be greater than zero."), callbacks);

        controller.execute(rice.getId(), "Brown rice", "750", Unit.GRAM, "");
        PantryItem updated = openPantry().getById(rice.getId());
        assertEquals("Brown rice", updated.getName());
        assertEquals(750, updated.getQuantity().getAmount());
        assertEquals(purchased, updated.getPurchasedDate());
        assertNull(updated.getExpiryDate());
        assertTrue(history.getEvents(null, null).isEmpty());
        assertEquals(List.of("Quantity must be greater than zero.", "saved", "refresh"), callbacks);
    }
}
