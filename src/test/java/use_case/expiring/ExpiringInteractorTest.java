package use_case.expiring;

import entity.PantryItem;
import entity.Quantity;
import entity.Unit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExpiringInteractorTest {

    private InMemoryExpiringDataAccessObject dao;
    private TestPresenter presenter;
    private AlertQueue alertQueue;
    private ExpiringInteractor interactor;

    private final LocalDate today = LocalDate.now();

    @BeforeEach
    void setUp() {
        dao = new InMemoryExpiringDataAccessObject();
        presenter = new TestPresenter();
        alertQueue = new AlertQueue();
        interactor = new ExpiringInteractor(dao, presenter, alertQueue);
    }

    @Test
    void testOrdersExpiredByMagnitudeThenUpcomingAscending() {
        addItem("1", "Cheddar", today.plusDays(4));
        addItem("2", "Milk", today.minusDays(1));
        addItem("3", "Bread", today.minusDays(5));
        addItem("4", "Spinach", today);
        addItem("5", "Chicken", today.plusDays(1));

        interactor.execute(new ExpiringInputData(AlertQueue.DEFAULT_WARNING_DAYS));

        assertNotNull(presenter.outputData);
        assertNull(presenter.error);

        List<ExpiringAlertData> alerts = presenter.outputData.getAlerts();
        assertEquals(5, alerts.size());

        assertEquals("3", alerts.get(0).getItemId());
        assertEquals(-5L, alerts.get(0).getDaysUntilExpiry());
        assertTrue(alerts.get(0).isExpired());

        assertEquals("2", alerts.get(1).getItemId());
        assertEquals(-1L, alerts.get(1).getDaysUntilExpiry());
        assertTrue(alerts.get(1).isExpired());

        assertEquals("4", alerts.get(2).getItemId());
        assertEquals(0L, alerts.get(2).getDaysUntilExpiry());
        assertTrue(alerts.get(2).isExpired());

        assertEquals("5", alerts.get(3).getItemId());
        assertEquals(1L, alerts.get(3).getDaysUntilExpiry());
        assertFalse(alerts.get(3).isExpired());

        assertEquals("1", alerts.get(4).getItemId());
        assertEquals(4L, alerts.get(4).getDaysUntilExpiry());
        assertFalse(alerts.get(4).isExpired());
    }

    @Test
    void testWarningWindowBoundaryAndNullExpiryExcluded() {
        addItem("1", "OnBoundary", today.plusDays(5));
        addItem("2", "PastBoundary", today.plusDays(6));
        addItem("3", "Salt", null);

        interactor.execute(new ExpiringInputData(5));

        assertNotNull(presenter.outputData);
        List<ExpiringAlertData> alerts = presenter.outputData.getAlerts();
        assertEquals(1, alerts.size());
        assertEquals("1", alerts.get(0).getItemId());
        assertEquals("OnBoundary", alerts.get(0).getItemName());
    }

    @Test
    void testCustomWarningWindowFiltersAccordingly() {
        addItem("1", "Yogurt", today.plusDays(2));
        addItem("2", "Cheese", today.plusDays(4));

        interactor.execute(new ExpiringInputData(2));

        assertNotNull(presenter.outputData);
        List<ExpiringAlertData> alerts = presenter.outputData.getAlerts();
        assertEquals(1, alerts.size());
        assertEquals("1", alerts.get(0).getItemId());
    }

    @Test
    void testNoItemsExpiringSoon() {
        addItem("1", "Rice", today.plusDays(30));

        interactor.execute(new ExpiringInputData(AlertQueue.DEFAULT_WARNING_DAYS));

        assertNotNull(presenter.outputData);
        assertTrue(presenter.outputData.getAlerts().isEmpty());
        assertNull(presenter.error);
    }

    @Test
    void testRepeatedExecutionRebuildsWithoutDuplicates() {
        addItem("1", "Milk", today.plusDays(1));

        interactor.execute(new ExpiringInputData(AlertQueue.DEFAULT_WARNING_DAYS));
        interactor.execute(new ExpiringInputData(AlertQueue.DEFAULT_WARNING_DAYS));

        assertEquals(1, presenter.outputData.getAlerts().size());
        assertEquals(1, alertQueue.size());
    }

    @Test
    void testNullPantryListCallsFailView() {
        dao.returnNull = true;

        interactor.execute(new ExpiringInputData(AlertQueue.DEFAULT_WARNING_DAYS));

        assertEquals("Could not load items from pantry.", presenter.error);
        assertNull(presenter.outputData);
    }

    private void addItem(String id, String name, LocalDate expiryDate) {
        dao.items.add(TestPantryItemFactory.create(id, name, expiryDate));
    }

    private static final class TestPantryItemFactory {
        private TestPantryItemFactory() {
        }

        static PantryItem create(String itemId, String name, LocalDate expiryDate) {
            try {
                Constructor<PantryItem> constructor = PantryItem.class.getDeclaredConstructor(
                        String.class,
                        String.class,
                        Quantity.class,
                        LocalDate.class,
                        LocalDate.class
                );
                constructor.setAccessible(true);
                return constructor.newInstance(
                        itemId,
                        name,
                        new Quantity(1, Unit.COUNT),
                        LocalDate.now(),
                        expiryDate
                );
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("Failed to construct test PantryItem.", exception);
            }
        }
    }

    private static class InMemoryExpiringDataAccessObject
            implements ExpiringDataAccessInterface {

        private final List<PantryItem> items = new ArrayList<>();
        private boolean returnNull;

        @Override
        public List<PantryItem> getItemsInPantry() {
            if (returnNull) {
                return null;
            }
            return new ArrayList<>(items);
        }
    }

    private static class TestPresenter implements ExpiringOutputBoundary {

        private ExpiringOutputData outputData;
        private String error;

        @Override
        public void prepareSuccessView(ExpiringOutputData outputData) {
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String error) {
            this.error = error;
        }
    }
}