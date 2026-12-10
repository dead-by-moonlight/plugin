package dev.gyongyosi.dbm.main.test;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.config.GameComponentConfig;
import dev.gyongyosi.dbm.api.config.ItemConfig;
import dev.gyongyosi.dbm.api.config.PerkConfig;
import dev.gyongyosi.dbm.api.config.StatusEffectConfig;
import dev.gyongyosi.dbm.api.extension.ExtensionBuilder;
import dev.gyongyosi.dbm.api.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.api.game.item.ItemCore;
import dev.gyongyosi.dbm.api.game.item.RarityEnum;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.game.player.DbmPlayerTypeEnum;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;
import dev.gyongyosi.dbm.main.EventListenerManager;
import dev.gyongyosi.dbm.main.SingleThreadApi;
import dev.gyongyosi.dbm.main.game.EventDispatchTest.DispatchGameComponent;
import dev.gyongyosi.dbm.main.game.EventDispatchTest.DispatchPerk;
import dev.gyongyosi.dbm.main.game.EventDispatchTest.DispatchStatusEffect;
import dev.gyongyosi.dbm.main.language.LanguageManagerImpl;
import dev.gyongyosi.dbm.main.test.gamecomponent.TestGameComponentCore;
import dev.gyongyosi.dbm.main.test.item.TestItemCoreOne;
import dev.gyongyosi.dbm.main.test.perk.TestPerk;

import java.util.List;
import java.util.Locale;
import java.util.logging.Logger;

public class TestAPI {

    private static boolean initialized = false;

    private static final Logger LOGGER = Logger.getLogger(TestAPI.class.getName());

    private static final List<Class<? extends ItemCore>> ITEM_CORES = List.of(TestItemCoreOne.class);
    private static final List<Class<? extends GameComponentCore>> GAME_COMPONENT_CORES =
            List.of(TestGameComponentCore.class, DispatchGameComponent.class);
    private static final List<Class<? extends PerkCore>> PERK_CORES = List.of(TestPerk.class, DispatchPerk.class);

    private TestAPI() {
    }

    public static void registerTestComponents() {
        if (initialized) return;
        LanguageManagerImpl.setPrimary(Locale.ENGLISH);
        LanguageManagerImpl.setSecondary(Locale.ENGLISH);
        initialized = true;
        var items = new NestedLinkedHashMap();
        for (var itemClass : ITEM_CORES) {
            var cName = itemClass.getSimpleName();
            items.put(cName + ".classpath", itemClass.getName());
            for (var r : RarityEnum.values()) {
                items.put(cName + ".rarity." + r.toString() + ".durability", 100);
            }
        }
        var gameComponents = new NestedLinkedHashMap();
        for (var componentClass : GAME_COMPONENT_CORES) {
            var cName = componentClass.getSimpleName();
            gameComponents.put(cName + ".classpath", componentClass.getName());
        }
        var perks = new NestedLinkedHashMap();
        for (var perkClass : PERK_CORES) {
            var cName = perkClass.getSimpleName();
            perks.put(cName + ".classpath", perkClass.getName());
            perks.put(cName + ".playerTypes", List.of(DbmPlayerTypeEnum.KILLER, DbmPlayerTypeEnum.SURVIVOR));
        }
        var statusEffects = new NestedLinkedHashMap();
        statusEffects.put("dispatch.classpath", DispatchStatusEffect.class.getName());
        statusEffects.put("dispatch.playerTypes", List.of(DbmPlayerTypeEnum.KILLER, DbmPlayerTypeEnum.SURVIVOR));
        try {
            var f = ApiHolder.class.getDeclaredField("deadByMoonlightApi");
            f.setAccessible(true);
            f.set(null, new SingleThreadApi(null, new TestPerkCache()));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        var extension = new ExtensionBuilder(LOGGER)
                .setConfig(ItemConfig.class, items)
                .setConfig(GameComponentConfig.class, gameComponents)
                .setConfig(PerkConfig.class, perks)
                .setConfig(StatusEffectConfig.class, statusEffects)
                .build();
        ApiHolder.getApi().registerExtension(extension);
        EventListenerManager.initializeEventListeners(LOGGER, (SingleThreadApi)ApiHolder.getApi());
    }
}
