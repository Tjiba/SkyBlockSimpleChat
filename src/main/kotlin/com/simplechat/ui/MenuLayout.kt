package com.simplechat.ui

import com.simplechat.config.RuleSettings
import com.simplechat.rules.Category
import com.simplechat.rules.Group
import com.simplechat.rules.Registry
import com.simplechat.rules.Section
import com.simplechat.rules.Tab

/**
 * Plan du menu, construit depuis le registre de règles : onglet haut → section → ids de réglages.
 * Une catégorie absente d'ici s'affiche en liste plate. Pur, aucun import Minecraft.
 */
object MenuLayout {

    // Réglages qui ne viennent pas d'une règle : placés à la main, en tête de leur bloc. Une map
    // par endroit où on peut en poser — sections de l'onglet General, onglets, catégories sans
    // section — pour qu'une clé désigne toujours la même chose.
    private val GENERAL_EXTRAS: Map<Section, List<String>> = mapOf(
        Section.GENERAL to listOf("enabled"),
        Section.WORLD to listOf("hoppity"),
    )
    // Dans un onglet aussi, un extra appartient à une section : sans ça les couleurs du Bazaar
    // atterrissent en tête de la première section venue plutôt que sous ECONOMY.
    private val TAB_EXTRAS: Map<Tab, Map<Section, List<String>>> = mapOf(
        Tab.DUNGEONS to mapOf(Section.DUNGEONS to listOf("soloClass")),
        Tab.ECONOMY to mapOf(
            Section.DROPS to listOf("rareDropStyle", "rareDropMagicFind"),
            Section.ECONOMY to listOf("bazaarItemsColor", "bazaarSalesColor")),
    )
    private val CATEGORY_EXTRAS: Map<Category, List<String>> = mapOf(
        Category.LOBBY to listOf("enabled"),
        Category.SYSTEM to listOf("enabled"),
    )

    val views: Map<String?, LinkedHashMap<String, LinkedHashMap<String, List<String>>>> = build()

    /** Groupes couvrant plusieurs phrases : id du groupe -> ids de ses phrases. */
    val bulk: Map<String, List<String>> = Registry.groups.mapNotNull { group ->
        RuleSettings.perPhrase(group).takeIf { it.isNotEmpty() }?.let { group.id to it.map { rule -> rule.id } }
    }.toMap()

    /** Phrase -> groupe auquel elle appartient (pour la replier avec lui). */
    val phraseOwner: Map<String, String> =
        bulk.flatMap { (groupId, ids) -> ids.map { it to groupId } }.toMap()

    /** Tous les réglages de règles d'une catégorie, pour la barre du haut de page. */
    val categoryBulk: Map<String, List<String>> = Registry.groups
        .groupBy { RuleSettings.configId(it.category) }
        .mapValues { (_, groups) ->
            groups.flatMap { group ->
                RuleSettings.perPhrase(group).map { it.id }.ifEmpty { listOf(group.id) }
            }
        }

    /** Titre et description de chaque groupe, pour la barre « tout mettre à ». */
    val titles: Map<String, Pair<String, String>> =
        Registry.groups.associate { it.id to (it.title to it.description) }

    /**
     * Découpe [tabs] en lignes qui tiennent dans [width]. La largeur d'un onglet est fournie par
     * l'appelant : le calcul reste pur, la police ne vit que dans le rendu. Un onglet plus large
     * que [width] part seul sur sa ligne plutôt que de bloquer le découpage.
     */
    fun tabRows(tabs: List<String>, width: Int, gap: Int, tabWidth: (String) -> Int): List<List<String>> {
        val rows = ArrayList<List<String>>()
        var row = ArrayList<String>()
        var x = 0
        for (tab in tabs) {
            val w = tabWidth(tab)
            if (row.isNotEmpty() && x + w > width) {
                rows.add(row); row = ArrayList(); x = 0
            }
            row.add(tab)
            x += w + gap
        }
        if (row.isNotEmpty()) rows.add(row)
        return rows
    }

    private fun build(): Map<String?, LinkedHashMap<String, LinkedHashMap<String, List<String>>>> {
        val skyblock = Registry.groups.filter { it.category == Category.SKYBLOCK }

        val bySection = skyblock.filter { it.tab == null }.groupBy { it.section }
        val general = LinkedHashMap<String, List<String>>()
        for (section in Section.entries) {
            val ids = GENERAL_EXTRAS[section].orEmpty() + bySection[section].orEmpty().flatMap { withPhrases(it) }
            if (ids.isNotEmpty()) general[section.title] = ids
        }

        // Un contenu = un onglet. Une seule section dedans : pas d'en-tête, la page ne parle que
        // d'elle. Plusieurs : en-têtes, dans l'ordre de déclaration de Section.
        val tabs = linkedMapOf("General" to general)
        for (tab in Tab.entries) {
            val groups = skyblock.filter { it.tab == tab }
            if (groups.isEmpty()) continue
            val extras = TAB_EXTRAS[tab].orEmpty()
            val bySection = groups.groupBy { it.section }
            val page = LinkedHashMap<String, List<String>>()
            val sections = Section.entries.filter { it in bySection }
            if (sections.size == 1) page[""] = extras.values.flatten() + groups.flatMap { withPhrases(it) }
            else for (section in sections) {
                page[section.title] = extras[section].orEmpty() +
                    bySection.getValue(section).flatMap { withPhrases(it) }
            }
            tabs[tab.title] = page
        }

        val views = linkedMapOf<String?, LinkedHashMap<String, LinkedHashMap<String, List<String>>>>(
            "SkyBlock" to tabs,
        )

        // Lobby et System n'ont pas de sections : un seul onglet, sans en-tête. Ils passent
        // quand même par ici pour avoir les barres de groupe et le repliage.
        for (category in listOf(Category.LOBBY, Category.SYSTEM)) {
            val groups = Registry.groups.filter { it.category == category }
            if (groups.isEmpty()) continue
            val ids = CATEGORY_EXTRAS[category].orEmpty() + groups.flatMap { withPhrases(it) }
            views[RuleSettings.configId(category)] = linkedMapOf("General" to linkedMapOf("" to ids))
        }

        return views
    }

    /** Le réglage du groupe, puis un réglage par phrase qu'il couvre. */
    private fun withPhrases(group: Group): List<String> =
        listOf(group.id) + RuleSettings.perPhrase(group).map { it.id }
}
