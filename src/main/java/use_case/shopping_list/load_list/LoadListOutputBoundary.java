package use_case.shopping_list.load_list;

public interface LoadListOutputBoundary {
    void prepareSuccessView(LoadListOutputData outputData);

    void prepareFailView(String errorMessage);
}
