package com.simplechat.rules.common

import com.simplechat.config.RuleConfig
import com.simplechat.engine.ChatRules
import com.simplechat.engine.RuleAction
import com.simplechat.engine.Verdict
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class MiscTest {

    private val full = "§cInventory full? Don't forget to check out your Storage inside the SkyBlock Menu!"

    @Test fun `hidden by default`() {
        assertEquals(Verdict.Hide, ChatRules.evaluate(full, RuleConfig.DEFAULT))
        assertEquals(Verdict.Hide, ChatRules.evaluate("§eThe Frog is exhausted and needs to rest.", RuleConfig.DEFAULT))
    }

    @Test fun `compact shortens the storage reminder`() {
        val compact = RuleConfig.DEFAULT.copy(groupActions = mapOf("misc" to RuleAction.COMPACT))
        assertEquals(Verdict.Replace("§cInventory full"), ChatRules.evaluate(full, compact))
    }

    // Une phrase trop courte pour être raccourcie n'a pas de compact : COMPACT garde l'original.
    @Test fun `a phrase without a short version keeps the raw message`() {
        val frog = "§eThe Frog is exhausted and needs to rest."
        val compact = RuleConfig.DEFAULT.copy(groupActions = mapOf("misc" to RuleAction.COMPACT))
        assertEquals(Verdict.Replace(frog), ChatRules.evaluate(frog, compact))
    }
}
