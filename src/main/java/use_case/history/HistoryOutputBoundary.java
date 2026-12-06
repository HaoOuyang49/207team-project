package use_case.history;

/**
 * Passes history results or errors to the presenter.
 */
public interface HistoryOutputBoundary {

  void prepareSuccessView(HistoryOutputData outputData);

  void prepareFailView(String error);
}
