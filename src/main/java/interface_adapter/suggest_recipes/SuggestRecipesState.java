package interface_adapter.suggest_recipes;

import java.util.List;

public class SuggestRecipesState {

    private List<RecipeRow> recipeRows = List.of();
    private String errorMessage = "";

    public List<RecipeRow> getRecipeRows() {
        return recipeRows;
    }

    public void setRecipeRows(List<RecipeRow> recipeRows) {
        this.recipeRows = List.copyOf(recipeRows);
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    // One row of the recipe table, already formatted for display.
    public static final class RecipeRow {

        private final String title;
        private final String usedIngredients;
        private final String missingIngredients;
        private final String sourceUrl;
        private final boolean canMakeNow;

        public RecipeRow(String title, String usedIngredients,
                         String missingIngredients, String sourceUrl,
                         boolean canMakeNow) {
            this.title = title;
            this.usedIngredients = usedIngredients;
            this.missingIngredients = missingIngredients;
            this.sourceUrl = sourceUrl;
            this.canMakeNow = canMakeNow;
        }

        public String getTitle() {
            return title;
        }

        public String getUsedIngredients() {
            return usedIngredients;
        }

        public String getMissingIngredients() {
            return missingIngredients;
        }

        public String getSourceUrl() {
            return sourceUrl;
        }

        public boolean canMakeNow() {
            return canMakeNow;
        }
    }
}
