package interface_adapter.suggest_recipes;

import use_case.suggest_recipes.SuggestRecipesInputBoundary;
import use_case.suggest_recipes.SuggestRecipesInputData;

public class SuggestRecipesController {

    private static final int DEFAULT_MAX_RESULTS = 10;

    private final SuggestRecipesInputBoundary suggestRecipesInteractor;

    public SuggestRecipesController(SuggestRecipesInputBoundary suggestRecipesInteractor) {
        this.suggestRecipesInteractor = suggestRecipesInteractor;
    }

    public void execute() {
        execute(DEFAULT_MAX_RESULTS);
    }

    public void execute(int maxResults) {
        suggestRecipesInteractor.execute(new SuggestRecipesInputData(maxResults));
    }
}
