package use_case.shopping_list.create_list;

public interface CreateListOutputBoundary {
    void prepareSuccessView(CreateListOutputData outputData);

    void prepareFailView(String errorMessage);
}
