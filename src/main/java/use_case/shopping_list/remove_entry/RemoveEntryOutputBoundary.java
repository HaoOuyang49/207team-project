package use_case.shopping_list.remove_entry;

public interface RemoveEntryOutputBoundary {
    void prepareSuccessView(RemoveEntryOutputData outputData);

    void prepareFailView(String errorMessage);
}
