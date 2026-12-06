package entity;

import java.util.List;
import java.util.Objects;

public class Recipe {
    private final int recipeId;
    private final String title;
    private final String imageUrl;
    private final String sourceUrl;
    private final List<String> usedIngredients;
    private final List<String> missingIngredients;

    public Recipe(int recipeId, String title, String imageUrl, String sourceUrl,
                  List<String> usedIngredients, List<String> missingIngredients) {
        this.recipeId = recipeId;
        this.title = Objects.requireNonNull(title, "title");
        this.imageUrl = imageUrl;
        this.sourceUrl = Objects.requireNonNull(sourceUrl, "sourceUrl");
        this.usedIngredients = List.copyOf(
                Objects.requireNonNull(usedIngredients, "usedIngredients"));
        this.missingIngredients = List.copyOf(
                Objects.requireNonNull(missingIngredients, "missingIngredients"));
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

    public int getUsedCount() {
        return usedIngredients.size();
    }

    public int getMissingCount() {
        return missingIngredients.size();
    }

    // A recipe the pantry already covers: it uses something that is there and
    // needs nothing that isn't, so it can be cooked without shopping first.
    public boolean isFullyCovered() {
        return getUsedCount() > 0 && getMissingCount() == 0;
    }

    public double matchRatio() {
        final int total = getUsedCount() + getMissingCount();
        if (total == 0) {
            return 0.0;
        }
        return (double) getUsedCount() / total;
    }
}
