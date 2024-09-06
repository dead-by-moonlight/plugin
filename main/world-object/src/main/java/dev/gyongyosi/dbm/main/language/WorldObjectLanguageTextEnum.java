package dev.gyongyosi.dbm.main.language;

import dev.gyongyosi.dbm.api.language.LanguageRecord;

public enum WorldObjectLanguageTextEnum implements LanguageRecord {
    //#region Generator
    GENERATOR_DISPLAY_NAME("worldobjects.generator.displayName", "Generator"),
    GENERATOR_DESCRIPTION("worldobjects.generator.description", "Survivors must repair a set amount of this in order to escape."),
    GENERATOR_BLOCKED("worldobjects.generator.blocked", "§eThis Generator has been blocked by the Entity."),
    GENERATOR_COMPLETED_ANNOUNCEMENT("worldobjects.generator.completedAnnouncement", "§cA Generator has been completed!"),
    GENERATOR_COMPLETED("worldobjects.generator.completed", "§eThis Generator is already up and running."),
    GENERATOR_FULL("worldobjects.generator.full", "§eYour Allies leave no space for you. You can't help them."),
    GENERATOR_KICK("worldobjects.generator.kick", "Kicking Generator"),
    GENERATOR_POWERED("worldobjects.generator.powered", "§eYou don't need to repair Generators anymore. Find the Exit Gates and escape!"),
    GENERATOR_REGRESS("worldobjects.generator.regress", "§eThis Generator is already regressing."),
    GENERATOR_NO_PROGRESS("worldobjects.generator.noProgress", "§eThis Generator hasn't been touched yet."),
    GENERATOR_FAIL("worldobjects.generator.fail", "§e%s failed a Skill Check! This Generator lost some progress and will be blocked for 3 seconds."),
    //#endregion

    //#region Chest
    CHEST_DISPLAY_NAME("worldobjects.chest.displayName", "Chest"),
    CHEST_DESCRIPTION("worldobjects.chest.description", "Supplies Survivors with more or less useful Items."),
    //#endregion

    //#region Totem
    TOTEM_DISPLAY_NAME("worldobjects.totem.displayName", "Totem"),
    TOTEM_DESCRIPTION("worldobjects.totem.description", "Depending on the Players' Perks, may provide strong powers as long as the Totem is active."),
    TOTEM_CLEANSE_TITLE("worldobjects.totem.title.cleanse", "Cleansing Totem"),
    TOTEM_BLESS_TITLE("worldobjects.totem.title.bless", "Blessing Totem"),
    TOTEM_SNUFF_TITLE("worldobjects.totem.title.snuff", "Snuffing Totem"),
    //#endregion

    //#region Hatch
    HATCH_DISPLAY_NAME("worldobjects.hatch.displayName", "Hatch"),
    HATCH_DESCRIPTION("worldobjects.hatch.description", "Another way of escaping from the Trial."),
    HATCH_OPEN("worldobjects.hatch.open", "The Hatch is open!"),
    HATCH_CLOSED("worldobjects.hatch.closed", "The Hatch is closed!"),
    //#endregion
    ;

    private final String path;
    private final String defaultText;

    WorldObjectLanguageTextEnum(String path, String defaultText) {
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
