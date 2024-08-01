package dev.gyongyosi.dbm.spigot.language;

import dev.gyongyosi.dbm.api.language.LanguageRecord;
import dev.gyongyosi.dbm.spigot.command.player.CommandHelp;
import dev.gyongyosi.dbm.spigot.game.player.SpigotKiller;

public enum SpigotLanguageTextEnum implements LanguageRecord {

    //#region Commands
    //#region Arena
    COMMANDS_ARENA_DELETE_SUCCESS("core.commands.arena.delete.success", "§aThe Arena was successfully deleted."),
    COMMANDS_ARENA_DELETE_FAILURE("core.commands.arena.delete.failure", "§cAn unexpected error occurred while deleting the Arena. Please contact the server administrators."),
    COMMANDS_ARENA_ERROR("core.commands.arena.error", "§eThis arena has not been properly set up:"),
    COMMANDS_ARENA_NOTFOUND("core.commands.arena.notFound", "§cThis Arena does not exist."),
    COMMANDS_ARENA_NOAVAILABLE("core.commands.arena.noAvailable", "§cCould not find an available Arena. Please try again later."),
    COMMANDS_ARENA_EDITING("core.commands.arena.editing", "§eThis arena is under construction right now."),

    //#endregion

    //#region List
    COMMANDS_LIST_ARENAS("core.commands.list.arenas", "§eHere are the Arenas:"),
    COMMANDS_LIST_FULL("core.commands.list.full", "Unfortunately, this Arena is full. You can't join at this time."),
    COMMANDS_LIST_GAMECOMPONENTS("core.commands.list.gameComponents", "§eInstalled Game Components:"),
    COMMANDS_LIST_ITEMS("core.commands.list.items", "§eInstalled Items:"),
    COMMANDS_LIST_PROGRESS("core.commands.list.progress", "Game is in progress! Please wait until it's finished."),
    COMMANDS_LIST_JOIN("core.commands.list.join", "Click here to join into this Arena!"),
    COMMANDS_LIST_PARAMETER("core.commands.list.parameter", "%s is not an actual parameter for this command."),
    //#region Perks
    COMMANDS_LIST_PERKS_KILLER("core.commands.list.perks.killer", "§eInstalled Killer Perks:"),
    COMMANDS_LIST_PERKS_SURVIVOR("core.commands.list.perks.survivor", "§eInstalled Survivor Perks:"),
    //#endregion
    COMMANDS_LIST_PLAYERS("core.commands.list.players", "Players:"),
    COMMANDS_LIST_WORLDOBJECTS("core.commands.list.worldObjects", "§eInstalled World Objects:"),
    COMMANDS_LIST_STATUSEFFECTS("core.commands.list.statusEffects", "§eInstalled Status Effects:"),
    //#endregion

    COMMANDS_DBM("core.commands.dbm", "§aThank you for using Dead by Moonlight!\n§aUse /dbm help for the list of commands."),
    COMMANDS_EDITING("core.commands.editing", "§eYou are already editing an arena. Please type in /dbm finish if you're done."),
    COMMANDS_FORBIDDEN("core.commands.forbidden", "§eYou must leave the Trial before typing a non-dbm command. /dbm leave"),
    COMMANDS_HELP("core.commands.help", CommandHelp.HELP_TEXT),
    COMMANDS_LEFTCREATING("core.commands.leftCreating", "§aYou have successfully left the creation session."),
    COMMANDS_INGAME("core.commands.inGame", "§eYou are currently in a game."),
    COMMANDS_NOTCREATING("core.commands.notCreating", "§eYou are not in a creation session."),
    COMMANDS_NOTINGAME("core.commands.notInGame", "§eYou are not in a game."),
    COMMANDS_RELOAD("core.commands.reload", "§aThe Arenas, config files and translations were reloaded!"),
    COMMANDS_PERMISSION("core.commands.permission", "§cYou don't have permission to do that."),
    //#endregion

    //#region Creator
    //#region Items
    CREATOR_ITEMS_WAND("core.creator.items.wand", "Selection Wand"),
    CREATOR_ITEMS_LOBBY("core.creator.items.lobby", "Lobby Spawnpoint"),
    CREATOR_ITEMS_SURVIVOR("core.creator.items.survivor", "Survivor Spawnpoint"),
    CREATOR_ITEMS_KILLER("core.creator.items.killer", "Killer Spawnpoint"),
    CREATOR_ITEMS_HOOK("core.creator.items.hook", "Hook"),
    CREATOR_ITEMS_LEVER("core.creator.items.lever", "Exit Lever"),
    //#endregion

    //#region Remove
    CREATOR_REMOVE_HOOK("core.creator.remove.hook", "§aHook was removed."),
    CREATOR_REMOVE_SURVIVOR("core.creator.remove.survivor", "§aSurvivor spawnpoint was removed."),
    CREATOR_REMOVE_KILLER("core.creator.remove.killer", "§aKiller spawnpoint was removed."),
    CREATOR_REMOVE_LEVER("core.creator.remove.lever", "§aExit Lever was removed."),
    CREATOR_REMOVE_LOBBY("core.creator.remove.lobby", "§aLobby spawnpoint was removed."),
    CREATOR_REMOVE_WORLDOBJECT("core.creator.remove.worldObject", "§a§l%s§r§a was removed."),
    //#endregion

    //#region Set
    //#region Variable
    //#region Global
    CREATOR_SET_VARIABLE_GLOBAL_SUCCESS("core.creator.set.variable.global.success", "§aThe global variable has been successfully set."),
    CREATOR_SET_VARIABLE_GLOBAL_FAILURE("core.creator.set.variable.global.failure", "§eThe global variable has not been set due to an error."),
    //#endregion
    //#region Object
    CREATOR_SET_VARIABLE_OBJECT_NOTSELECTED("core.creator.set.variable.object.notSelected", "§eYou have not selected a WorldObject yet."),
    CREATOR_SET_VARIABLE_OBJECT_SUCCESS("core.creator.set.variable.object.success", "§aThe selected WorldObject's variable has been successfully set."),
    CREATOR_SET_VARIABLE_OBJECT_KEYERROR("core.creator.set.variable.object.keyError", "§eThe key you provided is unknown to the selected WorldObject."),
    //#endregion
    //#endregion
    CREATOR_SET_HOOK("core.creator.set.hook", "§aHook was set."),
    CREATOR_SET_SURVIVOR("core.creator.set.survivor", "§aSurvivor spawnpoint was set."),
    CREATOR_SET_KILLER("core.creator.set.killer", "§aKiller spawnpoint was set."),
    CREATOR_SET_LEVER("core.creator.set.lever", "§aExit Lever was set."),
    CREATOR_SET_LOBBY("core.creator.set.lobby", "§aLobby spawnpoint was set."),
    CREATOR_SET_WORLDOBJECT("core.creator.set.worldObject", "§a§l%s§r§a was set."),
    //#endregion

    //#region Select
    CREATOR_SELECT_NOCONFIG("core.creator.select.noConfig", "§eThis WorldObject has no per-object configurations."),
    CREATOR_SELECT_NOTOBJECT("core.creator.select.notObject", "§eThis block is not a WorldObject."),
    CREATOR_SELECT_SUCCESS("core.creator.select.success", "§aWorldObject successfully selected and ready to be configured."),
    //#endregion

    //#region Unselect
    CREATOR_UNSELECT_SUCCESS("core.creator.unselect.success", "§aYou have successfully removed the WorldObject from your selection."),
    CREATOR_UNSELECT_FAILURE("core.creator.unselect.failure", "§eYou do not have a WorldObject selected."),
    //#endregion
    CREATOR_ARENACREATED("core.creator.arenaCreated", "§aThe Arena has been created!"),
    CREATOR_ARENAREADY("core.creator.arenaReady", "§aThe Arena is ready to be edited!"),
    CREATOR_INVALIDLEVER("core.creator.invalidLever", "§eThis is not a valid Exit Lever placement."),
    CREATOR_IOERROR("core.creator.ioError", "§cAn unexpected IO error occurred when trying to save the file. Please contact the server administrator."),
    CREATOR_WRONGWORLD("core.creator.wrongWorld", "§eYou are not in the world where this Arena was created!"),
    //#endregion

    //#region Killer
    //#region Tip
    KILLER_TIP_DOWNED("core.killer.tip.downed", "§eThe survivor is on the ground. You should pick them up and bring them to a Hook."),
    KILLER_TIP_HOOKED("core.killer.tip.hooked", "§eThe survivor is on the Hook. There is nothing more you can do with them. Look for the others!"),
    //#endregion
    KILLER_AXE_NAME("core.killer.axe.name", "Rusty Axe"),
    KILLER_AXE_LORE("core.killer.axe.lore", SpigotKiller.DEFAULT_AXE_LORE),
    KILLER_BLOCKED("core.killer.blocked", "§eSomething is in the way!"),
    KILLER_HITCOOLDOWN("core.killer.hitCooldown", "§cYou must wait before hitting again!"),
    KILLER_STUNNED("core.killer.stunned", "§eYou have been stunned for {duration/20} seconds!"),
    //#endregion

    //#region Players
    //#region Pages
    PLAYERS_PAGES_FIRST("core.players.pages.first", "First page"),
    PLAYERS_PAGES_LAST("core.players.pages.last", "Last page"),
    PLAYERS_PAGES_PREVIOUS("core.players.pages.previous", "Previous page"),
    PLAYERS_PAGES_NEXT("core.players.pages.next", "Next page"),
    //#endregion

    //#region Team
    //#region Fail
    PLAYERS_TEAM_FAIL_KILLERALREADYSELECTED("core.players.team.fail.killerAlreadySelected", "§eThere is already a Killer selected."),
    PLAYERS_TEAM_FAIL_KILLERALREADYYOU("core.players.team.fail.killerAlreadyYou", "§eYou are already the Killer."),
    PLAYERS_TEAM_FAIL_SURVIVOR("core.players.team.fail.survivor", "§eYou are already a Survivor."),
    //#endregion
    //#region Success
    PLAYERS_TEAM_SUCCESS_KILLER("core.players.team.success.killer", "§aYou are the Killer now!"),
    PLAYERS_TEAM_SUCCESS_SURVIVOR("core.players.team.success.survivor", "§aYou are a Survivor now!"),
    //#endregion

    //#endregion
    PLAYERS_ARENAFULL("core.players.arenaFull", "§eThis Arena is full!"),
    PLAYERS_AREYOUREADY("core.players.areYouReady", "§f§lAre you ready?"),
    PLAYERS_CHANGETEAM("core.players.changeTeam", "§e§lChange Team"),
    PLAYERS_EMPTYSLOT("core.players.emptySlot", "Empty Slot"),
    PLAYERS_ENDGAME("core.players.endgame", "Endgame Collapse"),
    PLAYERS_FARAWAY("core.players.farAway", "§eYou are too far away."),
    PLAYERS_INANOTHERGAME("core.players.inAnotherGame", "§eYou are already in another game!"),
    PLAYERS_INGAME("core.players.inGame", "§eYou are already in the game!"),
    PLAYERS_INPROGRESS("core.players.inProgress", "§eThe game is already in progress!"),
    PLAYERS_KILLER("core.players.killer", "§lKiller"),
    PLAYERS_LEFT("core.players.left", "§aYou are no longer in the game!"),
    PLAYERS_NOTREADY("core.players.notReady", "§cNot Ready"),
    PLAYERS_PERKLIST("core.players.perkList", "§lPerk List"),
    PLAYERS_READY("core.players.ready", "§aReady"),
    PLAYERS_SURVIVOR("core.players.survivor", "§lSurvivor"),
    //#endregion

    //#region Signs
    SIGNS_EDITED("core.signs.edited", "§4[BEING EDITED]"),
    SIGNS_FULL("core.signs.full", "§4[FULL]"),
    SIGNS_INVALID("core.signs.invalid", "§4[INVALID ARENA]"),
    SIGNS_JOIN("core.signs.join", "§2[JOIN]"),
    SIGNS_NOTFOUND("core.signs.notFound", "§4[NOT FOUND]"),
    SIGNS_PROGRESS("core.signs.progress", "§4[IN PROGRESS]"),
    SIGNS_SIGNBLOCK("core.signs.signBlock", "§eThere is a Join Sign on that block!"),
    SIGNS_SIGNCREATED("core.signs.signCreated", "§aJoin Sign created."),
    SIGNS_SIGNREMOVED("core.signs.signRemoved", "§aJoin Sign removed."),
    //#endregion

    ;

    final String path;
    final String defaultText;

    SpigotLanguageTextEnum(String path, String defaultText) {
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

    @Override
    public String toString() {
        return getPath() + " - " + getDefaultText();
    }
}
