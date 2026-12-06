package interface_adapter.suggest_recipes;

import use_case.suggest_recipes.SuggestRecipesOutputBoundary;
import use_case.suggest_recipes.SuggestRecipesOutputData;

import java.util.ArrayList;
import java.util.List;

public class SuggestRecipesPresenter implements SuggestRecipesOutputBoundary {

    private static final String NOTHING_MISSING = "nothing! go cook";
    private static final String NONE = "—";

    private final SuggestRecipesViewModel viewModel;

    public SuggestRecipesPresenter(SuggestRecipesViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SuggestRecipesOutputData outputData) {
        final List<SuggestRecipesState.RecipeRow> rows = new ArrayList<>();

        for (SuggestRecipesOutputData.RecipeData recipe : outputData.getRecipes()) {
            rows.add(new SuggestRecipesState.RecipeRow(
                    recipe.getTitle(),
                    joinNames(recipe.getUsedIngredients()),
                    missingWording(recipe),
                    recipe.getSourceUrl(),
                    recipe.canMakeNow()));
        }

        final SuggestRecipesState state = new SuggestRecipesState();
        state.setRecipeRows(rows);
        state.setErrorMessage("");

        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final SuggestRecipesState state = viewModel.getState();
        state.setRecipeRows(List.of());
        state.setErrorMessage(errorMessage);

        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    // A recipe the pantry covers outright says so in words rather than showing
    // an empty list, since that is the one case worth celebrating.
    private String missingWording(SuggestRecipesOutputData.RecipeData recipe) {
        if (recipe.canMakeNow()) {
            return NOTHING_MISSING;
        }
        return joinNames(recipe.getMissingIngredients());
    }

    private String joinNames(List<String> names) {
        if (names.isEmpty()) {
            return NONE;
        }
        return String.join(", ", names);
    }
}
