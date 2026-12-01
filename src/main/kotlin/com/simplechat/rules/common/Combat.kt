package com.simplechat.rules.common

import com.simplechat.engine.ChatRules
import com.simplechat.engine.RuleAction
import com.simplechat.rules.Category
import com.simplechat.rules.Fmt
import com.simplechat.rules.Group
import com.simplechat.rules.Section
import com.simplechat.rules.Tab
import com.simplechat.rules.rules

/** Lignes de boss et chiffres de dégâts, valables sur toutes les îles. */
object Combat {

    val BOSS = Group("boss", "Boss messages", Category.SKYBLOCK, Section.COMBAT, RuleAction.HIDE,
        description = "[BOSS] / [STATUE] dialog, '… has spawned!', 'ARACHNE DOWN!' shouts",
        tab = Tab.COMBAT)
    val DAMAGE = Group("damageSpam", "Damage numbers", Category.SKYBLOCK, Section.COMBAT, RuleAction.GREY,
        tab = Tab.COMBAT)
    val KILL_COMBO = Group("killCombo", "Kill combo", Category.SKYBLOCK, Section.COMBAT, RuleAction.GREY,
        tab = Tab.COMBAT)
    val MOB_ABILITY = Group("mobAbility", "Mob abilities", Category.SKYBLOCK, Section.COMBAT, RuleAction.GREY,
        tab = Tab.COMBAT)
    val PLAYER_DEATH = Group("playerDeath", "Player deaths", Category.SKYBLOCK, Section.COMBAT, RuleAction.GREY,
        description = "'☠ Player was killed by …' — other players only, yours stays",
        tab = Tab.COMBAT)
    val BESTIARY = Group("bestiary", "Bestiary milestones", Category.SKYBLOCK, Section.COMBAT, RuleAction.COMPACT,
        description = "The BESTIARY block, merged into one line",
        tab = Tab.COMBAT)
    val ARACHNE = Group("arachne-summon", "Arachne summons", Category.SKYBLOCK, Section.COMBAT, RuleAction.HIDE,
        description = "'☄ Player placed an Arachne's Calling!' and its Crystal, from everyone in the Den",
        tab = Tab.COMBAT)
    val COMBAT_HEAL = Group("combat", "Combat / heal", Category.SKYBLOCK, Section.COMBAT, RuleAction.HIDE,
        description = "Damage taken, healing, buffs, tethers, orbs",
        tab = Tab.COMBAT)

    private val BOSS_TAG = Regex("\\[(?:BOSS|STATUE)]\\s*")
    private val SPACES = Regex("\\s+")

    val rules =
        rules(BESTIARY) {
            // Jamais atteinte en jeu : BestiaryBlock tranche avant. Elle existe pour le réglage
            // et pour montrer dans l'aperçu ce que la fusion produit.
            rule("bestiary-block", RuleAction.COMPACT,
                "^BESTIARY$",
                compact = { "§6§lBESTIARY §r§bDropship §73 §8➡ §b4 §8· §b+1 SkyBlock XP §8· §6Milestone §e366" },
                sample = "§f §6§lBESTIARY")
        } +
        rules(BOSS) {
            // Arachne et compagnie parlent tagées « [BOSS] » ou nues selon les cas : les deux comptent.
            // Les boss d'étage des Catacombes ont leur propre réglage, côté Dungeons.
            rule("boss", RuleAction.HIDE,
                "^\\[(?:BOSS|STATUE)] |^(?:${ChatRules.WORLD_BOSSES}): |^ *[A-Z][A-Z ]+ DOWN!| has spawned!$",
                compact = { it.raw.replaceFirst(BOSS_TAG, "") },
                sample = "§c[BOSS] Arachne§r§f: You dare disturb me?")
        } +
        rules(ARACHNE) {
            // Tout le monde pose ses callings dans la Den : quatre lignes par invocation, une par
            // joueur. Le Crystal se dit sans apostrophe et sans compteur, il réveille seul.
            rule("arachne-summon", RuleAction.HIDE,
                "^☄ (\\S+) placed an Arachne(?:'s)? (Calling|Crystal)!(?: (Something is awakening!))?(?: \\((\\d+)/(\\d+)\\))?$",
                compact = {
                    "§5☄ ${Fmt.rawSpan(it.raw, it[1], "§7")} §8· §d${it[2]}" +
                        (if (it[4].isEmpty()) "" else " §8· §e${it[4]}/${it[5]}") +
                        (if (it[3].isEmpty()) "" else " §cawakening")
                },
                sample = "§4☄ §aThe_Maxi §eplaced an §9Arachne's Calling! §e(1/4)")
        } +
        rules(DAMAGE) {
            rule("damage-spam", RuleAction.GREY,
                "^Your (.+?) hit \\d+ enem(?:y|ies) for ([0-9,.]+) damage\\.",
                compact = { "§6${it[1]} §7· §c${Fmt.shortNum(it[2])}" },
                sample = "Your Implosion hit 4 enemies for 2,637,430.3 damage.")
        } +
        rules(KILL_COMBO) {
            rule("kill-combo", RuleAction.GREY,
                "^\\+(\\d+) Kill Combo (.*)$",
                compact = {
                    "§6+${it[1]} Combo §7" + it[2].replace("✯", "").replace(SPACES, " ").trim()
                },
                sample = "+5 Kill Combo §6+3% §b✯ Magic Find",
                title = "Kill combo gained")
            rule("kill-combo-expired", RuleAction.HIDE,
                "^Your Kill Combo has expired! You reached a (\\d+) Kill Combo!",
                compact = { "§7Combo ended §8· §f${it[1]}" },
                sample = "§cYour Kill Combo has expired! You reached a 30 Kill Combo!",
                title = "Kill combo expired")
        } +
        rules(MOB_ABILITY) {
            rule("mob-ability", RuleAction.GREY,
                "^.+ used (.+?) on you hitting you for ([0-9,.]+) damage",
                compact = { "§c${it[1]} §7· §f-${Fmt.shortNum(it[2])}" },
                sample = "The Zombie Soldier used Slam on you hitting you for 1,200 damage")
        } +
        rules(PLAYER_DEATH) {
            // Ta propre mort ("☠ You died.") n'est pas prise : c'est une information, pas du bruit.
            rule("player-death", RuleAction.GREY,
                "^☠ (?!You )(\\S+) (.+?)\\.?$",
                compact = { "§c☠ ${Fmt.rawSpan(it.raw, it[1], "§7")} §8· ${cause(it.raw, it[2])}" },
                sample = "§c ☠ §r§7Timo §r§7was killed by §r§cKuudra§r§7.")
        }

    // Les morts sans tueur, dites en un mot.
    private val CAUSES = mapOf(
        "fell to their death" to "fell",
        "fell into the void" to "void",
        "burnt to death" to "burnt",
        "burned to death" to "burnt",
        "starved to death" to "starved",
        "was blown up" to "blown up",
    )

    /** "was killed by Kuudra and became a ghost" -> "§cKuudra §8(ghost)" : le tueur garde sa
     *  couleur, le reste de la phrase saute. */
    private fun cause(raw: String, text: String): String {
        val ghost = text.endsWith(" and became a ghost")
        val body = text.removeSuffix(" and became a ghost")
        val killer = body.removePrefix("was killed by ")
        val short = if (killer != body) Fmt.rawSpan(raw, killer, "§c") else "§7" + (CAUSES[body] ?: body)
        return if (ghost) "$short §8(ghost)" else short
    }

    /** Le tout-venant du combat : un seul réglage, évalué après les règles précises. */
    val spam =
        rules(COMBAT_HEAL) {
            rule("combat-hit-you", RuleAction.HIDE,
                "^(.+?) (?:hit|burnt) you for ([\\d,.]+) (?:true )?damage",
                compact = { "§c-${Fmt.shortNum(it[2])} §7(${Fmt.src(it[1])})" },
                sample = "§cGoldor's TNT Trap hit you for 1,200 true damage",
                title = "Damage taken")
            // "Took 6❤ (ICED) from Twinclaws!" : le coeur distingue ces lignes du "Took N coins".
            rule("combat-took-hearts", RuleAction.HIDE,
                "^Took ([\\d,.]+)❤ (?:\\((.+?)\\) )?from (.+?)!",
                compact = { "§c-${it[1]}❤ §7(${it[3]})" + if (it[2].isEmpty()) "" else " §8${it[2].lowercase()}" },
                sample = "§cTook 6❤ (ICED) from §cTwinclaws§c!",
                title = "Hearts taken")
            rule("combat-self-heal", RuleAction.HIDE,
                "^You healed yourself for ([\\d,.]+) health!",
                compact = { "§a+${Fmt.shortNum(it[1])}❤" },
                sample = "§aYou healed yourself for 500 health!",
                title = "Self heal")
            rule("combat-invulnerable", RuleAction.HIDE,
                "^You need to kill the (.+?)(?:'s)? hatchlings before it can be damaged again!",
                compact = { "§c${it[1]} §7immune §8· kill the hatchlings" },
                sample = "§cYou need to kill the Broodfather's hatchlings before it can be damaged again!",
                title = "Boss immune")
            rule("combat-explosion", RuleAction.HIDE,
                "^A (.+) exploded, hitting you for ([\\d,.]+) damage",
                compact = { "§c-${Fmt.shortNum(it[2])} §7(${it[1]})" },
                sample = "A Crypt Wither Skull exploded, hitting you for 3,400 damage.",
                title = "Explosion damage")
            rule("combat-healed", RuleAction.HIDE,
                "^You were healed for ([\\d,.]+) health",
                compact = { "§a+${Fmt.shortNum(it[1])}❤" },
                sample = "§aYou were healed for 500 health!",
                title = "You were healed")
            rule("combat-healed-by", RuleAction.HIDE,
                "^(.+?) healed you for ([\\d,.]+) health",
                compact = { "§a+${Fmt.shortNum(it[2])}❤ §7(${Fmt.src(it[1])})" },
                sample = "§aMeteoFrance healed you for 500 health!",
                title = "Healed by someone")
            rule("combat-absorption", RuleAction.HIDE,
                "^You gained ([\\d,.]+) HP worth of absorption",
                compact = { "§e+${Fmt.shortNum(it[1])} absorption" },
                sample = "§eYou gained 250 HP worth of absorption for 3s from Timo!",
                title = "Absorption gained")
            rule("combat-strength", RuleAction.HIDE,
                "^(.+) granted you ([\\d,.]+) strength for 20 seconds!",
                compact = { "§4+${it[2]}❁ §7(20s)" },
                sample = "§cTimo granted you 50 strength for 20 seconds!",
                title = "Strength granted")
            rule("combat-tether", RuleAction.HIDE,
                "^(.+) formed a tether with you!$",
                compact = { "§a⚯ ${Fmt.rawSpan(it.raw, it[1])}" },
                sample = "§aTimo formed a tether with you!",
                title = "Tether formed")
            rule("combat-orb-taken", RuleAction.HIDE,
                "^(.+) picked up your (.+) Orb!",
                compact = { "§d⬤ §7${it[2]} (${it[1]})" },
                sample = "§dTimo picked up your Mana Flux Orb!",
                title = "Your orb picked up")
            rule("combat-orb-picked", RuleAction.HIDE,
                "^You picked up a (.+) Orb from (.+?) healing you",
                compact = { "§d⬤ §7${it[1]} (${it[2]})" },
                sample = "§dYou picked up a Radiant Orb from Timo healing you for 120 health!",
                title = "Orb picked up")
            rule("combat-heal-buff", RuleAction.HIDE,
                "BUFF! You (?:were splashed by .+ with Healing VIII!|have gained Healing V!)",
                sample = "§aBUFF! You have gained Healing V!",
                title = "Healing buff")
            rule("combat-bone-plating", RuleAction.HIDE,
                "Your bone plating reduced the damage you took by .+!",
                compact = { "§aBone plating §7absorbed" },
                sample = "§aYour bone plating reduced the damage you took by 20%!",
                title = "Bone plating")
            rule("combat-mute", RuleAction.HIDE,
                "Mute silenced you!",
                sample = "§cMute silenced you!",
                title = "Mute silenced you")
            rule("combat-shiver", RuleAction.HIDE,
                "A shiver runs down your spine\\.\\.\\.",
                sample = "§7A shiver runs down your spine...",
                title = "Shiver down your spine")
            rule("combat-used-on-you", RuleAction.HIDE,
                "^(.+) used (.+) on you!$",
                compact = { "§c${it[2]} §7(${Fmt.src(it[1])})" },
                sample = "The Frozen Adventurer used Ice Spray on you!",
                title = "Ability used on you")
            // Filet générique, en dernier : tout ce qui frappe sans forme connue.
            rule("combat-generic-hit", RuleAction.HIDE,
                ".+ (?:struck|hit|exploded) .+ (?:for |you for ).+",
                sample = "§cSomething struck Timo for 400 damage",
                title = "Other damage lines")
        }
}
