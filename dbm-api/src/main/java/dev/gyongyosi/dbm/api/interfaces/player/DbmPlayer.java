package dev.gyongyosi.dbm.api.interfaces.player;

import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.perk.Perk;
import dev.gyongyosi.dbm.api.util.Message;
import dev.gyongyosi.dbm.api.util.MessageBuilder;
import dev.gyongyosi.dbm.api.util.PointCategoryEnum;
import dev.gyongyosi.dbm.api.util.Position;

import java.util.Set;
import java.util.UUID;

public interface DbmPlayer {
    UUID getId();
    String getDisplayName();
    Game getGame();
    Aura getAura();
    Set<Perk> getPerks();
    Set<StatusEffect> getStatusEffects();
    void sendMessage(Message... message);

    Position getLocation();
    void addPoints(PointCategoryEnum pointCategory, double amount, String reason, boolean instantlySay);

    default void sendMessage(String text) {
        sendMessage(new MessageBuilder().setMessage(text).toMessage());
    }

    boolean teleport(Position position);

}
