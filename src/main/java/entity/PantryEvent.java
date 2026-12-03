package entity;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Stores the details of a pantry event when it occurs.
 */
public final class PantryEvent {
    private final String eventId;
    private final String itemId;
    private final String itemName;
    private final Quantity quantity;
    private final EventType type;
    private final LocalDate occurredAt;

    /**
    * Creates a history record for a pantry item.
    *
    * @param eventId unique event ID
    * @param itemId pantry item ID
    * @param itemName name of the item
    * @param quantity quantity at the time of the event
    * @param type event type
    * @param occurredAt date of the event
    * @throws NullPointerException if any argument is null
     */
    public PantryEvent(String eventId, String itemId, String itemName,
                       Quantity quantity, EventType type, LocalDate occurredAt) {
        this.eventId = Objects.requireNonNull(eventId, "eventId");
        this.itemId = Objects.requireNonNull(itemId, "itemId");
        this.itemName = Objects.requireNonNull(itemName, "itemName");
        this.quantity = Objects.requireNonNull(quantity, "quantity");
        this.type = Objects.requireNonNull(type, "type");
        this.occurredAt = Objects.requireNonNull(occurredAt, "occurredAt");
    }

    public String getEventId() {
        return eventId;
    }

    public String getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public Quantity getQuantity() {
        return quantity;
    }

    public EventType getType() {
        return type;
    }

    public LocalDate getOccurredAt() {
        return occurredAt;
    }
}
