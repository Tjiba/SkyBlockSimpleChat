package com.simplechat

import com.simplechat.config.RuleConfig
import com.simplechat.engine.ChatRules
import com.simplechat.engine.RuleAction
import com.simplechat.engine.Verdict
import com.simplechat.rules.Fmt
import java.util.regex.Pattern

/**
 * Recolle le pavé du Tree Gift — tirets, titre, participation, récompenses, puis le bonus et ce
 * qu'il fait tomber — en une ligne, rendue à la fermeture du pavé. État côté client (appelé par
 * le mixin avant ChatRules) : Hypixel envoie le pavé en autant de messages, une règle du registre
 * n'en verrait jamais qu'un.
 *
 * La ligne montre le gift du moment, drop compris, mais se replie sur le seul gift : couper cent
 * fois le même arbre donne un (xN) qui continue de compter quand un bonus tombe, et la ligne
 * affichée reste celle du dernier coup. Le détail des drops vit dans le survol, cumulé par
 * [TreeGiftTotals].
 */
object TreeGiftBlock {

    private val SEPARATOR = Pattern.compile("^[▬=-]{8,}$")
    private val HEADER = Pattern.compile("^TREE GIFT$")
    private val CUT = Pattern.compile("^You helped cut ([\\d.]+)% of the (.+?)\\.$")
    private val REWARDS = Pattern.compile("^\\+([\\d,]+) rewards? gained!(?: \\(hover\\))?$")
    private val BONUS = Pattern.compile("^BONUS GIFT$")
    // "Stretching Sticks x2 (10%)" : le bonus dit ce qu'il donne, combien, et sa chance.
    private val PERK = Pattern.compile("^(.+?)(?: x([\\d,]+))? \\(([\\d.]+%)\\)$")
    private val DROP = Pattern.compile("^An? (.+?) fell from the Tree!$")
    // Les trois formes de SkyHanni : sa ligne unique, puis un drop rare par ligne, mob ou objet.
    private val LINE = Pattern.compile("^(.+?) Tree Gift\\. You helped cut [\\d.]+% and gained")
    private val SENT_DROP = Pattern.compile("^- (.+)$")
    private val APPEARED = Pattern.compile("^An? (?:wild )?(.+?) (?:has )?appeared!$")
    // Légendaire, mythique, divin, spécial : les teintes qui valent un passage à l'écran.
    private val RARE = setOf("§6", "§d", "§b", "§c")

    /** Id du réglage dans le menu : le pavé n'a pas de règle propre, il vit hors du registre. */
    const val SETTING = "foraging-tree-gift"

    private const val MAX_LINES = 12
    private const val MAX_SENT_DROPS = 6

    private var active = false
    private var seen = 0
    private var tree = ""
    private var gift = ""
    private var perk = ""
    private var bonus = false
    // Les drops que SkyHanni colle sous sa ligne : jamais plus d'une poignée, et jamais ailleurs
    // qu'à la suite immédiate du gift.
    private var sent = 0
    private val extras = ArrayList<String>()
    private var held: String? = null
    private var key: String? = null

    fun trimsOpening(clean: String, cfg: RuleConfig): Boolean =
        cfg.masterEnabled && cfg.skyblockEnabled && cfg.groupActions[SETTING] != RuleAction.OFF
            && HEADER.matcher(clean).matches()

    fun isSeparator(clean: String): Boolean = SEPARATOR.matcher(clean).matches()

    /** L'arbre du gift en cours quand [clean] est sa ligne de récompenses — celle qui porte le
     *  survol — null sinon : le nom de l'arbre, lui, est arrivé une ligne plus tôt. */
    fun tree(clean: String): String? =
        if (active && tree.isNotEmpty() && REWARDS.matcher(clean).matches()) tree else null

    /** Le brut de la ligne qui nomme l'arbre : le survol arrive sur la suivante, qui ne le
     *  nomme plus, et le cumul y reprend sa couleur. */
    var treeRaw = ""
        private set

    /** Le cumul à poser en survol de la ligne qui vient d'être rendue, drop compris : la ligne
     *  sort sur la barre de fin, qui n'a aucun survol à reporter. */
    fun takeHeld(): String? {
        val h = held
        held = null
        return h
    }

    /** Ce sur quoi la ligne se replie : le gift seul, sans le bonus, pour qu'un coup d'épée
     *  chanceux ne rompe pas le (xN) de tous les autres. */
    fun takeKey(): String? {
        val k = key
        key = null
        return k
    }

    /** Verdict du pavé, ou null si la ligne n'en fait pas partie. `clean` = texte décoloré. */
    fun process(clean: String, legacy: String, cfg: RuleConfig): Verdict? {
        val action = cfg.groupActions[SETTING] ?: RuleAction.COMPACT
        if (!cfg.masterEnabled || !cfg.skyblockEnabled || action == RuleAction.OFF) {
            reset()
            return null
        }

        if (HEADER.matcher(clean).matches()) {
            reset(); held = null; active = true
            return Verdict.Hide
        }
        // SkyHanni avale le pavé et le renvoie en une ligne, suivie de ses drops rares en " - X".
        // La ligne est au registre ; ses drops, eux, n'ont de sens qu'accrochés au gift qui précède.
        val line = LINE.matcher(clean)
        if (line.find()) {
            reset()
            tree = line.group(1)
            treeRaw = legacy
            sent = MAX_SENT_DROPS
            return null
        }
        if (sent > 0) {
            val extra = SENT_DROP.matcher(clean)
            if (extra.matches()) {
                val mob = APPEARED.matcher(extra.group(1))
                val item = if (mob.matches()) mob.group(1) else extra.group(1)
                val label = Fmt.rawSpan(legacy, item, "§d")
                sent--
                count(item, label, 1)
                if (action == RuleAction.HIDE) return Verdict.Hide
                return Verdict.Replace(dress(action, "§d§lBONUS §r$label"))
            }
            sent = 0
        }
        if (!active) return null
        if (++seen > MAX_LINES) { reset(); return null }

        if (clean.isEmpty()) return Verdict.Hide
        if (BONUS.matcher(clean).matches()) { bonus = true; return Verdict.Hide }
        // La barre de fin ferme le pavé : le gift ne s'écrit qu'une fois son bonus connu.
        if (isSeparator(clean)) {
            val done = gift.isNotEmpty() && action != RuleAction.HIDE
            val line = if (done) line(action) else null
            if (done) key = ChatRules.clean(gift)
            reset()
            return if (line == null) Verdict.Hide else Verdict.Replace(line)
        }

        val cut = CUT.matcher(clean)
        if (cut.matches()) {
            val pct = cut.group(1)
            tree = cut.group(2).removeSuffix(" Tree")
            treeRaw = legacy
            gift = "${Fmt.rawSpan(legacy, cut.group(2), "§9")} Gift §8- " +
                "${Fmt.rawColor(legacy, "$pct%", "§a")}${pct.removeSuffix(".0")}%"
            return Verdict.Hide
        }

        val got = REWARDS.matcher(clean)
        if (got.matches()) {
            if (gift.isEmpty()) { reset(); return null }
            val n = got.group(1)
            gift += " §8| ${Fmt.rawColor(legacy, "$n rewards", "§e")}$n rewards"
            return Verdict.Hide
        }

        // Le bonus nomme ce qu'il donne, puis ce qu'il a fait tomber : les deux vont au cumul,
        // et seuls les rares restent à l'écran — un Stretching Sticks à 10% tombe sans arrêt.
        val hit = PERK.matcher(clean)
        if (bonus && hit.matches()) {
            val label = Fmt.rawSpan(legacy, hit.group(1), "§f")
            count(hit.group(1), label, hit.group(2)?.let { num(it) } ?: 1)
            if (rare(label)) perk = "$label §8(${hit.group(3)})"
            return Verdict.Hide
        }
        val drop = DROP.matcher(clean)
        if (drop.matches()) {
            val item = drop.group(1)
            val label = Fmt.rawSpan(legacy, item, "§d")
            count(item, label, 1)
            if (rare(label)) extras += label
            return Verdict.Hide
        }

        // Ligne inattendue : on rend la main plutôt que d'avaler la suite du chat.
        reset()
        return null
    }

    /** Le survol d'Hypixel, lu sur la ligne des récompenses, remplacé par le cumul de session. */
    fun hold(totals: String) { held = totals }

    /** Ce que le bonus a donné entre au cumul : c'est la seule trace qu'il en reste une fois le
     *  (xN) passé par-dessus la ligne. */
    private fun count(item: String, label: String, n: Long) {
        val totals = TreeGiftTotals.drop(tree, label, item, n)
        if (totals != null) held = totals
    }

    /** Rareté lue à la couleur, comme partout dans SkyBlock : légendaire et au-dessus restent sur
     *  la ligne, le reste se contente du survol. */
    private fun rare(label: String) = label.take(2) in RARE

    private fun num(s: String) = s.replace(",", "").toLongOrNull()

    fun reset() {
        active = false; seen = 0; bonus = false; sent = 0
        tree = ""; treeRaw = ""; gift = ""; perk = ""; extras.clear()
    }

    private fun line(action: RuleAction): String {
        val bonus = (if (perk.isEmpty()) emptyList() else listOf(perk)) + extras
        return dress(action, gift + bonus.joinToString("") { " §8| $it" })
    }

    private fun dress(action: RuleAction, body: String) =
        if (action == RuleAction.GREY || action == RuleAction.COMPACT_GREY) "§8" + ChatRules.clean(body)
        else body
}
