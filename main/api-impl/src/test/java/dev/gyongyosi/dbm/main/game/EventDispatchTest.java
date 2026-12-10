package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.TrialStartTypeEnum;
import dev.gyongyosi.dbm.api.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffectCore;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.main.event.CancellableEventImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.main.reflect.ReflectionHelper;
import dev.gyongyosi.dbm.main.test.TestAPI;
import dev.gyongyosi.dbm.main.test.TestKiller;
import dev.gyongyosi.dbm.main.test.TestSurvivor;
import dev.gyongyosi.dbm.main.test.TestTrial;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class EventDispatchTest {

    @BeforeEach
    void setUp() {
        TestAPI.registerTestComponents();
    }

    @Test
    void ordersGroupsBeforeApplyingPriorityWithinEachGroup() {
        var trial = new TestTrial();
        joinSurvivor(trial);
        var killer = new TestKiller(UUID.randomUUID(), trial);
        equipDispatchPerk(killer);
        trial.joinGame(killer);
        trial.start(TrialStartTypeEnum.ADMIN);

        var event = new DispatchEvent(trial, false);
        trial.runEvent(event);

        assertEquals(List.of("game first", "game last", "survivor status", "survivor perk",
                "survivor observer", "killer status", "killer perk", "killer observer"), event.calls);
    }

    @Test
    void checksCancellationBetweenInstancesOfTheSameHandler() {
        var trial = new TestTrial();
        joinSurvivor(trial);
        joinSurvivor(trial);
        trial.start(TrialStartTypeEnum.ADMIN);

        var event = new DispatchEvent(trial, true);
        trial.runEvent(event);

        assertEquals(List.of("game first", "game last", "survivor status", "survivor status",
                "survivor perk", "survivor observer", "survivor observer"), event.calls);
    }

    private static void joinSurvivor(TrialImpl trial) {
        var survivor = new TestSurvivor(UUID.randomUUID(), trial);
        equipDispatchPerk(survivor);
        trial.joinGame(survivor);
    }

    @SuppressWarnings("unchecked")
    private static void equipDispatchPerk(DbmPlayerImpl player) {
        Perk<?> perk = ReflectionHelper.createPerk(DispatchPerk.class, player);
        player.addPerk((Perk<PerkCore>) perk);
    }

    public static class DispatchEvent extends CancellableEventImpl {
        private final List<String> calls = new ArrayList<>();
        private final boolean cancelOnPerk;

        DispatchEvent(Trial trial, boolean cancelOnPerk) {
            super(trial);
            this.cancelOnPerk = cancelOnPerk;
        }
    }

    public static class DispatchGameComponent implements GameComponentCore {
        @EventHandler(priority = Integer.MAX_VALUE)
        public void first(DispatchEvent event) {
            event.calls.add("game first");
        }

        @EventHandler(priority = Integer.MIN_VALUE)
        public void last(DispatchEvent event) {
            event.calls.add("game last");
        }
    }

    public static class DispatchStatusEffect implements StatusEffectCore {
        @Inject
        private StatusEffect<DispatchStatusEffect> effect;

        @EventHandler(priority = Integer.MIN_VALUE)
        public void status(DispatchEvent event) {
            event.calls.add(roleOf(effect.getDbmPlayer()) + " status");
        }
    }

    public static class DispatchPerk implements PerkCore {
        @Inject
        private Perk<DispatchPerk> perk;

        @EventHandler(priority = Integer.MAX_VALUE)
        public void perk(DispatchEvent event) {
            event.calls.add(roleOf(perk.getDbmPlayer()) + " perk");
            if (event.cancelOnPerk) {
                event.setCancelled(true);
            }
        }

        @EventHandler(ignoreCancelled = true, priority = Integer.MIN_VALUE)
        public void observe(DispatchEvent event) {
            event.calls.add(roleOf(perk.getDbmPlayer()) + " observer");
        }
    }

    private static String roleOf(DbmPlayer owner) {
        return owner instanceof Survivor ? "survivor" : "killer";
    }
}
