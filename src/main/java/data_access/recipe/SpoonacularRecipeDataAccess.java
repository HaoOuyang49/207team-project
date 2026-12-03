package data_access.recipe;

import entity.Recipe;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.suggest_recipes.RecipeDataAccessInterface;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Calls Spoonacular's findByIngredients endpoint and turns the response into Recipe entities.
public class SpoonacularRecipeDataAccess implements RecipeDataAccessInterface {

    private static final String ENDPOINT =
            "https://api.spoonacular.com/recipes/findByIngredients";
    private static final String RECIPE_PAGE = "https://spoonacular.com/recipes/";
    private static final int MAXIMISE_USED_INGREDIENTS = 1;
    private static final int OK = 200;
    private static final int QUOTA_EXCEEDED = 402;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final String apiKey;

    public SpoonacularRecipeDataAccess(String apiKey) {
        this.apiKey = apiKey == null ? "" : apiKey;
    }

    @Override
    public List<Recipe> findByIngredients(List<String> ingredientNames, int maxResults) {
        // Checked here rather than in the constructor so that a clone with no
        // key still starts up and every other feature keeps working.
        if (apiKey.isBlank()) {
            throw new RecipeServiceException(
                    "No Spoonacular API key configured. See the README for setup.");
        }

        final HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(buildUrl(ingredientNames, maxResults)))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        final HttpResponse<String> response;

        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        }
        catch (IOException exception) {
            throw new RecipeServiceException("Could not reach the recipe service.", exception);
        }
        catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RecipeServiceException("Recipe lookup was interrupted.", exception);
        }

        if (response.statusCode() == QUOTA_EXCEEDED) {
            throw new RecipeServiceException("The recipe service's daily quota has run out.");
        }
        if (response.statusCode() != OK) {
            throw new RecipeServiceException(
                    "The recipe service returned status " + response.statusCode() + ".");
        }

        return toRecipes(response.body());
    }

    private String buildUrl(List<String> ingredientNames, int maxResults) {
        return ENDPOINT
                + "?ingredients=" + encode(String.join(",", ingredientNames))
                + "&number=" + maxResults
                + "&ranking=" + MAXIMISE_USED_INGREDIENTS
                + "&ignorePantry=false"
                + "&apiKey=" + encode(apiKey);
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    // Package-private so a test can feed it a saved response without making a call.
    List<Recipe> toRecipes(String body) {
        final JSONArray array = new JSONArray(body);
        final List<Recipe> recipes = new ArrayList<>();

        for (int i = 0; i < array.length(); i++) {
            final JSONObject json = array.getJSONObject(i);
            final int id = json.getInt("id");
            final String title = json.getString("title");

            recipes.add(new Recipe(
                    id,
                    title,
                    json.optString("image", null),
                    recipePageUrl(title, id),
                    names(json.optJSONArray("usedIngredients")),
                    names(json.optJSONArray("missedIngredients"))));
        }

        return recipes;
    }

    private List<String> names(JSONArray ingredients) {
        if (ingredients == null) {
            return List.of();
        }

        final List<String> names = new ArrayList<>();
        for (int i = 0; i < ingredients.length(); i++) {
            names.add(ingredients.getJSONObject(i).getString("name"));
        }
        return names;
    }

    // findByIngredients returns no link, so build the one Spoonacular's
    // attribution terms require out of the title and id.
    private String recipePageUrl(String title, int id) {
        final String slug = title.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        return RECIPE_PAGE + slug + "-" + id;
    }
}