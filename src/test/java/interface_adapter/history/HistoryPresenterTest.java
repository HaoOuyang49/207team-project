package interface_adapter.history;

import entity.EventType;
import entity.PantryEvent;
import entity.Quantity;
import entity.Unit;
import entity.WasteStats;
import org.junit.jupiter.api.Test;
import use_case.history.HistoryOutputData;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HistoryPresenterTest {

  @Test
  void testPrepareSuccessView() {
    HistoryViewModel viewModel = new HistoryViewModel();
    HistoryPresenter presenter = new HistoryPresenter(viewModel);

    PantryEvent event = new PantryEvent(
            "E1",
            "I1",
            "apple",
            new Quantity(3, Unit.COUNT),
            EventType.PURCHASED,
            LocalDate.of(2026, 11, 30)
    );

    WasteStats stats = new WasteStats(
            "apple", 3, 1, 2
    );

    HistoryOutputData outputData = new HistoryOutputData(
            List.of(event),
            List.of(stats)
    );

    presenter.prepareSuccessView(outputData);

    HistoryState state = viewModel.getState();

    assertEquals(1, state.getHistoryRows().size());
    assertEquals(1, state.getWasteRows().size());
    assertEquals("", state.getErrorMessage());

    HistoryState.HistoryRow historyRow =
            state.getHistoryRows().get(0);

    assertEquals("2026-11-30", historyRow.getDate());
    assertEquals("apple", historyRow.getItemName());
    assertEquals("3 COUNT", historyRow.getQuantity());
    assertEquals("PURCHASED", historyRow.getEventType());

    HistoryState.WasteRow wasteRow =
            state.getWasteRows().get(0);

    assertEquals("apple", wasteRow.getFood());
    assertEquals(3, wasteRow.getTimesPurchased());
    assertEquals(1, wasteRow.getTimesUsed());
    assertEquals(2, wasteRow.getTimesDiscarded());
    assertEquals("66.7%", wasteRow.getWasteRate());
    assertTrue(wasteRow.isFrequentlyWasted());
  }

  @Test
  void testPrepareEmptySuccessView() {
    HistoryViewModel viewModel = new HistoryViewModel();
    HistoryPresenter presenter = new HistoryPresenter(viewModel);

    presenter.prepareSuccessView(
            new HistoryOutputData(List.of(), List.of())
    );

    HistoryState state = viewModel.getState();

    assertTrue(state.getHistoryRows().isEmpty());
    assertTrue(state.getWasteRows().isEmpty());
    assertEquals("", state.getErrorMessage());
  }

  @Test
  void testPrepareFailView() {
    HistoryViewModel viewModel = new HistoryViewModel();
    HistoryPresenter presenter = new HistoryPresenter(viewModel);

    presenter.prepareFailView("Invalid date range.");

    assertEquals(
            "Invalid date range.",
            viewModel.getState().getErrorMessage()
    );
  }

  @Test
  void testSuccessClearsPreviousError() {
    HistoryViewModel viewModel = new HistoryViewModel();
    HistoryPresenter presenter = new HistoryPresenter(viewModel);

    presenter.prepareFailView("Invalid date range.");

    presenter.prepareSuccessView(
            new HistoryOutputData(List.of(), List.of())
    );

    assertEquals("", viewModel.getState().getErrorMessage());
  }

  @Test
  void testPresenterNotifiesListener() {
    HistoryViewModel viewModel = new HistoryViewModel();
    HistoryPresenter presenter = new HistoryPresenter(viewModel);

    int[] notificationCount = {0};

    viewModel.addListener(() -> notificationCount[0]++);

    presenter.prepareSuccessView(
            new HistoryOutputData(List.of(), List.of())
    );

    assertEquals(1, notificationCount[0]);

    presenter.prepareFailView("Invalid date range.");

    assertEquals(2, notificationCount[0]);
  }

  @Test
  void testNewestEventsAppearFirst() {
    HistoryViewModel viewModel = new HistoryViewModel();
    HistoryPresenter presenter = new HistoryPresenter(viewModel);

    LocalDate date = LocalDate.of(2026, 12, 2);

    PantryEvent purchase = new PantryEvent(
            "event1", "item1", "apple",
            new Quantity(3, Unit.COUNT),
            EventType.PURCHASED, date
    );

    PantryEvent discard = new PantryEvent(
            "event2", "item1", "apple",
            new Quantity(3, Unit.COUNT),
            EventType.DISCARDED, date
    );

    presenter.prepareSuccessView(
            new HistoryOutputData(
                    List.of(purchase, discard), List.of()
            )
    );

    assertEquals("DISCARDED",
            viewModel.getState().getHistoryRows()
                    .get(0).getEventType());

    assertEquals("PURCHASED",
            viewModel.getState().getHistoryRows()
                    .get(1).getEventType());
  }
}
