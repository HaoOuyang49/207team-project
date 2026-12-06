package data_access.recipe;

import entity.Recipe;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpoonacularRecipeDataAccessTest {

    private static final String SAMPLE_RESPONSE = "["
            + "{\"id\":643514,"
            + "\"title\":\"Fresh Spinach Omelette\","
            + "\"image\":\"https://img.spoonacular.com/recipes/643514-312x231.jpg\","
            + "\"usedIngredients\":[{\"name\":\"spinach\"},{\"name\":\"eggs\"}],"
            + "\"missedIngredients\":[{\"name\":\"feta cheese\"}]}"
            + "]";

    private final SpoonacularRecipeDataAccess dataAccess =
            new SpoonacularRecipeDataAccess("test-key");

    @Test
    void testResponseIsParsedIntoRecipes() {
        final List<Recipe> recipes = dataAccess.toRecipes(SAMPLE_RESPONSE);

        assertEquals(1, recipes.size());

        final Recipe recipe = recipes.get(0);
        assertEquals(643514, recipe.getRecipeId());
        assertEquals("Fresh Spinach Omelette", recipe.getTitle());
        assertEquals(List.of("spinach", "eggs"), recipe.getUsedIngredients());
        assertEquals(List.of("feta cheese"), recipe.getMissingIngredients());
        assertEquals(2.0 / 3, recipe.matchRatio(), 0.0001);
    }

    @Test
    void testSourceUrlIsBuiltFromTitleAndId() {
        final Recipe recipe = dataAccess.toRecipes(SAMPLE_RESPONSE).get(0);

        assertEquals("https://spoonacular.com/recipes/fresh-spinach-omelette-643514",
                recipe.getSourceUrl());
    }

    // Constructing without a key must stay harmless so that the whole
    // application still starts on a clone that has no .env file.
    @Test
    void testConstructingWithoutKeyDoesNotFail() {
        assertDoesNotThrow(() -> new SpoonacularRecipeDataAccess("  "));
    }

    @Test
    void testMissingKeyIsReportedWhenRecipesAreRequested() {
        final SpoonacularRecipeDataAccess withoutKey =
                new SpoonacularRecipeDataAccess("  ");

        final RecipeServiceException exception = assertThrows(
                RecipeServiceException.class,
                () -> withoutKey.findByIngredients(List.of("eggs"), 5));

        assertTrue(exception.getMessage().contains("API key"));
    }

    @Test
    void testEmptyResponseGivesNoRecipes() {
        assertEquals(0, dataAccess.toRecipes("[]").size());
    }
}
