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
                new SuggestRecipesOutputData(toRecipeData(recipes, ingredientNames)));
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

    private List<SuggestRecipesOutputData.RecipeData> toRecipeData(
            List<Recipe> recipes, List<String> pantryNames) {
        final List<SuggestRecipesOutputData.RecipeData> result = new ArrayList<>();
        for (Recipe recipe : recipes) {
            result.add(new SuggestRecipesOutputData.RecipeData(
                    recipe.getRecipeId(),
                    recipe.getTitle(),
                    recipe.getImageUrl(),
                    recipe.getSourceUrl(),
                    inPantryWording(recipe.getUsedIngredients(), pantryNames),
                    recipe.getMissingIngredients(),
                    recipe.isFullyCovered()));
        }
        return result;
    }

    // The recipe service answers with its own name for whatever it matched, so a
    // pantry holding "milk" is told it has "carnation milk". Each match is
    // reported back in the pantry's own wording wherever one is recognisable.
    private List<String> inPantryWording(List<String> usedIngredients,
                                         List<String> pantryNames) {
        final Set<String> displayed = new LinkedHashSet<>();
        final List<String> unexplained = new ArrayList<>();

        for (String usedIngredient : usedIngredients) {
            final String pantryName = pantryNameFor(usedIngredient, pantryNames);
            if (pantryName == null) {
                unexplained.add(usedIngredient);
            }
            else {
                displayed.add(pantryName);
            }
        }

        displayed.addAll(attributed(unexplained, pantryNames, displayed));
        return List.copyOf(displayed);
    }

    // Every match came from an ingredient this pantry was asked about, so one the
    // names do not explain still belongs to some item no other match claimed.
    // Which item is only certain when a single one is left over: a pantry holding
    // just "apple" is told it has "granny smiths", and that can only be the apple.
    // With more than one left over there is nothing to choose between them, so
    // those matches stay in the service's own wording.
    private List<String> attributed(List<String> unexplained,
                                    List<String> pantryNames,
                                    Set<String> alreadyExplained) {
        if (unexplained.isEmpty()) {
            return List.of();
        }

        final List<String> leftover = new ArrayList<>(pantryNames);
        leftover.removeAll(alreadyExplained);

        if (leftover.size() == 1) {
            return leftover;
        }
        return unexplained;
    }

    // The longest pantry name contained in the service's name wins, so a pantry
    // holding both "milk" and "coconut milk" reports the more specific one.
    // Null means nothing in the pantry accounts for this match.
    private String pantryNameFor(String usedIngredient, List<String> pantryNames) {
        final String lowered = usedIngredient.toLowerCase(Locale.ROOT);
        String best = null;
        int bestLength = 0;

        for (String pantryName : pantryNames) {
            if (lowered.contains(pantryName) && pantryName.length() > bestLength) {
                best = pantryName;
                bestLength = pantryName.length();
            }
        }
        return best;
    }
}