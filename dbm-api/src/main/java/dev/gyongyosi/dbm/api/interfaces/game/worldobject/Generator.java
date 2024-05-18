package dev.gyongyosi.dbm.api.interfaces.game.worldobject;

public interface Generator extends WorldObjectCore {
    /**
     * Starts the regression.
     *
     * @param amount     The amount of progress subtracted before staring the regression progress.
     * @param multiplier The multiplier of the regression itself. 1 = the normal regression speed; 2 - twice as fast; 0.5 two times slower than usual...
     */
    void regressStart(double amount, double multiplier);

    /**
     * Regresses the Generator with the specified value.
     *
     * @param amount Subtracts this much from the Generator's progress.
     */
    void regress(double amount);

    /**
     * Checks if the Generator is currently regressing.
     *
     * @return True if it is regressing.
     */
    boolean isRegressing();

    /**
     * Checks if this Generator is repaired.
     *
     * @return True if it is repaired.
     */
    boolean isDone();

    /**
     * Returns the maximum amount of progress.
     *
     * @return The amount of progress needed to repair this Generator.
     */
    int getMaxProgress();

    /**
     * Kicks the Survivors off the Generator.
     */
    void kickSurvivors();

    /**
     * Checks if this Generator is blocked by the Entity.
     *
     * @return True if it is enabled.
     */
    boolean isBlocked();

    /**
     * Blocks or unblocks this Generator.
     *
     * @param isBlocked Blocked or unblocked.
     */
    void setBlocked(boolean isBlocked);
}
