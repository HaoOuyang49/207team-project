package interface_adapter.load_pantry;

import data_access.pantry_access.PantryDataAccessObject;
import entity.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.LocalDate;
import interface_adapter.dashboard.DashboardState.PantryRow;
import interface_adapter.dashboard.DashboardViewModel;
import use_case.load_pantry.LoadPantryInteractor;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoadPantryFlowTest {
    @TempDir
    Path directory;

    private final PantryItemFactory factory = new PantryItemFactory();
    private final LocalDate purchased = LocalDate.of(2026, 11, 28);

    private PantryDataAccessObject openPantry() {
        return new PantryDataAccessObject(directory.resolve("pantry.csv").toString(), factory);
    }

    @Test
    void loadsRowsAndNotifiesDashboard() {
        PantryDataAccessObject pantry = openPantry();
        DashboardViewModel model = new DashboardViewModel();
        AtomicInteger notifications = new AtomicInteger();
        model.addListener(notifications::incrementAndGet);
        LoadPantryController controller = new LoadPantryController(
                new LoadPantryInteractor(pantry, new LoadPantryPresenter(model)));

        controller.execute();
        assertTrue(model.getState().getPantryRows().isEmpty());

        PantryItem rice = factory.create("Rice", new Quantity(500, Unit.GRAM), purchased);
        pantry.save(rice);
        controller.execute();

        PantryRow row = model.getState().getPantryRows().get(0);
        assertEquals(rice.getId(), row.getItemId());
        assertEquals("500 g", row.getQuantityText());
        assertEquals("GRAM", row.getUnit());
        assertEquals("", row.getExpiryDate());
        assertEquals("No expiry date", row.getExpiryText());
        assertEquals(2, notifications.get());
    }
}
