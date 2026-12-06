package use_case.suggest_recipes;

// Defines the input boundary for the recipe suggestion use case.
public interface SuggestRecipesInputBoundary {

    /**
     * Suggests recipes that can be made from what is currently in the pantry.
     */
    void execute(SuggestRecipesInputData inputData);
}
