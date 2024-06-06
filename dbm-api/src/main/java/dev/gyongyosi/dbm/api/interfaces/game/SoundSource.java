package dev.gyongyosi.dbm.api.interfaces.game;

import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.util.Position;
import dev.gyongyosi.dbm.api.util.SoundEffectTypeEnum;

import java.util.List;

public interface SoundSource {
    SoundEffectTypeEnum getType();

    List<DbmPlayer> getAudibleFor();

    Position getPosition();

    double getRange();

    double getMaxVolume();

    double getVolume();

    void setVolume(double volume);

    long getInterval();

    void on();

    boolean isOn();

    void off();
}
