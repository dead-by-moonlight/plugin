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
    //#region Rulebook
    //#region Survivor
    PLAYERS_BOOK_SURVIVOR_TITLE("core.players.book.survivor.title", "§lSurvivor Handbook: How to Escape Alive"),
    PLAYERS_BOOK_SURVIVOR_CONTENT("core.players.book.survivor.content", """
            §5§lSurvivor Handbook
            §r§2§o How to Escape Alive
            
            §rYou have been
            captured by the
            Entity, and are
            now facing a
            §4Killer§r, who is
            hell-bent on
            sacrificing your
            soul to the Entity.
            
            But do not worry,
            §2you are not alone§r.
            §r§5§lStop Jumping!
            §r§o(and start vaulting)
            §rYou §4cannot§r jump.
            You can, however,
            §6vault§r (jump) through
            windows, and holes
            in walls and §6dropped
            Pallets§r.
            Whenever you are
            looking somewhere
            you can vault over,
            you will receive
            the Dolphin's Grace
            effect.
            You can vault §2faster
            §rthan the Killer, so
            make sure you vault
            over obstacles to
            get distance.
            
            §5§lStun the Killer!
            §rIf you close a
            fence gate, you
            are dropping a
            §6Pallet§r. If the
            Killer is very
            close when you
            drop the Pallet,
            you can §2stun
            §rthem for a few
            seconds. If you stun
            the Killer while they
            are carrying a
            Survivor, the Survivor
            §2jumps off§r the Killer!
            
            §5§lRepair Generators!
            §rIn the beginning,
            the §6Exit Gates§r are
            not powered, and
            cannot be opened.
            However, if you
            repair enough
            §6Generators§r, the
            gates will §2start
            functioning.§r
            Once the Exit Gates
            are powered, you
            must open them and
            walk through.
            
            §5§lThe Hatch
            §rAlternatively,
            if there is only
            §4one§r Survivor left,
            the §6Hatch§r will
            appear and open.
            You can §2escape§r by
            falling through
            the Hatch, so
            make sure you
            find it before
            the Killer does,
            because the Killer
            can §4close§r the Hatch.
            If the Hatch is
            closed, the Exit
            Gates become
            powered, and you
            can open them.
            
            §5§lTerror Radius
            §rThe Killer has a
            terrifying §6Aura§r,
            and you can §2sense§r
            their closeness
            to you. The
            experience bar
            will show you
            how close the Killer
            is to you.
            
            §5§lHealth and Death
            §rThere are many
            §6Health States§r.
            Survivors can heal
            each other, but
            you cannot heal
            yourself.
            
            §6Healthy§r: You
            are healthy and
            require no medical
            assistance. If
            the Killer hits
            you, you will
            become Injured.
            
            §6Injured§r: You
            have injuries,
            which should be
            healed. If the
            Killer hits you,
            you will go to
            the Dying State.
            
            §6Dying§r: You
            are on the ground,
            and cannot get up
            on your own. You
            can, however,
            recover up to 95%.
            The last percentages
            must be healed by
            another Survivor.
            If you remain in
            this state, you
            can bleed out and die,
            which is why the
            Killer has to pick
            you up.
            
            §6On Killer§r: You
            are in the
            Killer's grasp.
            The Killer is
            currently bringing
            you to a §6Hook§r, where
            you will go to the
            On Hook State. You
            can hold down the
            SNEAK button, which
            will cause you to
            §6wiggle§r. If the Killer
            cannot find a Hook
            in time, you can
            §2wiggle off §rand
            go back to the
            Injured State!
            
            §6On Hook§r: You
            are hanging from
            a Hook. There are
            §6three§r stages, and
            you can either go
            to the next stage
            by spending time
            on a Hook, or by
            being hooked again.
            If someone else has
            been hooked, you
            should unhook them,
            because escaping
            alone is hard.
            
            §6First Hook State
            §rYou can attempt
            to unhook yourself
            by holding down
            the SNEAK button,
            but you only have
            4% change of
            succeeding. If
            you fail an
            attempt, you lose
            a lot of time on
            Hook, meaning
            you will go to
            the next stage
            sooner.
            
            §6Second Hook State
            §rYou must hit
            §6Skill Checks§r in
            order to stay alive.
            If you fail them, you
            lose a lot of time
            on Hook, meaning
            you will go to
            the next stage
            sooner.
            
            §6Third Hook State
            §rThe sacrifice has
            been successfully
            completed, and
            you §4died§r.
            
            §5§lThere's More!
            §rBut this is all
            this book contains.
            I believe in you
            figuring out the rest.
            
            Oh, and do not forget
            to equip 4 §6Perks
            §rwhich will help you
            accomplish your goals.
            """),
    //#endregion
    //#region Killer
    PLAYERS_BOOK_KILLER_TITLE("core.players.book.killer.title", "§lKiller Handbook: How to Kill Them All"),
    PLAYERS_BOOK_KILLER_CONTENT("core.players.book.killer.content", """
            §5§lKiller Handbook
            §r§2§o How to Kill Them All
            
            §rYou have been
            captured by the
            Entity, and are
            now forced to
            brutally sacrifice
            §4Survivors§r, for
            all eternity.
            
            But do not worry,
            §2you were made
            for this§r.
            §5§lStop Jumping!
            §r§o(and start vaulting)
            §rYou §4cannot§r jump.
            You can, however,
            §6vault§r (jump) through
            windows, and holes
            in walls.
            Whenever you are
            looking somewhere
            you can vault over,
            you will receive
            the Dolphin's Grace
            effect.
            You can vault §4slower
            §rthan the Survivors, so
            vaulting over may not
            be the best choice.
            If the Survivor vaults
            through the same
            location three times
            in a row, the Entity
            §2blocks§r the vault
            location.
            
            §5§lLocate Survivors!
            §rWhen Survivors
            are sprinting,
            they leave behind
            §6Scratch Marks§r,
            which will help you
            find them. Just
            §2follow§r the Scratch
            Marks.
            
            You can also receive
            a §6Killer Alert§r
            from a Survivor
            who was being loud.
            You will hear an
            explosion sound
            and see particles
            which will §2lead you
            §rwhere the Alert
            happened.
            
            §5§lAttack Survivors!
            §rYou have two types
            of attack: §6Quick
            Attack§r and §6Lunge
            Attack§r. Quick Attack
            is a very §4short-
            ranged §2short-
            cooldown §rattack,
            while Lunge Attack
            is a §2very long-
            ranged §4long-cooldown
            §rtype attack.
            
            You can Quick Attack
            by clicking with the
            §6left mouse button§r.
            
            You can initiate
            Lunge Attack with
            the §6right mouse
            §6button§r. Lunge Attack
            lasts for one second.
            During this one
            second, you have
            §2increased movement
            §2speed§r, and §2increased
            §2range§r. You can hit a
            Survivor with the
            §6left mouse button§r to
            finish a Lunge Attack.
            
            §5§lSacrifice
            Survivors!
            §rOnce you knocked
            down a Survivor,
            you can §2pick them
            §2up §rwith the right
            mouse button.
            After you have a
            Survivor in your
            grasp, you must
            bring them to
            a §6Hook§r. While you
            are carrying a
            Survivor, you §4cannot
            attack other
            Survivors, so bring
            the Survivor to a
            Hook fast!
            
            §5§lDestroy Pallets!
            §rWhen Survivors
            drop down §6Pallets§r,
            you can §2break§r them
            using your axe.
            Only Survivors can
            vault through
            Pallets, so destroying
            them gets rid of
            their advantage.
            
            §5§lDamage
            Generators!
            §rSurvivors must
            §4repair§r §6Generators
            §rin order to escape,
            but you can §2kick§r
            the Generators by
            interacting with them,
            which will cause them
            to §2regress§r.
            
            §5§lClose the Hatch!
            §rIf you close the
            §6Hatch§r, you force
            the remaining
            Survivor to §4open
            §rone of the Exit
            Gates, so they
            must §2stop hiding§r.
            
            §5§lThere's More!
            §rBut this is all
            this book contains.
            I believe in you
            figuring out the rest.
            
            Oh, and do not forget
            to equip 4 §6Perks
            §rwhich will help you
            accomplish your goals.
            """),
    //#endregion
    //#endregion
    PLAYERS_CHANGETEAM("core.players.changeTeam", "§e§lChange Team"),
    PLAYERS_EMPTYSLOT("core.players.emptySlot", "Empty Slot"),
    PLAYERS_ENDGAME("core.players.endgame", "Endgame Collapse"),
    PLAYERS_FARAWAY("core.players.farAway", "§eYou are too far away."),
    PLAYERS_JOIN_TIP("core.players.join", """
    
    §fAs a §eSurvivor§f: Repair §eGenerators§f and §aescape§f!
    §fAs the §eKiller§f: Sacrifice every §eSurvivor §fusing Sacrificial Hooks!
    §aRemember to set Particles to All for the full experience.
    §fRead the provided handbook for further information (and especially if you are unfamiliar with Dead by Daylight).
    """),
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
