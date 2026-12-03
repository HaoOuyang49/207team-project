package use_case.delete_item;

import entity.EventType;
import entity.PantryEvent;
import entity.PantryItem;
import use_case.HistoryDataAccessInterface;
import use_case.PantryDataAccessInterface;

import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Removes an item from the pantry and records its deletion.
 */
public class DeleteItemInteractor implements DeleteItemInputBoundary {

  private final PantryDataAccessInterface pantryDataAccessObject;
  private final DeleteItemOutputBoundary deleteItemPresenter;
  private final HistoryDataAccessInterface historyDataAccessObject;

  /**
   * Sets up the delete item use case.
   *
   * @param pantryDataAccessObject access to pantry items
   * @param deleteItemPresenter presenter for deletion results
   * @param historyDataAccessObject access to pantry history
   */
  public DeleteItemInteractor(
          PantryDataAccessInterface pantryDataAccessObject,
          DeleteItemOutputBoundary deleteItemPresenter,
          HistoryDataAccessInterface historyDataAccessObject) {

    this.pantryDataAccessObject = pantryDataAccessObject;
    this.deleteItemPresenter = deleteItemPresenter;
    this.historyDataAccessObject = historyDataAccessObject;
  }

  @Override
  public void execute(DeleteItemInputData inputData) {

    final String itemId = inputData.getItemId();

    if (!pantryDataAccessObject.existsById(itemId)) {
      deleteItemPresenter.prepareFailView(
              "This item is no longer in the pantry."
      );
      return;
    }

    final PantryItem item =
            pantryDataAccessObject.getById(itemId);

    final PantryEvent event = new PantryEvent(
            UUID.randomUUID().toString(),
            item.getId(),
            item.getName(),
            item.getQuantity(),
            EventType.DELETED,
            LocalDate.now()
    );

    try {
      pantryDataAccessObject.deleteById(itemId);
    } catch (UncheckedIOException exception) {
      deleteItemPresenter.prepareFailView(
              "Could not save the deletion to the pantry file."
      );
      return;
    }

    try {
      historyDataAccessObject.record(event);
    } catch (RuntimeException exception) {
      deleteItemPresenter.prepareFailView(
              "Item deleted, but history could not be saved."
      );
      return;
    }

    deleteItemPresenter.prepareSuccessView();
  }
}
