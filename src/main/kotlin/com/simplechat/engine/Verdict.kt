package com.simplechat.engine

/** Résultat d'évaluation d'un message par ChatRules. Aucun type Minecraft. */
sealed interface Verdict {
    /** Laisser le message strictement inchangé. */
    data object Pass : Verdict
    /** Annuler l'affichage (ci.cancel). */
    data object Hide : Verdict
    /** Remplacer par une chaîne legacy (§-codée). */
    data class Replace(val legacy: String) : Verdict
    /** Remplacer par des segments RGB déjà construits (couleurs par canal). */
    data class Segments(val segs: List<Seg>) : Verdict
    /** Ligne courte affichée, message complet visible au survol (compact style SkyHanni). */
    data class Compact(val shortLegacy: String, val hoverLegacy: String) : Verdict
}

/** Action configurable par règle. Le collapse des répétitions est global (pas une action). */
enum class RuleAction {
    OFF, GREY, COMPACT, COMPACT_GREY, HIDE;

    /** L'équivalent sans compact : une règle qui n'a pas de version courte rend COMPACT
     *  identique à OFF et COMPACT_GREY identique à GREY. */
    fun orPlain(): RuleAction = when (this) {
        COMPACT -> OFF
        COMPACT_GREY -> GREY
        else -> this
    }

    companion object {
        /** Ce que propose une règle sans version courte : les deux modes compacts n'y changeraient rien. */
        val PLAIN = listOf(OFF, GREY, HIDE)
    }
}

/** Segment de texte coloré/formaté produit par LegacyText, consommé par le mixin. */
data class Seg(
    @JvmField val text: String,
    @JvmField val color: Int?,
    @JvmField val bold: Boolean = false,
    @JvmField val italic: Boolean = false,
    @JvmField val underlined: Boolean = false,
    @JvmField val strikethrough: Boolean = false,
    @JvmField val obfuscated: Boolean = false,
)
