package com.simplechat.rules.islands

import com.simplechat.engine.RuleAction
import com.simplechat.rules.Category
import com.simplechat.rules.Fmt
import com.simplechat.rules.Group
import com.simplechat.rules.Section
import com.simplechat.rules.Tab
import com.simplechat.rules.rules

/** Pêche : trophées, prises, Golden Fish des lacs de lave, hotspots. */
object Fishing {

    val TROPHY = Group("fishing-trophy", "Trophy catch", Category.SKYBLOCK, Section.GENERAL, RuleAction.COMPACT,
        description = "'TROPHY FISH!' and 'TROPHY FROG!', compact keeps the species and its tier",
        tab = Tab.FISHING)
    val GOOD_CATCH = Group("fishing-good-catch", "Good catch", Category.SKYBLOCK, Section.GENERAL, RuleAction.COMPACT,
        description = "'GOOD CATCH! You caught a ...', the item keeps its rarity color",
        tab = Tab.FISHING)
    val DOUBLE_HOOK = Group("fishing-double-hook", "Double hook", Category.SKYBLOCK, Section.GENERAL, RuleAction.COMPACT,
        description = "Both of Hypixel's wordings, with or without the 'Woot woot!'",
        tab = Tab.FISHING)
    val HOTSPOT = Group("fishing-hotspot", "Hotspot gone", Category.SKYBLOCK, Section.GENERAL, RuleAction.COMPACT,
        description = "A fishing hotspot fading away",
        tab = Tab.FISHING)
    // Le pavé est fusionné hors du registre (neuf messages en un) : ce groupe porte le réglage.
    val LILY = Group("fishing-lily", "Lily-splosion rewards", Category.SKYBLOCK, Section.GENERAL, RuleAction.COMPACT,
        description = "The Exploding Frog block, merged into one line",
        tab = Tab.FISHING)
    // Une prière par étape : deux d'entre elles ne disent rien et spamment, deux comptent.
    val GOLDEN_FISH = Group("fishing-golden-fish", "Golden Fish", Category.SKYBLOCK, Section.LAVA, RuleAction.COMPACT,
        description = "The five steps of a Golden Fish fight, in the Crimson Isle lava",
        tab = Tab.FISHING)

    private val TIERS = mapOf(
        "BRONZE" to "§8Bronze", "SILVER" to "§7Silver",
        "GOLD" to "§6Gold", "DIAMOND" to "§bDiamond")

    val rules =
        rules(TROPHY) {
            // Pas d'ancre : Hypixel pose un glyphe de sa police devant le cri.
            // L'espèce garde sa couleur de rareté, le palier prend la sienne.
            rule("trophy-catch", RuleAction.COMPACT,
                "TROPHY (?:FISH|FROG)! You caught (?:an? )?(.+?) (BRONZE|SILVER|GOLD|DIAMOND)!",
                compact = {
                    "§6 §r${Fmt.rawSpan(it.raw, it[1], "§b")} §8· ${TIERS[it[2]] ?: it[2]}"
                },
                sample = "§6 §lTROPHY FROG! §r§fYou caught §aCommon Frog §8BRONZE§f!")
        } +
        rules(GOOD_CATCH) {
            rule("good-catch", RuleAction.COMPACT,
                "GOOD CATCH! You caught (?:an? )?(.+?)!",
                compact = { "§a+ §r${Fmt.rawSpan(it.raw, it[1])}" },
                sample = "§9 §lGOOD CATCH! §r§fYou caught a §9Flames§f!")
        } +
        rules(DOUBLE_HOOK) {
            rule("double-hook", RuleAction.COMPACT,
                "^It's a Double Hook!",
                compact = { "${Fmt.rawColor(it.raw, "Double Hook", "§9")}Double Hook" },
                sample = "§9§lIt's a Double Hook! §r§9Woot woot!")
        } +
        rules(HOTSPOT) {
            rule("hotspot-faded", RuleAction.COMPACT,
                "^The Fishing Hotspot faded away\\.\\.\\.",
                compact = { "§dHotspot §7faded" },
                sample = "§dThe Fishing Hotspot faded away...")
        } +
        rules(LILY) {
            // Jamais atteinte en jeu : LilySummary tranche avant. Elle existe pour le réglage
            // et pour montrer dans l'aperçu ce que la fusion produit.
            rule("lily-summary", RuleAction.COMPACT,
                "^LILY-SPLOSION!$",
                compact = { "§a§lLILY §r§fLily Pad §7x169 §8· §fLotus §7x60 §8· §b+120 Fishing Exp" },
                sample = "  §a§lLILY-SPLOSION! ")
        } +
        rules(GOLDEN_FISH) {
            // Le repérage et le passage à « weak » sont les deux seuls moments où le joueur a
            // quelque chose à faire ; « resisting » et « weakened » ne font que compter les coups.
            rule("golden-fish-spotted", RuleAction.COMPACT,
                "^You spot a Golden Fish surface from beneath the lava!",
                compact = { "§6Golden Fish §8· §espotted" },
                sample = "§6You spot a Golden Fish surface from beneath the lava!",
                title = "Golden Fish · spotted")
            rule("golden-fish-resisting", RuleAction.HIDE,
                "^The Golden Fish is resisting\\.\\.\\.",
                compact = { "§6Golden Fish §8· §7resisting" },
                sample = "§6The Golden Fish is resisting...",
                title = "Golden Fish · resisting")
            rule("golden-fish-weakened", RuleAction.HIDE,
                "^The Golden Fish escapes your hook(?: but looks weakened)?\\.",
                compact = { "§6Golden Fish §8· §7weakened" },
                sample = "§6The Golden Fish escapes your hook but looks weakened.",
                title = "Golden Fish · weakened")
            rule("golden-fish-weak", RuleAction.COMPACT,
                "^The Golden Fish is weak!",
                compact = { "§6Golden Fish §8· §aweak!" },
                sample = "§6The Golden Fish is weak!",
                title = "Golden Fish · weak")
            rule("golden-fish-gone", RuleAction.COMPACT,
                "^The Golden Fish swims back beneath the lava\\.\\.\\.",
                compact = { "§6Golden Fish §8· §8gone" },
                sample = "§6The Golden Fish swims back beneath the lava...",
                title = "Golden Fish · gone")
        }
}
