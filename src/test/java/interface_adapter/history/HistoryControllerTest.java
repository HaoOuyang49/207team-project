package interface_adapter.history;

import org.junit.jupiter.api.Test;
import use_case.history.HistoryInputBoundary;
import use_case.history.HistoryInputData;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class HistoryControllerTest {

  private static class TestInteractor
          implements HistoryInputBoundary {

    private HistoryInputData receivedData;

    @Override
    public void execute(HistoryInputData inputData) {
      receivedData = inputData;
    }
  }

  @Test
  void testExecuteWithDateRange() {
    TestInteractor interactor = new TestInteractor();
    HistoryController controller =
            new HistoryController(interactor);

    LocalDate from = LocalDate.of(2026, 11, 1);
    LocalDate to = LocalDate.of(2026, 11, 30);

    controller.execute(from, to);

    assertNotNull(interactor.receivedData);
    assertEquals(from,
            interactor.receivedData.getFromDate());
    assertEquals(to,
            interactor.receivedData.getToDate());
  }

  @Test
  void testExecuteWithoutDateRange() {
    TestInteractor interactor = new TestInteractor();
    HistoryController controller =
            new HistoryController(interactor);

    controller.execute(null, null);

    assertNotNull(interactor.receivedData);
    assertNull(interactor.receivedData.getFromDate());
    assertNull(interactor.receivedData.getToDate());
  }
}
