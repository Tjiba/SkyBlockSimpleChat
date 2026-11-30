package com.simplechat.engine

import com.simplechat.CompactRules
import com.simplechat.config.RuleConfig
import com.simplechat.rules.Registry
import java.util.regex.Pattern

/** Moteur pur : texte brut Hypixel -> Verdict. Aucun import Minecraft. */
object ChatRules {

    private val COLOR_CODE = Pattern.compile(LegacyText.CODE)
    private val SPACES = Pattern.compile("\\s+")
    private val NUMBERS = Pattern.compile("\\d[\\d,.]*")

    /** Retire les codes couleur/format et compacte les espaces. */
    fun clean(raw: String): String =
        SPACES.matcher(COLOR_CODE.matcher(raw).replaceAll("")).replaceAll(" ").trim()

    // Avertissement anti-phishing greffé par Hypixel aux messages contenant "discord" (suffixe inline).
    private val DISCORD_WARNING = Pattern.compile(
        "(?:${LegacyText.CODE}|\\s)*Please be mindful of Discord links in chat as they may pose a security risk\\.?(?:${LegacyText.CODE}|\\s)*$",
        Pattern.CASE_INSENSITIVE)

    /** Retire l'avertissement Discord greffé par Hypixel, en gardant le reste du message. */
    fun stripDiscordWarning(raw: String): String =
        DISCORD_WARNING.matcher(raw).replaceFirst("")

    /** Clé de collapse « intelligente » : normalise les nombres pour fusionner
     *  "hit 3 for 2,200 damage" et "hit 4 for 999 damage" en une seule ligne comptée. */
    fun collapseKey(clean: String): String = NUMBERS.matcher(clean).replaceAll("#")

    // La signature d'un autre mod client : son préfixe, ou son nom glissé dans la ligne — SkyHanni
    // signe jusqu'à ses queues de message ("+1 ✴ SkyHanni User Luck"). Les noms courts (NEU, Odin)
    // ne comptent qu'en préfixe : ce sont des mots qu'une phrase du jeu peut contenir.
    private val FOREIGN = Pattern.compile(
        "SkyHanni|Skytils|NotEnoughUpdates|ChatTriggers|^\\[(?:NEU|Odin|SBE|Patcher)] ",
        Pattern.CASE_INSENSITIVE)

    // Jamais touché : MP + co-op.
    private val HARD_PASS = Pattern.compile("^(Co-op) > .*|^(From|To) .+", Pattern.DOTALL)

    // Détection de canal sur texte nettoyé.
    private val CH_COOP = Pattern.compile("^Co-op > .+")
    private val CH_GUILD = Pattern.compile("^(Guild|G) > .+")
    private val CH_OFFICER = Pattern.compile("^(Officer|O) > .+")
    private val CH_PARTY = Pattern.compile("^(Party|P) > .+")
    private val CH_WHISPER = Pattern.compile("^(From|To) .+")
    /** Les PNJ des Catacombes parlent sans rang : "Mort: Good luck." passerait pour un message de
     *  joueur. Liste partagée avec les règles Dungeons qui les masquent. */
    const val DUNGEON_SPEAKERS = "Mort|Fairy|The Watcher"

    /** Les boss non plus n'ont ni rang ni tag depuis qu'Hypixel a lâché « [BOSS] ». Un étage des
     *  Catacombes pour la règle Dungeons, le reste de SkyBlock pour la règle Combat. */
    const val FLOOR_BOSSES = "Bonzo|Scarf|The Professor|Thorn|Livid|Sadan|Necron|Maxor|Storm|Goldor"
    const val WORLD_BOSSES = "Arachne|Endstone Protector|Barbarian Duke X|Mage Outlaw|Ashfang|" +
        "Bladesoul|Magma Boss|Kuudra|Headless Horseman|Sea Emperor|Water Hydra|Reindrake|Grim Reaper"

    private val CH_SPEAKER = Pattern.compile(
        "^(?:\\[(?:BOSS|NPC)] )?(?:Master )?(?:$DUNGEON_SPEAKERS|$FLOOR_BOSSES|$WORLD_BOSSES): ")

    // Les emblèmes peuvent se cumuler et inclure une lettre Unicode (Σ), contrairement aux pseudos.
    internal const val PUBLIC_EMBLEMS = "(?:[^\\[\\w\\s]\\S* )*"

    // Message joueur public : (préfixe niveau/emblèmes optionnels) rank/nom puis ": ".
    // [NPC] est un dialogue SYSTEM, pas un rank -> exclu via lookahead.
    private val CH_PUBLIC = Pattern.compile("^(?!\\[NPC] )(?!\\[BOSS] )(?!\\[STATUE] )(?!\\[GUARD] )(?:\\[\\d{1,4}] )?$PUBLIC_EMBLEMS(?:\\[[A-Za-z+]+] )?[\\w]+: .+")

    fun classify(clean: String): Channel = when {
        CH_COOP.matcher(clean).find() -> Channel.COOP
        CH_GUILD.matcher(clean).find() -> Channel.GUILD
        CH_OFFICER.matcher(clean).find() -> Channel.OFFICER
        CH_PARTY.matcher(clean).find() -> Channel.PARTY
        CH_WHISPER.matcher(clean).find() -> Channel.WHISPER
        CH_PUBLIC.matcher(clean).find() && !CH_SPEAKER.matcher(clean).find() -> Channel.PUBLIC
        else -> Channel.SYSTEM
    }

    /** La ligne porte la signature d'un autre mod client. À ne croire que sur un message injecté
     *  côté client : ce qui vient du serveur est du jeu, même si un joueur y écrit "skyhanni". */
    fun isForeign(clean: String): Boolean = FOREIGN.matcher(clean).find()

    fun evaluate(raw: String, cfg: RuleConfig): Verdict {
        if (!cfg.masterEnabled) return Verdict.Pass
        val clean = clean(raw)
        if (clean.isEmpty()) return Verdict.Pass
        val ch = classify(clean)
        // MP et co-op ne sont jamais touchés, sauf sourdine : elle couvre les deux sens.
        if (HARD_PASS.matcher(clean).matches())
            return if (Mute.matches(clean, ch, cfg)) Verdict.Hide else Verdict.Pass

        when (ch) {
            Channel.WHISPER, Channel.COOP -> return Verdict.Pass
            Channel.GUILD, Channel.OFFICER, Channel.PARTY, Channel.PUBLIC -> {
                // Avant le mode : un joueur en sourdine reste masqué même en affichage vanilla.
                if (Mute.matches(clean, ch, cfg)) return Verdict.Hide
                val style = when (ch) {
                    Channel.PARTY -> cfg.partyStyle
                    Channel.PUBLIC -> cfg.publicStyle
                    else -> cfg.guildStyle
                }
                if (!style.enabled || !style.compact) return Verdict.Pass
                ChannelFormat.format(raw, ch, cfg)?.let { return Verdict.Segments(it) }
                return Verdict.Pass
            }
            Channel.SYSTEM -> { /* règles v1 ci-dessous */ }
        }

        // Compact + survol (style SkyHanni) : passe avant le registre, il a son propre réglage.
        CompactRules.compact(clean, cfg)?.let { return it }
        // Une règle du registre qui matche décide seule (OFF = laisser tel quel, sans repli).
        Registry.match(clean, raw, cfg)?.let { return it }
        return Verdict.Pass
    }

    /** Thème compact : recolore les mots blancs (§f) de NOS compacts avec la couleur choisie. */
    internal fun theme(s: String, cfg: RuleConfig): String =
        if (!cfg.compactTheme) s else s.replace("§f", "§#%06X".format(cfg.compactThemeColor and 0xFFFFFF))
}
