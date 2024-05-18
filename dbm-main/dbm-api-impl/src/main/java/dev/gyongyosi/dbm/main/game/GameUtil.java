package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.util.HealthStateEnum;

public class GameUtil {
    private GameUtil() {

    }

    public static boolean canHatchAppear(Game game) {
        int repairAmount = (int)game.getArena().getWorldObjectsOfType(Generator.class).stream()
                .findFirst()
                .orElseThrow().getGlobalConfigMap().get("repairAmount");
        long completedGens = game.getArena().getWorldObjectsOfType(Generator.class).stream()
                .map(WorldObject::getCore)
                .filter(Generator::isDone).count();
        long gensToDo = repairAmount - completedGens;
        return game.getInProgress()
                && ((gensToDo <= game.getSurvivorsWithState(HealthStateEnum.HEALTHY, HealthStateEnum.INJURED, HealthStateEnum.DOWNED, HealthStateEnum.ESCAPED, HealthStateEnum.ON_HOOK, HealthStateEnum.ON_KILLER).size() - gensToDo)
                || game.getSurvivorsWithState(HealthStateEnum.HEALTHY, HealthStateEnum.INJURED, HealthStateEnum.DOWNED, HealthStateEnum.ON_HOOK, HealthStateEnum.ON_KILLER).size() <= 1);
    }
}
