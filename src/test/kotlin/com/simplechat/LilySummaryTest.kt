package com.simplechat

import com.simplechat.config.RuleConfig
import com.simplechat.engine.RuleAction
import com.simplechat.engine.Verdict
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/** Le pavé d'un Exploding Frog arrive en neuf messages et doit tenir sur une ligne. */
class LilySummaryTest {

    private val bar = "▬".repeat(64)

    @AfterEach fun clear() = LilySummary.reset()

    private fun feed(vararg lines: String): List<Verdict?> =
        lines.map { LilySummary.process(it, RuleConfig.DEFAULT) }

    @Test fun `the whole block collapses to one growing line`() {
        val out = feed("LILY-SPLOSION!", "", "REWARDS", "Lily Pad x169", "Lotus x60",
            "+120 Fishing Experience", "Exploding Frog SILVER", bar)
        assertEquals(Verdict.Hide, out[0])
        assertEquals(Verdict.Hide, out[1])
        assertEquals(Verdict.Hide, out[2])
        assertEquals(Verdict.Replace("§a§lLILY §r§fLily Pad §7x169"), out[3])
        assertEquals(Verdict.Replace("§a§lLILY §r§fLily Pad §7x169 §8· §fLotus §7x60"), out[4])
        assertEquals(Verdict.Replace(
            "§a§lLILY §r§fLily Pad §7x169 §8· §fLotus §7x60 §8· §b+120 Fishing Exp"), out[5])
        // Le palier est déjà passé avec le cri TROPHY FROG! : il ne se redit pas.
        assertEquals(Verdict.Hide, out[6])
        assertEquals(Verdict.Hide, out[7])
    }

    @Test fun `a line outside the block is left alone`() {
        assertNull(LilySummary.process("Party > Timo: gg", RuleConfig.DEFAULT))
        assertNull(LilySummary.process("Lily Pad x169", RuleConfig.DEFAULT))
    }

    // Une ligne inattendue rend la main : le pavé ne doit pas avaler la suite du chat.
    @Test fun `an unexpected line closes the block`() {
        feed("LILY-SPLOSION!", "REWARDS", "Lily Pad x12")
        assertNull(LilySummary.process("Guild > Timo: yo", RuleConfig.DEFAULT))
        assertNull(LilySummary.process("Lotus x60", RuleConfig.DEFAULT))
    }

    @Test fun `OFF leaves every line of the block untouched`() {
        val off = RuleConfig.DEFAULT.copy(groupActions = mapOf(LilySummary.SETTING to RuleAction.OFF))
        assertNull(LilySummary.process("LILY-SPLOSION!", off))
        assertNull(LilySummary.process("Lily Pad x169", off))
    }

    @Test fun `HIDE drops the block without leaving a line`() {
        val hide = RuleConfig.DEFAULT.copy(groupActions = mapOf(LilySummary.SETTING to RuleAction.HIDE))
        assertEquals(Verdict.Hide, LilySummary.process("LILY-SPLOSION!", hide))
        assertEquals(Verdict.Hide, LilySummary.process("REWARDS", hide))
        assertEquals(Verdict.Hide, LilySummary.process("Lily Pad x169", hide))
    }
}
