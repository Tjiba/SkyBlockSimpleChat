package com.simplechat

import com.simplechat.config.RuleConfig
import com.simplechat.engine.ChatRules
import com.simplechat.engine.RuleAction
import com.simplechat.engine.Verdict
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** Le gift arrive en pavé : seul un état côté client peut recoller ses lignes. */
class TreeGiftBlockTest {

    private val cfg = RuleConfig.DEFAULT
    private val bar = "-----------------------------"
    private val line = "§dFig Tree Gift §8- §a100% §8| §e4 rewards"

    @BeforeEach fun reset() { TreeGiftBlock.reset(); TreeGiftTotals.reset() }

    private fun feed(clean: String, legacy: String = clean, c: RuleConfig = cfg) =
        TreeGiftBlock.process(clean, legacy, c)

    /** Le gift, sans son bonus : c'est le même geste répété, il doit donner le même texte. */
    private fun gift(c: RuleConfig = cfg): Verdict? {
        feed("TREE GIFT", "§2§lTREE GIFT", c)
        feed("You helped cut 100.0% of the Fig Tree.", "§7You helped cut §a100.0% §7of the §dFig Tree§7.", c)
        return feed("+4 rewards gained! (hover)", "§e+4 rewards gained! §8(hover)", c)
    }

    @Test fun `the block becomes one line, its rare drops kept`() {
        assertEquals(Verdict.Hide, gift())
        assertEquals(Verdict.Hide, feed("BONUS GIFT", "§d§lBONUS GIFT"))
        assertEquals(Verdict.Hide, feed("Chameleon Shard (0.08%)", "§6Chameleon Shard (0.08%)"))
        assertEquals(Verdict.Hide, feed("A Phanflare fell from the Tree!", "§7A §dPhanflare §7fell from the Tree!"))
        assertEquals(Verdict.Replace("$line §8| §6Chameleon Shard §8(0.08%) §8| §dPhanflare"),
            feed(bar, "§a$bar"))
        assertNull(feed("Party > Timo: gg"))
    }

    /** Un Stretching Sticks à 10% tombe sans arrêt : il n'a rien à faire sur la ligne, mais le
     *  survol le compte comme le reste. */
    @Test fun `a common bonus only reaches the hover`() {
        gift()
        TreeGiftTotals.record("Fig", "§dFig Tree", "§aForest Essence §7x16")
        feed("BONUS GIFT", "§d§lBONUS GIFT")
        feed("Stretching Sticks x2 (10%)", "§aStretching Sticks x2 (10%)")
        assertEquals(Verdict.Replace(line), feed(bar))
        assertEquals("§dFig §8· §71 gift this session\n§aForest Essence §7x16\n§aStretching Sticks §7x2",
            TreeGiftBlock.takeHeld())
    }

    /** Un gift chanceux ne doit pas rompre le (xN) des autres : le drop est dans la ligne, pas
     *  dans ce sur quoi elle se replie. */
    @Test fun `the bonus stays out of the collapse key`() {
        gift()
        feed("BONUS GIFT", "§d§lBONUS GIFT")
        feed("A Phanflare fell from the Tree!", "§7A §dPhanflare §7fell from the Tree!")
        feed(bar)
        val withDrop = TreeGiftBlock.takeKey()

        gift()
        assertEquals(Verdict.Replace(line), feed(bar))
        assertEquals(withDrop, TreeGiftBlock.takeKey())
        assertNull(TreeGiftBlock.takeKey())
    }

    /** SkyHanni avale le pavé et le renvoie en une ligne suivie de ses drops rares : la ligne est
     *  au registre, les drops tiennent au gift qui précède. */
    @Test fun `the SkyHanni form keeps its drops`() {
        val line = "§9Fig Tree Gift. §7You helped cut §a100.0% §7and gained §e4 rewards§a!"
        assertNull(feed(ChatRules.clean(line), line))
        TreeGiftTotals.record("Fig", line, "§aForest Essence §7x16")

        assertEquals(Verdict.Replace("§d§lBONUS §r§6Chameleon"), feed("- Chameleon", "§f - §6Chameleon"))
        assertEquals(Verdict.Replace("§d§lBONUS §r§dPhanpyre"),
            feed("- A wild Phanpyre appeared!", "§f - A wild §dPhanpyre §fappeared!"))
        assertEquals("§9Fig §8· §71 gift this session" +
            "\n§aForest Essence §7x16\n§6Chameleon §7x1\n§dPhanpyre §7x1", TreeGiftBlock.takeHeld())
        // La liste finie, une ligne qui commence par un tiret redevient ce qu'elle est.
        assertNull(feed("Party > Timo: gg"))
        assertNull(feed("- Chameleon", "§f - §6Chameleon"))
    }

    // Sous 10% de participation, Hypixel passe le pourcentage en rouge : le compact le garde.
    @Test fun `colors come from the raw message`() {
        feed("TREE GIFT", "§2§lTREE GIFT")
        feed("You helped cut 9.8% of the Mangrove Tree.", "§7You helped cut §c9.8% §7of the §9Mangrove Tree§7.")
        feed("+0 rewards gained!", "§e+0 rewards gained!")
        assertEquals(Verdict.Replace("§9Mangrove Tree Gift §8- §c9.8% §8| §e0 rewards"), feed(bar))
    }

    /** Le survol des quantités arrive sur la ligne des récompenses, qui ne nomme plus l'arbre. */
    @Test fun `the rewards line names the tree for the totals`() {
        assertNull(TreeGiftBlock.tree("+4 rewards gained! (hover)"))
        feed("TREE GIFT", "§2§lTREE GIFT")
        feed("You helped cut 100.0% of the Fig Tree.", "§7You helped cut §a100.0% §7of the §dFig Tree§7.")
        assertEquals("Fig", TreeGiftBlock.tree("+4 rewards gained! (hover)"))
        assertNull(TreeGiftBlock.tree("You helped cut 100.0% of the Fig Tree."))
    }

    /** Le drop n'a pas de survol : il apporte lui-même le cumul, le sien compris. */
    @Test fun `the drop carries the session totals`() {
        gift()
        TreeGiftTotals.record("Fig", "§dFig Tree", "§aForest Essence §7x16")
        // Le survol d'Hypixel est posé par le mixin sur la ligne des récompenses ; le drop le remplace.
        TreeGiftBlock.hold("§dFig §8· §71 gift this session")
        feed("BONUS GIFT", "§d§lBONUS GIFT")
        feed("A Phanflare fell from the Tree!", "§7A §dPhanflare §7fell from the Tree!")
        assertEquals("§dFig §8· §71 gift this session\n§aForest Essence §7x16\n§dPhanflare §7x1",
            TreeGiftBlock.takeHeld())
        assertNull(TreeGiftBlock.takeHeld())
    }

    @Test fun `HIDE removes the whole block`() {
        val hide = cfg.copy(groupActions = mapOf(TreeGiftBlock.SETTING to RuleAction.HIDE))
        assertEquals(Verdict.Hide, gift(hide))
        assertEquals(Verdict.Hide, feed("BONUS GIFT", "§d§lBONUS GIFT", hide))
        assertEquals(Verdict.Hide,
            feed("A Phanflare fell from the Tree!", "§7A §dPhanflare §7fell from the Tree!", hide))
        assertEquals(Verdict.Hide, feed(bar, bar, hide))
        assertNull(feed("Party > Timo: gg", "Party > Timo: gg", hide))
    }

    @Test fun `disabled settings give the block back`() {
        for (off in listOf(cfg.copy(masterEnabled = false), cfg.copy(skyblockEnabled = false),
            cfg.copy(groupActions = mapOf(TreeGiftBlock.SETTING to RuleAction.OFF)))) {
            feed("TREE GIFT", "§2§lTREE GIFT")
            assertNull(feed("You helped cut 100.0% of the Fig Tree.", "§7You helped cut", off))
            assertNull(feed("+4 rewards gained!", "§e+4 rewards gained!"))
        }
    }

    @Test fun `an unfinished block has a bounded number of lines`() {
        feed("TREE GIFT", "§2§lTREE GIFT")
        repeat(12) { assertEquals(Verdict.Hide, feed("")) }
        assertNull(feed(""))
        assertNull(feed("+4 rewards gained!", "§e+4 rewards gained!"))
    }

    // Les récompenses sans leur ligne de participation : rien à nommer, on rend la main.
    @Test fun `rewards alone are left alone`() {
        feed("TREE GIFT", "§2§lTREE GIFT")
        assertNull(feed("+4 rewards gained!", "§e+4 rewards gained!"))
        assertNull(feed(bar))
    }
}
