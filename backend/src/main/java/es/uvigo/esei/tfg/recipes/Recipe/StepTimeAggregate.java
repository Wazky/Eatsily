package es.uvigo.esei.tfg.recipes.Recipe;

import es.uvigo.esei.tfg.recipes.RecipeStep.RecipeStepDAO;

/**
 * Immutable holder of step-time aggregates for a recipe, in minutes. Used by
 * {@code RecipeStepDAO#sumDurationsByRecipeIds} so callers can read times by name instead
 * of relying on positional {@code int[]} indices.
 *
 * <p>{@link #getActiveMinutes()} and {@link #getTotalMinutes()} are derived (preparation +
 * cooking and preparation + cooking + waiting respectively); they are not stored.</p>
 *
 * <p>It also carries the number of steps, computed in the same query, so list endpoints
 * can show it without loading the steps.</p>
 */
public final class StepTimeAggregate {
    
    private final int preparationMinutes;
    private final int cookingMinutes;
    private final int waitingMinutes;
    private final int stepCount;

    public StepTimeAggregate(int preparationMinutes, int cookingMinutes, int waitingMinutes, int stepCount) {
        if (preparationMinutes < 0) throw new IllegalArgumentException("Preparation minutes cannot be negative");
        if (cookingMinutes < 0) throw new IllegalArgumentException("Cooking minutes cannot be negative");
        if (waitingMinutes < 0) throw new IllegalArgumentException("Waiting minutes cannot be negative");
        if (stepCount < 0) throw new IllegalArgumentException("Step count cannot be negative");

        this.preparationMinutes = preparationMinutes;
        this.cookingMinutes = cookingMinutes;
        this.waitingMinutes = waitingMinutes;
        this.stepCount = stepCount;
    }

    /**
     * Returns a new StepTimeAggregate with all times set to zero.
     *
     * @return a StepTimeAggregate instance with zero preparation, cooking, and waiting minutes.
     */
    public static StepTimeAggregate zero() {
        return new StepTimeAggregate(0, 0, 0, 0);
    }
    
    public int getPreparationMinutes() { return preparationMinutes; }
    public int getCookingMinutes() { return cookingMinutes; }
    public int getWaitingMinutes() { return waitingMinutes; }
    public int getStepCount() { return stepCount; }

    /**
     * Returns the total active minutes (preparation + cooking) for the recipe step.
     * 
     * @return total active minutes in the step.
     */
    public int getActiveMinutes() { return preparationMinutes + cookingMinutes;}

    /**
     * Returns the total minutes (preparation + cooking + waiting) for the recipe step.
     * 
     * @return total minutes in the step.
     */
    public int getTotalMinutes() { return preparationMinutes + cookingMinutes + waitingMinutes; }

    @Override
    public String toString() {
        return "StepTimeAggregate{" +
            "preparationMinutes=" + preparationMinutes +
            ", cookingMinutes=" + cookingMinutes +
            ", waitingMinutes=" + waitingMinutes +
            ", stepCount=" + stepCount +
        "}";
    }

}
