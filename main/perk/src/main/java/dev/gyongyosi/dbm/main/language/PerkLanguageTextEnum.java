package dev.gyongyosi.dbm.main.language;

import dev.gyongyosi.dbm.api.language.LanguageRecord;

public enum PerkLanguageTextEnum implements LanguageRecord {

    ADRENALINE_DISPLAY_NAME("perks.adrenaline.displayName", "Adrenaline"),
    ADRENALINE_DESCRIPTION("perks.adrenaline.description", """
            §fYou are fuelled by unexpecting
            §fenergy when on the verge of
            §fescape. Once the Exit Gates are
            §fpowered, Adrenaline activates:
            
            §fInstantly heal the equivalent
            §fof 1 Health State.
            §fGrants a §e+{boost*100}% §fHaste Status
            §fEffect for §e{seconds} seconds.
            
            §fAdrenaline ignores an existing
            §fExhausted Status Effect, but
            §fcauses it for §e{exhausted} seconds."""),

    ALERT_DISPLAY_NAME("perks.alert.displayName", "Alert"),
    ALERT_DESCRIPTION("perks.alert.description", """
            §fYour acute senses
            §fare on high alert.
            
            §fWhenever the Killer performs
            §fthe Break or Damage action,
            §fAlert triggers:
            
            §fTheir Aura is revealed
            §fto you for §e{seconds} §fseconds.
            
            §o"I have true sight,"
            §o— Feng Min"""),

    BALANCED_LANDING_DISPLAY_NAME("perks.balancedLanding.displayName", "Balanced Landing"),
    BALANCED_LANDING_DESCRIPTION("perks.balancedLanding.description", """
            §fYour agility and cat-like
            §freflexes are incomparable.
            
            §fWhen falling from height,
            §fyou benefit from the
            §ffollowing effects:
            
            §fReduces the duration of the
            §fStagger upon landing by §e-{staggerPercentage*100}%§f.
            §fGrants a §e+{boost*100}% §fHaste Status
            §fEffect for §e{seconds} §fseconds upon landing.
            
            §fBalanced Landing causes the
            §fExhausted Status Effect for
            §e{exhausted} §fseconds.
            §fBalanced Landing cannot be
            §fused when Exhausted.
            
            §o"I have jumped from higher
            §oplaces." — Nea Karlsson"""),

    BAMBOOZLE_DISPLAY_NAME("perks.bamboozle.displayName", "Bamboozle"),
    BAMBOOZLE_DESCRIPTION("perks.bamboozle.description", """
            §fYour Vault speed is §e15% §ffaster.
            
            §fPerforming a Vault action calls
            §fupon The Entity to block that
            §fVault location for §e16 seconds§f.
            
            §fOnly one Vault location may be
            §fblocked this way at any given time.
            §fThe Vault location is blocked
            §fonly for Survivors."""),

    BBQ_N_CHILI_DISPLAY_NAME("perks.bbqNChili.displayName", "BBQ & Chili"),
    BBQ_N_CHILI_DESCRIPTION("perks.bbqNChili.description", """
            §fA deep bond with The Entity
            §funlocks potential in one's
            §fAura-reading ability.
            
            §fAfter hooking a Survivor,
            §fall Survivors who are at
            §fleast §e{range} §fblocks away from
            §fthat Hook have their Aura
            §frevealed to you for §e{seconds} §fseconds.
            
            §o"I just can't take no
            §opleasure in killing.
            §oThere's just some things
            §oyou gotta do. Don't mean
            §oyou have to like it."
            §o— Drayton Sawyer"""),

    BLOOD_ECHO_DISPLAY_NAME("perks.bloodEcho.displayName", "Blood Echo"),
    BLOOD_ECHO_DESCRIPTION("perks.bloodEcho.description", """
            §fThe agony of one is inflicted
            §fonto others.
            
            §fWhen hooking a Survivor, all
            §fother Survivors who are injured
            §fsuffer from the Haemorrhage and
            §fExhausted Status Effects for §e{seconds} §fseconds.
            
            §fBlood Echo has a cool-down
            §fof §e{cooldown} §fseconds.
            
            §o"Attack an enemy with precision
            §oand their allies will feel it."
            §o— Renjiro's Doctrine 6:3"""),

    BOND_DISPLAY_NAME("perks.bond.displayName", "Bond"),
    BOND_DESCRIPTION("perks.bond.description", """
            §fUnlocks potential in your
            §fAura-reading ability:
            
            §fThe Auras of all other
            §fSurvivors within §e{range} §fblocks
            §fof your location are
            §frevealed to you.
            
            §o"We have to work as a team,
            §oI need you to survive so
            §othat I can survive!"
            §o— Dwight Fairfield"""),

    BOON_CIRCLE_OF_HEALING_DISPLAY_NAME("perks.boonCircleOfHealing.displayName", "Boon: Circle of Healing"),
    BOON_CIRCLE_OF_HEALING_DESCRIPTION("perks.boonCircleOfHealing.description", """
            §fA Boon that offers comfort amidst the terror.
            
            §fAll Survivors benefit from the following
            §feffects when inside the Boon Totem's radius:
            
            §f- Increases Altruistic Healing speeds by §e{percentage*100}%
            §f  when not using a Med-Kit.
            §f- If a Survivor is injured, their Aura will be
            §f  revealed to all other Survivors.
            
            §fSurvivors can only be affected by one
            §finstance of Boon: Circle of Healing at a time.
            
            §o"Try this, it is better than anything
            §oyou'll find in a pharmacy." — Mikaela Reid"""),

    BOON_DARK_THEORY_DISPLAY_NAME("perks.boonDarkTheory.displayName", "Boon: Dark Theory"),
    BOON_DARK_THEORY_DESCRIPTION("perks.boonDarkTheory.description", """
            §fYour obsessive study of the paranormal has
            §fgiven you unprecedented knowledge of other
            §fRealms and planes of existence.
            
            §fAll Survivors benefit from the following
            §feffects when inside the Boon Totem's radius:
            
            §f- Grants a §e+{percentage*100}% §fHaste Status Effect.
            §f  - This effect lingers for §e{seconds} §fseconds after
            §f    leaving the Boon Totem's range."""),

    BOON_EXPONENTIAL_DISPLAY_NAME("perks.boonExponential.displayName", "Boon: Exponential"),
    BOON_EXPONENTIAL_DESCRIPTION("perks.boonExponential.description", """
            §fWhen it seems like your number is up,
            §fyou consider ways to recalculate the odds.
            
            §fAll Survivors benefit from the following
            §feffects when inside the Boon Totem's radius:
            
            §f- §e{percentage*100}% §fbonus to the Recovery speed.
            §f- Unlocks the Self-Recovery ability,
            §f  allowing you to fully recover from
            §f  the Dying State.
            
            §o"It is not our time to die... probably."
            §o— Jonah Vasquez"""),

    BOON_SHADOW_STEP_DISPLAY_NAME("perks.boonShadowStep.displayName", "Boon: Shadow Step"),
    BOON_SHADOW_STEP_DESCRIPTION("perks.boonShadowStep.description", """
            §fA Boon that conceals the truth.
            
            §fAll Survivors benefit from the following
            §feffects when inside the Boon Totem's radius:
            
            §f- Scratch Marks are suppressed.
            §f- Auras are hidden from The Killer.
            §fBoth effects linger for §e{seconds} §fseconds after
            §fleaving the Boon Totem's range.
            
            §o"Stick to the shadows and cover
            §oyour tracks." — Mikaela Reid"""),

    BORROWED_TIME_DISPLAY_NAME("perks.borrowedTime.displayName", "Borrowed Time"),
    BORROWED_TIME_DESCRIPTION("perks.borrowedTime.description", """
            §fYou are fuelled with an
            §funexpected energy when
            §fsaving an ally from a Hook.
            
            §fSurvivors you unhook benefit
            §ffrom the following effects:
            
            §fExtends the duration of their
            §fEndurance Status Effect by §e{enduranceSeconds} §fseconds.
            §fExtends the duration of their
            §fHaste Status Effect by §e{hasteSeconds} §fseconds.
            
            §o"Probably stings like hell,
            §obut it ain't gonna kill ya.
            §oUp and at 'em soldier.
            §oTime to move!" — Bill Overbeck"""),

    BRUTAL_STRENGTH_DISPLAY_NAME("perks.brutalStrength.displayName", "Brutal Strength"),
    BRUTAL_STRENGTH_DESCRIPTION("perks.brutalStrength.description", """
            §fYour great strength allows you
            §fto shred through your prey's defences.
            
            §fIncreases the Action speed of
            §fbreaking Pallets and damaging
            §fGenerators by §e25%§f.
            
            §o"It is more than muscles.
            §oA dark power motivates the beast.\""""),

    CORRUPT_INTERVENTION_DISPLAY_NAME("perks.corruptIntervention.displayName", "Corrupt Intervention"),
    CORRUPT_INTERVENTION_DESCRIPTION("perks.corruptIntervention.description", """
            §fYour prayers invoke a dark power
            §fthat meddles with the Survivors'
            §fchances of survival.
            
            §fAt the start of the Trial,
            §fthe §e{generators} Generators
            §flocated farthest from you are
            §fblocked by The Entity for §e{seconds} §fseconds.
            
            §fCorrupt Intervention deactivates
            §fprematurely once the first Survivor
            §fis put into the Dying State.
            
            §o"It shall be known across the land
            §othat the Gods curse the unfaithful."
            §o— (The Tablet of Adiris, 3.7)"""),

    DARK_SENSE_DISPLAY_NAME("perks.darkSense.displayName", "Dark Sense"),
    DARK_SENSE_DESCRIPTION("perks.darkSense.description", """
            §fUnlocks potential in
            §fyour Aura-reading ability:
            
            §fEach time a Generator is
            §fcompleted, Dark Sense activates:
            
            §fThe Aura of the Killer is
            §frevealed to you for §e{seconds} §fseconds,
            §fas soon as they come within
            §e{range} §fblocks of your location,
            §fafter which Dark Sense deactivates.
            
            §o"Take it from an old-timer:
            §oSlow down, don't rush and
            §otry not to worry so much!
            §oThe best way to beat him
            §ois to know how he thinks."
            §o— Murf, The Lost Tapes"""),

    DECISIVE_STRIKE_DISPLAY_NAME("perks.decisiveStrike.displayName", "Decisive Strike"),
    DECISIVE_STRIKE_DESCRIPTION("perks.decisiveStrike.description", """
            §fUsing whatever is at hand,
            §fyou stab your aggressor in
            §fan ultimate attempt to escape.
            
            §fAfter being unhooked or
            §funhooking yourself, Decisive
            §fStrike activates for the next
            §e{seconds} §fseconds:
            
            §fWhen grabbed or picked up by
            §fthe Killer, succeed a Skill
            §fCheck to stab the Killer and
            §fescape from their grasp.
            §fStuns the Killer for §e{stunSeconds} §fseconds.
            §fCauses you to become the
            §fnext Obsession.
            
            §fDecisive Strike is deactivated
            §fprematurely when the Exit Gates
            §fare powered.
            §fDecisive Strike is disabled for
            §fthe remainder of the Trial after use.
            
            §fDecisive Strike is deactivated
            §fprematurely when performing a
            §fConspicuous Action and remains
            §fdisabled for the remainder of the Trial.
            
            §o"There is nothing to be scared of."
            §o— Laurie Strode"""),

    DELIVERANCE_DISPLAY_NAME("perks.deliverance.displayName", "Deliverance"),
    DELIVERANCE_DESCRIPTION("perks.deliverance.description", """
            §fAfter performing a Safe Hook
            §fRescue on another Survivor,
            §fDeliverance activates:
            
            §fGrants the ability to
            §fsuccessfully unhook yourself.
            §fAfter successfully unhooking
            §fyourself, you suffer from the
            §fBroken Status Effect for §e{seconds} §fseconds.
            
            §fDeliverance is not available
            §fduring the second Hook Stage
            §for if you are hooked as the
            §flast living Survivor in the Trial,
            §fregardless of your Hook Stage then.
            
            §o"I was raised by a strict man
            §owho taught me how to make
            §othe best of a bad situation."
            §o— Adam Francis"""),

    DESPERATE_MEASURES_DISPLAY_NAME("perks.desperateMeasures.displayName", "Desperate Measures"),
    DESPERATE_MEASURES_DESCRIPTION("perks.desperateMeasures.description", """
            §fYou refuse to fail, even
            §fduring your darkest hour.
            
            §fIncreases your Action speed
            §fin Healing and Unhooking
            §fby §e{percentage*100}% §ffor each injured,
            §fhooked, or dying Survivor,
            §fup to a maximum of §e{maxPercentage*100}%§f.
            
            §o"When they come with a
            §owrecking ball, build
            §ostronger walls."
            §o— Felix Richter"""),

    DISTORTION_DISPLAY_NAME("perks.distortion.displayName", "Distortion"),
    DISTORTION_DESCRIPTION("perks.distortion.description", """
            §fStart the Trial with §e{tokens} §fTokens.
           
            §fWhenever the Killer attempts to read your Aura,
            §fDistortion activates, consuming 1 Token, and
            §fthe following effects apply:
            
            §f- Blocks your Aura from being read for the next §e{seconds} §fseconds.
            §f- Suppresses the creation of Scratch Marks for the
            §f  next §e{seconds} §fseconds.
            
            §fFor every §e{rechargeSeconds} §fseconds you are within the Killer's
            §fTerror Radius, Distortion recharges 1 Token.
            
            §fDistortion cannot accumulate more Tokens than
            §fits initial count.
            
            §fDistortion does not activate when you are in the Dying State.
            
            §o"Death Fooled by the Cloak of Falcon Feathers.
            §oSketch inspired by a few sleepless nights during
            §owinter. Exploration of Norse mythology: bravery
            §ocan conceal your flaws, even when you are at your
            §omost vulnerable." — Jeff, pencil on tone paper, 12x12\""""),

    DYING_LIGHT_DISPLAY_NAME("perks.dyingLight.displayName", "Dying Light"),
    DYING_LIGHT_DESCRIPTION("perks.dyingLight.description", """
            §fEach time you hook a Survivor
            §fother than your Obsession,
            §fyou gain 1 Token:
            
            §fFor as long as the Obsession
            §fis alive, all other Survivors
            §fsuffer from a stack-able §e{percentage*100}%
            §fpenalty to Repairing and Healing
            §fspeeds per Token, up to a
            §fmaximum of §e{percentage*100*maxTokens}% §for §e{maxTokens} §fTokens.
            §fThe Obsession is unaffected by
            §fthis penalty and instead granted
            §fa permanent §e{percentage*100*maxTokens}% §fAction Speed
            §fbonus to Unhooking and Healing
            §fother Survivors.
            
            §o"This isn't a man..."
            §o— Dr Sam Loomis"""),

    EMPATHY_DISPLAY_NAME("perks.empathy.displayName", "Empathy"),
    EMPATHY_DESCRIPTION("perks.empathy.description", """
            §fUnlocks potential in your
            §fAura-reading ability:
            
            §fThe Auras of Survivors in
            §fthe Injured State or in
            §fthe Dying State within §e{range}
            §fblocks of your location are
            §frevealed to you.
            
            §fEmpathy does not reveal the
            §fAura of a Survivor being
            §fcarried by the Killer."""),

    ENDURING_DISPLAY_NAME("perks.enduring.displayName", "Enduring"),
    ENDURING_DESCRIPTION("perks.enduring.description", """
            §fYou are resilient to pain.
            
            §fYou reduce the duration of
            §fPallet Stuns by §e50%§f.
            
            §fEnduring has no effect while
            §fcarrying a Survivor.
            
            §o"He stops at nothing.\""""),

    HEX_CROWD_CONTROL_DISPLAY_NAME("perks.hexCrowdControl.displayName", "Hex: Crowd Control"),
    HEX_CROWD_CONTROL_DESCRIPTION("perks.hexCrowdControl.description", """
            §fA Hex that ensures those
            §flesser than you are
            §fproperly herded.
            
            §fWhenever a Survivor
            §fperforms a Rush Vault action,
            §fHex: Crowd Control triggers
            §fits effect:
            
            §fBlocks the vaulted Window
            §fto every Survivor for the
            §fnext §e{seconds} §fseconds.
            
            §fAll effects of the Hex
            §fPerk persist until its Hex
            §fTotem is cleansed or blessed.
            
            §o"You have no control.
            §oPeople like you never did."
            §o— Ji-Woon Hak"""),

    HEX_HAUNTED_GROUND_DISPLAY_NAME("perks.hexHauntedGround.displayName", "Hex: Haunted Ground"),
    HEX_HAUNTED_GROUND_DESCRIPTION("perks.hexHauntedGround.description", """
            §fTwo trapped Hex Totems
            §fwill spawn in the
            §fTrial Grounds.
            
            §fWhen either Hex Totem
            §fis cleansed or blessed,
            §fall Survivors suffer
            §ffrom the Exposed Status
            §fEffect for §e{seconds} §fseconds.
            §fThe second Hex Totem
            §fwill immediately turn
            §finto a Dull Totem.
            
            §o"Her home become profane.\""""),

    HEX_NOED_DISPLAY_NAME("perks.hexNOED.displayName", "Hex: No One Escapes Death"),
    HEX_NOED_DESCRIPTION("perks.hexNOED.description", """
            §fOnce the Exit Gates are powered,
            §fif there is still a Dull Totem
            §fremaining on the Map, Hex: No
            §fOne Escapes Death activates
            §fand lights it:
            
            §fGrants a §e{percentage*100}% §fHaste Status Effect.
            §fSurvivors suffer from a permanent
            §fExposed Status Effect.
            
            §fOnce the Status Effect is revealed
            §fto Survivors, Hex: No One Escapes
            §fDeath reveals the Aura of its Hex
            §fTotem to all Survivors within §e{range.min}
            §fblocks and gradually expands that
            §frange to §e{range.max} §fblocks over the course
            §fof §e{range.seconds} §fseconds.
            
            §o"And the beast became faster and
            §omore powerful as if The Entity's
            §oshadowy whips were lashing
            §oat its back.\""""),

    HEX_RUIN_DISPLAY_NAME("perks.hexRuin.displayName", "Hex: Ruin"),
    HEX_RUIN_DESCRIPTION("perks.hexRuin.description", """
            §fA Hex that affects the Generator
            §fRepair progress of all Survivors.
            
            §fWhenever a Generator is
            §fnot being repaired by a
            §fSurvivor, it will immediately
            §fand automatically regress
            §fits Repair progress at §e{percentage}%
            §fof the normal Regression speed.
            
            §fAll effects of the Hex Perk
            §fpersist until its Hex Totem
            §fis cleansed or blessed.
            
            §o"A curse is upon you.
            §oIt will cause your ruin.\""""),

    INSIDIOUS_DISPLAY_NAME("perks.insidious.displayName", "Insidious"),
    INSIDIOUS_DESCRIPTION("perks.insidious.description", """
            §fUnlocks the stealth ability.
            
            §fGrants the Undetectable Status
            §fEffect after standing
            §fstill for §e{seconds} §fseconds.
            
            §fThis effect lasts until you
            §fstart moving again."""),

    KINDRED_DISPLAY_NAME("perks.kindred.displayName", "Kindred"),
    KINDRED_DESCRIPTION("perks.kindred.description", """
            §fUnlocks potential in your
            §fAura-reading ability:
            
            §fWhile you are hooked:
            §f- The Auras of all Survivors
            §f  are revealed to one another.
            §f- Whenever the Killer is
            §f  within §e{selfRange} §fblocks of your Hook,
            §f  their Aura is revealed to all Survivors.
            
            §fWhile any other Survivor is hooked:
            §f- The Auras of all other
            §f  Survivors are revealed to you.
            §f- Whenever the Killer is within
            §f  §e{otherRange} §fblocks of the hooked Survivor,
            §f  their Aura is revealed to you.
            
            §o"Be kind to one another,
            §oWe're all in this together"
            §o— Sujan, The Lost Tapes"""),

    LETHAL_PURSUER_DISPLAY_NAME("perks.lethalPursuer.displayName", "Lethal Pursuer"),
    LETHAL_PURSUER_DESCRIPTION("perks.lethalPursuer.description", """
            §fYou have been designed to track
            §fdown and eliminate targets.
            
            §fAt the start of the Trial,
            §fthe Auras of all Survivors are
            §frevealed to you for §e{seconds} §fseconds.
            §fExtends the duration of a
            §fSurvivor's Aura being revealed
            §fto you by §e+{delay} §fseconds.
            
            §fLethal Pursuer benefits
            §ffrom its own effect.
            
            §o"...it knows what it wants and
            §owon't stop till it gets it."
            §o— Carlos Oliveira"""),

    LIGHTWEIGHT_DISPLAY_NAME("perks.lightweight.displayName", "Lightweight"),
    LIGHTWEIGHT_DESCRIPTION("perks.lightweight.description", """
            §fYour running is light and soft,
            §fmaking your tracks harder to follow.
            
            §fReduces the duration of your
            §fScratch Marks by §e{seconds} §fseconds.
            
            §o"Take it slow, he knows where
            §oyou have been... just like I have
            §oalways said: 'live slow and die old'."
            §o— Dylan, The Lost Tapes"""),


    LITHE_DISPLAY_NAME("perks.lithe.displayName", "Lithe"),
    LITHE_DESCRIPTION("perks.lithe.description", """
            §fPerforming a Rushed
            §fVault triggers Lithe:
            
            §fGrants a §e+{boost*100}% §fHaste
            §fStatus Effect for §e{seconds} §fseconds.
            
            §fLithe causes the Exhausted
            §fStatus Effect for §e{exhausted} §fseconds.
            §fLithe cannot be used
            §fwhen Exhausted.
            
            §o"U mad?" — Feng Min"""),

    MAKE_YOUR_CHOICE_DISPLAY_NAME("perks.makeYourChoice.displayName", "Make Your Choice"),
    MAKE_YOUR_CHOICE_DESCRIPTION("perks.makeYourChoice.description", """
            §fWhenever a Survivor is rescued
            §ffrom a Hook, while you are
            §ffarther than §e{range} §fblocks away,
            §fMake Your Choice activates:
            
            §fCauses the unhooking Survivor to
            §freveal their location to you.
            §fCauses them to suffer from the
            §fExposed Status Effect for §e{exposedTime} §fseconds.
            
            §fMake Your Choice has a
            §fcooldown of §e{cooldown} §fseconds.
            
            §o"You'd be surprised what tools
            §ocan save a life." — Amanda Young"""),

    OVERWHELMING_PRESENCE_DISPLAY_NAME("perks.overwhelmingPresence.displayName", "Overwhelming Presence"),
    OVERWHELMING_PRESENCE_DESCRIPTION("perks.overwhelmingPresence.description", """
            §fJust knowing you are near is
            §fenough to disturb your victims.
            
            §fSurvivors within your Terror
            §fRadius suffer from inefficiency:
            
            §fWhen using an Item, its Depletion
            §frate is increased by §e{percentage*100}%§f.
            
            §o"Shit!! I dropped the gauze!\""""),

    PLUNDERERS_INSTINCT_DISPLAY_NAME("perks.plunderersInstinct.displayName", "Plunderer's Instinct"),
    PLUNDERERS_INSTINCT_DESCRIPTION("perks.plunderersInstinct.description", """
            §fThe Auras of closed Chests within §e{range} §fblocks
            §fof your location are revealed to you.
            
            §fGrants a considerably better chance at
            §ffinding an Item of a higher Rarity from Chests.
            
            §o"The pioneers used to loot these babies for hours."
            §o- Aizeyu, The Lost Tapes"""),

    POP_GOES_THE_WEASEL_DISPLAY_NAME("perks.popGoesTheWeasel.displayName", "Pop Goes the Weasel"),
    POP_GOES_THE_WEASEL_DESCRIPTION("perks.popGoesTheWeasel.description", """
            §fA deep bond with The Entity
            §funlocks great strength.
            
            §fAfter hooking a Survivor,
            §fPop Goes the Weasel activates
            §ffor the next §e{seconds} §fseconds:
            
            §fPerforming the Damage Generator
            §fAction on a Generator instantly
            §fregresses it by §e-{percentage*100}% §fof its
            §fcurrent Progression
            §fNormal Generator Regression
            §fapplies afterwards.
            
            §fPop Goes the Weasel deactivates
            §fafter damaging a Generator or
            §fwhen its timer elapses."""),

    PROVE_THYSELF_DISPLAY_NAME("perks.proveThyself.displayName", "Prove Thyself"),
    PROVE_THYSELF_DESCRIPTION("perks.proveThyself.description", """
            §fFor every other Survivor repairing
            §fa Generator within §e{range} §fblocks,
            §fProve Thyself increases your
            §fRepair speed by §e{percentage*100}%§f,
            §fup to a maximum of §e{maxPercentage*100}%§f.
            
            §fThis effect is also applied to
            §fall other Survivors in range.
            
            §fSurvivors can only be affected
            §fby one instance of Prove Thyself
            §fat a time.
            
            §o"Show me what you can do!"
            §o— Dwight Fairfield"""),

    REMEMBER_ME_DISPLAY_NAME("perks.rememberMe.displayName", "Remember Me"),
    REMEMBER_ME_DESCRIPTION("perks.rememberMe.description", """
            §fWhenever the Obsession loses
            §fa Health State by any means,
            §fRemember Me gains §e+1 §fToken,
            §fup to a maximum of §e{maxTokens} §fTokens:
            
            §fIncreases the Opening time for
            §fExit Gates by §e+{secondsPerToken} §fseconds per Token,
            §fup to a maximum of §e{maxTokens*secondsPerToken} §fseconds,
            §ffor all Survivors other
            §fthan the Obsession.
            §fThe Obsession is exempt
            §ffrom this penalty.
            
            §o"You don't remember? You must.
            §oYou're my number one, and you'll
            §onever wake up again." — Freddy Krueger"""),

    RESURGENCE_DISPLAY_NAME("perks.resurgence.displayName", "Resurgence"),
    RESURGENCE_DESCRIPTION("perks.resurgence.description", """
            §fYou have come back from near
            §fimpossible odds... and you
            §fwill do it again.
            
            §fBeing unhooked or unhooking
            §fyourself grants you
            §e{percentage*100}% §fHealing progress.
            
            §o"It's my turn, bitch!"
            §o— Jill Valentine"""),

    SAVE_THE_BEST_FOR_LAST_DISPLAY_NAME("perks.saveTheBestForLast.displayName", "Save the Best for Last"),
    SAVE_THE_BEST_FOR_LAST_DESCRIPTION("perks.saveTheBestForLast.description", """
            §fWhenever you hit a Survivor other
            §fthan your Obsession with a Basic
            §fAttack, Save the Best for Last
            §fgains §e+1 Token§f, up to a maximum of §e{maxTokens}§f.
            
            §fGrants a stack-able §e-{percentage}% §fCool-down
            §freduction on successful Basic Attacks
            §fper Token, up to a maximum of §e{percentage*maxTokens}%§f.
            
            §fWhenever you hit your Obsession
            §fwith a Basic or Special Attack,
            §fSave the Best for Last loses §c-{lostTokens} §fTokens.
            
            §fWhen the Obsession is sacrificed
            §for killed, Save the Best for Last
            §ffreezes its current Token count.
            
            §o"Death has come to your little town,
            §oSheriff." — Dr Sam Loomis"""),

    SELF_CARE_DISPLAY_NAME("perks.selfCare.displayName", "Self-Care"),
    SELF_CARE_DESCRIPTION("perks.selfCare.description", """
            §fUnlocks the Self-Care ability,
            §fallowing you to self-heal without
            §fneeding a Med-Kit at §e{percentage*100}% §fof the
            §fnormal Healing speed."""),

    SLOPPY_BUTCHER_DISPLAY_NAME("perks.sloppyButcher.displayName", "Sloppy Butcher"),
    SLOPPY_BUTCHER_DESCRIPTION("perks.sloppyButcher.description", """
            §fYou know where to hit
            §fto make them bleed.
            
            §fWounds inflicted by Basic Attacks
            §fcause Survivors to suffer from
            §fthe Haemorrhage and Mangled Status
            §fEffects for §e{seconds} §fseconds.
            §fIncreases the Regression rate at
            §fwhich partial Healing Progression
            §fis lost because of Haemorrhage by §e+{haemorrhagePercentage*100}%§f.
            
            §o"It is in its sadistic nature.
            §oThere is no swift kill as it
            §odelights in the obscene spectacle
            §oof our agonising suffering.\""""),

    SMASH_HIT_DISPLAY_NAME("perks.smashHit.displayName", "Smash Hit"),
    SMASH_HIT_DESCRIPTION("perks.smashHit.description", """
            §fWhen your rival makes a mistake,
            §fyou seize the opportunity.
            
            §fStunning the Killer with a
            §fPallet triggers Smash Hit:
            
            §fGrants a §e+{boost*100}% §fHaste
            §fStatus Effect for §e{seconds} §fseconds.
            
            §fSmash Hit causes the
            §fExhausted Status Effect
            §ffor §e{exhausted} §fseconds.
            §fSmash Hit cannot be
            §fused when Exhausted.
            
            §o"I have dealt with psychopaths
            §oin suits. You're just uglier
            §oand worse dressed." — Yun-Jin Lee"""),

    SPRINT_BURST_DISPLAY_NAME("perks.sprintBurst.displayName", "Sprint Burst"),
    SPRINT_BURST_DESCRIPTION("perks.sprintBurst.description", """
            §fStarting to run
            §ftriggers Sprint Burst:
            
            §fGrants a §e+{boost*100}% §fHaste
            §fStatus Effect for §e{seconds} §fseconds.
            
            §fSprint Burst causes the
            §fExhausted Status Effect
            §ffor §e{exhausted} §fseconds.
            §fSprint Burst cannot be
            §fused when Exhausted.
            
            §o"See you if you can
            §ocatch up..." — Meg Thomas"""),

    STARSTRUCK_DISPLAY_NAME("perks.starstruck.displayName", "Starstruck"),
    STARSTRUCK_DESCRIPTION("perks.starstruck.description", """
            §fYour unmatched showmanship
            §fdazzles all.
            
            §fWhen carrying a Survivor,
            §fStarstruck activates:
            §fSurvivors suffer from the
            §fExposed Status Effect while
            §fin your Terror Radius.
            §fThe Status Effect lingers
            §ffor §e{seconds} §fseconds after leaving
            §fyour Terror Radius.
            
            §fAfter hooking or dropping
            §fthe carried Survivor,
            §fStarstruck deactivates:
            §fThe Status Effect persists
            §ffor §e{seconds} §fseconds for any Survivor
            §finside your Terror Radius
            §fat that moment.
            
            §fStarstruck has a cool-down of
            §e{cooldown} §fseconds once the Survivor
            §fis no longer being carried.
            
            §o"Enjoy this moment, few get
            §oso close." — Ji-Woon Hak"""),

    STREETWISE_DISPLAY_NAME("perks.streetwise.displayName", "Streetwise"),
    STREETWISE_DESCRIPTION("perks.streetwise.description", """
            §fLong nights out taught you to
            §fdo a lot with what you've got.
            
            §fReduces your Items' Consumption
            §frate by §e{percentage*100}%§f.
            §frange of §e{range} blocks§f.
            
            §fStreetwise extends its effect to
            §fall other Survivors within §e{range} §fblocks
            §fof your location and lingers for §e{linger/20} seconds§f.
            
            §o"You're doing it wrong!
            §oLet me show you how it's done."
            §o- Nea Karlsson"""),

    SURGE_DISPLAY_NAME("perks.surge.displayName", "Surge"),
    SURGE_DESCRIPTION("perks.surge.description", """
            §fYour eerie presence charges the air
            §fand interferes with technology.
            
            §fWhenever you put a Survivor into
            §fthe Dying State, all Generators
            §fwithin §e{range} §fblocks of your location
            §finstantly explode and start regressing.
            
            §fInstantly regresses affected
            §fGenerators by §e{percentage*100}%§f.
            
            §o"The creature appears to have some
            §ounknown influence over electricity
            §oand nearby electronics."
            §o— Hawkins National Laboratory"""),

    THANATOPHOBIA_DISPLAY_NAME("perks.thanatophobia.displayName", "Thanatophobia"),
    THANATOPHOBIA_DESCRIPTION("perks.thanatophobia.description", """
            §fTheir courage fades in the face of
            §ftheir undeniable mortality.
            
            §fEach injured, dying, or hooked
            §fSurvivor afflicts Survivors with a
            §fstack-able §e{percentage*100}% §fAction Speed penalty
            §fto Repairing, Sabotaging, and Cleansing,
            §fup to a maximum of §e{percentage*400}%§f.
            §fIncreases the Action Speed penalty
            §fby a further §e{extraPercentage*100}%§f, if there are §e4
            §fSurvivors, who are either injured,
            §fdying, or hooked at the same time.
            
            §o"She plays with us and
            §orevels in our pain.\""""),

    UNBREAKABLE_DISPLAY_NAME("perks.unbreakable.displayName", "Unbreakable"),
    UNBREAKABLE_DESCRIPTION("perks.unbreakable.description", """
            §fPast battles have taught you
            §fa thing or two about survival.
            
            §fOnce per Trial, you can
            §fcompletely recover from the Dying State.
            
            §fYour Recovery speed is
            §fincreased by §e{percentage*100}%§f.
            
            §o"Goddammit, I am seriously FUBAR!"
            §o— Bill Overbeck"""),

    UNNERVING_PRESENCE_DISPLAY_NAME("perks.unnervingPresence.displayName", "Unnerving Presence"),
    UNNERVING_PRESENCE_DESCRIPTION("perks.unnervingPresence.description", """
            §fYour presence alone instils great fear.
            
            §fSurvivors repairing or healing within
            §fyour Terror Radius suffer from the
            §ffollowing effects:
            
            §fIncreases the Trigger odds
            §fof Skill Check by §e{oddPercentage*100}%§f.
            §fDecreases the Success zone
            §fof Skill Checks by §e{zonePercentage*100}%§f.
            
            §o"Its presence befalls us.\""""),

    UNRELENTING_DISPLAY_NAME("perks.unrelenting.displayName", "Unrelenting"),
    UNRELENTING_DESCRIPTION("perks.unrelenting.description", """
            §fYou recuperate faster from missed
            §fattacks made with your main weapon.
            
            §fReduces the Cool-down of missed
            §fBasic Attacks by §e{percentage*100}%§f."""),

    WE_ARE_GONNA_LIVE_FOREVER_DISPLAY_NAME("perks.weAreGonnaLiveForever.displayName", "We're Gonna Live Forever"),
    WE_ARE_GONNA_LIVE_FOREVER_DESCRIPTION("perks.weAreGonnaLiveForever.description", """
            §fYour few friends deserve the best protection.
            §fIncreases your Healing speed by §e{percentage*100}%§f
            §fwhen healing dying Survivors..
            
            §fPerforming any of the following
            §factions grants +1 Token:
            
            §f- Performing a Safe Hook Rescue
            §f- Taking a Protection Hit for an injured Survivor
            §f- Stunning the Killer to rescue a carried Survivor
            
            §fAny dying Survivor you heal back to injured
            §fbenefits from the following effect
            §fwhile consuming -1 Token:
            
            §fGrants the Endurance Status Effect for §e{seconds} §fseconds.
            §fEndurance is cancelled prematurely when
            §fperforming a Conspicuous Action.
            
            §o"Come on then, let's ave' it! I don't
            §ogive a shit pal." — David King"""),

    WE_WILL_MAKE_IT_DISPLAY_NAME("perks.weWillMakeIt.displayName", "We'll Make It"),
    WE_WILL_MAKE_IT_DESCRIPTION("perks.weWillMakeIt.description", """
            §fHelping others
            §fheightens your morale.
            
            §fIncreases your Altruistic
            §fHealing speed by §e{percentage*100}% §ffor
            §fthe next §e{seconds} §fseconds whenever
            §fyou rescue another Survivor
            §ffrom a Hook
            
            §o"I am confident we can all
            §oescape in one piece if we
            §ohelp each other.\""""),
    ;

    private final String path;
    private final String defaultText;

    PerkLanguageTextEnum(String path, String defaultText) {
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
