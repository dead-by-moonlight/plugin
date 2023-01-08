package dev.gyongyosi.dbm.api.interfaces.game.worldobject;

public interface Generator extends WorldObject{
    /**
     * Starts the regression.
     * @param amount The amount of progress subtracted before staring the regression progress.
     * @param multiplier The multiplier of the regression itself. 1 = the normal regression speed; 2 - twice as fast; 0.5 two times slower than usual...
     */
    void regressStart(double amount, double multiplier);

    /**
     * Regresses the Generator with the specified value.
     * @param multiplier Subtracts this much from the Generator's progress.
     */
    void regressProgress(double multiplier);

    /**
     * Checks if the Generator is currently regressing.
     * @return True if it is regressing.
     */
    boolean isRegressing();

    /**
     * Checks if this Generator is repaired.
     * @return True if it is repaired.
     */
    boolean isDone();

    /**
     * Returns the maximum amount of progress.
     * @return The amount of progress needed to repair this Generator.
     */
    int getMaxProgress();

    /**
     * Kicks the Survivors off the Generator.
     */
    void kickSurvivors();

    /**
     * Checks if this Generator is enabled and can be interacted with.
     * @return True if it is enabled.
     */
    boolean isInteractable();

    /**
     * Enables or disables the Generator. Disabled Generators cannot be interacted by anyone.
     * @param isInteractable Enabled or not.
     */
    void setInteractable(boolean isInteractable);
}
