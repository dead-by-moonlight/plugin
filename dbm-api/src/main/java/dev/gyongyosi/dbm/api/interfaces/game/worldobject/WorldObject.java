package dev.gyongyosi.dbm.api.interfaces.game.worldobject;

import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.interfaces.game.Aura;
import dev.gyongyosi.dbm.api.interfaces.game.menu.Menu;
import dev.gyongyosi.dbm.api.interfaces.game.menu.MenuProcess;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

import java.util.Map;

public interface WorldObject<T extends WorldObjectCore> extends Interactable {

    T getCore();

    WorldObjectConfig getConfig();

    BlockCoordinate getBlockCoordinate();

    Aura getAura();

    Map<String, Object> getGlobalConfigMap();

    Map<String, Object> getObjectConfigMap();

    Menu createMenu(int size, String title);
    MenuProcess createMenuProcess(Menu menu);
}
