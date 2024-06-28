package dev.gyongyosi.dbm.api.game.sound;

import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.location.Position;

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
