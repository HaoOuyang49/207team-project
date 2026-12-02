package interface_adapter.suggest_recipes;

import use_case.suggest_recipes.SuggestRecipesOutputBoundary;
import use_case.suggest_recipes.SuggestRecipesOutputData;

import java.util.ArrayList;
import java.util.List;

public class SuggestRecipesPresenter implements SuggestRecipesOutputBoundary {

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
                    joinNames(recipe.getMissingIngredients()),
                    recipe.getSourceUrl()));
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

    private String joinNames(List<String> names) {
        if (names.isEmpty()) {
            return "—";
        }
        return String.join(", ", names);
    }
}