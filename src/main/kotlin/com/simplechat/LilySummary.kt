package com.simplechat

import com.simplechat.config.RuleConfig
import com.simplechat.engine.ChatRules
import com.simplechat.engine.RuleAction
import com.simplechat.engine.Verdict
import com.simplechat.rules.Fmt
import java.util.regex.Pattern

/**
 * Fusionne le pavé d'un Exploding Frog — barre, cri, ligne vide, en-tête, gains, palier, barre —
 * en une seule ligne. État côté client (appelé par le mixin avant ChatRules) : les neuf lignes
 * arrivent en neuf messages, une règle du registre n'en verrait jamais qu'une.
 * Le palier est déjà annoncé par la ligne TROPHY FROG! au-dessus : il saute ici.
 */
object LilySummary {

    private val HEADER = Pattern.compile("^LILY-SPLOSION!$")
    private val SEPARATOR = Pattern.compile("^[▬-]{8,}$")
    private val REWARDS = Pattern.compile("^REWARDS$")
    private val ITEM = Pattern.compile("^(.+?) x([\\d,]+)$")
    private val XP = Pattern.compile("^[+]([\\d,]+) Fishing Experience$")
    private val TIER = Pattern.compile("^.+ (?:BRONZE|SILVER|GOLD|DIAMOND)$")

    /** Id du réglage dans le menu ; le récap n'a pas de règle propre, il vit hors du registre. */
    const val SETTING = "fishing-lily"

    private const val MAX_LINES = 10

    private var active = false
    private var seen = 0
    private val gains = LinkedHashMap<String, String>()
    private var xp: String? = null
    private var shown: String? = null
    private var stale: String? = null
    private var pending = false

    fun trimsOpening(clean: String, cfg: RuleConfig): Boolean =
        enabled(cfg) && action(cfg) != RuleAction.OFF && HEADER.matcher(clean).matches()

    fun isSeparator(clean: String): Boolean = SEPARATOR.matcher(clean).matches()

    /** Verdict du pavé, ou null si la ligne n'en fait pas partie. `clean` = texte décoloré. */
    fun process(clean: String, cfg: RuleConfig): Verdict? {
        pending = false
        val action = action(cfg)
        if (!enabled(cfg) || action == RuleAction.OFF) {
            reset()
            return null
        }

        if (HEADER.matcher(clean).matches()) {
            reset(); active = true
            return Verdict.Hide
        }
        if (!active) return null
        if (++seen > MAX_LINES) { reset(); return null }

        if (clean.isEmpty() || REWARDS.matcher(clean).matches()) return Verdict.Hide
        // Le palier est déjà passé dans le chat avec le cri : on ne le redit pas.
        if (TIER.matcher(clean).matches()) return Verdict.Hide

        val x = XP.matcher(clean)
        if (x.matches()) {
            xp = x.group(1)
            return update(action)
        }
        val item = ITEM.matcher(clean)
        if (item.matches()) {
            gains[item.group(1)] = item.group(2)
            return update(action)
        }
        // La barre de fin ferme le pavé sans le déplacer.
        if (isSeparator(clean)) {
            reset()
            return Verdict.Hide
        }
        // Ligne inattendue : on rend la main plutôt que d'avaler la suite du chat.
        reset()
        return null
    }

    fun isUpdating() = pending

    fun stale(): String? {
        val s = stale
        stale = null
        return s
    }

    fun displayed(rendered: String) {
        if (!pending) return
        pending = false
        shown = rendered
    }

    fun reset() {
        active = false; seen = 0; gains.clear(); xp = null
        shown = null; stale = null; pending = false
    }

    private fun enabled(cfg: RuleConfig) = cfg.masterEnabled && cfg.skyblockEnabled

    private fun action(cfg: RuleConfig) = cfg.groupActions[SETTING] ?: RuleAction.COMPACT

    private fun update(action: RuleAction): Verdict {
        if (action == RuleAction.HIDE) return Verdict.Hide
        stale = shown; pending = true
        return Verdict.Replace(line(action, gains, xp))
    }

    private fun line(action: RuleAction, gains: Map<String, String>, xp: String?): String {
        val parts = gains.entries.map { (what, amount) -> "§f$what §7x$amount" } +
            (xp?.let { listOf("§b+${Fmt.shortNum(it)} Fishing Exp") } ?: emptyList())
        val body = parts.joinToString(" §8· ")
        return if (action == RuleAction.GREY || action == RuleAction.COMPACT_GREY)
            "§8LILY · " + ChatRules.clean(body)
        else "§a§lLILY §r$body"
    }
}
