package com.simplechat.ui

import com.simplechat.BazaarSummary
import com.simplechat.HoppityCompact
import com.simplechat.PickupStash
import com.simplechat.config.RuleConfig
import com.simplechat.engine.ChatRules
import com.simplechat.engine.LegacyText
import com.simplechat.engine.RuleAction
import com.simplechat.engine.Seg
import com.simplechat.engine.SelfPlayer
import com.simplechat.engine.Verdict
import com.simplechat.rules.Fmt
import com.simplechat.rules.Registry
import com.simplechat.rules.Rule

/**
 * Échantillons de chat rendus avec la config courante, pour l'aperçu live. Pur.
 * L'ordre vient de la liste de réglages affichée : une ligne d'aperçu suit son réglage.
 */
object Preview {

    // Canaux joueur : pas de règles derrière, seulement du formatage — exemples écrits à la main.
    // Un message d'un autre membre puis un du joueur : le pseudo du joueur porte sa couleur, celui
    // du membre celle de tout le monde — les deux lignes se comparent d'un coup d'œil.
    private fun guild(self: SelfPlayer?) = listOf(
        "Guild > BotName: G > DiscordUser: hey from discord",
        "Guild > [MVP++] BotName: [V1] DiscordUser: gg wp",
        "Guild > §b[MVP§c+§b] Player §7[Member]§f: gg",
        "Guild > ${who(self, "§b[MVP§c+§b] ", "Player")} §7[Member]§f: hey all",
        "Officer > §6[MVP§1++§6] Officer §e[Staff]§f: on it",
    )
    private val PARTY = listOf(
        "Party > §b[MVP§c+§b] Friend§8: §ron my way",
    )
    private fun public(self: SelfPlayer?) = listOf(
        "§8[§d330§8] §6⛃ §8[§6MVP§1++§8] §6Player§8:§r wanna trade?",
        "${level(self, "§8[§d330§8]")} §6⛃ ${who(self, "§8[§6MVP§1++§8] §6", "MeteoFrance")}§8:§r selling stuff",
    )

    /** Ce qu'Hypixel écrit devant un message, et rien d'autre : "[MVP++] Nom". */
    private val RANKED_NAME = Regex("^\\[[A-Z+]+] \\w{3,16}$")

    /**
     * Le joueur avec son rang Hypixel. La liste des joueurs ne le donne pas toujours : sur SkyBlock
     * elle sert aussi de tableau de bord et son entrée porte son niveau et son emblème à la place
     * du rang — recopiée telle quelle, la ligne sortirait avec deux niveaux et un emblème échoué
     * derrière le pseudo. Son pseudo garde alors sa place sur le rang de l'exemple : c'est lui
     * qu'il vient chercher dans l'aperçu, pas le rang.
     */
    private fun who(self: SelfPlayer?, sampleRank: String, sampleName: String): String {
        val player = self ?: return sampleRank + sampleName
        if (!RANKED_NAME.matches(ChatRules.clean(player.display))) return sampleRank + player.name
        return player.display
    }

    /** Le niveau que porte l'entrée de tab, "[372]", quand elle en porte un. */
    private val TAB_LEVEL = Regex("^\\[\\d{1,4}]")

    /**
     * Son niveau, couleur d'Hypixel comprise, repris de la liste des joueurs — c'est là que
     * SkyBlock l'écrit, à la place du rang. Sinon celui de l'exemple : les deux lignes de l'aperçu
     * ne doivent pas se ressembler au point qu'on ne voie plus laquelle parle de lui.
     */
    private fun level(self: SelfPlayer?, sample: String): String {
        val display = self?.display ?: return sample
        val tag = TAB_LEVEL.find(ChatRules.clean(display))?.value ?: return sample
        return Fmt.rawSpan(display, tag)
    }

    /** Catégorie factice : force l'aperçu à suivre les réglages passés, pas une page de canal. */
    const val SEARCH = "search"

    private val sampleByRule: Map<String, String> = Registry.rules.associate { it.id to it.sample }

    /**
     * Réglages qui ne sont pas des règles mais qui changent le rendu d'une phrase : leur aperçu
     * est celui de la ligne qu'ils habillent. Sans ça, les sélectionner n'affiche rien.
     * Plusieurs phrases quand le réglage en habille plusieurs : voir [borrowed].
     */
    private val BORROWED: Map<String, List<String>> = mapOf(
        "rareDropStyle" to listOf("rare-drop", "rare-drop-very", "rare-drop-crazy"),
        "rareDropMagicFind" to listOf("rare-drop", "rare-drop-very", "rare-drop-crazy"),
        "rareDropMagicFindColor" to listOf("rare-drop", "rare-drop-very", "rare-drop-crazy"),
        "bazaarSalesColor" to listOf(BazaarSummary.SETTING),
    )

    private val ruleById: Map<String, Rule> = Registry.rules.associateBy { it.id }

    /**
     * Les phrases qui se voient encore, ou toutes si elles sont toutes masquées : un aperçu
     * entièrement barré ne dit plus à quoi ressemble la ligne qu'on règle.
     */
    private fun shown(cfg: RuleConfig, ids: List<String>): List<String> =
        ids.filter { ruleById[it]?.let { rule -> Registry.actionOf(rule, cfg) } != RuleAction.HIDE }
            .ifEmpty { ids }

    /**
     * La première phrase habillée qui se voit encore. Masquer les drops ordinaires et garder les
     * VERY / CRAZY sortait un aperçu barré pour les deux réglages de forme : ils avaient l'air
     * morts alors qu'ils habillent toujours les paliers restants.
     */
    private fun borrowed(cfg: RuleConfig, ids: List<String>): String = shown(cfg, ids).first()

    /** Phrase d'exemple d'un réglage qui n'a ni règle ni ligne toute faite. */
    private val OWN_SAMPLE: Map<String, String> = mapOf(
        "soloClass" to "§eYour Mage stats are doubled because you are the only player using this class!",
        // La règle de la banque a l'exemple du compte perso : la marque ne se voit que sur l'autre.
        "bankCoop" to "§aDeposited §r§615.7M coins§r§a! There's now §r§647.4M coins §r§ain the account!",
    )

    private val ruleIdsByGroup: Map<String, List<String>> =
        Registry.byGroup.entries.associate { (group, rules) -> group.id to rules.map { it.id } }

    private val ownerByRule: Map<String, String> = Registry.rules.associate { it.id to it.group.id }

    /**
     * Groupes qu'on ne peut pas déplier, et les règles dont l'aperçu parle pour eux : c'est le
     * seul endroit où voir tout ce qu'ils couvrent. Les phrases qui ne produisent rien en sont
     * exclues — celles laissées intactes (OFF) et celles qui disparaissent toujours (compact vide).
     */
    private val wholeRules: Map<String, List<String>> = Registry.groups.filterNot { it.split }
        .associate { group ->
            group.id to Registry.byGroup[group].orEmpty()
                .filter { it.default != RuleAction.OFF && !alwaysGone(it) }.map { it.id }
        }

    /** Une phrase dont le compact est vide n'a pas d'aperçu : elle n'apparaît jamais en jeu. */
    private fun alwaysGone(rule: Rule): Boolean = rule.shortSample?.isEmpty() == true

    /**
     * Un bloc par réglage affiché : les phrases d'un même groupe déplié forment un seul bloc,
     * un groupe replié n'en montre qu'un exemple. Une ligne d'aperçu par ligne de réglage.
     */
    private fun blocksFor(cfg: RuleConfig, ids: List<String>, batch: Line? = null): List<List<Msg>> {
        val listed = ids.toSet()
        val blocks = ArrayList<List<Msg>>()
        var phrases = ArrayList<Pair<String, Set<String>>>()
        var owner: String? = null

        // Un réglage de forme habille les phrases d'autres règles. Quand elles sont déjà
        // affichées — ou leur groupe — il s'accroche à leurs lignes au lieu d'en ajouter une
        // copie : la page sortait trois fois le même drop pour dire la même chose.
        val dressers = HashMap<String, MutableSet<String>>()
        val attached = HashSet<String>()
        for (setting in ids) {
            val targets = BORROWED[setting] ?: continue
            val hosts = targets.filter { it in listed }
                .ifEmpty { targets.mapNotNull { ownerByRule[it] }.distinct().filter { it in listed } }
            if (hosts.isEmpty()) continue
            hosts.forEach { dressers.getOrPut(it) { HashSet() }.add(setting) }
            attached.add(setting)
        }
        fun owners(id: String): Set<String> = dressers[id]?.plus(id) ?: setOf(id)

        fun flush() {
            if (phrases.isNotEmpty()) blocks.add(phrases.map { (raw, by) -> Msg.Sample(raw, by) })
            phrases = ArrayList(); owner = null
        }

        for (rawId in ids) {
            if (rawId in attached) continue
            val id = BORROWED[rawId]?.let { borrowed(cfg, it) } ?: rawId
            OWN_SAMPLE[id]?.let { own ->
                flush()
                blocks.add(msgs(listOf(own), owners(rawId)))
                return@let
            }
            if (id in OWN_SAMPLE) continue
            // Le lot Bazaar n'a pas de règle : c'est son réglage de couleur qui porte son aperçu.
            if (id == BazaarSummary.SETTING && batch != null) {
                flush()
                blocks.add(listOf(Msg.Ready(batch, owners(rawId))))
                continue
            }
            if (id == PickupStash.SETTING) {
                flush()
                blocks.add(pickupStash(cfg).map { Msg.Ready(it, owners(rawId)) })
                continue
            }
            // Hoppity fusionne deux messages hors du registre : sa ligne est fournie toute faite.
            if (id == HoppityCompact.SETTING) {
                flush()
                blocks.add(listOf(Msg.Ready(Line(LegacyText.parse(HoppityCompact.preview())), owners(rawId))))
                continue
            }
            val sample = sampleByRule[id]
            if (sample != null) {
                if (ownerByRule[id] != owner) { flush(); owner = ownerByRule[id] }
                phrases.add(sample to owners(rawId))
                continue
            }
            flush()
            val ruleIds = ruleIdsByGroup[id] ?: continue
            // Groupe déplié : ce sont ses phrases qui parlent, pas lui. Replié, il en montre une,
            // et c'est une qui se voit : masquer les drops ordinaires laissait la ligne du groupe
            // barrée alors que les paliers rares, eux, sortaient toujours.
            if (ruleIds.none { it in listed }) blocks.add(msgs(
                wholeRules[id]?.takeIf { it.isNotEmpty() }?.let { shown(cfg, it) }
                    ?.map { sampleByRule.getValue(it) }
                    ?: listOf(sampleByRule.getValue(borrowed(cfg, ruleIds))), owners(rawId)))
        }
        flush()
        return blocks
    }

    /** Une ligne d'aperçu : ses segments, et le survol qu'elle porte en jeu (null = aucun). */
    /** [owners] : les réglages dont elle parle — celui qui l'a produite, plus ceux qui
     *  l'habillent. Survoler n'importe lequel la surligne. */
    data class Line(val segs: List<Seg>, val hover: String? = null, val owners: Set<String> = emptySet())

    /** Ce qu'un réglage met dans l'aperçu : une phrase à passer aux règles, ou une ligne déjà
     *  faite pour ce qui n'en a pas — le lot Bazaar. Le rendu attend le rognage. */
    private sealed class Msg {
        class Sample(val raw: String, val owners: Set<String> = emptySet()) : Msg()
        class Ready(val line: Line, val owners: Set<String> = emptySet()) : Msg()
    }

    private fun msgs(raws: List<String>, owners: Set<String> = emptySet()): List<Msg> =
        raws.map { Msg.Sample(it, owners) }

    /** Le lot Bazaar tel qu'il sortirait en jeu, survol compris : il ne passe par aucune règle. */
    private fun bazaarBatch(cfg: RuleConfig): Line = BazaarSummary.preview(cfg)
        .let { Line(LegacyText.parse(it.shortLegacy), it.hoverLegacy) }

    private fun pickupStash(cfg: RuleConfig): List<Line> = PickupStash.preview(cfg).flatMap { (raw, v) ->
        when (v) {
            is Verdict.Replace -> v.legacy.lines().map { Line(LegacyText.parse(it)) }
            Verdict.Hide -> listOf(Line(listOf(Seg(ChatRules.clean(raw), 0x555555, strikethrough = true))))
            Verdict.Pass -> listOf(Line(LegacyText.parse(raw)))
            else -> error("Pickup Stash preview must be a plain verdict")
        }
    }

    // Un message masqué est montré barré : l'aperçu sert justement à voir ce qui disparaît.
    private fun render(cfg: RuleConfig, raw: String): Line =
        when (val v = ChatRules.evaluate(raw, cfg)) {
            is Verdict.Segments -> Line(v.segs)
            is Verdict.Compact -> Line(LegacyText.parse(v.shortLegacy), v.hoverLegacy)
            is Verdict.Replace -> Line(LegacyText.parse(v.legacy))
            Verdict.Hide -> Line(listOf(Seg(ChatRules.clean(raw), 0x555555, strikethrough = true)))
            Verdict.Pass -> Line(LegacyText.parse(raw))
        }

    private val TS_FMT = java.time.format.DateTimeFormatter.ofPattern("HH:mm")

    /**
     * Lignes rendues pour la page affichée : [ids] = les réglages listés à partir du premier
     * visible, dans l'ordre. [limit] borne le travail, l'aperçu est de toute façon rogné.
     */
    fun forSettings(cfg: RuleConfig, categoryId: String?, ids: List<String>, limit: Int = 30): List<Line> {
        val blocks = when (categoryId) {
            "Guild Chat" -> listOf(msgs(guild(cfg.self)))
            "Party Chat" -> listOf(msgs(PARTY))
            "Public Chat" -> listOf(msgs(public(cfg.self)))
            // page racine : réglages globaux, les 3 canaux
            null -> listOf(msgs(public(cfg.self)), msgs(PARTY), msgs(guild(cfg.self)))
            else -> capped(blocksFor(cfg, ids, bazaarBatch(cfg)), limit)
        }
        val ts = if (cfg.masterEnabled && cfg.showTimestamps) Seg("[${java.time.LocalTime.now().format(TS_FMT)}] ", cfg.timestampColor) else null

        // Ligne vide entre deux blocs : on voit d'un coup d'œil à quel réglage chaque ligne appartient.
        val lines = ArrayList<Line>()
        for (block in blocks) {
            if (lines.isNotEmpty()) lines.add(Line(emptyList()))
            for (msg in block) {
                val line = when (msg) {
                    is Msg.Sample -> render(cfg, msg.raw).copy(owners = msg.owners)
                    is Msg.Ready -> msg.line.copy(owners = msg.owners.ifEmpty { msg.line.owners })
                }
                lines.add(if (ts == null) line else line.copy(segs = listOf(ts) + line.segs))
            }
        }
        return lines
    }

    /** Coupe à [limit] messages au total, sans casser un bloc en cours. */
    private fun capped(blocks: List<List<Msg>>, limit: Int): List<List<Msg>> {
        val kept = ArrayList<List<Msg>>()
        var count = 0
        for (block in blocks) {
            if (count >= limit) break
            kept.add(block)
            count += block.size
        }
        return kept
    }
}
