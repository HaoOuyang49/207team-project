package use_case.expiring;

import entity.PantryItem;
import java.util.List;

public interface ExpiringDataAccessInterface {
    List<PantryItem> getItemsInPantry();
}
