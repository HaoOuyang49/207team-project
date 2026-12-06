package data_access.recipe;

import entity.Recipe;
import org.junit.jupiter.api.Test;
import use_case.suggest_recipes.RecipeDataAccessInterface;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CachedRecipeDataAccessTest {

    private static final List<String> EGGS_AND_SPINACH = List.of("eggs", "spinach");

    @Test
    void testRepeatedLookupDoesNotReachTheDelegate() {
        final CountingRecipeDataAccess counting = new CountingRecipeDataAccess();
        final CachedRecipeDataAccess cached = new CachedRecipeDataAccess(counting);

        cached.findByIngredients(EGGS_AND_SPINACH, 5);
        cached.findByIngredients(EGGS_AND_SPINACH, 5);
        cached.findByIngredients(EGGS_AND_SPINACH, 5);

        assertEquals(1, counting.getCallCount());
    }

    @Test
    void testDifferentIngredientsReachTheDelegateAgain() {
        final CountingRecipeDataAccess counting = new CountingRecipeDataAccess();
        final CachedRecipeDataAccess cached = new CachedRecipeDataAccess(counting);

        cached.findByIngredients(EGGS_AND_SPINACH, 5);
        cached.findByIngredients(List.of("rice"), 5);

        assertEquals(2, counting.getCallCount());
    }

    @Test
    void testADifferentResultCountIsADifferentRequest() {
        final CountingRecipeDataAccess counting = new CountingRecipeDataAccess();
        final CachedRecipeDataAccess cached = new CachedRecipeDataAccess(counting);

        cached.findByIngredients(EGGS_AND_SPINACH, 5);
        cached.findByIngredients(EGGS_AND_SPINACH, 10);

        assertEquals(2, counting.getCallCount());
    }

    private static final class CountingRecipeDataAccess implements RecipeDataAccessInterface {

        private int callCount;

        @Override
        public List<Recipe> findByIngredients(List<String> ingredientNames, int maxResults) {
            callCount++;
            return List.of();
        }

        int getCallCount() {
            return callCount;
        }
    }
}
