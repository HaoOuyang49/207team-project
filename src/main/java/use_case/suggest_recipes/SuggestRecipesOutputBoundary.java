package use_case.suggest_recipes;

// Defines the output boundary for the recipe suggestion use case.
public interface SuggestRecipesOutputBoundary {

    void prepareSuccessView(SuggestRecipesOutputData outputData);

    void prepareFailView(String error);
}
