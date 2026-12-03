package entity;

/**
 * Types of events recorded in pantry history.
 */
public enum EventType {
  PURCHASED,
  USED,
  DISCARDED,
  DELETED // Removes an incorrect entry without counting it as waste.
}
