package use_case.suggest_recipes;

import entity.PantryItem;
import entity.PantryItemFactory;
import entity.Quantity;
import entity.Unit;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Holds pantry items in memory so the recipe use case can be tested
// without a CSV file or the real pantry DAO.
public class InMemoryPantryIngredients implements PantryIngredientsDataAccessInterface {

    private final PantryItemFactory factory = new PantryItemFactory();
    private final List<PantryItem> items = new ArrayList<>();

    @Override
    public List<PantryItem> getItemsInPantry() {
        return List.copyOf(items);
    }

    public void addItem(String name, LocalDate expiryDate) {
        items.add(factory.create(name, new Quantity(1, Unit.COUNT),
                LocalDate.now(), expiryDate));
    }

    public void addItem(String name) {
        addItem(name, null);
    }
}
