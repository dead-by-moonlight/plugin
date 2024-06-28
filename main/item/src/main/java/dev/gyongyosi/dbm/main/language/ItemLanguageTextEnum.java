package dev.gyongyosi.dbm.main.language;

import dev.gyongyosi.dbm.api.language.LanguageRecord;

public enum ItemLanguageTextEnum implements LanguageRecord {
    //#region Toolbox
    TOOLBOX_DISPLAY_NAME("items.toolbox.displayName", "Toolbox"),
    TOOLBOX_DESCRIPTION("items.toolbox.description", "A portable container equipped with various tools essential for performing repairs."),

    //#region Rarities
    TOOLBOX_COMMON_NAME("items.toolbox.common.name", "§r§6Worn-Out Tools"),
    TOOLBOX_COMMON_DESCRIPTION("items.toolbox.common.description", """
            §fA metal box containing out of condition
            §ftools that could break at any moment.
            §fEven without training, can be used to repair
            §for break various mechanical components.
                        
            §eIncreases Generator repair speed."""),

    TOOLBOX_UNCOMMON_NAME("items.toolbox.uncommon.name", "§r§eToolbox"),
    TOOLBOX_UNCOMMON_DESCRIPTION("items.toolbox.uncommon.description", """
            §fA metal box containing a set of basic tools.
            §fEven without training, can be used to repair
            §for break various mechanical components.
                        
            §eIncreases Generator repair speed."""),

    TOOLBOX_RARE_NAME("items.toolbox.rare.name", "§r§2Mechanic's Toolbox"),
    TOOLBOX_RARE_DESCRIPTION("items.toolbox.rare.description", """
            §fA metal box with specialised mechanics tools.
            §fEven without training, can be used to repair
            §for break various mechanical components.
                        
            §eIncreases Generator repair speed."""),

    TOOLBOX_VERY_RARE_NAME("items.toolbox.very_rare.name", "§r§5Engineer's Toolbox"),
    TOOLBOX_VERY_RARE_DESCRIPTION("items.toolbox.very_rare.description", """
            §fA metal box with highly specialised
            §ftools meant for engineering.
            §fMost of the tools can be used by
            §fneophytes to make quick repairs or
            §fbreak various mechanical components.
                        
            §eIncreases Generator repair speed."""),

    TOOLBOX_ULTRA_RARE_NAME("items.toolbox.ultra_rare.name", "§r§cMathieu's Toolbox"),
    TOOLBOX_ULTRA_RARE_DESCRIPTION("items.toolbox.ultra_rare.description", """
            §fA metal box containing everything
            §fyou need to do a pretty good job.
                        
            §eIncreases Generator repair speed."""),
    //#endregion
    //#endregion

    //#region Medkit
    MEDKIT_DISPLAY_NAME("items.medkit.displayName", "Medkit"),
    MEDKIT_DESCRIPTION("items.medkit.description", "A portable collection of medical supplies used for emergency treatment of injuries."),

    //#region Rarities
    MEDKIT_COMMON_NAME("items.medkit.common.name", "§r§6Camping Aid Kit"),
    MEDKIT_COMMON_DESCRIPTION("items.medkit.common.description", """
            §fA rudimentary First Aid Kit which
            §fcan save lives in emergencies,
            §feven if it's lacking some of its supplies.
                        
            §eUnlocks Self-Heal and gives speed bonus
            §ewhen healing your Allies."""),

    MEDKIT_UNCOMMON_NAME("items.medkit.uncommon.name", "§r§eFirst Aid Kit"),
    MEDKIT_UNCOMMON_DESCRIPTION("items.medkit.uncommon.description", """
            §fA standard First Aid Kit with
            §fall the necessary equipment for
            §ftreating common to more serious injuries.
                        
            §eUnlocks Self-Heal and gives speed bonus
            §ewhen healing your Allies."""),

    MEDKIT_RARE_NAME("items.medkit.rare.name", "§r§2Emergency Med-Kit"),
    MEDKIT_RARE_DESCRIPTION("items.medkit.rare.description", """
            §fA sturdy and well organised Med-Kit
            §fequipped with top condition
            §femergency supplies.
                        
            §eUnlocks Self-Heal and gives speed bonus
            §ewhen healing your Allies."""),

    MEDKIT_VERY_RARE_NAME("items.medkit.very_rare.name", "§r§5Ranger Med-Kit"),
    MEDKIT_VERY_RARE_DESCRIPTION("items.medkit.very_rare.description", """
            §fA large metal box containing medical supplies
            §faimed at emergency frescues in hard to reach,
            §foften isolated locations.
                        
            §eUnlocks Self-Heal and gives speed bonus
            §ewhen healing your Allies."""),

    MEDKIT_ULTRA_RARE_NAME("items.medkit.ultra_rare.name", "§r§cClaudette's Med-Kit"),
    MEDKIT_ULTRA_RARE_DESCRIPTION("items.medkit.ultra_rare.description", """
            §fThe med-kit of a well-known botanist
            §ffilled with useful supplies.
                        
            §eUnlocks Self-Heal and gives speed bonus
            §ewhen healing your Allies."""),
    //#endregion
    //#endregion
    ;

    private final String path;
    private final String defaultText;

    ItemLanguageTextEnum(String path, String defaultText) {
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
