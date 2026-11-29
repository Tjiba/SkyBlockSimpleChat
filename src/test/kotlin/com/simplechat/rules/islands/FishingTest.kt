package com.simplechat.rules.islands

import com.simplechat.config.RuleConfig
import com.simplechat.engine.ChatRules
import com.simplechat.engine.RuleAction
import com.simplechat.engine.Verdict
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Versions courtes de la pêche. Les cris d'Hypixel portent un glyphe de sa police en tête. */
class FishingTest {

    private val T = "\uE02A"
    private val C = "\uE025"

    private fun cfg(group: String) =
        RuleConfig.DEFAULT.copy(groupActions = mapOf(group to RuleAction.COMPACT))

    // L'espèce garde la couleur qu'Hypixel lui donne, le palier prend la sienne.
    @Test fun `trophy catch keeps species color and tier`() {
        val c = cfg("fishing-trophy")
        assertEquals(Verdict.Replace("§6$T §r§aCommon Frog §8· §8Bronze"),
            ChatRules.evaluate("§6$T §lTROPHY FROG! §r§fYou caught §aCommon Frog §8BRONZE§f!", c))
        assertEquals(Verdict.Replace("§6$T §r§9Blobfish §8· §7Silver"),
            ChatRules.evaluate("§6$T §lTROPHY FISH! §r§fYou caught §9Blobfish §7SILVER§f!", c))
        // « an Exploding Frog » : l'article ne doit pas entrer dans le nom.
        assertEquals(Verdict.Replace("§6$T §r§aExploding Frog §8· §6Gold"),
            ChatRules.evaluate("§6$T §lTROPHY FROG! §r§fYou caught an §aExploding Frog §6GOLD§f!", c))
    }

    @Test fun `good catch keeps the item rarity`() {
        val c = cfg("fishing-good-catch")
        assertEquals(Verdict.Replace("§a+ §r§9Flames"),
            ChatRules.evaluate("§9$C §lGOOD CATCH! §r§fYou caught a §9Flames§f!", c))
        assertEquals(Verdict.Replace("§a+ §r§aEnchanted Glowstone Dust x5"),
            ChatRules.evaluate("§9$C §lGOOD CATCH! §r§fYou caught an §aEnchanted Glowstone Dust x5§f!", c))
    }

    // Les deux tournures d'Hypixel tombent sur la même ligne : elles se replient en (xN).
    @Test fun `both double hook wordings give the same line`() {
        val c = cfg("fishing-double-hook")
        assertEquals(Verdict.Replace("§9Double Hook"),
            ChatRules.evaluate("§9§lIt's a Double Hook!", c))
        assertEquals(Verdict.Replace("§9Double Hook"),
            ChatRules.evaluate("§9§lIt's a Double Hook! §r§9Woot woot!", c))
    }

    @Test fun `hotspot fading is shortened`() {
        assertEquals(Verdict.Replace("§dHotspot §7faded"),
            ChatRules.evaluate("§dThe Fishing Hotspot faded away...", cfg("fishing-hotspot")))
    }

    // Les cinq étapes partagent un préfixe : seul le dernier mot change, le repli compte juste.
    @Test fun `golden fish steps each keep their own word`() {
        val c = cfg("fishing-golden-fish")
        assertEquals(Verdict.Replace("§6Golden Fish §8· §espotted"),
            ChatRules.evaluate("§6You spot a Golden Fish surface from beneath the lava!", c))
        assertEquals(Verdict.Replace("§6Golden Fish §8· §7resisting"),
            ChatRules.evaluate("§6The Golden Fish is resisting...", c))
        assertEquals(Verdict.Replace("§6Golden Fish §8· §7weakened"),
            ChatRules.evaluate("§6The Golden Fish escapes your hook but looks weakened.", c))
        // Hypixel écrit aussi la version courte, sans « but looks weakened ».
        assertEquals(Verdict.Replace("§6Golden Fish §8· §7weakened"),
            ChatRules.evaluate("§6The Golden Fish escapes your hook.", c))
        assertEquals(Verdict.Replace("§6Golden Fish §8· §aweak!"),
            ChatRules.evaluate("§6The Golden Fish is weak!", c))
        assertEquals(Verdict.Replace("§6Golden Fish §8· §8gone"),
            ChatRules.evaluate("§6The Golden Fish swims back beneath the lava...", c))
    }

    // Par défaut les deux étapes qui ne disent rien sautent, les autres restent.
    @Test fun `golden fish noise is hidden by default`() {
        val c = RuleConfig.DEFAULT
        assertEquals(Verdict.Hide, ChatRules.evaluate("§6The Golden Fish is resisting...", c))
        assertEquals(Verdict.Hide, ChatRules.evaluate("§6The Golden Fish escapes your hook but looks weakened.", c))
        assertEquals(Verdict.Replace("§6Golden Fish §8· §aweak!"),
            ChatRules.evaluate("§6The Golden Fish is weak!", c))
    }
}
