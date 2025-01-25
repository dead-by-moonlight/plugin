package dev.gyongyosi.dbm.main.language;

import dev.gyongyosi.dbm.api.language.LanguageRecord;

public enum OnboardingLanguageTextEnum implements LanguageRecord {
    ONBOARDING_ADVISOR_MISSEDQUICKATTACK("core.onboarding.advisor.missedQuickAttack", "The Lunge Attack has bigger range. Before hitting a Survivor, press the right mouse button to start a Lunge Attack."),
    ONBOARDING_ADVISOR_MISSEDSKILLCHECK("core.onboarding.advisor.missedSkillCheck", "For a successful Skill Check, you must wait for the cursor (black wool) to be in either the Great Skill Check area (light green wool) or the Good Skill Check area (green wool), and then click the middle (red) wool."),
    ONBOARDING_ADVISOR_PREFIX("core.onboarding.advisor.prefix", "§e[§aAdvice§e]§f"),

    ONBOARDING_TIP_TIPS("core.onboarding.tip.tips", """
    If you can develop a Bukkit plugin, you can also add your own Perks (and other stuff) into DbM using its API.
    The Entity is an almighty malevolent being, travelling through the cosmos and slowly consuming worlds.
    Survivors can see how close they are to the Killer using the experience bar.
    Survivors can open Chests, which contain useful Items.
    There are many rarity levels for each Item, the rarer the Item, the more powerful it is.
    If a Survivor misses a Skill Check, the Killer usually receives a notification, showing them where the Survivor was.
    In the First Hook Stage, Survivors can attempt to unhook themselves, however this has a 4% chance of succeeding, and upon fail, the Survivor gets closer to death.
    Survivors cannot heal themselves. However, they can recover in the Dying State up to 95%, the last few percentages must be healed by another Survivor.
    A Medkit (in addition to faster healing) allows a Survivor to heal themselves.
    A Toolbox grants the Survivor faster Generator repair speed.
    Survivors can only be hooked maximum 3 times, the third hook always ends in the Survivor being sacrificed.
    When Survivors sprint, they leave behind Scratch Marks which the Killer can use to locate them.
    The Killer can kick Generators which will cause them to regress. A Generator will keep on regressing to 0 as long as it is not being repaired by a Survivor.
    Hex Perks are generally more powerful, but they are disabled for the rest of the Trial once their corresponding Hex Totem is cleansed.
    Boon Perks work with Boon Totems, which Survivors can create by right clicking a Totem. A Boon Perk user can cleanse Totems by left-clicking the Totem.
    Survivors can cleanse Totems by interacting with them.
    The Killer can snuff Boon Totems, which forces the Survivor to create a new Boon Totem.
    Boon Perks can be reactivated, unlike Hex Perks.
    If there is only one alive Survivor left, the Hatch will spawn, which the last Survivor can use to escape.
    The Killer can close the Hatch, which will power the Exit Gates.
    Once an Exit Gate is open or the Hatch is closed, the Endgame Collapse begins. Once the Endgame Collapse is over, every living Survivor is immediately sacrificed.
    The Endgame Collapse progresses slower if there are Dying or Hooked Survivors.
    The Haste Status Effect gives the player movement speed boost.
    The Undetectable Status Effect hides the Killer's Terror Radius, meaning the Survivor's experience bar stays at 0.
    A Survivor with the Broken Status Effect can only be healed up to the Injured State.
    If the Killer hits a Survivor who has the Endurance Status Effect, the Survivor goes into the Deep Wounds State instead of the Dying State.
    In the Deep Wound State, Survivors can sprint indefinitely, but if they stand still for too long without mending, they will pass out and go to the Dying State.
    Mending does not count as healing and as such, does not benefit from healing speed boosts.
    The Exhausted Status Effect acts like a common cooldown for specific Perks.
    Scratch Marks left by a Survivor with the Haemorrhage Status Effect are visible for longer. In addition, partial heal progress is lost over time for this Survivor.
    Survivors with the Mangled Status Effect are healed slower.
    Players, World Objects and Hooks all have Auras, which players can see under specific conditions.
    The Killer can see the Auras of uncompleted Generators.
    The Killer has two attack types in their arsenal: Quick Attack is a very short-range, short-cooldown type attack, while Lunge Attack is a very long-range, long-cooldown type attack.
    The Killer can initiate Lunge Attack with the right mouse button. During Lunge Attack, the Killer has increased movement speed.
    Survivors can stun the Killer by closing fence gates (dropping Pallets). If the Killer was carrying a Survivor while they were stunned, the Survivor escapes from the Killer's grasp!
    There is always one Survivor who is the Killer's Obsession (marked by a knife on the scoreboard). The Obsession is selected randomly at the beginning of the Trial, but can change via Perks.
    Survivors suffering from the Oblivious Status Effect cannot sense the Killer's Terror Radius.
    """),
    ONBOARDING_TIP_PREFIX("core.onboarding.tip.prefix", "§e[§aTip§e]§f"),
    ;

    private final String path;
    private final String defaultText;

    OnboardingLanguageTextEnum(String path, String defaultText) {
        this.path = path;
        this.defaultText = defaultText;
    }

    @Override
    public String getPath() {
        return path;
    }

    @Override
    public String getDefaultText() {
        return defaultText;
    }
}
