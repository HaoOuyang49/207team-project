package use_case.expiring;

import entity.PantryItem;
import entity.Quantity;
import entity.Unit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AlertQueueTest {

    private AlertQueue alertQueue;
    private final LocalDate today = LocalDate.now();

    @BeforeEach
    void setUp() {
        alertQueue = new AlertQueue();
    }

    @Test
    void testEmptyQueueOnInitialization() {
        assertTrue(alertQueue.isEmpty());
        assertEquals(0, alertQueue.size());
        assertNull(alertQueue.peek());
        assertNull(alertQueue.dequeue());
        assertTrue(alertQueue.getOrderedAlerts().isEmpty());
    }

    @Test
    void testConstructorWithItemsUsesDefaultWarningWindow() {
        List<PantryItem> items = List.of(
                item("1", "Milk", today.minusDays(1)),
                item("2", "Yogurt", today.plusDays(AlertQueue.DEFAULT_WARNING_DAYS)),
                item("3", "Pasta", today.plusDays(AlertQueue.DEFAULT_WARNING_DAYS + 1))
        );

        AlertQueue populatedQueue = new AlertQueue(items);

        assertEquals(2, populatedQueue.size());
        assertEquals("1", populatedQueue.peek().getId());
        assertEquals("2", populatedQueue.getOrderedAlerts().get(1).getId());
    }

    @Test
    void testRebuildOrdersExpiredByMagnitudeThenUpcomingAscending() {
        List<PantryItem> items = List.of(
                item("1", "Cheddar", today.plusDays(4)),
                item("2", "Milk", today.minusDays(1)),
                item("3", "Bread", today.minusDays(5)),
                item("4", "Spinach", today),
                item("5", "Chicken", today.plusDays(1))
        );

        alertQueue.rebuild(items, AlertQueue.DEFAULT_WARNING_DAYS);

        assertEquals(5, alertQueue.size());
        assertEquals("3", alertQueue.peek().getId());

        assertEquals("3", alertQueue.dequeue().getId());
        assertEquals("2", alertQueue.dequeue().getId());
        assertEquals("4", alertQueue.dequeue().getId());
        assertEquals("5", alertQueue.dequeue().getId());
        assertEquals("1", alertQueue.dequeue().getId());
        assertTrue(alertQueue.isEmpty());
    }

    @Test
    void testSameDayTiesPreserveInputOrder() {
        List<PantryItem> items = List.of(
                item("1", "FirstExpired", today.minusDays(2)),
                item("2", "SecondExpired", today.minusDays(2)),
                item("3", "FirstUpcoming", today.plusDays(3)),
                item("4", "SecondUpcoming", today.plusDays(3))
        );

        alertQueue.rebuild(items, AlertQueue.DEFAULT_WARNING_DAYS);

        List<PantryItem> ordered = alertQueue.getOrderedAlerts();
        assertEquals(4, ordered.size());
        assertEquals("1", ordered.get(0).getId());
        assertEquals("2", ordered.get(1).getId());
        assertEquals("3", ordered.get(2).getId());
        assertEquals("4", ordered.get(3).getId());
    }

    @Test
    void testCustomThresholdAndNullExpiryExclusion() {
        List<PantryItem> items = List.of(
                item("1", "Berries", today.plusDays(2)),
                item("2", "Carrots", today.plusDays(3)),
                item("3", "Salt", null)
        );

        alertQueue.rebuild(items, 2);

        assertEquals(1, alertQueue.size());
        assertEquals("1", alertQueue.peek().getId());
    }

    @Test
    void testDequeueByIdRemovesSpecificItemAndReturnsNullWhenMissing() {
        alertQueue.rebuild(List.of(
                item("1", "Milk", today.minusDays(2)),
                item("2", "Spinach", today),
                item("3", "Yogurt", today.plusDays(2))
        ), AlertQueue.DEFAULT_WARNING_DAYS);

        PantryItem removed = alertQueue.dequeueById("2");

        assertNotNull(removed);
        assertEquals("2", removed.getId());
        assertEquals(2, alertQueue.size());
        assertEquals("1", alertQueue.getOrderedAlerts().get(0).getId());
        assertEquals("3", alertQueue.getOrderedAlerts().get(1).getId());

        assertNull(alertQueue.dequeueById("non-existent"));
        assertEquals(2, alertQueue.size());
    }

    @Test
    void testRebuildClearsPreviousItems() {
        alertQueue.rebuild(List.of(
                item("1", "Milk", today.minusDays(1)),
                item("2", "Eggs", today.plusDays(1))
        ), AlertQueue.DEFAULT_WARNING_DAYS);

        alertQueue.rebuild(List.of(
                item("3", "Juice", today.plusDays(2))
        ), AlertQueue.DEFAULT_WARNING_DAYS);

        assertEquals(1, alertQueue.size());
        assertEquals("3", alertQueue.peek().getId());
    }

    private PantryItem item(String id, String name, LocalDate expiryDate) {
        return TestPantryItemFactory.create(id, name, expiryDate);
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
}