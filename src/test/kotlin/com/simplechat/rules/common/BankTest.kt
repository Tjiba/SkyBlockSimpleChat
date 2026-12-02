package com.simplechat.rules.common

import com.simplechat.config.RuleConfig
import com.simplechat.engine.ChatRules
import com.simplechat.engine.Verdict
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class BankTest {

    @Test fun `the personal account keeps its balance on the line`() {
        assertEquals(Verdict.Replace("§6Bank §a+56.2M §8· §7112.4M"),
            ChatRules.evaluate(
                "§aYou have deposited §r§656.2M coins§r§a! You now have §r§6112.4M coins §r§ain your personal bank account!",
                RuleConfig.DEFAULT))
        assertEquals(Verdict.Replace("§6Bank §c-1,000 §8· §72,000"),
            ChatRules.evaluate(
                "§aYou have withdrawn §r§61,000 coins§r§a! You now have §r§62,000 coins §r§ain your account!",
                RuleConfig.DEFAULT))
    }

    private val deposit = "§aDeposited §r§615.7M coins§r§a! There's now §r§647.4M coins §r§ain the account!"
    private val withdraw = "§aWithdrew §r§69.5M coins§r§a! There's now §r§637.9M coins §r§aleft in the account!"

    // Le compte co-op dit la même chose en d'autres mots, et le retrait glisse un "left" avant
    // le compte. Marqué par défaut : sur un profil co-op les deux comptes bougent, et deux lignes
    // identiques à un solde près ne disent pas laquelle est laquelle.
    @Test fun `the co-op account is compacted too`() {
        assertEquals(Verdict.Replace("§6Bank co-op §a+15.7M §8· §747.4M"),
            ChatRules.evaluate(deposit, RuleConfig.DEFAULT))
        assertEquals(Verdict.Replace("§6Bank co-op §c-9.5M §8· §737.9M"),
            ChatRules.evaluate(withdraw, RuleConfig.DEFAULT))
    }

    // Les deux intérêts sont dans le même groupe : celui-ci arrivait des notifications Lobby,
    // caché, sous le même libellé que l'autre.
    @Test fun `both interest lines are compacted`() {
        assertEquals(Verdict.Replace("§6Bank §a+12.0k §7interest"),
            ChatRules.evaluate(
                "§aYou have just received §612,000 coins §aas interest in your personal bank account!",
                RuleConfig.DEFAULT))
        assertEquals(Verdict.Replace("§6Bank §a+0 §7interest"),
            ChatRules.evaluate(
                "§6Since you've been away you earned §a0 coins §6as interest in your personal bank account!",
                RuleConfig.DEFAULT))
    }

    @Test fun `the co-op mark can be turned off`() {
        val plain = RuleConfig.DEFAULT.copy(bankCoop = false)
        assertEquals(Verdict.Replace("§6Bank §a+15.7M §8· §747.4M"), ChatRules.evaluate(deposit, plain))
        assertEquals(Verdict.Replace("§6Bank §c-9.5M §8· §737.9M"), ChatRules.evaluate(withdraw, plain))
    }
}
