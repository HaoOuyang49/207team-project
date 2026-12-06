package use_case.expiring;

public interface ExpiringOutputBoundary {
    void prepareSuccessView(ExpiringOutputData outputData);
    void prepareFailView(String errorMessage);
}
