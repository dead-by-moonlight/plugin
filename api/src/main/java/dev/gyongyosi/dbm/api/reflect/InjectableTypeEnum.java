package dev.gyongyosi.dbm.api.reflect;

import java.util.EnumSet;
import java.util.Set;

public enum InjectableTypeEnum {
    LOGGER(EnumSet.of(ComponentTypeEnum.GAME_COMPONENT, ComponentTypeEnum.WORLD_OBJECT, ComponentTypeEnum.PERK, ComponentTypeEnum.ITEM, ComponentTypeEnum.STATUS_EFFECT)),
    GAME(EnumSet.of(ComponentTypeEnum.GAME_COMPONENT, ComponentTypeEnum.WORLD_OBJECT, ComponentTypeEnum.PERK, ComponentTypeEnum.ITEM, ComponentTypeEnum.STATUS_EFFECT)),
    DBM_PLAYER(EnumSet.of(ComponentTypeEnum.PERK, ComponentTypeEnum.STATUS_EFFECT)),
    ITEM(EnumSet.of(ComponentTypeEnum.ITEM)),
    PERK(EnumSet.of(ComponentTypeEnum.PERK)),
    STATUS_EFFECT(EnumSet.of(ComponentTypeEnum.STATUS_EFFECT)),
    WORLD_OBJECT(EnumSet.of(ComponentTypeEnum.WORLD_OBJECT))

    ;

    private final Set<ComponentTypeEnum> injectable;

    InjectableTypeEnum(Set<ComponentTypeEnum> injectable) {
        this.injectable = injectable;
    }

    public Set<ComponentTypeEnum> getInjectable() {
        return injectable;
    }
}
