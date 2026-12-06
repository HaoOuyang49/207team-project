package data_access.recipe;

// Thrown when the recipe service cannot be reached or refuses the request.
public class RecipeServiceException extends RuntimeException {

    public RecipeServiceException(String message) {
        super(message);
    }

    public RecipeServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
