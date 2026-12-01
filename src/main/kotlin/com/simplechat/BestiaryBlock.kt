package com.simplechat

import com.simplechat.config.RuleConfig
import com.simplechat.engine.ChatRules
import com.simplechat.engine.LegacyText
import com.simplechat.engine.RuleAction
import com.simplechat.engine.Verdict
import java.util.regex.Pattern

/**
 * Fusionne le pavé du Bestiary — barre, en-tête, palier du mob, bloc de récompenses, parfois un
 * palier global, barre — en une seule ligne. État côté client (appelé par le mixin avant
 * ChatRules) : les quinze lignes arrivent en quinze messages, une règle du registre n'en verrait
 * jamais qu'une.
 * Les récompenses ne dépendent que du palier atteint et sont toujours les mêmes : seuls le mob,
 * son palier, l'XP SkyBlock et le palier global restent sur la ligne. Le pavé entier passe au
 * survol, comme le fait SkyHanni : rien n'est perdu, tout tient sur une ligne.
 */
object BestiaryBlock {

    private val HEADER = Pattern.compile("^BESTIARY$")
    private val SEPARATOR = Pattern.compile("^[▬-]{8,}$")
    private val REWARDS = Pattern.compile("^REWARDS$")
    private val TIER = Pattern.compile("^(.+?) ([\\d,]+) ?➡ ?([\\d,]+)$")
    private val MILESTONE_HEADER = Pattern.compile("^BESTIARY MILESTONE$")
    // Les deux lignes de SkyHanni : le pavé déjà replié, et le palier global qu'il sort à part.
    private val SENT = Pattern.compile("^BESTIARY (.+?) ([\\d,]+) ?➡ ?([\\d,]+)$")
    private val SENT_MILESTONE = Pattern.compile("^BESTIARY MILESTONE ([\\d,]+) ?➡ ?([\\d,]+)$")
    private val MILESTONE = Pattern.compile("^([\\d,]+) ?➡ ?([\\d,]+)$")
    private val XP = Pattern.compile("^\\+([\\d,]+) SkyBlock XP$")
    private val REWARD = Pattern.compile("^\\+.+$")

    /** Id du réglage dans le menu ; le récap n'a pas de règle propre, il vit hors du registre. */
    const val SETTING = "bestiary"

    private const val MAX_LINES = 16

    private var active = false
    private var seen = 0
    private var milestoneNext = false
    private var mob = ""
    private var from = ""
    private var to = ""
    private var xp: String? = null
    private val body = ArrayList<String>()
    private var milestone: String? = null
    private var shown: String? = null
    private var stale: String? = null
    private var pending = false

    fun trimsOpening(clean: String, cfg: RuleConfig): Boolean =
        enabled(cfg) && action(cfg) != RuleAction.OFF && HEADER.matcher(clean).matches()

    fun isSeparator(clean: String): Boolean = SEPARATOR.matcher(clean).matches()

    /** Verdict du pavé, ou null si la ligne n'en fait pas partie. `clean` = texte décoloré. */
    fun process(clean: String, legacy: String, cfg: RuleConfig): Verdict? {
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
        // SkyHanni avale le pavé et le renvoie en deux lignes, le palier global d'abord : il n'y
        // reste ni récompenses ni XP. On les recolle pour que la ligne ait la même forme que la
        // nôtre, au lieu de laisser deux lignes BESTIARY se suivre.
        val sentStep = SENT_MILESTONE.matcher(clean)
        if (sentStep.matches()) {
            clearBlock()
            milestone = sentStep.group(2)
            return update(action)
        }
        val sent = SENT.matcher(clean)
        if (sent.matches()) {
            val step = milestone
            clearBlock()
            mob = sent.group(1); from = sent.group(2); to = sent.group(3); milestone = step
            val v = update(action)
            clearBlock()
            return v
        }
        if (!active) return null
        if (++seen > MAX_LINES) { reset(); return null }

        if (clean.isEmpty() || REWARDS.matcher(clean).matches()) return Verdict.Hide
        // L'en-tête du palier global annonce ses chiffres sur la ligne suivante, qui ne dit
        // plus de quoi elle parle : sans ce drapeau, c'est un palier de mob sans nom.
        if (MILESTONE_HEADER.matcher(clean).matches()) { milestoneNext = true; return Verdict.Hide }

        // Le palier global n'a que ses deux chiffres : il tient à l'en-tête qui le précède.
        val step = MILESTONE.matcher(clean)
        if (milestoneNext && step.matches()) {
            milestoneNext = false
            milestone = step.group(2)
            body += unpad(legacy)
            return update(action)
        }

        val tier = TIER.matcher(clean)
        if (tier.matches()) {
            if (mob.isNotEmpty()) { reset(); return null }
            mob = tier.group(1); from = tier.group(2); to = tier.group(3)
            body += unpad(legacy)
            return update(action)
        }

        val x = XP.matcher(clean)
        if (x.matches()) {
            xp = x.group(1)
            body += unpad(legacy)
            return update(action)
        }
        // Les autres gains ne font que répéter le palier : +3 Magic Find, +3 Strength, +2% coins.
        // Ils ne quittent pas le pavé pour autant, ils passent au survol.
        if (REWARD.matcher(clean).matches()) { body += unpad(legacy); return Verdict.Hide }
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
        clearBlock()
        shown = null; stale = null; pending = false
    }

    /** Le pavé en cours, sans toucher à la ligne déjà affichée : les deux lignes de SkyHanni
     *  arrivent hors pavé et doivent pouvoir se remplacer l'une l'autre. */
    private fun clearBlock() {
        active = false; seen = 0; milestoneNext = false
        mob = ""; from = ""; to = ""; xp = null; milestone = null; body.clear()
    }

    // Hypixel centre le pavé avec des §f suivis d'espaces : `trim` ne voit pas ceux qui sont
    // derrière un code et le survol se retrouve avec une marge vide. SkyHanni jette le §f puis
    // trim ; on fait pareil, en retirant aussi les espaces coincés entre deux codes.
    private val LEAD = Pattern.compile("^((?:${LegacyText.CODE})*)\\s+")
    private val TRAIL = Pattern.compile("\\s+((?:${LegacyText.CODE})*)\$")

    private fun unpad(legacy: String): String {
        var s = legacy.replace("§f", "")
        while (true) {
            val next = LEAD.matcher(s).replaceFirst("$1")
            if (next == s) return TRAIL.matcher(next).replaceFirst("$1")
            s = next
        }
    }

    private fun enabled(cfg: RuleConfig) = cfg.masterEnabled && cfg.skyblockEnabled

    private fun action(cfg: RuleConfig) = cfg.groupActions[SETTING] ?: RuleAction.COMPACT

    private fun update(action: RuleAction): Verdict {
        if (mob.isEmpty() && milestone == null) return Verdict.Hide
        if (action == RuleAction.HIDE) return Verdict.Hide
        stale = shown; pending = true
        val short = line(action)
        // Les deux lignes de SkyHanni arrivent sans pavé derrière elles : le survol qu'il leur
        // a mis est reporté par le mixin, on n'en fabrique pas un vide.
        return if (body.isEmpty()) Verdict.Replace(short)
        else Verdict.Compact(short, body.joinToString("\n"))
    }

    private fun line(action: RuleAction): String {
        val tier = if (mob.isEmpty()) "" else "§b$mob §7$from §8➡ §b$to"
        val body = listOfNotNull(
            tier.takeIf { it.isNotEmpty() },
            xp?.let { "§b+$it SkyBlock XP" },
            milestone?.let { "§6Milestone §e$it" },
        ).joinToString(" §8· ")
        return if (action == RuleAction.GREY || action == RuleAction.COMPACT_GREY)
            "§8BESTIARY · " + ChatRules.clean(body)
        else "§6§lBESTIARY §r$body"
    }
}
