package dev.gyongyosi.dbm.main.game.worldobject;

import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.player.Killer;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class Hatch implements dev.gyongyosi.dbm.api.interfaces.game.worldobject.Hatch {
    @Override
    public boolean isOpen() {
        return false;
    }

    @Override
    public int getClosedAmount() {
        return 0;
    }

    @Override
    public Set<Survivor> getSurvivors() {
        return null;
    }

    @Override
    public void setGlobalConfiguration(Map<String, Object> globalConfiguration) {

    }

    @Override
    public void setObjectConfiguration(Map<String, Object> objectConfiguration) {

    }

    @Override
    public boolean canInteract(DbmPlayer player) {
        if (player instanceof Killer)
            return isOpen();
        else if (player instanceof Survivor)
            return false;
        else
            throw new IllegalStateException("DbmPlayer is neither a Survivor nor a Killer.");
    }

    @Override
    public void startInteraction(DbmPlayer player) {

    }

    @Override
    public List<String> getArenaConfigurationErrorList(Map<String, Object> arenaConfiguration) {
        return null;
    }
}
