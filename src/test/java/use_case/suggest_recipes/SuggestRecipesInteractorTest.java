package use_case.suggest_recipes;

import entity.Recipe;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SuggestRecipesInteractorTest {

    private InMemoryPantryIngredients pantry;
    private InMemoryRecipeDataAccess recipeService;
    private TestPresenter presenter;
    private SuggestRecipesInteractor interactor;

    @BeforeEach
    void setUp() {
        pantry = new InMemoryPantryIngredients();
        recipeService = new InMemoryRecipeDataAccess();
        presenter = new TestPresenter();
        interactor = new SuggestRecipesInteractor(pantry, recipeService, presenter);
    }

    @Test
    void testSoonestExpiringIngredientIsRequestedFirst() {
        pantry.addItem("Rice", LocalDate.now().plusDays(30));
        pantry.addItem("Spinach", LocalDate.now().plusDays(1));
        pantry.addItem("Eggs", LocalDate.now().plusDays(7));
        recipeService.addRecipe(recipe("Spinach Omelette"));

        interactor.execute(new SuggestRecipesInputData(5));

        assertEquals(List.of("spinach", "eggs", "rice"),
                recipeService.getLastIngredientsRequested());
        assertEquals(5, recipeService.getLastMaxResultsRequested());
    }

    @Test
    void testEmptyPantryReportsFailure() {
        interactor.execute(new SuggestRecipesInputData(5));

        assertNull(presenter.outputData);
        assertEquals("Your pantry is empty. Add some items first.", presenter.error);
    }

    @Test
    void testUnavailableServiceReportsFailure() {
        pantry.addItem("Rice");
        recipeService.setUnavailable(true);

        interactor.execute(new SuggestRecipesInputData(5));

        assertNull(presenter.outputData);
        assertEquals("Recipe suggestions are unavailable right now.", presenter.error);
    }

    @Test
    void testSuggestionsReachThePresenter() {
        pantry.addItem("Spinach");
        recipeService.addRecipe(recipe("Spinach Omelette"));

        interactor.execute(new SuggestRecipesInputData(5));

        assertNull(presenter.error);
        assertEquals(1, presenter.outputData.getRecipes().size());
        assertEquals("Spinach Omelette",
                presenter.outputData.getRecipes().get(0).getTitle());
    }

    @Test
    void testMatchesAreReportedInThePantrysOwnWording() {
        pantry.addItem("Milk");
        recipeService.addRecipe(new Recipe(2, "Lemon Pie", null,
                "https://example.com/recipe/2",
                List.of("carnation milk"), List.of("lemon")));

        interactor.execute(new SuggestRecipesInputData(5));

        assertEquals(List.of("milk"),
                presenter.outputData.getRecipes().get(0).getUsedIngredients());
    }

    @Test
    void testAMatchSharingNoWordsIsAttributedToTheOnlyItemLeft() {
        pantry.addItem("Apple");
        recipeService.addRecipe(new Recipe(3, "Traditional Apple Tart", null,
                "https://example.com/recipe/3",
                List.of("granny smiths"), List.of("pastry")));

        interactor.execute(new SuggestRecipesInputData(5));

        assertEquals(List.of("apple"),
                presenter.outputData.getRecipes().get(0).getUsedIngredients());
    }

    @Test
    void testAnUnexplainedMatchKeepsTheServiceWordingWhenTheItemIsAmbiguous() {
        pantry.addItem("Apple");
        pantry.addItem("Rice");
        recipeService.addRecipe(new Recipe(4, "Paella", null,
                "https://example.com/recipe/4",
                List.of("saffron"), List.of("prawns")));

        interactor.execute(new SuggestRecipesInputData(5));

        assertEquals(List.of("saffron"),
                presenter.outputData.getRecipes().get(0).getUsedIngredients());
    }

    private Recipe recipe(String title) {
        return new Recipe(1, title, null, "https://example.com/recipe/1",
                List.of("spinach"), List.of("cheese"));
    }

    private static final class TestPresenter implements SuggestRecipesOutputBoundary {
        private SuggestRecipesOutputData outputData;
        private String error;

        @Override
        public void prepareSuccessView(SuggestRecipesOutputData outputData) {
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String error) {
            this.error = error;
        }
    }
}
