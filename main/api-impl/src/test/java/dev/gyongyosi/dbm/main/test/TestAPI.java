package dev.gyongyosi.dbm.main.test;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.config.ComponentOwnerBuilder;
import dev.gyongyosi.dbm.api.config.GameComponentConfig;
import dev.gyongyosi.dbm.api.config.ItemConfig;
import dev.gyongyosi.dbm.api.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.api.game.item.ItemCore;
import dev.gyongyosi.dbm.api.game.item.RarityEnum;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;
import dev.gyongyosi.dbm.main.EventListenerManager;
import dev.gyongyosi.dbm.main.SingleThreadApiInstance;
import dev.gyongyosi.dbm.main.language.LanguageManagerImpl;
import dev.gyongyosi.dbm.main.test.gamecomponent.TestGameComponentCore;
import dev.gyongyosi.dbm.main.test.item.TestItemCoreOne;

import java.util.List;
import java.util.Locale;
import java.util.logging.Logger;

public class TestAPI {

    private static boolean initialized = false;

    private static final Logger LOGGER = Logger.getLogger(TestAPI.class.getName());

    private static final List<Class<? extends ItemCore>> ITEM_CORES = List.of(TestItemCoreOne.class);
    private static final List<Class<? extends GameComponentCore>> GAME_COMPONENT_CORES = List.of(TestGameComponentCore.class);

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
        try {
            var f = DeadByMoonlightApi.class.getDeclaredField("apiInstance");
            f.setAccessible(true);
            f.set(null, new SingleThreadApiInstance(null));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        var owner = new ComponentOwnerBuilder(LOGGER).setConfig(ItemConfig.class, items).setConfig(GameComponentConfig.class, gameComponents).build();
        DeadByMoonlightApi.getApiInstance().registerComponentOwner(owner);
        EventListenerManager.initializeEventListeners(LOGGER, (SingleThreadApiInstance)DeadByMoonlightApi.getApiInstance());
    }
}
