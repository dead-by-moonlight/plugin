package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.game.TrialStartTypeEnum;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.main.exception.InvalidArenaException;
import dev.gyongyosi.dbm.main.test.TestAPI;
import dev.gyongyosi.dbm.main.test.TestArena;
import dev.gyongyosi.dbm.main.test.TestSurvivor;
import dev.gyongyosi.dbm.main.test.TestTrial;
import dev.gyongyosi.dbm.main.util.Cache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class TrialLifecycleTest {
    @BeforeEach
    void setUp() {
        TestAPI.registerTestComponents();
    }

    @Test
    void rollsBackResourcesAcquiredBeforeArenaCreationFails() {
        var trial = new LifecycleTrial();
        trial.failAt = FailurePoint.CREATE_ARENA;

        assertThrows(IllegalStateException.class, () -> trial.start(TrialStartTypeEnum.ADMIN));

        assertFalse(trial.getInProgress());
        assertNull(trial.getArena());
        assertEquals(List.of("restore lever"), trial.released);
        assertEquals(0, trial.rewards);
    }

    @Test
    void restoresPartiallyPlacedBlocksWhenPlacementFails() {
        var trial = new LifecycleTrial();
        trial.failAt = FailurePoint.PLACE_BLOCKS;

        assertThrows(IllegalStateException.class, () -> trial.start(TrialStartTypeEnum.ADMIN));

        assertFalse(trial.getInProgress());
        assertNull(trial.getArena());
        assertEquals(List.of("restore blocks", "restore lever"), trial.released);
        assertEquals(0, trial.rewards);
    }

    @Test
    void continuesRollbackWhenOneResourceFailsToClose() {
        var trial = new LifecycleTrial();
        trial.failAt = FailurePoint.START_PLATFORM;
        trial.failCancellation = true;

        var failure = assertThrows(IllegalStateException.class, () -> trial.start(TrialStartTypeEnum.ADMIN));

        assertEquals("Startup failed at START_PLATFORM", failure.getMessage());
        assertEquals(List.of("cancel match task", "restore blocks", "restore lever"), trial.released);
        assertFalse(trial.getInProgress());
        assertNull(trial.getArena());
    }

    @Test
    void cancelsTheMatchTaskAndCanRetryAfterStartupFails() {
        var trial = new LifecycleTrial();
        var survivor = new TestSurvivor(UUID.randomUUID(), trial);
        assertTrue(trial.joinGame(survivor));
        trial.failAt = FailurePoint.START_PLATFORM;

        assertThrows(IllegalStateException.class, () -> trial.start(TrialStartTypeEnum.ADMIN));

        var matchReleases = List.of("cancel match task", "restore blocks", "restore lever");
        assertEquals(matchReleases, trial.released);
        assertFalse(trial.getInProgress());
        assertEquals(0, trial.rewards);
        assertSame(survivor, Cache.getPlayer(survivor.getId()).orElseThrow());
        assertEquals(0, trial.lobbyDisposals);

        trial.failAt = FailurePoint.NONE;
        trial.released.clear();
        trial.start(TrialStartTypeEnum.ADMIN);

        assertTrue(trial.getInProgress());
        assertTrue(trial.released.isEmpty());

        trial.tryEnd(true);
        trial.tryEnd(true);
        assertEquals(matchReleases, trial.released);
        assertEquals(1, trial.rewards);
        assertEquals(0, trial.lobbyDisposals);
        trial.dispose();
    }

    @Test
    void repeatedDisposalReleasesTheMatchAndLobbyOnlyOnce() {
        var trial = new LifecycleTrial();
        var survivor = new TestSurvivor(UUID.randomUUID(), trial);
        assertTrue(trial.joinGame(survivor));
        trial.start(TrialStartTypeEnum.ADMIN);

        trial.dispose();
        trial.dispose();

        assertEquals(List.of("cancel match task", "restore blocks", "restore lever"), trial.released);
        assertEquals(1, trial.rewards);
        assertEquals(1, trial.lobbyDisposals);
        assertEquals(1, trial.playerRestorations);
        assertTrue(Cache.getPlayer(survivor.getId()).isEmpty());
        assertTrue(trial.getSurvivors().isEmpty());
        assertFalse(trial.getInProgress());
        assertThrows(IllegalStateException.class, () -> trial.start(TrialStartTypeEnum.ADMIN));
    }

    private enum FailurePoint {
        NONE, CREATE_ARENA, PLACE_BLOCKS, START_PLATFORM
    }

    private static class LifecycleTrial extends TestTrial {
        private final List<String> released = new ArrayList<>();
        private FailurePoint failAt = FailurePoint.NONE;
        private boolean failCancellation;
        private int rewards;
        private int lobbyDisposals;
        private int playerRestorations;

        LifecycleTrial() {
            setLobbyManager(new LobbyManager() {
                @Override
                protected Toggleable createTimer() {
                    return createToggleableTimer(0, 20);
                }

                @Override
                protected void dispose() {
                    super.dispose();
                    lobbyDisposals++;
                }
            });
        }

        @Override
        protected PlayArena createArena() throws InvalidArenaException {
            onMatchCleanup(() -> released.add("restore lever"));
            failIf(FailurePoint.CREATE_ARENA);
            return new TestArena(Logger.getLogger(LifecycleTrial.class.getName()), getSurvivors().size()) {
                @Override
                public void placeBlocks() {
                    failIf(FailurePoint.PLACE_BLOCKS);
                }

                @Override
                public void removeBlocks() {
                    released.add("restore blocks");
                }
            };
        }

        @Override
        protected void finishStartArena() {
            onMatchCleanup(() -> {
                released.add("cancel match task");
                if (failCancellation) {
                    throw new IllegalStateException("Could not cancel task");
                }
            });
            failIf(FailurePoint.START_PLATFORM);
        }

        @Override
        protected void awardMatchRewards() {
            rewards++;
        }

        @Override
        protected void disposePlatform() {
            playerRestorations++;
        }

        private void failIf(FailurePoint point) {
            if (failAt == point) {
                throw new IllegalStateException("Startup failed at " + point);
            }
        }
    }
}
