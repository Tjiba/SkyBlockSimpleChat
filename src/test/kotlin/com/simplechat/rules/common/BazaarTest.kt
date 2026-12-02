package com.simplechat.rules.common

import com.simplechat.config.RuleConfig
import com.simplechat.engine.ChatRules
import com.simplechat.engine.RuleAction
import com.simplechat.engine.Verdict
import com.simplechat.rules.Registry
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

class BazaarTest {

    private val compact = RuleConfig.DEFAULT.copy(groupActions = mapOf("bazaar" to RuleAction.COMPACT))

    @Test fun `hidden by default`() {
        assertEquals(Verdict.Hide,
            ChatRules.evaluate("§6[Bazaar] §7Submitting sell offer...", RuleConfig.DEFAULT))
        assertEquals(Verdict.Hide,
            ChatRules.evaluate("§7Putting item in escrow...", RuleConfig.DEFAULT))
    }

    // L'ancienne forme, sans préfixe ni prix, circule encore.
    @Test fun `compacted`() {
        assertEquals(Verdict.Replace("§6Bz §a✔ §f64x §fEnchanted Cobblestone"),
            ChatRules.evaluate("§6Buy Order Setup! §a64x §fEnchanted Cobblestone", compact))
    }

    // Les lignes d'attente ne disent rien : elles partent même quand le groupe est en COMPACT.
    @Test fun `the in-progress lines never show`() {
        for (raw in listOf(
            "§6[Bazaar] §7Submitting sell offer...",
            "§6[Bazaar] §7Submitting buy order...",
            "§6[Bazaar] §7Executing instant buy...",
            "§6[Bazaar] §7Executing instant sell...",
            "§6[Bazaar] §7Claiming order...",
            "§7Putting item in escrow...",
            "§7Setting up the auction...",
        )) {
            assertEquals(Verdict.Hide, ChatRules.evaluate(raw, compact), raw)
        }
    }

    // Lignes réelles d'achat/vente instantané : elles n'étaient couvertes par aucune règle.
    // La quantité garde sa couleur à elle, l'item la sienne — sans ça les deux se confondent.
    @Test fun `instant orders are compacted`() {
        assertEquals(Verdict.Replace("§6Bz §a+ §f64x §fRaw Cod §7· §c-20.4k"),
            ChatRules.evaluate("§6[Bazaar] §fBought §a64x §fRaw Cod §ffor §620,422 coins§f!", compact))
        assertEquals(Verdict.Replace("§6Bz §c- §f399x §fRuby Veilshroom §7· §a+391.5k"),
            ChatRules.evaluate("§6[Bazaar] §fSold §a399x §fRuby Veilshroom §ffor §6391,539 coins§f!", compact))
        assertEquals(Verdict.Replace("§6Bz §c- §f92x §aWhale Bait §7· §a+1.5M"),
            ChatRules.evaluate("§6[Bazaar] §fSold §a92x §aWhale Bait §ffor §61,532,000 coins§f!", compact))
        assertEquals(Verdict.Replace("§6Bz §a+1.4M §7· §f1x §fFuming Potato Book"),
            ChatRules.evaluate(
                "§6[Bazaar] §fClaimed §61,387,133 coins §ffrom selling §a1x §fFuming Potato Book §fat §61,401,145 each§f!",
                compact))
    }

    @Test fun `an unknown Bazaar line still obeys the group`() {
        assertEquals(Verdict.Hide,
            ChatRules.evaluate("§6[Bazaar] §7Something new from Hypixel", RuleConfig.DEFAULT))
    }

    @Test fun `off leaves the message untouched`() {
        val off = RuleConfig.DEFAULT.copy(groupActions = mapOf("bazaar" to RuleAction.OFF))
        assertEquals(Verdict.Pass, ChatRules.evaluate("§6[Bazaar] §7Submitting sell offer...", off))
    }

    // Formes réelles qu'Hypixel envoie aujourd'hui : préfixées "[Bazaar]" et prix compris.
    // Sans elles, tout l'ordre par carnet tombait dans le filet "Other Bazaar lines", caché.
    @Test fun `book orders are compacted`() {
        assertEquals(Verdict.Replace("§6Bz §a✔ §f64x §fEnchanted Cobblestone §7· §620.0k"),
            ChatRules.evaluate(
                "§6[Bazaar] §eBuy Order Setup! §a64x §fEnchanted Cobblestone §7for §620,000 coins§7.", compact))
        assertEquals(Verdict.Replace("§6Bz §e⇄ §f5x §fCoal §7· §a+13"),
            ChatRules.evaluate(
                "§6[Bazaar] §eOrder Flipped! §a5x §fCoal §7for §613.0 coins §7of total expected profit.", compact))
        assertEquals(Verdict.Replace("§6Bz §a+ §f24x §fNessie Shard §7· §c-4.8M"),
            ChatRules.evaluate(
                "§6[Bazaar] §fClaimed §a24x §fNessie Shard §fworth §64.8M coins §fbought for §6202k each§f!", compact))
        assertEquals(Verdict.Replace("§6Bz §c✖ §7· §a+12.3k"),
            ChatRules.evaluate(
                "§6[Bazaar] §cCancelled! §7Refunded §612,345 coins §7from cancelling Buy Order!", compact))
        assertEquals(Verdict.Replace("§6Bz §c✖ §f64x §fCoal"),
            ChatRules.evaluate(
                "§6[Bazaar] §cCancelled! §7Refunded §a64x §fCoal §7from cancelling Sell Offer!", compact))
    }

    @Test fun `the new waiting lines never show either`() {
        for (raw in listOf("§6[Bazaar] §7Cancelling order...", "§6[Bazaar] §7Putting goods in escrow...")) {
            assertEquals(Verdict.Hide, ChatRules.evaluate(raw, compact), raw)
        }
    }

    // Le filet ne doit attraper que l'inconnu : une ligne d'ordre qui y tombe disparaît alors que
    // son propre réglage dit COMPACT, et le joueur ne voit plus rien de son Bazaar.
    @Test fun `no real order line falls into the net`() {
        val net = Registry.rules.first { it.id == "bazaar-other" }
        for (raw in listOf(
            "§6[Bazaar] §eBuy Order Setup! §a64x §fEnchanted Cobblestone §7for §620,000 coins§7.",
            "§6[Bazaar] §eSell Offer Setup! §a447,199x §fSpider Essence §7for §6486,999,711 coins§7.",
            "§6[Bazaar] §eOrder Flipped! §a5x §fCoal §7for §613.0 coins §7of total expected profit.",
            "§6[Bazaar] §fClaimed §a24x §fNessie Shard §fworth §64.8M coins §fbought for §6202k each§f!",
            "§6[Bazaar] §cCancelled! §7Refunded §612,345 coins §7from cancelling Buy Order!",
            "§6[Bazaar] §7Cancelling order...",
            "§6[Bazaar] §7Putting goods in escrow...",
        )) {
            val clean = ChatRules.clean(raw)
            assertNotEquals(net, Registry.find(clean, raw)?.first, clean)
        }
    }
}
