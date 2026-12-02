package com.simplechat.rules.common

import com.simplechat.engine.RuleAction
import com.simplechat.rules.Category
import com.simplechat.rules.Fmt
import com.simplechat.rules.Group
import com.simplechat.rules.Section
import com.simplechat.rules.Tab
import com.simplechat.rules.rules

/** Bazaar et Hôtel des ventes : les lignes de confirmation d'ordres. */
object Bazaar {

    val BAZAAR = Group(
        id = "bazaar",
        title = "Bazaar / Auction House",
        category = Category.SKYBLOCK,
        section = Section.ECONOMY,
        default = RuleAction.HIDE,
        description = "Escrow, submitting offers, order setup spam",
        tab = Tab.ECONOMY,
    )

    val rules = rules(BAZAAR) {
        // Neuf lignes d'attente pour la même chose, chacune suivie de son résultat : elles n'ont
        // rien à dire que la ligne d'après ne dise mieux. Compact vide pour qu'elles disparaissent
        // aussi quand le groupe est en COMPACT.
        rule("bazaar-progress", RuleAction.HIDE,
            "^(?:\\[Bazaar] (?:Submitting (?:sell offer|buy order)|Executing instant (?:buy|sell)" +
                "|Claiming order|Cancelling order|Putting goods in escrow)" +
                "|Putting item in escrow|Setting up the auction)",
            compact = { "" },
            sample = "§6[Bazaar] §7Submitting sell offer...",
            title = "Order in progress")
        // Hypixel préfixe la confirmation depuis peu et y ajoute le prix ; l'ancienne forme, sans
        // l'un ni l'autre, circule encore — les deux morceaux sont donc optionnels.
        rule("bazaar-order-setup", RuleAction.HIDE,
            "^(?:\\[Bazaar] )?(?:Buy Order|Sell Offer) Setup! ([\\d,]+)x (.+?)(?: for ([\\d,.]+) coins)?\\.?$",
            compact = {
                "§6Bz §a✔ §f${it[1]}x ${Fmt.rawColor(it.raw, it[2])}${it[2]}" +
                    if (it[3].isEmpty()) "" else " §7· §6${Fmt.shortNum(it[3])}"
            },
            sample = "§6[Bazaar] §eBuy Order Setup! §a64x §fEnchanted Cobblestone §7for §620,000 coins§7.",
            title = "Order set up")
        rule("bazaar-bought", RuleAction.HIDE,
            "^\\[Bazaar] Bought ([\\d,]+)x (.+) for ([\\d,.]+) coins!",
            compact = { "§6Bz §a+ §f${it[1]}x ${Fmt.rawColor(it.raw, it[2])}${it[2]} §7· §c-${Fmt.shortNum(it[3])}" },
            sample = "§6[Bazaar] §fBought §a64x §fRaw Cod §ffor §620,422 coins§f!",
            title = "Instant buy filled")
        rule("bazaar-sold", RuleAction.HIDE,
            "^\\[Bazaar] Sold ([\\d,]+)x (.+) for ([\\d,.]+) coins!",
            compact = { "§6Bz §c- §f${it[1]}x ${Fmt.rawColor(it.raw, it[2])}${it[2]} §7· §a+${Fmt.shortNum(it[3])}" },
            sample = "§6[Bazaar] §fSold §a399x §fRuby Veilshroom §ffor §6391,539 coins§f!",
            title = "Instant sell filled")
        rule("bazaar-flipped", RuleAction.HIDE,
            "^\\[Bazaar] Order Flipped! ([\\d,]+)x (.+) for ([\\d,.]+) coins of total expected profit",
            compact = { "§6Bz §e⇄ §f${it[1]}x ${Fmt.rawColor(it.raw, it[2])}${it[2]} §7· §a+${Fmt.shortNum(it[3])}" },
            sample = "§6[Bazaar] §eOrder Flipped! §a5x §fCoal §7for §613.0 coins §7of total expected profit.",
            title = "Order flipped")
        // Deux sens pour la même confirmation : l'ordre de vente rend des coins, l'ordre d'achat
        // rend les items — et Hypixel abrège déjà les montants de celui-là, gardés tels quels.
        rule("bazaar-claimed", RuleAction.HIDE,
            "^\\[Bazaar] Claimed (?:([\\d,.]+) coins from selling ([\\d,]+)x (.+) at " +
                "|([\\d,]+)x (.+?) worth ([\\d,.]+[kKMB]?) coins bought for )",
            compact = {
                if (it[1].isNotEmpty()) "§6Bz §a+${Fmt.shortNum(it[1])} §7· §f${it[2]}x ${Fmt.rawColor(it.raw, it[3])}${it[3]}"
                else "§6Bz §a+ §f${it[4]}x ${Fmt.rawColor(it.raw, it[5])}${it[5]} §7· §c-${it[6]}"
            },
            sample = "§6[Bazaar] §fClaimed §61,387,133 coins §ffrom selling §a1x §fFuming Potato Book §fat §61,401,145 each§f!",
            title = "Order claimed")
        rule("bazaar-cancelled", RuleAction.HIDE,
            "^(?:\\[Bazaar] )?Cancelled! Refunded (?:([\\d,.]+) coins|([\\d,]+)x (.+?)) from cancelling ",
            compact = {
                if (it[1].isNotEmpty()) "§6Bz §c✖ §7· §a+${Fmt.shortNum(it[1])}"
                else "§6Bz §c✖ §f${it[2]}x ${Fmt.rawColor(it.raw, it[3])}${it[3]}"
            },
            sample = "§6[Bazaar] §cCancelled! §7Refunded §612,345 coins §7from cancelling Buy Order!",
            title = "Order cancelled")
        // Filet, en dernier : toute autre ligne [Bazaar] obéit quand même au groupe.
        rule("bazaar-other", RuleAction.HIDE,
            "^\\[Bazaar] ",
            sample = "§6[Bazaar] §7Something new from Hypixel",
            title = "Other Bazaar lines")
    }
}
