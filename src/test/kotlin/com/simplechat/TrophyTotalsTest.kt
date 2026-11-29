package com.simplechat

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Totaux de session des trophées : une ligne par espèce, ses paliers dans l'ordre. */
class TrophyTotalsTest {

    private val T = "\uE02A"

    @AfterEach fun clear() = TrophyTotals.reset()

    private fun caught(species: String, tier: String) =
        TrophyTotals.record("$T TROPHY FROG! You caught $species $tier!")

    @Test fun `nothing caught says so`() {
        assertEquals(listOf("§7No trophy caught this session."), TrophyTotals.report())
    }

    @Test fun `species and tiers are counted apart`() {
        caught("Common Frog", "BRONZE")
        caught("Common Frog", "BRONZE")
        caught("Common Frog", "SILVER")
        caught("Leap Frog", "GOLD")
        assertEquals(listOf(
            "§3Trophies §8· §74 this session",
            "§bCommon Frog §8· §8Bronze §7x2 §8· §7Silver §7x1",
            "§bLeap Frog §8· §6Gold §7x1",
        ), TrophyTotals.report())
    }

    // L'article de « an Exploding Frog » n'est pas dans le nom, sinon l'espèce compte deux fois.
    @Test fun `the article is not part of the species`() {
        TrophyTotals.record("$T TROPHY FROG! You caught an Exploding Frog BRONZE!")
        TrophyTotals.record("$T TROPHY FROG! You caught Exploding Frog BRONZE!")
        assertEquals("§bExploding Frog §8· §8Bronze §7x2", TrophyTotals.report()[1])
    }

    @Test fun `anything else is ignored`() {
        TrophyTotals.record("Party > Timo: TROPHY FROG!")
        TrophyTotals.record("$T TROPHY FROG! You caught Common Frog PLATINUM!")
        assertEquals(1, TrophyTotals.report().size)
    }
}
