package dev.gyongyosi.dbm.api.game.statuseffect;

import dev.gyongyosi.dbm.api.Component;
import dev.gyongyosi.dbm.api.config.StatusEffectConfig;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;

public interface StatusEffect<T extends StatusEffectCore> extends Component {
    T getCore();

    DbmPlayer getDbmPlayer();

    StatusEffectConfig getConfig();

    void on(long delay);
    void off();
    boolean isActive();
}
