package com.simplechat.rules.common

import com.simplechat.config.RuleConfig
import com.simplechat.engine.ChatRules
import com.simplechat.engine.Verdict
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Les deux messages d'une vente encaissée : l'avis cliquable, puis l'encaissement. */
class AuctionSaleTest {

    @Test fun `the notice keeps its item, price and buyer`() {
        assertEquals(Verdict.Replace("§6Auction §r§aWashed-up Souvenir §8· §6150.0k §8· §7emwo"),
            ChatRules.evaluate(
                "§6[Auction] §aemwo §fbought §aWashed-up Souvenir §ffor §6150,000 coins", RuleConfig.DEFAULT))
    }

    @Test fun `the collected line leads with what was earned`() {
        assertEquals(Verdict.Replace("§6+150.0k §8· §dWashed-up Souvenir §8· §7[MVP+] emwo"),
            ChatRules.evaluate(
                "§aYou collected §6150,000 coins §afrom selling §dWashed-up Souvenir §ato §b[MVP+] emwo §ain an auction!",
                RuleConfig.DEFAULT))
    }
}
