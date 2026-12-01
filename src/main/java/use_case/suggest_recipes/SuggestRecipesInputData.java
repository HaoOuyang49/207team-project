package use_case.suggest_recipes;

//Carries how many recipe suggestions asked for by the user.
public class SuggestRecipesInputData {

    private final int maxResults;

    public SuggestRecipesInputData(int maxResults) {
        this.maxResults = maxResults;
    }

    public int getMaxResults() {
        return maxResults;
    }
}
