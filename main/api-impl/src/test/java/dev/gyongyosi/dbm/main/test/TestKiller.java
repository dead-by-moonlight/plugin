package dev.gyongyosi.dbm.main.test;

import dev.gyongyosi.dbm.api.game.Game;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.api.message.Message;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;

import java.util.UUID;
import java.util.logging.Logger;

public class TestKiller extends KillerImpl {
    private static final Logger LOGGER = Logger.getLogger(TestKiller.class.getName());
    private static long globalId = 0;
    private final long id = globalId++;

    public TestKiller(UUID uuid, Game game) {
        super(LOGGER, uuid, game);
        setMenuManager(new TestMenuManager(this));
    }

    @Override
    public String getDisplayName() {
        return "Killer_" + id;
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
    protected void sendTle(Message title, Message subtitle, int fadeIn, int stay, int fadeOut) {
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
    protected void setLunging(boolean value) {

    }

    @Override
    public void stun(int duration) {

    }

    @Override
    protected void stunRemovePassenger() {

    }

    @Override
    protected void showStunEffect(int duration) {

    }

    @Override
    protected void alertEffectTick(Toggleable toggleable, Position position) {

    }

    @Override
    protected void showAttackEffect(int duration) {

    }

    @Override
    protected void setSurvivorOnKiller(SurvivorImpl survivorImpl) {

    }

    @Override
    protected void dropSurvivor() {

    }

    @Override
    protected void updatePerkItems() {

    }

    @Override
    public void updateBars() {

    }
}
