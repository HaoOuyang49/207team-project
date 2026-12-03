package use_case.shopping_list.add_entry;


public interface AddEntryOutputBoundary {
    void prepareSuccessView(AddEntryOutputData outputData);

    void prepareFailView(String errorMessage);
}
