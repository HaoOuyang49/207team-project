package interface_adapter.expiring;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.expiring.ExpiringAlertData;
import use_case.expiring.ExpiringOutputData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExpiringPresenterTest {

    private ExpiringViewModel viewModel;
    private ExpiringPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new ExpiringViewModel();
        presenter = new ExpiringPresenter(viewModel);
    }

    @Test
    void testPrepareSuccessViewMapsExpiredAndExpiringRows() {
        ExpiringAlertData expiredMilk = new ExpiringAlertData("1", "Milk", -2L);
        ExpiringAlertData expiresTodaySpinach = new ExpiringAlertData("2", "Spinach", 0L);
        ExpiringAlertData expiringYogurt = new ExpiringAlertData("3", "Yogurt", 3L);

        presenter.prepareSuccessView(new ExpiringOutputData(
                List.of(expiredMilk, expiresTodaySpinach, expiringYogurt)));

        ExpiringState state = viewModel.getState();
        assertEquals("", state.getErrorMessage());
        assertEquals(3, state.getAlerts().size());

        ExpiringState.AlertRow first = state.getAlerts().get(0);
        assertEquals("1", first.getItemId());
        assertEquals("Milk", first.getName());
        assertEquals("EXPIRED 2 days ago", first.getExpiryText());
        assertTrue(first.isExpired());

        ExpiringState.AlertRow second = state.getAlerts().get(1);
        assertEquals("2", second.getItemId());
        assertEquals("Spinach", second.getName());
        assertEquals("EXPIRES TODAY", second.getExpiryText());
        assertTrue(second.isExpired());

        ExpiringState.AlertRow third = state.getAlerts().get(2);
        assertEquals("3", third.getItemId());
        assertEquals("Yogurt", third.getName());
        assertEquals("Expires in 3 days", third.getExpiryText());
        assertFalse(third.isExpired());
    }

    @Test
    void testPrepareFailViewSetsErrorAndNotifiesListeners() {
        final int[] notifications = {0};
        viewModel.addListener(() -> notifications[0]++);

        presenter.prepareFailView("Could not load expiring items.");

        ExpiringState state = viewModel.getState();
        assertEquals("Could not load expiring items.", state.getErrorMessage());
        assertEquals(1, notifications[0]);
    }
}