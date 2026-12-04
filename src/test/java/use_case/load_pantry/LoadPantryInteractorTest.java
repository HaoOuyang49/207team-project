package use_case.load_pantry;

import data_access.pantry_access.PantryDataAccessObject;
import entity.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.util.concurrent.atomic.AtomicReference;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LoadPantryInteractorTest {
    @TempDir
    Path directory;

    private final PantryItemFactory factory = new PantryItemFactory();
    private final LocalDate purchased = LocalDate.of(2026, 11, 28);

    @Test
    void returnsItemSnapshots() {
        PantryDataAccessObject pantry = openPantry();
        PantryItem item = factory.create("Rice", new Quantity(500, Unit.GRAM), purchased);
        pantry.save(item);
        AtomicReference<LoadPantryOutputData> result = new AtomicReference<>();

        new LoadPantryInteractor(pantry, result::set).execute();
        item.editPantryItem("Brown rice", new Quantity(750, Unit.GRAM), purchased);

        assertEquals(1, result.get().getItems().size());
        LoadPantryOutputData.ItemData row = result.get().getItems().get(0);
        assertEquals(item.getId(), row.getItemId());
        assertEquals("Rice", row.getName());
        assertEquals(500, row.getAmount());
        assertEquals(Unit.GRAM, row.getUnit());
        assertNull(row.getExpiryDate());
    }

    private PantryDataAccessObject openPantry() {
        return new PantryDataAccessObject(csvPath().toString(), factory);
    }

    private Path csvPath() {
        return directory.resolve("pantry.csv");
    }
}
