package com.simplechat

import com.simplechat.config.RuleConfig
import com.simplechat.engine.RuleAction
import com.simplechat.engine.Verdict
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** Les quatre messages d'une annonce BIN, barres comprises, deviennent une seule ligne. */
class AuctionBlockTest {

    private val cfg = RuleConfig.DEFAULT
    private val bar = "-----------------------------------------------------"

    @BeforeEach fun clear() = AuctionBlock.reset()

    private fun feed(vararg lines: String, cfg: RuleConfig = this.cfg): List<Verdict?> =
        lines.map { AuctionBlock.process(it, it, cfg) }

    @Test fun `the whole announcement becomes one line`() {
        val out = feed("BIN Auction started for Hilt of Revelations!", bar,
            "[MVP+] LaMeteo created a BIN auction for Hilt of Revelations at 180,000 coins!", bar)
        assertEquals(Verdict.Hide, out[0])
        assertEquals(Verdict.Hide, out[1])
        assertEquals(Verdict.Replace("§6BIN §r§fHilt of Revelations §8· §6180.0k §8· §7[MVP+] LaMeteo"), out[2])
        assertEquals(Verdict.Hide, out[3])
    }

    @Test fun `a bar outside an announcement is left alone`() {
        assertNull(AuctionBlock.process(bar, bar, cfg))
    }

    @Test fun `HIDE drops the announcement whole`() {
        val hide = cfg.copy(groupActions = mapOf(AuctionBlock.SETTING to RuleAction.HIDE))
        val out = feed("BIN Auction started for Hilt of Revelations!", bar,
            "[MVP+] LaMeteo created a BIN auction for Hilt of Revelations at 180,000 coins!", bar, cfg = hide)
        assertEquals(listOf<Verdict?>(Verdict.Hide, Verdict.Hide, Verdict.Hide, Verdict.Hide), out)
    }

    @Test fun `an unexpected line gives the chat back`() {
        feed("BIN Auction started for Hilt of Revelations!")
        assertNull(AuctionBlock.process("Party > Timo: gg", "Party > Timo: gg", cfg))
    }
}
