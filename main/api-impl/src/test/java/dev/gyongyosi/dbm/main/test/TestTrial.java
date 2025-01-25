package dev.gyongyosi.dbm.main.test;

import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.reason.SkillCheckReason;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheck;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheckSpeedEnum;
import dev.gyongyosi.dbm.api.game.sound.SoundSource;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.api.message.Message;
import dev.gyongyosi.dbm.main.exception.InvalidArenaException;
import dev.gyongyosi.dbm.main.game.PlayArena;
import dev.gyongyosi.dbm.main.game.TrialImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.main.test.scoreboard.TestScoreboardManager;

import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

public class TestTrial extends TrialImpl {
    private static final Logger LOGGER = Logger.getLogger(TestTrial.class.getName());

    public TestTrial() {
        super(LOGGER, Map.of("spawnpoints.lobby", new BlockCoordinate("test", 0, 0, 0, 0, 0, 0, null), "players.maximumSurvivors", 4), false, new TestScoreboardManager());
        setLobbyManager(new TestLobbyManager());
        setVaultManager(new TestVaultManager());
    }

    public TestTrial(Map<String, Object> arenaConfiguration) {
        super(LOGGER, arenaConfiguration, false, new TestScoreboardManager());
    }

    @Override
    public void announce(Message message) {

    }

    @Override
    public void announce(String message) {

    }

    @Override
    public Optional<SkillCheck> createSkillCheck(Survivor survivor, SkillCheckReason reason, int goodSize, SkillCheckSpeedEnum speed) {
        return Optional.empty();
    }

    @Override
    protected void playSound(SoundSource soundSource) {

    }

    @Override
    protected PlayArena createArena() throws InvalidArenaException {
        return new TestArena(LOGGER, getSurvivors().size());
    }

    @Override
    protected void finishStartArena() {

    }

    @Override
    protected void handleAddSpectator(Survivor survivor) {

    }

    @Override
    protected void announcePoints() {

    }

    @Override
    protected void showEndgameCollapse() {

    }

    @Override
    protected void setGameBaseInventory(DbmPlayerImpl dbmPlayerImpl) {

    }

    @Override
    protected void setLobbyInventory(DbmPlayerImpl dbmPlayerImpl) {

    }

    @Override
    public void updateObjectivesDisplay() {

    }

    @Override
    protected void updateMenus() {

    }

    @Override
    protected void updatePerkItems() {

    }

    @Override
    protected void cleanUp() {

    }

    @Override
    protected int getMinimumSurvivorAmount() {
        return 0;
    }

    private class TestLobbyManager extends LobbyManager {

        @Override
        protected Toggleable createTimer() {
            return createToggleableTimer(0, 20);
        }
    }

    private class TestVaultManager extends VaultManager {
        public TestVaultManager() {
            super();
        }

        @Override
        protected void displayBlock(BlockCoordinate blockCoordinate) {

        }
    }
}
