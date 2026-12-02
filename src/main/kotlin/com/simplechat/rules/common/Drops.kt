package com.simplechat.rules.common

import com.simplechat.config.MagicFindStyle
import com.simplechat.config.RareDropStyle
import com.simplechat.engine.RuleAction
import com.simplechat.rules.Category
import com.simplechat.rules.Fmt
import com.simplechat.rules.Group
import com.simplechat.rules.Match
import com.simplechat.rules.Section
import com.simplechat.rules.Tab
import com.simplechat.rules.rules

/** Essences, bonus d'XP, rappels de récompenses, radio, charmes. */
object Drops {

    val ESSENCE = Group("essence", "Essence", Category.SKYBLOCK, Section.DROPS, RuleAction.HIDE,
        description = "Essence found, the Wither Essence bonus, unlocks and the end-of-run recap",
        tab = Tab.ECONOMY)
    // Id = celui de sa phrase d'avant le découpage : un groupe d'une règle écrit son propre id,
    // et le joueur garde son réglage.
    val SHARD_CHARM = Group("shard-charmed", "Shard charmed", Category.SKYBLOCK, Section.DROPS, RuleAction.HIDE,
        description = "'You charmed a … and captured its Shard'",
        tab = Tab.ECONOMY)
    val RARE_DROP = Group("rareDrop", "Rare drops", Category.SKYBLOCK, Section.RARE_DROPS, RuleAction.COMPACT,
        description = "RARE, VERY RARE and CRAZY RARE drops — the two settings above shape the line",
        tab = Tab.ECONOMY)
    val SKYBLOCK_XP = Group("skyblockXp", "SkyBlock XP gains", Category.SKYBLOCK, Section.XP, RuleAction.COMPACT,
        description = "Every '+N SkyBlock XP' line, shortened but never hidden",
        tab = Tab.ECONOMY)
    val XP_BONUS = Group("xpGains", "XP and bonuses", Category.SKYBLOCK, Section.XP, RuleAction.COMPACT,
        description = "RNG meter, Event EXP, skill XP bonus and the experience team bonus",
        tab = Tab.ECONOMY)
    val REWARDS = Group("rewards", "Event rewards", Category.SKYBLOCK, Section.ECONOMY, RuleAction.HIDE,
        description = "Unclaimed event rewards and the 'CLICK HERE to claim' reminder",
        tab = Tab.ECONOMY)

    /**
     * Déclarée avant tout le reste : un gain d'XP SkyBlock est traité ici et par aucune autre règle.
     * Le milestone reste, la progression (69/100) saute. Ancrée des deux côtés : un pavé multi-ligne
     * (COLLECTION LEVEL UP) qui contient un gain d'XP n'est pas un gain d'XP.
     */
    val skyblockXp = rules(SKYBLOCK_XP) {
        rule("skyblock-xp", RuleAction.COMPACT,
            "^\\+([\\d,.]+) SkyBlock XP(?: \\((?![\\d,]+/[\\d,]+\\))(.+?)\\))?(?: \\([\\d,]+/[\\d,]+\\))?$",
            compact = { Fmt.indent(it.raw) + "§b+${it[1]} SB XP" + if (it[2].isEmpty()) "" else " §7(${it[2]})" },
            sample = "§b+2 SkyBlock XP §7(Bag Upgrades) §8(69/100)")
    }

    /** Ligne d'un drop rare. [tier] 1/2/3 = RARE / VERY / CRAZY : il décide du nombre de "+"
     *  et du cri complet. [m] porte l'objet en 1 et le Magic Find en 2. */
    private fun dropLine(m: Match, tier: Int): String {
        val gold = Fmt.rawColor(m.raw, "RARE DROP!", "§6")
        val head = when (m.cfg.rareDropStyle) {
            RareDropStyle.ITEM -> ""
            // Un + par palier : le cri complet répète à chaque ligne ce que la couleur dit déjà.
            RareDropStyle.SHORT -> gold + "+".repeat(tier) + " §r"
            RareDropStyle.FULL -> gold + "§l" +
                when (tier) { 3 -> "CRAZY RARE!"; 2 -> "VERY RARE!"; else -> "RARE DROP!" } + " §r"
        }
        // La queue a sa propre couleur : elle suit l'objet sans lui disputer la ligne.
        val tail = "§#%06X".format(m.cfg.rareDropMagicFindColor and 0xFFFFFF)
        val mf = if (m[2].isEmpty()) "" else when (m.cfg.rareDropMagicFind) {
            MagicFindStyle.OFF -> ""
            // Le symbole qu'Hypixel emploie lui-même pour le Magic Find.
            MagicFindStyle.STAR -> " $tail(+${m[2]}✯)"
            MagicFindStyle.TEXT -> " $tail(+${m[2]} Magic Find)"
        }
        return head + Fmt.rawSpan(m.raw, m[1]) + mf
    }

    fun isSkyblockXp(clean: String): Boolean = skyblockXp.any { it.match(clean, clean) != null }

    val rules = rules(ESSENCE) {
        rule("essence-found", RuleAction.HIDE,
            "^ESSENCE! .+ found ([\\d,]+) (.+) Essence!",
            compact = { "§d+${it[1]} ${it[2]} Essence" },
            sample = "§dESSENCE! §fTimo §dfound 3 Wither Essence!",
            title = "Essence found")
        rule("wither-essence-bonus", RuleAction.HIDE,
            "^.+ found a Wither Essence! Everyone gains an extra essence!$",
            compact = { "§d+1 Wither Essence" },
            sample = "§dTimo found a Wither Essence! Everyone gains an extra essence!",
            title = "Wither Essence bonus")
        rule("essence-unlocked", RuleAction.HIDE,
            ".+ unlocked .+ Essence.+",
            sample = "§dTimo unlocked Wither Essence x3!",
            title = "Essence unlocked")
        // Sous-ligne de récap de fin de donjon : indentée en jeu, aplatie par clean().
        rule("essence-recap", RuleAction.HIDE,
            "^.+ Essence x[\\d,]+$",
            sample = "    Wither Essence x5",
            title = "Essence recap line")
    } + rules(SHARD_CHARM) {
        rule("shard-charmed", RuleAction.HIDE,
            "^(?:CHARM|SALT) You charmed a (.+) and captured its Shard\\.",
            compact = { "§a+ §fShard §7(${it[1]})" },
            sample = "§dCHARM §fYou charmed a Flare and captured its Shard.")
    } + rules(RARE_DROP) {
        // Un palier = une règle, donc un réglage chacun : on peut masquer les drops ordinaires
        // et garder les VERY / CRAZY. Chaque pattern porte son propre cri, pas d'ordre à respecter.
        // L'objet ne peut pas contenir de "(" : sans ça il avalerait la parenthèse du Magic Find et
        // en perdrait la fermeture. S'il en contient une, la règle ne matche pas et la ligne passe
        // intacte — mieux vaut ne rien faire que découper de travers.
        rule("rare-drop", RuleAction.COMPACT,
            "^RARE DROP! (?:You dropped )?\\(?([^(]+?)\\)?!?(?: \\(\\+([\\d,]+)[^)]*Magic Find\\))?$",
            compact = { dropLine(it, 1) },
            sample = "§6§lRARE DROP! §r§9Enchanted Rotten Flesh §r§b(+130 Magic Find)",
            title = "Rare drop")
        rule("rare-drop-very", RuleAction.COMPACT,
            "^VERY RARE DROP! \\(?([^(]+?)\\)?!?(?: \\(\\+([\\d,]+)[^)]*Magic Find\\))?$",
            compact = { dropLine(it, 2) },
            sample = "§6§lVERY RARE DROP! §r§9(Revenant Viscera) §r§b(+95 Magic Find)",
            title = "Very rare drop")
        rule("rare-drop-crazy", RuleAction.COMPACT,
            "^CRAZY RARE DROP! \\(?([^(]+?)\\)?!?(?: \\(\\+([\\d,]+)[^)]*Magic Find\\))?$",
            compact = { dropLine(it, 3) },
            sample = "§6§lCRAZY RARE DROP! §r§9(Smoldering VI) §r§b(+134 Magic Find)",
            title = "Crazy rare drop")
    } + rules(XP_BONUS) {
        // XP : raccourci, jamais masqué par défaut — un gain qu'on ne voit plus passe pour perdu.
        rule("rng-meter", RuleAction.COMPACT,
            "^RNG Meter - ([\\d,]+) Stored XP$",
            compact = { "§dRNG §8· §f${it[1]} XP" },
            sample = "§dRNG Meter §8- §f240 Stored XP",
            title = "RNG meter")
        rule("exp-from-playing", RuleAction.COMPACT,
            "^You earned ([\\d,]+) (Event EXP|GEXP) from playing ",
            compact = { if (it[2] == "GEXP") "§2+${it[1]} GEXP" else "§e+${it[1]} Event EXP" },
            sample = "§eYou earned 633 Event EXP from playing SkyBlock!",
            title = "Event EXP / GEXP earned")
        rule("skill-xp-bonus", RuleAction.COMPACT,
            "^BONUS! Temporarily earn (\\d+)% more skill experience!",
            compact = { "§e+${it[1]}% skill XP" },
            sample = "§eBONUS! Temporarily earn 25% more skill experience!",
            title = "Skill XP bonus")
        rule("experience-team-bonus", RuleAction.GREY,
            "Experience Team Bonus",
            sample = "§e+120 Experience Team Bonus",
            title = "Experience team bonus")
    } + rules(REWARDS) {
        rule("unclaimed", RuleAction.HIDE,
            "You have .+ unclaimed .+",
            sample = "§eYou have 3 unclaimed event rewards!",
            title = "Unclaimed rewards")
        // OFF de base : la ligne porte le clic qui ouvre le menu des récompenses, la cacher
        // d'office retire le bouton.
        rule("claim-reminder", RuleAction.OFF,
            "^(?:>>> CLICK HERE to claim! <<<|Event rewards are deleted after 10 SkyBlock years!)$",
            sample = "   >>> CLICK HERE to claim! <<<",
            title = "Claim reminder")
    }
}
