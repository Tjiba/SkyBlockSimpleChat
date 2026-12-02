package com.simplechat

import com.simplechat.config.RuleConfig
import com.simplechat.engine.ChatRules
import com.simplechat.engine.RuleAction
import com.simplechat.engine.Verdict
import com.simplechat.rules.Fmt
import com.simplechat.rules.Registry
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

    /**
     * Les lignes de vente qu'Hypixel encadre de barres. Elles gardent leur règle du registre
     * (`auction-collected`, `auction-sold-notice`, `auction-sold`) : le pavé ne leur prend que
     * leurs barres, celle du dessus par [trimsOpening] et celle du dessous en restant armé.
     */
    private val FRAMED = Pattern.compile(
        "^(?:.+ collected an auction for [\\d,.]+ coins!" +
            "|\\[Auction] .+? bought .+? for [\\d,.]+ coins" +
            "|You collected [\\d,.]+ coins from selling .+ in an auction!)")

    /** Id du réglage dans le menu. Sa règle vit dans le registre, parmi les phrases de
     *  « Coins and purchases » : jamais atteinte en jeu, le pavé tranche avant elle. */
    const val SETTING = "bin-auction"

    private var active = false

    fun isSeparator(clean: String): Boolean = SEPARATOR.matcher(clean).matches()

    /** La ligne qui porte l'annonce : la barre juste au-dessus lui appartient. Hypixel n'envoie
     *  pas toujours le "Auction started for X!" d'ouverture — sur une mise en vente, l'annonce
     *  n'est que la barre, cette ligne, et la barre de fermeture. */
    fun trimsOpening(clean: String, cfg: RuleConfig): Boolean =
        enabled(cfg) && (FRAMED.matcher(clean).find() ||
            (action(cfg) != RuleAction.OFF && CREATED.matcher(clean).matches()))

    /** Verdict d'une ligne de l'annonce, ou null si elle n'en fait pas partie. */
    fun process(clean: String, legacy: String, cfg: RuleConfig): Verdict? {
        if (!enabled(cfg)) {
            active = false
            return null
        }
        // Ligne de vente : sa règle la formate, le pavé l'arme juste pour sa barre de fermeture.
        if (FRAMED.matcher(clean).find()) {
            active = true
            return null
        }
        // Les barres n'encadrent plus rien une fois la ligne repliée.
        if (active && isSeparator(clean)) return Verdict.Hide

        val action = action(cfg)
        if (action == RuleAction.OFF) {
            active = false
            return null
        }
        if (STARTED.matcher(clean).matches()) {
            active = true
            return Verdict.Hide
        }
        // L'annonce se reconnaît à sa ligne, pas à ce qui la précède : elle ouvre le pavé quand
        // rien ne l'a ouvert, et c'est elle qui laisse la barre de fermeture derrière.
        val created = CREATED.matcher(clean)
        if (created.matches()) {
            active = true
            if (action == RuleAction.HIDE) return Verdict.Hide
            return Verdict.Replace(line(action, created.group(1), created.group(2), created.group(3), legacy, cfg))
        }
        if (!active) return null
        // Ligne inattendue : on rend la main plutôt que d'avaler la suite du chat.
        active = false
        return null
    }

    fun reset() {
        active = false
    }

    private fun enabled(cfg: RuleConfig) = cfg.masterEnabled && cfg.skyblockEnabled

    // Lazy : le registre se construit après cet objet, le lire à l'init ferait un cycle.
    private val rule by lazy { Registry.rules.first { it.id == SETTING } }

    private fun action(cfg: RuleConfig): RuleAction {
        if (!enabled(cfg)) return RuleAction.OFF
        return Registry.actionOf(rule, cfg)
    }

    private fun line(action: RuleAction, seller: String, item: String, price: String,
                     legacy: String, cfg: RuleConfig): String {
        val full = "§6BIN §r${Fmt.rawSpan(legacy, item)} §8· §6${Fmt.shortNum(price)} §8· §7$seller"
        return if (action == RuleAction.GREY || action == RuleAction.COMPACT_GREY)
            "§8" + ChatRules.clean(full)
        else ChatRules.theme(full, cfg)
    }
}
