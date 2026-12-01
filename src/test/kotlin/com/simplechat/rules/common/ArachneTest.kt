package com.simplechat.rules.common

import com.simplechat.config.RuleConfig
import com.simplechat.engine.ChatRules
import com.simplechat.engine.Verdict
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ArachneTest {

    private val calling = "§4☄ §aThe_Maxi §eplaced an §9Arachne's Calling! §e(2/4)"
    private val last = "§4☄ §aThe_Maxi §eplaced an §9Arachne's Calling! §cSomething is awakening! §e(4/4)"
    private val crystal = "§4☄ §aJahok3010 §eplaced an §9Arachne Crystal! §cSomething is awakening!"

    @Test fun `summons are hidden by default`() {
        for (raw in listOf(calling, last, crystal)) {
            assertEquals(Verdict.Hide, ChatRules.evaluate(raw, RuleConfig.DEFAULT))
        }
    }

    @Test fun `compact keeps the placer, the item and the count`() {
        val cfg = RuleConfig.DEFAULT.copy(
            groupActions = mapOf(Combat.ARACHNE.id to com.simplechat.engine.RuleAction.COMPACT))
        assertEquals(Verdict.Replace("§5☄ §aThe_Maxi §8· §dCalling §8· §e2/4"),
            ChatRules.evaluate(calling, cfg))
        assertEquals(Verdict.Replace("§5☄ §aThe_Maxi §8· §dCalling §8· §e4/4 §cawakening"),
            ChatRules.evaluate(last, cfg))
        assertEquals(Verdict.Replace("§5☄ §aJahok3010 §8· §dCrystal §cawakening"),
            ChatRules.evaluate(crystal, cfg))
    }
}
