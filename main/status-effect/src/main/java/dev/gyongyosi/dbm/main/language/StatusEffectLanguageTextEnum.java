package dev.gyongyosi.dbm.main.language;

import dev.gyongyosi.dbm.api.language.LanguageRecord;

public enum StatusEffectLanguageTextEnum implements LanguageRecord {
    STATUS_EFFECT_NOTIFICATION_ON("statuseffects.notification.on", "%s is active!"),
    STATUS_EFFECT_NOTIFICATION_OFF("statuseffects.notification.off", "%s is no longer active!"),

    //#region Broken
    STATUS_EFFECTS_BROKEN_DISPLAY_NAME("statuseffects.broken.displayName", "Broken"),
    STATUS_EFFECTS_BROKEN_DESCRIPTION("statuseffects.broken.description", """
            §fSurvivors suffering from §eBroken §fcan
            §fno longer be healed past the §eInjured State§f,
            §fneither by themselves, other Survivors,
            §fnor any Healing effects."""),
    STATUS_EFFECTS_BROKEN_NOTIFICATION_ON("statuseffects.broken.notification.on", "§cYou are heavily wounded. You have become Broken!"),
    STATUS_EFFECTS_BROKEN_NOTIFICATION_OFF("statuseffects.broken.notification.off", "§aThe heavy wounds can be healed now. You are no longer Broken!"),
    STATUS_EFFECTS_BROKEN_HEALER_MESSAGE("statuseffects.broken.healerMessage", "§cThis Survivor is Broken. You cannot heal them!"),
    STATUS_EFFECTS_BROKEN_ANNOUNCEMENT_ON("statuseffects.broken.announcement.on", "%s has become Broken!"),
    STATUS_EFFECTS_BROKEN_ANNOUNCEMENT_OFF("statuseffects.broken.announcement.off", "%s is no longer Broken!"),
    //#endregion

    //#region Endurance
    STATUS_EFFECTS_ENDURANCE_DISPLAY_NAME("statuseffects.endurance.displayName", "Endurance"),
    STATUS_EFFECTS_ENDURANCE_DESCRIPTION("statuseffects.endurance.description", """
            §fSurvivors benefitting from §eEndurance §fcan
            §fresist damage from the Killer. §eEndurance
            §fis cancelled prematurely if the protected
            §fSurvivor performs a §eConspicuous Action§f.
            §fIt also cannot protect a Survivor in the
            §eDeep Wound State§f."""),
    STATUS_EFFECTS_ENDURANCE_NOTIFICATION_ON("statuseffects.endurance.notification.on", "§aYou feel like you could take a hit. You have Endurance!"),
    STATUS_EFFECTS_ENDURANCE_NOTIFICATION_OFF("statuseffects.endurance.notification.off", "§cYou have lost your Endurance!"),
    STATUS_EFFECTS_ENDURANCE_KILLER_MESSAGE("statuseffects.endurance.killerMessage", "§eYou have successfully hit the Survivor, however they had Endurance."),
    //#endregion

    //#region Exhausted
    STATUS_EFFECTS_EXHAUSTED_DISPLAY_NAME("statuseffects.exhausted.displayName", "Exhausted"),
    STATUS_EFFECTS_EXHAUSTED_DESCRIPTION("statuseffects.exhausted.description", """
            §fSurvivors suffering from §eExhausted §fare
            §funable to use any of the numerous
            §fExhaustion Perks, with §eExhausted §facting
            §fas a universal cool-down.
            
            §f§eExhaustion §frecovers whenever the affected
            §fSurvivor is §enot §frunning, and pauses if they run."""),
    STATUS_EFFECTS_EXHAUSTED_NOTIFICATION_ON("statuseffects.exhausted.notification.on", "§cYou are out of breath! You are Exhausted!"),
    STATUS_EFFECTS_EXHAUSTED_NOTIFICATION_OFF("statuseffects.exhausted.notification.off", "§aYou have regained enough stamina. You are no longer Exhausted!"),
    //#endregion

    //#region Exposed
    STATUS_EFFECTS_EXPOSED_DISPLAY_NAME("statuseffects.exposed.displayName", "Exposed"),
    STATUS_EFFECTS_EXPOSED_DESCRIPTION("statuseffects.exposed.description", """
            §fSurvivors suffering from §eExposed
            §fare extremely vulnerable to a
            §fKiller's Basic Attack, putting them
            §finto the Dying State with a §esingle hit§f."""),
    STATUS_EFFECTS_EXPOSED_NOTIFICATION_ON("statuseffects.exposed.notification.on", "§cYou feel a terrible attack incoming, you have become Exposed!"),
    STATUS_EFFECTS_EXPOSED_NOTIFICATION_OFF("statuseffects.exposed.notification.off", "§aYou feel safer now, you are no longer Exposed!"),
    //#endregion

    //#region Haemorrhage
    STATUS_EFFECTS_HAEMORRHAGE_DISPLAY_NAME("statuseffects.haemorrhage.displayName", "Haemorrhage"),
    STATUS_EFFECTS_HAEMORRHAGE_DESCRIPTION("statuseffects.haemorrhage.description", """
            §eHaemorrhage §fcauses Survivors
            §fto be easier to track, and to
            §flose any partial Healing progress
            §fat a rate of §e-7%/s§f, if not healed fully."""),
    STATUS_EFFECTS_HAEMORRHAGE_NOTIFICATION_ON("statuseffects.haemorrhage.notification.on", "§cYou are bleeding profusely. You are now haemorrhaging!"),
    STATUS_EFFECTS_HAEMORRHAGE_NOTIFICATION_OFF("statuseffects.haemorrhage.notification.off", "§aThe bleeding has calmed down. You are no longer haemorrhaging!"),
    //#endregion

    //#region Mangled
    STATUS_EFFECTS_MANGLED_DISPLAY_NAME("statuseffects.mangled.displayName", "Mangled"),
    STATUS_EFFECTS_MANGLED_DESCRIPTION("statuseffects.mangled.description", """
            §fThe effect causes an increase to the
            §faffected Survivor's Healing time by
            §freducing the Healing speed on them by
            §e20%§f, both when healing themselves
            §for when being healed by other Survivors."""),
    STATUS_EFFECTS_MANGLED_NOTIFICATION_ON("statuseffects.mangled.notification.on", "§cYou've suffered serious damage. You are Mangled!"),
    STATUS_EFFECTS_MANGLED_NOTIFICATION_OFF("statuseffects.mangled.notification.off", "§aThe serious damage seems to have healed. You are no longer Mangled!"),
    //#endregion

    //#region Streetwise
    STATUS_EFFECTS_STREETWISE_DISPLAY_NAME("statuseffects.streetwise.displayName", "Streetwise"),
    STATUS_EFFECTS_STREETWISE_DESCRIPTION("statuseffects.streetwise.description", """
            §fThe Status Effect of §eStreetwise Perk§f.
            
            §o"You are doing it wrong! Let me show
            §oyou how it is done." — Nea Karlsson"""),
    STATUS_EFFECTS_STREETWISE_NOTIFICATION_ON("statuseffects.streetwise.notification.on", "§aYou seem to be able to use Items more efficiently. Streetwise is active!"),
    STATUS_EFFECTS_STREETWISE_NOTIFICATION_OFF("statuseffects.streetwise.notification.off", "§cYou no longer use Items more efficiently. Streetwise is no longer active!"),
    //#endregion

    //#region Undetectable
    STATUS_EFFECTS_UNDETECTABLE_DISPLAY_NAME("statuseffects.undetectable.displayName", "Undetectable"),
    STATUS_EFFECTS_UNDETECTABLE_DESCRIPTION("statuseffects.undetectable.description", """
            §fKillers benefitting from §eUndetectable
            §fare granted several §estealth §fabilities
            §fand generally shielded from the
            §eAura-reading abilities §fof Survivors."""),
    STATUS_EFFECTS_UNDETECTABLE_NOTIFICATION_ON("statuseffects.undetectable.notification.on", "§aYou have become Undetectable!"),
    STATUS_EFFECTS_UNDETECTABLE_NOTIFICATION_OFF("statuseffects.undetectable.notification.off", "§cYou are no longer Undetectable!"),
    //#endregion
    ;

    private final String path;
    private final String defaultText;

    StatusEffectLanguageTextEnum(String path, String defaultText) {
        this.path = path;
        this.defaultText = defaultText;
    }

    @Override
    public final String getPath() {
        return path;
    }

    @Override
    public final String getDefaultText() {
        return defaultText;
    }


    @Override
    public String toString() {
        return getPath() + " - " + getDefaultText();
    }
}
