package use_case.suggest_recipes;

import java.util.List;

// Carries the suggested recipes out to the presenter as plain data,
// so nothing outside the use case layer handles a Recipe entity.
public class SuggestRecipesOutputData {

    private final List<RecipeData> recipes;

    public SuggestRecipesOutputData(List<RecipeData> recipes) {
        this.recipes = List.copyOf(recipes);
    }

    public List<RecipeData> getRecipes() {
        return recipes;
    }

    public static final class RecipeData {
        private final int recipeId;
        private final String title;
        private final String imageUrl;
        private final String sourceUrl;
        private final List<String> usedIngredients;
        private final List<String> missingIngredients;
        private final boolean canMakeNow;

        public RecipeData(int recipeId, String title, String imageUrl, String sourceUrl,
                          List<String> usedIngredients, List<String> missingIngredients,
                          boolean canMakeNow) {
            this.recipeId = recipeId;
            this.title = title;
            this.imageUrl = imageUrl;
            this.sourceUrl = sourceUrl;
            this.usedIngredients = List.copyOf(usedIngredients);
            this.missingIngredients = List.copyOf(missingIngredients);
            this.canMakeNow = canMakeNow;
        }

        public int getRecipeId() {
            return recipeId;
        }

        public String getTitle() {
            return title;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public String getSourceUrl() {
            return sourceUrl;
        }

        public List<String> getUsedIngredients() {
            return usedIngredients;
        }

        public List<String> getMissingIngredients() {
            return missingIngredients;
        }

        // Whether the pantry covers this recipe outright, decided by the use
        // case so that nothing outside it has to work the rule out again.
        public boolean canMakeNow() {
            return canMakeNow;
        }
    }
}
