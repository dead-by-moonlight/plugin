package dev.gyongyosi.dbm.api.game.player;

import dev.gyongyosi.dbm.api.game.Aura;
import dev.gyongyosi.dbm.api.game.Game;
import dev.gyongyosi.dbm.api.game.menu.MenuManager;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffectCore;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.api.message.Message;
import dev.gyongyosi.dbm.api.message.MessageBuilder;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface DbmPlayer {
    UUID getId();

    String getDisplayName();

    Game getGame();

    Aura getAura();

    Set<Perk<PerkCore>> getPerks();
    <T extends PerkCore> Optional<Perk<T>> getPerkOfType(Class<T> perkClass);

    Set<StatusEffect<StatusEffectCore>> getStatusEffects();
    <T extends StatusEffectCore> Optional<StatusEffect<T>> getStatusEffectOfType(Class<T> statusEffectClass);

    MenuManager getMenuManager();

    Position getLocation();

    boolean teleport(Position position);

    void addPoints(PointCategoryEnum pointCategory, double amount, String reason, boolean instantlySay);

    void sendMessage(Message... messages);

    void sendTitle(Message title, Message subtitle, int fadeIn, int stay, int fadeOut);

    default void sendMessage(String text) {
        sendMessage(new MessageBuilder().setMessage(text).toMessage());
    }

    default void sendTitle(String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        sendTitle(new MessageBuilder().setMessage(title).toMessage(), new MessageBuilder().setMessage(subtitle).toMessage(), fadeIn, stay, fadeOut);
    }


}
