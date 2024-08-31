package dev.gyongyosi.dbm.main.game.statuseffect;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.config.StatusEffectConfig;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffectCore;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.main.ComponentImpl;
import dev.gyongyosi.dbm.main.event.player.both.StatusEffectEventImpl;
import dev.gyongyosi.dbm.main.event.player.both.modifiableevent.GetStatusEffectLengthImpl;
import dev.gyongyosi.dbm.main.reflect.ReflectionHelper;

public class StatusEffectImpl<T extends StatusEffectCore> extends ComponentImpl implements StatusEffect<T> {
    private final T core;
    private DbmPlayer dbmPlayer;
    private Toggleable toggleable;
    private boolean offBecauseTurnedOn = false;
    private Toggleable canDecreaseChecker = null;
    private long delay = 0;

    public StatusEffectImpl(Class<T> clazz) {
        super(ApiHolder.getApi().getExtensionOf(clazz).orElseThrow(), ApiHolder.getApi().getConfigOfCore(clazz).orElseThrow());
        this.core = ReflectionHelper.instantiateCore(clazz);
    }

    @Override
    public T getCore() {
        return core;
    }

    @Override
    public DbmPlayer getDbmPlayer() {
        return dbmPlayer;
    }

    public void setDbmPlayer(DbmPlayer dbmPlayer) {
        this.dbmPlayer = dbmPlayer;
    }

    @Override
    public StatusEffectConfig getConfig() {
        return (StatusEffectConfig) super.getConfig();
    }

    @Override
    public void on(long delay) {
        if (delay <= 0)
            throw new IllegalArgumentException("Delay must be positive");

        GetStatusEffectLengthImpl e = new GetStatusEffectLengthImpl(dbmPlayer, (double) delay, this);
        dbmPlayer.getTrial().runEvent(e);
        delay = Math.round(e.calculateResult());

        if (this.delay > delay)
            return;
        if (canDecreaseChecker == null) {
            canDecreaseChecker = dbmPlayer.getTrial().createToggleableTimer(0, 1);
            canDecreaseChecker.addRunnable(ToggleableEventTypeEnum.TICK, this::canDecreaseTick);
            canDecreaseChecker.on();
        }
        if (toggleable == null) {
            var optOnMsg = LanguageManager.getInstance().getString(getConfig().getConfigName() + ".notification.on");
            String msg = optOnMsg.orElseGet(() -> LanguageManager.getInstance().getString("statuseffects.notification.on", "%s is active!", getDisplayName()));
            dbmPlayer.sendMessage(msg);
            core.turnedOn(delay);
        } else {
            offBecauseTurnedOn = true;
            toggleable.off();
            offBecauseTurnedOn = false;
        }
        toggleable = dbmPlayer.getTrial().createToggleable(delay);
        toggleable.addRunnable(ToggleableEventTypeEnum.OFF, this::onOff);
        toggleable.on();
        this.delay = delay;
        dbmPlayer.getTrial().runEvent(new StatusEffectEventImpl(dbmPlayer, this, true));
    }

    private void canDecreaseTick() {
        if (delay > 0) {
            if (!core.canDecreaseTime())
                on(delay);
            else
                delay--;
        }
    }

    @Override
    public void off() {
        if (toggleable != null && toggleable.isOn()) {
            delay = 0;
            toggleable.off();
            dbmPlayer.getTrial().runEvent(new StatusEffectEventImpl(dbmPlayer, this, false));
        }
    }

    private void onOff() {
        if (!offBecauseTurnedOn) {
            var optOffMsg = LanguageManager.getInstance().getString(getConfig().getConfigName() + ".notification.off");
            String msg = optOffMsg.orElseGet(() -> LanguageManager.getInstance().getString("statuseffects.notification.off", "%s is no longer active!", getDisplayName()));
            dbmPlayer.sendMessage(msg);
            toggleable = null;
            core.turnedOff();
        }
    }

    @Override
    public boolean isActive() {
        return toggleable != null && toggleable.isOn();
    }
}
