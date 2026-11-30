package com.simplechat

import com.simplechat.config.RuleConfig
import com.simplechat.engine.RuleAction
import com.simplechat.engine.Verdict
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/** Le pavé du Bestiary arrive en une quinzaine de messages et doit tenir sur une ligne. */
class BestiaryBlockTest {

    private val bar = "▬".repeat(64)

    @AfterEach fun clear() = BestiaryBlock.reset()

    private fun BestiaryBlock.process2(clean: String, cfg: RuleConfig) = process(clean, clean, cfg)

    private fun feed(vararg lines: String): List<Verdict?> =
        lines.map { BestiaryBlock.process(it, it, RuleConfig.DEFAULT) }

    @Test fun `the whole block collapses to one growing line`() {
        val out = feed("BESTIARY", "Dropship 3 ➡ 4", "", "REWARDS",
            "+3 Dropship Magic Find", "+3 Dropship Strength", "+2% Dropship coins",
            "+50% chance for extra XP Orbs", "+1 SkyBlock XP", "",
            "BESTIARY MILESTONE", "365➡366", "", bar)
        assertEquals(Verdict.Hide, out[0])
        assertEquals(Verdict.Compact("§6§lBESTIARY §r§bDropship §73 §8➡ §b4",
            "Dropship 3 ➡ 4"), out[1])
        for (i in 2..7) assertEquals(Verdict.Hide, out[i], "ligne $i")
        // Tout le pavé passe au survol, récompenses comprises : la ligne n'en garde que l'essentiel.
        val detail = listOf("Dropship 3 ➡ 4", "+3 Dropship Magic Find", "+3 Dropship Strength",
            "+2% Dropship coins", "+50% chance for extra XP Orbs", "+1 SkyBlock XP")
        assertEquals(Verdict.Compact("§6§lBESTIARY §r§bDropship §73 §8➡ §b4 §8· §b+1 SkyBlock XP",
            detail.joinToString("\n")), out[8])
        assertEquals(Verdict.Compact(
            "§6§lBESTIARY §r§bDropship §73 §8➡ §b4 §8· §b+1 SkyBlock XP §8· §6Milestone §e366",
            (detail + "365➡366").joinToString("\n")), out[11])
        assertEquals(Verdict.Hide, out[13])
    }

    // Le palier global n'arrive pas à chaque mob : le pavé se ferme très bien sans lui.
    @Test fun `a block without milestone closes on its bar`() {
        val out = feed("BESTIARY", "Kuudra Follower 11 ➡ 12", "REWARDS", "+1 SkyBlock XP", bar)
        assertEquals(Verdict.Compact(
            "§6§lBESTIARY §r§bKuudra Follower §711 §8➡ §b12 §8· §b+1 SkyBlock XP",
            "Kuudra Follower 11 ➡ 12\n+1 SkyBlock XP"), out[3])
        assertEquals(Verdict.Hide, out[4])
    }

    // SkyHanni replie le pavé lui-même et sort deux lignes, le palier global en premier : elles
    // se recollent en une seule, de la même forme que la nôtre.
    @Test fun `the two lines SkyHanni sends merge into one`() {
        val out = feed("BESTIARY MILESTONE 365➡366", "BESTIARY Dropship 3 ➡ 4")
        assertEquals(Verdict.Replace("§6§lBESTIARY §r§6Milestone §e366"), out[0])
        assertEquals(Verdict.Replace(
            "§6§lBESTIARY §r§bDropship §73 §8➡ §b4 §8· §6Milestone §e366"), out[1])
    }

    // Le palier global ne tombe pas à chaque mob : la ligne de SkyHanni se suffit à elle-même.
    @Test fun `a SkyHanni line without milestone stands alone`() {
        assertEquals(Verdict.Replace("§6§lBESTIARY §r§bKuudra Follower §711 §8➡ §b12"),
            BestiaryBlock.process2("BESTIARY Kuudra Follower 11 ➡ 12", RuleConfig.DEFAULT))
    }

    // Un palier global resté en l'air ne doit pas se coller au pavé suivant.
    @Test fun `a new block drops a stale milestone`() {
        BestiaryBlock.process2("BESTIARY MILESTONE 365➡366", RuleConfig.DEFAULT)
        val out = feed("BESTIARY", "Dropship 3 ➡ 4")
        assertEquals(Verdict.Compact("§6§lBESTIARY §r§bDropship §73 §8➡ §b4",
            "Dropship 3 ➡ 4"), out[1])
    }

    @Test fun `a line outside the block is left alone`() {
        assertNull(BestiaryBlock.process2("Party > Timo: gg", RuleConfig.DEFAULT))
        assertNull(BestiaryBlock.process2("Dropship 3 ➡ 4", RuleConfig.DEFAULT))
    }

    // Une ligne inattendue rend la main : le pavé ne doit pas avaler la suite du chat.
    @Test fun `an unexpected line closes the block`() {
        feed("BESTIARY", "Dropship 3 ➡ 4", "REWARDS")
        assertNull(BestiaryBlock.process2("Guild > Timo: yo", RuleConfig.DEFAULT))
        assertNull(BestiaryBlock.process2("+1 SkyBlock XP", RuleConfig.DEFAULT))
    }

    @Test fun `OFF leaves every line of the block untouched`() {
        val off = RuleConfig.DEFAULT.copy(groupActions = mapOf(BestiaryBlock.SETTING to RuleAction.OFF))
        assertNull(BestiaryBlock.process2("BESTIARY", off))
        assertNull(BestiaryBlock.process2("Dropship 3 ➡ 4", off))
    }

    @Test fun `HIDE drops the block without leaving a line`() {
        val hide = RuleConfig.DEFAULT.copy(groupActions = mapOf(BestiaryBlock.SETTING to RuleAction.HIDE))
        assertEquals(Verdict.Hide, BestiaryBlock.process2("BESTIARY", hide))
        assertEquals(Verdict.Hide, BestiaryBlock.process2("Dropship 3 ➡ 4", hide))
        assertEquals(Verdict.Hide, BestiaryBlock.process2("+1 SkyBlock XP", hide))
    }
}
