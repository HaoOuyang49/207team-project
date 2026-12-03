package interface_adapter.history;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the current history state and notifies listeners when it changes.
 */
public class HistoryViewModel {

  public static final String VIEW_NAME = "history";

  private final List<HistoryViewModelListener> listeners =
          new ArrayList<>();

  private HistoryState state = new HistoryState();

  public HistoryState getState() {
    return state;
  }

  public void setState(HistoryState state) {
    this.state = state;
  }

  public void addListener(HistoryViewModelListener listener) {
    listeners.add(listener);
  }

  /**
   * Notifies registered listeners to refresh the view.
   */
  public void notifyStateChanged() {
    for (HistoryViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
