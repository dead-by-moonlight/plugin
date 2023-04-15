package dev.gyongyosi.dbm.main.game.worldobject;

import dev.gyongyosi.dbm.api.interfaces.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.player.Killer;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class Totem implements dev.gyongyosi.dbm.api.interfaces.game.worldobject.Totem {
    @Override
    public boolean isHex() {
        return false;
    }

    @Override
    public boolean isCleansed() {
        return false;
    }

    @Override
    public void setHex(Perk perk) {

    }

    @Override
    public void setDull() {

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
            return false;
        else if (player instanceof Survivor s)
            return s.canInteract();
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
