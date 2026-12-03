package entity;

/**
 * Tracks purchase, usage and waste counts for a food.
 */
public class WasteStats {

  private static final int MIN_PURCHASES = 3;
  private static final double WASTE_THRESHOLD = 0.5;

  private final String food;
  private final int timesPurchased;
  private final int timesUsed;
  private final int timesDiscarded;

  /**
   * Stores the purchase, usage and waste counts for a food.
   *
   * @param food name of the food
   * @param timesPurchased number of purchases
   * @param timesUsed number of times used
   * @param timesDiscarded number of times discarded
   */
  public WasteStats(String food, int timesPurchased,
                    int timesUsed, int timesDiscarded) {
    this.food = food;
    this.timesPurchased = timesPurchased;
    this.timesUsed = timesUsed;
    this.timesDiscarded = timesDiscarded;
  }

  public String getFood() {
    return food;
  }

  public int getTimesPurchased() {
    return timesPurchased;
  }

  public int getTimesUsed() {
    return timesUsed;
  }

  public int getTimesDiscarded() {
    return timesDiscarded;
  }

  /**
   * Returns the fraction of purchases that were discarded.
   * Returns 0 if the food has never been purchased.
   *
   * @return the waste rate
   */
  public double wasteRate() {
    if (timesPurchased == 0) {
      return 0.0;
    }

    return (double) timesDiscarded / timesPurchased;
  }

  /**
   * A food is frequently wasted if it was purchased at least
   * three times and more than half of the purchases were discarded.
   *
   * @return whether the food is frequently wasted
   */
  public boolean isFrequentlyWasted() {
    return timesPurchased >= MIN_PURCHASES
            && wasteRate() > WASTE_THRESHOLD;
  }
}
