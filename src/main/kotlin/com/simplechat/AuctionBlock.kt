package com.simplechat

import com.simplechat.config.RuleConfig
import com.simplechat.engine.ChatRules
import com.simplechat.engine.RuleAction
import com.simplechat.engine.Verdict
import com.simplechat.rules.Fmt
import java.util.regex.Pattern

/**
 * Fusionne l'annonce d'une vente BIN — « BIN Auction started for X! », une barre, le vendeur et
 * son prix, une barre — en une seule ligne. Hypixel l'envoie en quatre messages : les deux barres
 * restaient seules dans le chat, repliées en (xN) à force d'annonces.
 */
object AuctionBlock {

    private val STARTED = Pattern.compile("^(?:BIN )?Auction started for (.+?)!$")
    private val CREATED = Pattern.compile("^(.+?) created an? (?:BIN )?auction for (.+?) at ([\\d,.]+) coins!$")
    private val SEPARATOR = Pattern.compile("^[▬-]{8,}$")

    /** Id du réglage dans le menu ; l'annonce n'a pas de règle propre, elle vit hors du registre. */
    const val SETTING = "bin-auction"

    private var active = false

    fun isSeparator(clean: String): Boolean = SEPARATOR.matcher(clean).matches()

    /** Verdict d'une ligne de l'annonce, ou null si elle n'en fait pas partie. */
    fun process(clean: String, legacy: String, cfg: RuleConfig): Verdict? {
        val action = action(cfg)
        if (action == RuleAction.OFF) {
            active = false
            return null
        }

        if (STARTED.matcher(clean).matches()) {
            active = true
            return Verdict.Hide
        }
        if (!active) return null
        // Les barres n'encadrent plus rien une fois l'annonce repliée.
        if (isSeparator(clean)) return Verdict.Hide

        val created = CREATED.matcher(clean)
        if (created.matches()) {
            if (action == RuleAction.HIDE) return Verdict.Hide
            return Verdict.Replace(line(action, created.group(1), created.group(2), created.group(3), legacy, cfg))
        }
        // Ligne inattendue : on rend la main plutôt que d'avaler la suite du chat.
        active = false
        return null
    }

    fun reset() {
        active = false
    }

    private fun action(cfg: RuleConfig): RuleAction {
        if (!cfg.masterEnabled || !cfg.skyblockEnabled) return RuleAction.OFF
        return cfg.groupActions[SETTING] ?: com.simplechat.rules.common.Economy.BIN_AUCTION.default
    }

    private fun line(action: RuleAction, seller: String, item: String, price: String,
                     legacy: String, cfg: RuleConfig): String {
        val full = "§6BIN §r${Fmt.rawSpan(legacy, item)} §8· §6${Fmt.shortNum(price)} §8· §7$seller"
        return if (action == RuleAction.GREY || action == RuleAction.COMPACT_GREY)
            "§8" + ChatRules.clean(full)
        else ChatRules.theme(full, cfg)
    }
}
