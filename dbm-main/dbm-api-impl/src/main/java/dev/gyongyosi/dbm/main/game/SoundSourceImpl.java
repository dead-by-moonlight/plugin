package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.interfaces.game.SoundSource;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.util.Position;
import dev.gyongyosi.dbm.api.util.SoundEffectTypeEnum;

import java.util.Collections;
import java.util.List;

public class SoundSourceImpl implements SoundSource {
    private final SoundEffectTypeEnum type;
    private final List<DbmPlayer> audibleFor;
    private final Position position;
    private final double range;
    private final double maxVolume;
    private final long interval;
    private double volume;
    private boolean isOn = false;
    private long currInterval = 0;

    protected SoundSourceImpl(SoundEffectTypeEnum type, List<DbmPlayer> audibleFor, Position position, double range, double maxVolume, long interval) {
        this.type = type;
        this.audibleFor = audibleFor;
        this.position = position;
        this.range = range;
        this.maxVolume = maxVolume;
        this.volume = maxVolume;
        this.interval = interval;
    }

    @Override
    public SoundEffectTypeEnum getType() {
        return type;
    }

    @Override
    public List<DbmPlayer> getAudibleFor() {
        return Collections.unmodifiableList(audibleFor);
    }

    @Override
    public Position getPosition() {
        return position;
    }

    @Override
    public double getRange() {
        return range;
    }

    @Override
    public double getMaxVolume() {
        return maxVolume;
    }

    @Override
    public double getVolume() {
        return volume;
    }

    @Override
    public void setVolume(double volume) {
        this.volume = Math.max(0, Math.min(maxVolume, volume));
    }

    @Override
    public long getInterval() {
        return interval;
    }

    public long getCurrInterval() {
        return currInterval;
    }

    public boolean tick() {
        if (++currInterval >= interval) {
            currInterval = 0;
            if (interval == 0)
                off();
            return true;
        }
        return false;
    }

    @Override
    public void on() {
        isOn = true;
    }

    @Override
    public boolean isOn() {
        return isOn;
    }

    @Override
    public void off() {
        isOn = false;
    }
}
