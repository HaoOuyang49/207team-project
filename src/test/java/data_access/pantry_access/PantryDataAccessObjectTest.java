package data_access.pantry_access;

import data_access.pantry_access.PantryDataAccessObject;
import entity.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PantryDataAccessObjectTest {
    @TempDir
    Path directory;

    private final PantryItemFactory factory = new PantryItemFactory();
    private final LocalDate purchased = LocalDate.of(2026, 11, 28);

    private PantryDataAccessObject openPantry() {
        return new PantryDataAccessObject(directory.resolve("pantry.csv").toString(), factory);
    }

    @Test
    void persistsInsertUpdateAndDelete() {
        PantryDataAccessObject pantry = openPantry();
        assertTrue(pantry.getItemsInPantry().isEmpty());
        PantryItem rice = factory.create("Rice", new Quantity(500, Unit.GRAM), purchased);
        pantry.save(rice);

        PantryDataAccessObject reopened = openPantry();
        PantryItem stored = reopened.getById(rice.getId());
        assertEquals("Rice", stored.getName());
        assertNull(stored.getExpiryDate());
        stored.editPantryItem("Brown rice", new Quantity(750, Unit.GRAM), purchased.plusDays(3));
        reopened.save(stored);

        PantryDataAccessObject updated = openPantry();
        assertEquals(1, updated.getItemsInPantry().size());
        assertEquals(750, updated.getById(rice.getId()).getQuantity().getAmount());
        assertEquals(purchased.plusDays(3), updated.getById(rice.getId()).getExpiryDate());
        updated.deleteById(rice.getId());
        assertFalse(openPantry().existsById(rice.getId()));
    }
}
