package dev.gyongyosi.dbm.main.test;

import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheck;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.api.message.Message;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;

import java.util.UUID;
import java.util.logging.Logger;

public class TestSurvivor extends SurvivorImpl {
    private static final Logger LOGGER = Logger.getLogger(TestSurvivor.class.getName());
    private static long globalId = 0;
    private final long id = globalId++;
    private boolean isItemInHands = false;

    public TestSurvivor(UUID uuid, Trial trial) {
        super(LOGGER, uuid, trial, false);
        setMenuManager(new TestMenuManager(this));
        setHealth(new TestHealth(this));
    }

    @Override
    public String getDisplayName() {
        return "Survivor_" + id;
    }

    @Override
    protected void sendMsg(Message... messages) {
        StringBuilder msg = new StringBuilder();
        for (var m : messages) {
            msg.append(m.getText()).append(";");
        }
        LOGGER.info(getDisplayName() + " just received a message: " + msg);
    }

    @Override
    protected void sendTle(Message title, Message subtitle, int fadeIn, int stay, int fadeOut) throws ImplementationException {
        LOGGER.info(getDisplayName() + " just received a title: " + title + ";" + subtitle);
    }

    @Override
    public Position getLocation() {
        return null;
    }

    @Override
    public boolean teleport(Position position) {
        return false;
    }

    @Override
    public void setSpeedBoost(double v) {

    }

    @Override
    public boolean isItemInHands() {
        return isItemInHands;
    }

    public void setIsItemInHands(boolean isItemInHands) {
        this.isItemInHands = isItemInHands;
    }

    @Override
    public void setItemInInventory() {

    }

    @Override
    public void showSkillCheck(SkillCheck skillCheck) {

    }

    @Override
    protected boolean isHoldingItem() {
        return false;
    }

    @Override
    protected void updatePerkItems() {

    }

    @Override
    public void updateBars() {

    }
}
