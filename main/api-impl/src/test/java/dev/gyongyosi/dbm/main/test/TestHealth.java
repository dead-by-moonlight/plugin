package dev.gyongyosi.dbm.main.test;

import dev.gyongyosi.dbm.main.game.player.HealthImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;

public class TestHealth extends HealthImpl {
    public TestHealth(SurvivorImpl survivor) {
        super(survivor);
        setHookManager(new TestHookManager());
    }

    @Override
    protected void updatePlayer() {

    }

    @Override
    protected void setPlayerOnGround() {

    }

    @Override
    public int getHookStage() {
        return 0;
    }

    private final class TestHookManager extends HealthImpl.HookManager {

        TestHookManager() {
            super();
        }

        @Override
        protected void simulateDamage() {

        }

        @Override
        protected void updateHealthBar() {

        }
    }
}