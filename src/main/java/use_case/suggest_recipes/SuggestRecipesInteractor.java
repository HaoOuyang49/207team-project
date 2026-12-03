package use_case.suggest_recipes;

import entity.PantryItem;
import entity.Recipe;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

// Suggests recipes that use what is currently in the pantry (prioritizing items expiring the soonest).
public class SuggestRecipesInteractor implements SuggestRecipesInputBoundary {

    private final PantryIngredientsDataAccessInterface pantryDataAccess;
    private final RecipeDataAccessInterface recipeDataAccess;
    private final SuggestRecipesOutputBoundary presenter;

    public SuggestRecipesInteractor(
            PantryIngredientsDataAccessInterface pantryDataAccess,
            RecipeDataAccessInterface recipeDataAccess,
            SuggestRecipesOutputBoundary presenter) {
        this.pantryDataAccess = pantryDataAccess;
        this.recipeDataAccess = recipeDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(SuggestRecipesInputData inputData) {
        final List<PantryItem> items;

        try {
            items = pantryDataAccess.getItemsInPantry();
        }
        catch (RuntimeException exception) {
            presenter.prepareFailView("Unable to read the pantry.");
            return;
        }

        if (items.isEmpty()) {
            presenter.prepareFailView("Your pantry is empty. Add some items first.");
            return;
        }

        final List<String> ingredientNames = ingredientNamesByExpiry(items);
        final List<Recipe> recipes;

        try {
            recipes = recipeDataAccess.findByIngredients(
                    ingredientNames, inputData.getMaxResults());
        }
        catch (RuntimeException exception) {
            presenter.prepareFailView("Recipe suggestions are unavailable right now.");
            return;
        }

        if (recipes.isEmpty()) {
            presenter.prepareFailView("No recipes matched what is in your pantry.");
            return;
        }

        presenter.prepareSuccessView(
                new SuggestRecipesOutputData(toRecipeData(recipes)));
    }

    // Soonest-expiring first, duplicates removed, so the recipe service ranks
    // recipes around the ingredients that most need using up.
    private List<String> ingredientNamesByExpiry(List<PantryItem> items) {
        final LocalDate today = LocalDate.now();
        final List<PantryItem> sorted = new ArrayList<>(items);
        sorted.sort(Comparator.comparingLong(
                (PantryItem item) -> item.daysUntilExpiry(today)));

        final Set<String> names = new LinkedHashSet<>();
        for (PantryItem item : sorted) {
            names.add(item.getName().trim().toLowerCase(Locale.ROOT));
        }
        return List.copyOf(names);
    }

    private List<SuggestRecipesOutputData.RecipeData> toRecipeData(List<Recipe> recipes) {
        final List<SuggestRecipesOutputData.RecipeData> result = new ArrayList<>();
        for (Recipe recipe : recipes) {
            result.add(new SuggestRecipesOutputData.RecipeData(
                    recipe.getRecipeId(),
                    recipe.getTitle(),
                    recipe.getImageUrl(),
                    recipe.getSourceUrl(),
                    recipe.getUsedIngredients(),
                    recipe.getMissingIngredients()));
        }
        return result;
    }
}