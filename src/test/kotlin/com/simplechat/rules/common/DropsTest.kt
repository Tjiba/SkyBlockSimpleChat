package com.simplechat.rules.common

import com.simplechat.config.MagicFindStyle
import com.simplechat.config.RareDropStyle
import com.simplechat.config.RuleConfig
import com.simplechat.engine.ChatRules
import com.simplechat.engine.RuleAction
import com.simplechat.engine.Verdict
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Les drops rares : quatre tournures d'Hypixel pour une seule ligne compacte. */
class DropsTest {

    private val cfg = RuleConfig.DEFAULT.copy(actions = mapOf(
        "rare-drop" to RuleAction.COMPACT, "rare-drop-very" to RuleAction.COMPACT,
        "rare-drop-crazy" to RuleAction.COMPACT),
        rareDropStyle = RareDropStyle.FULL, rareDropMagicFind = MagicFindStyle.OFF)

    // Le Magic Find vaut la même chose à chaque drop : c'est lui qu'on jette, pas l'objet.
    @Test fun `a plain drop keeps its item and drops the magic find`() {
        assertEquals(Verdict.Replace("§6§lRARE DROP! §r§9Enchanted Rotten Flesh"),
            ChatRules.evaluate("§6§lRARE DROP! §r§9Enchanted Rotten Flesh §r§b(+130 Magic Find)", cfg))
        assertEquals(Verdict.Replace("§6§lRARE DROP! §r§9Wither Essence"),
            ChatRules.evaluate("§6§lRARE DROP! §r§9Wither Essence §r§b(+169 Magic Find)", cfg))
    }

    // VERY et CRAZY mettent l'objet entre parenthèses, et méritent de garder leur qualificatif.
    @Test fun `very and crazy keep their word and lose the brackets`() {
        assertEquals(Verdict.Replace("§6§lVERY RARE! §r§9Revenant Viscera"),
            ChatRules.evaluate("§6§lVERY RARE DROP! §r§9(Revenant Viscera) §r§b(+95 Magic Find)", cfg))
        assertEquals(Verdict.Replace("§6§lCRAZY RARE! §r§9Smoldering VI"),
            ChatRules.evaluate("§6§lCRAZY RARE DROP! §r§9(Smoldering VI) §r§b(+134 Magic Find)", cfg))
        assertEquals(Verdict.Replace("§6§lVERY RARE! §r§93x Foul Flesh"),
            ChatRules.evaluate("§6§lVERY RARE DROP! §r§9(3x Foul Flesh) §r§b(+95 Magic Find)", cfg))
    }

    @Test fun `the you dropped wording keeps the quantity`() {
        assertEquals(Verdict.Replace("§6§lRARE DROP! §r§f24x §r§9Enchanted Sunflower"),
            ChatRules.evaluate("§6§lRARE DROP! §r§fYou dropped 24x §r§9Enchanted Sunflower§r§f!", cfg))
    }

    // Les drops sans queue de Magic Find existent aussi.
    @Test fun `a drop without magic find still matches`() {
        assertEquals(Verdict.Replace("§6§lRARE DROP! §r§9Hunk of Blue Ice"),
            ChatRules.evaluate("§6§lRARE DROP! §r§9Hunk of Blue Ice", cfg))
    }

    // Un joueur qui raconte son drop en guilde ou en public reste un message de joueur.
    @Test fun `another player quoting a drop is left alone`() {
        for (line in listOf(
            "Guild > §b[MVP§c+§b] Zeyn§f: CRAZY RARE DROP! (Smoldering VI) (+134 Magic Find)",
            "[498] §b[MVP§c+§b] 34rr§f: RARE DROP! Enchanted Gold Ingot (+133 Magic Find)")) {
            assertEquals(Verdict.Pass, ChatRules.evaluate(line, cfg.copy(
                guildStyle = cfg.guildStyle.copy(compact = false),
                publicStyle = cfg.publicStyle.copy(compact = false))))
        }
    }

    // Le Magic Find est optionnel : il vaut la même chose à chaque drop, mais certains le suivent.
    @Test fun `magic find comes back when asked`() {
        val c = cfg.copy(rareDropMagicFind = MagicFindStyle.STAR)
        assertEquals(Verdict.Replace("§6§lRARE DROP! §r§9Enchanted Rotten Flesh §#555555(+130✯)"),
            ChatRules.evaluate("§6§lRARE DROP! §r§9Enchanted Rotten Flesh §r§b(+130 Magic Find)", c))
        // Un drop qui n'en porte pas ne gagne pas de parenthèses vides.
        assertEquals(Verdict.Replace("§6§lRARE DROP! §r§9Hunk of Blue Ice"),
            ChatRules.evaluate("§6§lRARE DROP! §r§9Hunk of Blue Ice", c))
    }

    // SHORT remplace le cri par un marqueur, un + par palier.
    @Test fun `the short style keeps one plus per tier`() {
        val c = cfg.copy(rareDropStyle = RareDropStyle.SHORT)
        assertEquals(Verdict.Replace("§6+ §r§9Enchanted Rotten Flesh"),
            ChatRules.evaluate("§6§lRARE DROP! §r§9Enchanted Rotten Flesh §r§b(+130 Magic Find)", c))
        assertEquals(Verdict.Replace("§6++ §r§9Revenant Viscera"),
            ChatRules.evaluate("§6§lVERY RARE DROP! §r§9(Revenant Viscera) §r§b(+95 Magic Find)", c))
        assertEquals(Verdict.Replace("§6+++ §r§9Smoldering VI"),
            ChatRules.evaluate("§6§lCRAZY RARE DROP! §r§9(Smoldering VI) §r§b(+134 Magic Find)", c))
    }

    // ITEM ne garde que l'objet : plus rien ne dit que c'est un drop, sauf sa couleur.
    @Test fun `the item style leaves the item alone`() {
        val c = cfg.copy(rareDropStyle = RareDropStyle.ITEM)
        assertEquals(Verdict.Replace("§9Enchanted Rotten Flesh"),
            ChatRules.evaluate("§6§lRARE DROP! §r§9Enchanted Rotten Flesh §r§b(+130 Magic Find)", c))
        assertEquals(Verdict.Replace("§9Revenant Viscera §#555555(+95✯)"),
            ChatRules.evaluate("§6§lVERY RARE DROP! §r§9(Revenant Viscera) §r§b(+95 Magic Find)",
                c.copy(rareDropMagicFind = MagicFindStyle.STAR)))
    }

    // Le défaut : le marqueur du mod plutôt que le cri d'Hypixel, Magic Find gardé.
    @Test fun `by default a drop is a plus, its item and its magic find`() {
        assertEquals(RareDropStyle.SHORT, RuleConfig.DEFAULT.rareDropStyle)
        assertEquals(MagicFindStyle.STAR, RuleConfig.DEFAULT.rareDropMagicFind)
        assertEquals(Verdict.Replace("§6+ §r§9Enchanted Rotten Flesh §#555555(+130✯)"),
            ChatRules.evaluate("§6§lRARE DROP! §r§9Enchanted Rotten Flesh §r§b(+130 Magic Find)",
                RuleConfig.DEFAULT.copy(actions = mapOf("rare-drop" to RuleAction.COMPACT))))
    }

    // Le vrai format en jeu : un glyphe de la police d'Hypixel entre le nombre et "Magic Find".
    // Les logs l'avaient perdu, d'où un pattern qui ratait le Magic Find et mangeait sa parenthèse.
    @Test fun `the in-game magic find glyph is handled`() {
        val c = cfg.copy(rareDropMagicFind = MagicFindStyle.STAR)
        assertEquals(Verdict.Replace("§6§lRARE DROP! §r§aSword of Bad Health §#555555(+152✯)"),
            ChatRules.evaluate("§6§lRARE DROP! §r§aSword of Bad Health §b(+152✯ Magic Find)", c))
        assertEquals(Verdict.Replace("§6§lVERY RARE! §r§9Revenant Viscera §#555555(+95✯)"),
            ChatRules.evaluate("§6§lVERY RARE DROP! §r§9(Revenant Viscera) §b(+95✯ Magic Find)", c))
    }

    // Sans Magic Find affiché, la parenthèse disparaît avec lui, fermeture comprise.
    @Test fun `the magic find bracket never leaks into the item`() {
        for (raw in listOf(
            "§6§lRARE DROP! §r§aEnchanted String §b(+134✯ Magic Find)",
            "§6§lRARE DROP! §r§aEnchanted String §b(+134 Magic Find)")) {
            assertEquals(Verdict.Replace("§6§lRARE DROP! §r§aEnchanted String"),
                ChatRules.evaluate(raw, cfg))
        }
    }

    // Un objet qui porte lui-même une parenthèse : on préfère ne pas y toucher que mal couper.
    @Test fun `an item with its own bracket is left alone`() {
        assertEquals(Verdict.Pass,
            ChatRules.evaluate("§6§lRARE DROP! §r§9Enchanted Book (Sharpness VII)", cfg))
    }

    // Le libellé du Magic Find se choisit : rien, court, ou en toutes lettres.
    @Test fun `magic find can be short, long or gone`() {
        val raw = "§6§lRARE DROP! §r§aEnchanted String §b(+134✯ Magic Find)"
        assertEquals(Verdict.Replace("§6§lRARE DROP! §r§aEnchanted String"),
            ChatRules.evaluate(raw, cfg.copy(rareDropMagicFind = MagicFindStyle.OFF)))
        assertEquals(Verdict.Replace("§6§lRARE DROP! §r§aEnchanted String §#555555(+134✯)"),
            ChatRules.evaluate(raw, cfg.copy(rareDropMagicFind = MagicFindStyle.STAR)))
        assertEquals(Verdict.Replace("§6§lRARE DROP! §r§aEnchanted String §#555555(+134 Magic Find)"),
            ChatRules.evaluate(raw, cfg.copy(rareDropMagicFind = MagicFindStyle.TEXT)))
    }

    // La queue du Magic Find prend la couleur choisie, forme courte comme longue.
    @Test fun `the magic find tail takes the chosen color`() {
        val raw = "§6§lRARE DROP! §r§aEnchanted String §b(+134✳ Magic Find)"
        val c = cfg.copy(rareDropMagicFind = MagicFindStyle.STAR, rareDropMagicFindColor = 0x55FFFF)
        assertEquals(Verdict.Replace("§6§lRARE DROP! §r§aEnchanted String §#55FFFF(+134✯)"),
            ChatRules.evaluate(raw, c))
        assertEquals(Verdict.Replace("§6§lRARE DROP! §r§aEnchanted String §#55FFFF(+134 Magic Find)"),
            ChatRules.evaluate(raw, c.copy(rareDropMagicFind = MagicFindStyle.TEXT)))
    }

    // Un palier par réglage : masquer les drops ordinaires ne touche pas aux VERY et CRAZY.
    @Test fun `each tier is settable on its own`() {
        val c = cfg.copy(actions = mapOf("rare-drop" to RuleAction.HIDE,
            "rare-drop-very" to RuleAction.COMPACT, "rare-drop-crazy" to RuleAction.COMPACT))
        assertEquals(Verdict.Hide,
            ChatRules.evaluate("§6§lRARE DROP! §r§aEnchanted String §b(+134 Magic Find)", c))
        assertEquals(Verdict.Replace("§6§lVERY RARE! §r§9Revenant Viscera"),
            ChatRules.evaluate("§6§lVERY RARE DROP! §r§9(Revenant Viscera) §b(+95 Magic Find)", c))
        assertEquals(Verdict.Replace("§6§lCRAZY RARE! §r§9Smoldering VI"),
            ChatRules.evaluate("§6§lCRAZY RARE DROP! §r§9(Smoldering VI) §b(+134 Magic Find)", c))
    }

    @Test fun `HIDE still removes the line entirely`() {
        assertEquals(Verdict.Hide, ChatRules.evaluate(
            "§6§lRARE DROP! §r§9Enchanted Rotten Flesh §r§b(+130 Magic Find)",
            RuleConfig.DEFAULT.copy(actions = mapOf("rare-drop" to RuleAction.HIDE))))
    }
}
