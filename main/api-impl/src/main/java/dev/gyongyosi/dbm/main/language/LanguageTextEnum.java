package dev.gyongyosi.dbm.main.language;

import dev.gyongyosi.dbm.api.language.LanguageRecord;

/**
 * This enum contains every string value that is common across implementations.
 * <p>
 *     Implementing <code>LanguageRecord</code> makes it easy to use with <code>LanguageManager</code>.
 * </p>
 * @see LanguageRecord
 */
public enum LanguageTextEnum implements LanguageRecord {
    //#region Arena Error
    ARENAERROR_FAIRWORLDOBJECT("core.arenaError.fairWorldObject", "§eFair World Object placement was not successful with this configuration. More information can be found in the server log."),
    ARENAERROR_NOPLAYERSETTINGS("core.arenaError.noPlayerSettings", "Minimum and/or maximum amount of Survivors are not set."),
    ARENAERROR_MAXIMUMBIGGERTHANMINIMUM("core.arenaError.maximumBiggerThanMinimum", "The minimum amount of Survivors cannot be greater than the maximum amount of Survivors."),
    ARENAERROR_NOHOOKS("core.arenaError.noHooks", "There are no hooks set."),
    ARENAERROR_NOKILLER("core.arenaError.noKiller", "There are no killer spawnpoints set."),
    ARENAERROR_NOLEVER("core.arenaError.noLever", "There are not enough (2) exit lever spawnpoints set."),
    ARENAERROR_NOLOBBY("core.arenaError.noLobby", "There is no lobby spawnpoint set."),
    ARENAERROR_NOSURVIVORS("core.arenaError.noSurvivors", "There are not enough survivor spawnpoints set."),
    ARENAERROR_NOTENOUGHWORLDOBJECTS("core.arenaError.notEnoughWorldObjects", "There are less spawnpoints set than the required amount for %s"),
    //#endregion

    //#region Exit Gate
    EXIT_LEVER("core.exitLever", "Exit Lever"),
    //#endregion

    //#region Killer
    //#region Tip
    KILLER_TIP_PICKED("core.killer.tip.picked", "§eYou picked up a survivor. Bring them to a Hook before they can escape your grasp!"),
    //#endregion
    KILLER_ALREADYCARRYING("core.killer.alreadyCarrying", "§cYou are already carrying a Survivor."),
    KILLER_ATTACK_COOLDOWN("core.killer.attackCooldown", "§cYou cannot interact while your attack is on cooldown."),
    //#endregion

    //#region Players
    PLAYERS_COUNTDOWN_LEFT("core.players.countdown.left", "%d seconds are left until the Trial starts."),
    PLAYERS_COUNTDOWN_SCOREBOARD("core.players.countdown.scoreboard", "Time left:"),
    PLAYERS_COUNTDOWN_STOPPED("core.players.countdown.stopped", "Countdown stopped."),
    PLAYERS_ANNOUNCE_BEGUN_TITLE("core.players.announce.begun.title", "§aThe Trial has begun!"),
    PLAYERS_ANNOUNCE_BEGUN_SUBTITLE_SURVIVOR("core.players.announce.begun.subtitle.survivor", "Stay alive and escape!"),
    PLAYERS_ANNOUNCE_BEGUN_SUBTITLE_KILLER("core.players.announce.begun.subtitle.killer", "Sacrifice all Survivors!"),
    PLAYERS_ANNOUNCE_POWERED("core.players.announce.exitPowered", "§eThe Exit Gates are powered!"),
    PLAYERS_ANNOUNCE_TIMEUP("core.players.announce.timeUp", "Time is up! The remaining survivors are sacrificed to the Entity."),
    PLAYERS_SCOREBOARD_GENERATOR("core.players.scoreboard.generator", "§eGenerators left"),
    PLAYERS_PERKS_YES("core.players.perks.yes", "§eUsed the following perks:"),
    PLAYERS_PERKS_NO("core.players.perks.no", "§eDid not use any Perks."),
    PLAYERS_RESULTS("core.players.results", "§aTrial Results:"),
    //#endregion

    //#region Points
    //#region Category
    POINTS_CATEGORY_OBJECTIVES("core.points.category.objectives", "Objectives"),
    POINTS_CATEGORY_SURVIVAL("core.points.category.survival", "Survival"),
    POINTS_CATEGORY_ALTRUISM("core.points.category.altruism", "Altruism"),
    POINTS_CATEGORY_BOLDNESS("core.points.category.boldness", "Boldness"),
    POINTS_CATEGORY_BRUTALITY("core.points.category.brutality", "Brutality"),
    POINTS_CATEGORY_DEVIOUSNESS("core.points.category.deviousness", "Deviousness"),
    POINTS_CATEGORY_HUNTER("core.points.category.hunter", "Hunter"),
    POINTS_CATEGORY_SACRIFICE("core.points.category.sacrifice", "Sacrifice"),
    //#endregion
    POINTS_ABANDONED("core.points.abandoned", "Abandoned"),
    POINTS_BLESSING("core.points.blessing", "Blessing"),
    POINTS_CAUGHT("core.points.caught", "Caught!"),
    POINTS_CLEANSED("core.points.cleansed", "Cleansed"),
    POINTS_CHESTSEARCHED("core.points.chestSearched", "Chest Searched"),
    POINTS_CONSPICUOUSACTION("core.points.conspicuousAction", "Conspicuous Action"),
    POINTS_DAMAGEGENERATOR("core.points.damageGenerator", "Damage Generator"),
    POINTS_DESTRUCTION("core.points.destruction", "Destruction"),
    POINTS_ENTITY("core.points.entity", "Entity Summoned"),
    POINTS_FULLY_MENDED("core.points.fullyMended", "Fully Mended"),
    POINTS_GRASPESCAPE("core.points.graspEscape", "Killer Grasp Escape"),
    POINTS_GREATSKILL("core.points.greatSkill", "Great Skill Check"),
    POINTS_GOODSKILL("core.points.goodSkill", "Good Skill Check"),
    POINTS_HEAL("core.points.heal", "Heal"),
    POINTS_KILLERGRASP("core.points.killerGrasp", "Killer Grasp Rescue"),
    POINTS_KILLERSTUN("core.points.killerStun", "Killer Stun"),
    POINTS_NO_ONE_ESCAPED("core.points.noOneEscaped", "No One Escaped"),
    POINTS_HATCHESCAPE("core.points.hatchEscape", "Hatch Escape"),
    POINTS_HIT("core.points.hit", "Hit"),
    POINTS_HOOKED("core.points.hooked", "Hooked"),
    POINTS_HOOKESCAPE("core.points.hookEscape", "Hook Escape"),
    POINTS_PALLETDROP("core.points.palletDrop", "Pallet Drop"),
    POINTS_PROTECTION("core.points.protection", "Protection"),
    POINTS_QUITTER("core.points.quitter", "Quitter Bonus"),
    POINTS_REPAIRS("core.points.repairs", "Repairs"),
    POINTS_RECOVERY("core.points.recovery", "Recovery"),
    POINTS_REUNITED("core.points.reunited", "Reunited"),
    POINTS_SACRIFICE("core.points.sacrifice", "Sacrifice"),
    POINTS_SAFEHOOK("core.points.safeHook", "Safe Hook Rescue"),
    POINTS_STRUGGLE("core.points.struggle", "Struggle"),
    POINTS_SNUFFED("core.points.snuffed", "Totem Snuffed Out"),
    POINTS_SURVIVED("core.points.survived", "Survived"),
    POINTS_TENACIOUS("core.points.tenacious", "Tenacious"),
    POINTS_TIMEUP("core.points.timeUp", "Time's Up!"),
    POINTS_UNHOOK("core.points.unhook", "Unhook"),
    POINTS_UNLOCKING("core.points.unlocking", "Unlocking"),
    POINTS_VAULT("core.points.vault", "Vault"),
    POINTS_WIGGLE("core.points.wiggle", "Wiggle"),
    // Late Points
    POINTS_LATEHEAL("core.points.lateHeal", "Late Heal"),
    POINTS_LATEHOOK("core.points.lateHook", "Late Hook"),
    POINTS_LATERESCUE("core.points.lateRescue", "Late Hook Rescue"),
    POINTS_LATESACRIFICE("core.points.lateSacrifice", "Late Sacrifice"),
    //#endregion

    //#region Skill Check
    SKILLCHECK_SKILLCHECK("core.skillCheck.skillCheck", "Skill Check"),
    SKILLCHECK_GOOD("core.skillCheck.good", "§eGood Skill Check"),
    SKILLCHECK_GREAT("core.skillCheck.great", "§2Great Skill Check"),
    SKILLCHECK_CLICK("core.skillCheck.click", "Click Here!"),
    SKILLCHECK_CURSOR("core.skillCheck.cursor", "Cursor"),
    SKILLCHECK_FAIL("core.skillCheck.fail", "§cFailed Skill Check"),
    SKILLCHECK_WARNING("core.skillCheck.warning", "§7Skill Check coming up!"),
    //#endregion

    //#region Survivor

    //#region Announce
    //#region Health States
    SURVIVOR_ANNOUNCE_HEALTHY("core.survivor.announce.healthy", "%s is now Healthy!"),
    SURVIVOR_ANNOUNCE_INJURED("core.survivor.announce.injured", "%s is now Injured!"),
    SURVIVOR_ANNOUNCE_DEEP_WOUND("core.survivor.announce.deepWound", "%s is now suffering from deep wounds!"),
    SURVIVOR_ANNOUNCE_DOWNED("core.survivor.announce.downed", "%s is now Dying!"),
    SURVIVOR_ANNOUNCE_HOOKED("core.survivor.announce.hooked", "%s has been hooked!"),
    SURVIVOR_ANNOUNCE_SACRIFICED("core.survivor.announce.sacrificed", "%s has been sacrificed!"),
    SURVIVOR_ANNOUNCE_ESCAPED("core.survivor.announce.escaped", "%s has successfully escaped!"),
    SURVIVOR_ANNOUNCE_BLED_OUT("core.survivor.announce.bled", "%s has bled out!"),
    //#endregion
    //#region Obsession
    SURVIVOR_ANNOUNCE_OBSESSION("core.survivor.announce.obsession", "%s has become the Obsession!"),
    //#endregion

    //#endregion

    //#region Heal
    SURVIVOR_HEAL_FAIL("core.survivor.heal.fail", "§e%s failed a Skill Check! The wound has become bigger, prolonging the Healing process."),
    SURVIVOR_HEAL_FAILSELF("core.survivor.heal.failSelf", "§cYou can't heal yourself while your Allies are healing you."),
    SURVIVOR_HEAL_FULL("core.survivor.heal.full", "§cYour Allies are already giving their best, there is no need for you to join them."),
    SURVIVOR_HEAL_SELF("core.survivor.heal.self", "§cYou can't heal your Ally if they are healing themselves."),
    //#endregion

    //#region Notify
    SURVIVOR_NOTIFY_HEALTHY_TITLE("core.survivor.notify.healthy.title", "§aYou are healthy!"),
    SURVIVOR_NOTIFY_HEALTHY_SUBTITLE("core.survivor.notify.healthy.subtitle", "§fYou require no medical assistance."),
    SURVIVOR_NOTIFY_INJURED_TITLE("core.survivor.notify.injured.title", "§cYou are injured!"),
    SURVIVOR_NOTIFY_INJURED_SUBTITLE("core.survivor.notify.injured.subtitle", "§fFind someone to heal you!"),
    SURVIVOR_NOTIFY_DEEP_WOUND_TITLE("core.survivor.notify.deepWound.title", "§6You suffered deep wounds!"),
    SURVIVOR_NOTIFY_DEEP_WOUND_SUBTITLE("core.survivor.notify.deepWound.subtitle", "§fStand still and press the right mouse button to start mending!"),
    SURVIVOR_NOTIFY_DOWNED_TITLE("core.survivor.notify.downed.title", "§cYou are on the ground!"),
    SURVIVOR_NOTIFY_DOWNED_SUBTITLE("core.survivor.notify.downed.subtitle", "§fStay still and press the right mouse button to start recovering!"),
    SURVIVOR_NOTIFY_PICKED_TITLE("core.survivor.notify.picked.title", "§eThe Killer has picked you up!"),
    SURVIVOR_NOTIFY_PICKED_SUBTITLE("core.survivor.notify.picked.subtitle", "§fHold the SNEAK key to wiggle!"),
    SURVIVOR_NOTIFY_HOOKED_TITLE("core.survivor.notify.hooked.title", "§4You are now on a Hook!"),
    SURVIVOR_NOTIFY_HOOKED_SUBTITLE("core.survivor.notify.hooked.subtitle", "§fHold the SNEAK key to attempt!"),
    SURVIVOR_NOTIFY_WIGGLED("core.survivor.notify.wiggled", "§aYou wiggled free!"),
    SURVIVOR_NOTIFY_UNHOOKED("core.survivor.notify.unhooked", "§aYou successfully rescued yourself from the Hook!"),
    SURVIVOR_NOTIFY_ATTEMPTFAIL("core.survivor.notify.attemptFail", "§fAttempt unsuccessful. You are now closer to death."),

    SURVIVOR_NOTIFY_OBSESSION_BECOME("core.survivor.notify.obsession.become", "§eYou have become the Killer's Obsession!"),
    SURVIVOR_NOTIFY_OBSESSION_CHANGED("core.survivor.notify.obsession.changed", "§aYou are no longer the Killer's Obsession!"),
    //#endregion

    //#region Recovery Melon
    SURVIVOR_RECOVERY_NAME("core.survivor.recovery.name", "Recovery Melon"),
    SURVIVOR_RECOVERY_DESCRIPTION("core.survivor.recovery.description", """
            A delicious melon said to be
            able to heal fatal wounds.
            
            "The Entity's only gift to us.\""""),
    //#endregion

    //#region Tip
    SURVIVOR_TIP_ATTEMPT("core.survivor.tip.attempt", "§eHold down the Sneak button to attempt to escape."),
    SURVIVOR_TIP_INJURED("core.survivor.tip.injured", "§cFind someone to get yourself healed!"),
    SURVIVOR_TIP_DEEP_WOUNDS("core.survivor.tip.deepWounds", "§cYou have suffered deep wounds, mend yourself before you bleed out!"),
    SURVIVOR_TIP_DOWNED("core.survivor.tip.downed", "§4Find someone to get yourself back up!"),
    SURVIVOR_TIP_PICKED("core.survivor.tip.picked", "§eHold down the SNEAK button to wiggle off!"),
    SURVIVOR_TIP_HOOKED("core.survivor.tip.hooked", "§cHit the Skill Checks to survive!"),
    SURVIVOR_TIP_RECOVER("core.survivor.tip.recover", "§eThat is all you could do on your own, find help!"),
    //#endregion

    SURVIVOR_DIED_TITLE("core.survivor.died.title", "§4Defeat"),
    SURVIVOR_DIED_SUBTITLE("core.survivor.died.subtitle", "§cYou have died!"),
    SURVIVOR_ESCAPED_TITLE("core.survivor.escaped.title", "§2Victory"),
    SURVIVOR_ESCAPED_SUBTITLE("core.survivor.escaped.subtitle", "§aYou have escaped!"),
    //#endregion
    ;

    private final String path;
    private final String defaultText;

    LanguageTextEnum(String path, String defaultText) {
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
