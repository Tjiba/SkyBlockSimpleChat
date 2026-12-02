package com.simplechat.config

import com.google.gson.JsonObject
import com.simplechat.engine.ChatRules
import com.simplechat.engine.RuleAction
import com.simplechat.rules.Category
import com.simplechat.rules.Group
import com.simplechat.rules.Registry
import com.simplechat.rules.Rule
import com.simplechat.rules.islands.Dungeons

/**
 * Les réglages du menu viennent du registre, pas d'une liste écrite à la main.
 * Un groupe qui couvre plusieurs phrases n'a pas de réglage à lui : chaque phrase porte le sien,
 * et le menu offre une barre pour toutes les mettre d'un coup.
 * Les ids sont les clés écrites dans le fichier de config.
 */
object RuleSettings {

    fun register() {
        for (group in Registry.groups) {
            val category = categoryOf(group.category)
            val phrases = perPhrase(group)
            if (phrases.isEmpty()) {
                // Groupe d'une seule règle : le groupe EST le réglage.
                val rules = Registry.byGroup[group].orEmpty()
                category.addEnum(group.id, group.default, group.title, group.description,
                    options(rules), aliases(rules))
                continue
            }
            for (rule in phrases) {
                category.addEnum(rule.id, rule.default, label(rule), ChatRules.clean(rule.sample),
                    options(listOf(rule)), aliases(listOf(rule)))
            }
        }
    }

    /** Réglages des groupes d'une seule règle, par id de groupe. */
    fun groupActions(): Map<String, RuleAction> = buildMap {
        for (group in Registry.groups) {
            if (perPhrase(group).isNotEmpty()) continue
            put(group.id, categoryOf(group.category).entries[group.id]?.getEnum() as? RuleAction ?: group.default)
        }
    }

    /** Réglages des phrases, par id de règle. */
    fun overrides(): Map<String, RuleAction> = buildMap {
        for (group in Registry.groups) {
            val category = categoryOf(group.category)
            for (rule in perPhrase(group)) {
                put(rule.id, category.entries[rule.id]?.getEnum() as? RuleAction ?: rule.default)
            }
        }
    }

    /**
     * Config d'avant les réglages par phrase : un seul réglage par groupe. Chaque phrase encore
     * absente du fichier reprend la valeur du groupe, sinon le joueur repartirait sur les défauts.
     */
    fun migrate(root: JsonObject) {
        carryMoved(root)
        for (group in Registry.groups) {
            val phrases = perPhrase(group)
            if (phrases.isEmpty()) continue
            val saved = root.get(categoryOf(group.category).id) as? JsonObject ?: continue
            val legacy = (saved.get(group.id) ?: SPLIT_FROM[group.id]?.let { saved.get(it) })?.asString ?: continue
            val action = runCatching { RuleAction.valueOf(legacy) }.getOrNull() ?: continue
            for (rule in phrases) {
                if (saved.has(rule.id)) continue
                val entry = categoryOf(group.category).entries[rule.id] ?: continue
                entry.setEnum(entry.coerce(action))
            }
        }
    }

    /** Phrase passée d'une catégorie à une autre : son réglage est resté écrit sous l'ancienne,
     *  et la nouvelle ne le trouve pas. Sans reprise le joueur repart au défaut du groupe
     *  d'arrivée, qui n'est pas celui qu'il avait choisi. */
    private val MOVED_FROM = mapOf("bank-interest" to Category.LOBBY)

    private fun carryMoved(root: JsonObject) {
        for ((id, from) in MOVED_FROM) {
            val rule = Registry.rules.firstOrNull { it.id == id } ?: continue
            val category = categoryOf(rule.group.category)
            if ((root.get(category.id) as? JsonObject)?.has(id) == true) continue
            val legacy = (root.get(configId(from)) as? JsonObject)?.get(id)?.asString ?: continue
            val action = runCatching { RuleAction.valueOf(legacy) }.getOrNull() ?: continue
            val entry = category.entries[id] ?: continue
            entry.setEnum(entry.coerce(action))
        }
    }

    /** Groupe éclaté en plusieurs : ses phrases reprennent le réglage de celui d'avant plutôt
     *  que leur défaut, sinon un joueur qui avait tout laissé passer retrouverait tout caché. */
    private val SPLIT_FROM = mapOf(
        Dungeons.DIALOGUE.id to "dungeons",
        Dungeons.DOORS.id to "dungeons",
        Dungeons.ROOMS.id to "dungeons",
        Dungeons.PUZZLES.id to "dungeons",
        Dungeons.BLESSINGS.id to "dungeons",
    )

    /** Une version courte qui s'affiche : sans elle, les deux modes compacts donnent le même
     *  rendu qu'un autre choix et le menu ne les propose pas. */
    private fun shortens(rules: List<Rule>) = rules.any { !it.shortSample.isNullOrEmpty() }

    private fun options(rules: List<Rule>): List<RuleAction> =
        if (shortens(rules)) RuleAction.entries else RuleAction.PLAIN

    /** Où retombe un COMPACT retiré : la phrase sort telle quelle quand la règle n'a pas de
     *  version courte, et disparaît quand celle-ci est vide. */
    private fun aliases(rules: List<Rule>): Map<Enum<*>, Enum<*>> = when {
        shortens(rules) -> emptyMap()
        rules.all { it.shortSample != null } ->
            mapOf(RuleAction.COMPACT to RuleAction.HIDE, RuleAction.COMPACT_GREY to RuleAction.HIDE)
        else -> mapOf(RuleAction.COMPACT to RuleAction.OFF, RuleAction.COMPACT_GREY to RuleAction.GREY)
    }

    /** Phrases d'un groupe qui méritent leur propre réglage (aucune si le groupe n'en couvre qu'une
     *  ou s'il se règle d'un bloc). */
    fun perPhrase(group: Group): List<Rule> =
        Registry.byGroup[group].orEmpty().takeIf { group.split && it.size > 1 }.orEmpty()

    /** Nom de la catégorie dans le fichier de config ("Lobby", "SkyBlock", "System"). */
    fun configId(category: Category): String = categoryOf(category).id

    /** Libellé de la règle, ou à défaut son id lissé ("key-picked-up" -> "Key picked up"). */
    private fun label(rule: Rule) =
        rule.title ?: rule.id.replace('-', ' ').replaceFirstChar { it.uppercase() }

    private fun categoryOf(category: Category): HscCategory = when (category) {
        Category.LOBBY -> LobbyCleanup
        Category.SKYBLOCK -> SkyBlockCleanup
        Category.SYSTEM -> SystemCat
    }
}
