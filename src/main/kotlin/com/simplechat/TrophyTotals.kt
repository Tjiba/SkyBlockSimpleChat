package com.simplechat

import java.util.regex.Pattern

/**
 * Compte les trophées pêchés pendant la session, un total par espèce et par palier. L'espèce et le
 * palier sont tous les deux dans la ligne : rien à aller chercher dans un survol, le mixin passe
 * juste le texte nettoyé. État côté client, remis à zéro au lancement, à la déconnexion et par
 * `/ssc trophy reset`. Ne décide d'aucun verdict : la ligne reste celle de la règle trophy-catch.
 */
object TrophyTotals {

    // Pas d'ancre : Hypixel pose un glyphe de sa police devant le cri.
    private val CATCH = Pattern.compile(
        "TROPHY (?:FISH|FROG)! You caught (?:an? )?(.+?) (BRONZE|SILVER|GOLD|DIAMOND)!")

    private val TIERS = listOf("BRONZE", "SILVER", "GOLD", "DIAMOND")
    private val LABELS = listOf("§8Bronze", "§7Silver", "§6Gold", "§bDiamond")

    private val caught = LinkedHashMap<String, IntArray>()

    /** Compte la prise portée par [clean], si c'en est une. */
    fun record(clean: String) {
        val m = CATCH.matcher(clean)
        if (!m.find()) return
        val tier = TIERS.indexOf(m.group(2))
        if (tier < 0) return
        caught.getOrPut(m.group(1)) { IntArray(TIERS.size) }[tier]++
    }

    /** Récap de `/ssc trophy` : le total, puis une ligne par espèce avec ses paliers. */
    fun report(): List<String> {
        if (caught.isEmpty()) return listOf("§7No trophy caught this session.")
        val out = ArrayList<String>()
        var total = 0
        for ((species, tiers) in caught) {
            total += tiers.sum()
            out += "§b$species §8· " + tiers.withIndex().filter { it.value > 0 }
                .joinToString(" §8· ") { (i, n) -> "${LABELS[i]} §7x$n" }
        }
        out.add(0, "§3Trophies §8· §7$total this session")
        return out
    }

    fun reset() = caught.clear()
}
