package com.simplechat.rules.common

import com.simplechat.engine.RuleAction
import com.simplechat.rules.Category
import com.simplechat.rules.Fmt
import com.simplechat.rules.Group
import com.simplechat.rules.Section
import com.simplechat.rules.Tab
import com.simplechat.rules.rules

/** Gains : sacs, loot share, GEXP, coffres rares. */
object Economy {

    val SACKS = Group("sacks", "Sacks notifications", Category.SKYBLOCK, Section.DROPS, RuleAction.GREY,
        tab = Tab.ECONOMY)
    val PICKUP_STASH = Group("pickup-stash", "Pickup stash", Category.SKYBLOCK, Section.DROPS, RuleAction.COMPACT,
        description = "Compact stash reminders and pickups", split = false, tab = Tab.ECONOMY)
    val LOOT_SHARE = Group("lootShare", "Loot share", Category.SKYBLOCK, Section.DROPS, RuleAction.COMPACT,
        description = "Loot earned by assisting someone", split = false, tab = Tab.ECONOMY)
    val GEXP = Group("gexp", "Guild EXP earned", Category.SKYBLOCK, Section.XP, RuleAction.COMPACT,
        tab = Tab.ECONOMY)
    val RARE_REWARD = Group("rareReward", "Rare reward (chest)", Category.SKYBLOCK, Section.DROPS, RuleAction.COMPACT,
        tab = Tab.ECONOMY)

    val COINS = Group("coins", "Coins and purchases", Category.SKYBLOCK, Section.ECONOMY, RuleAction.COMPACT,
        description = "Coins received, items bought, auctions, and the 'Withdrawing…' progress lines",
        tab = Tab.ECONOMY)
    val BANK = Group("bank", "Bank", Category.SKYBLOCK, Section.ECONOMY, RuleAction.COMPACT,
        description = "Deposits, withdrawals and interest, personal account and co-op",
        tab = Tab.ECONOMY)

    val rules =
        rules(COINS) {
            rule("coins-received", RuleAction.COMPACT,
                "^You received ([\\d,.]+) coins!$",
                compact = { "§6+${Fmt.shortNum(it[1])} coins" },
                sample = "§6You received 387,650.2 coins!",
                title = "Coins received")
            rule("coins-bought", RuleAction.COMPACT,
                "^You bought (.+?)(?: for ([\\d,]+) Coins)?!$",
                compact = {
                    "§6- ${Fmt.rawSpan(it.raw, it[1])}" +
                        if (it[2].isEmpty()) "" else " §8· §6${Fmt.shortNum(it[2])}"
                },
                sample = "§aYou bought §fGrand Experience Bottle §afor §64,365 Coins§a!",
                title = "Item bought")
            rule("coins-lost", RuleAction.COMPACT,
                "^You died and lost ([\\d,.]+) coins!$",
                compact = { "§c-${Fmt.shortNum(it[1])} coins §8· death" },
                sample = "§cYou died and lost §c39,840.8 coins§c!",
                title = "Coins lost on death")
            // Jamais atteinte en jeu : AuctionBlock tranche avant. Elle existe pour le réglage
            // et pour montrer dans l'aperçu ce que la fusion produit.
            rule("bin-auction", RuleAction.COMPACT,
                "^(?:BIN )?Auction started for (.+?)!$",
                compact = { "§6BIN §r§fHilt of Revelations §8· §6180.0k §8· §7[MVP+] LaMeteo" },
                sample = "§eBIN Auction started for §fHilt of Revelations§e!",
                title = "BIN auction announcement")
            rule("auction-collected", RuleAction.COMPACT,
                "^(.+?) collected an auction for ([\\d,.]+) coins!$",
                compact = { "§6+${Fmt.shortNum(it[2])} §7auction" },
                sample = "§a[MVP+] LaMeteo collected an auction for 3,663,000 coins!",
                title = "Auction collected")
            // Une vente aux enchères encaissée arrive en deux temps : l'avis, qui porte le bouton
            // pour récupérer les coins, puis la ligne d'encaissement. Un réglage chacun : le
            // second redit le premier, mais c'est lui qui donne le montant touché.
            rule("auction-sold-notice", RuleAction.COMPACT,
                "^\\[Auction] (.+?) bought (.+?) for ([\\d,.]+) coins",
                compact = { "§6Auction §r${Fmt.rawSpan(it.raw, it[2])} §8· §6${Fmt.shortNum(it[3])} §8· §7${it[1]}" },
                sample = "§6[Auction] §aemwo §fbought §aWashed-up Souvenir §ffor §6150,000 coins",
                title = "Auction sold (notice)")
            rule("auction-sold", RuleAction.COMPACT,
                "^You collected ([\\d,.]+) coins from selling (.+?) to (.+?) in an auction!$",
                compact = { "§6+${Fmt.shortNum(it[1])} §8· ${Fmt.rawSpan(it.raw, it[2])} §8· §7${it[3]}" },
                sample = "§aYou collected §6150,000 coins §afrom selling §dWashed-up Souvenir §ato §b[MVP+] emwo §ain an auction!",
                title = "Auction sale collected")
            rule("coins-purchased", RuleAction.COMPACT,
                "^You purchased (.+?) for ([\\d,.]+) coins!$",
                compact = { "§6- ${Fmt.rawSpan(it.raw, it[1])} §8· §6${Fmt.shortNum(it[2])}" },
                sample = "§aYou purchased §fCake Slice of the Century §afor §61,000,000 coins§a!",
                title = "Item purchased")
            rule("coins-progress", RuleAction.HIDE,
                "^(?:Withdrawing coins|Depositing coins|Putting coins in escrow|Processing purchase)",
                compact = { "" },
                sample = "§7Withdrawing coins...",
                title = "Transfer in progress")
        } +
        rules(BANK) {
            // Le compte co-op dit la même chose en d'autres mots : "Deposited 15.7M coins! There's
            // now 47.4M coins in the account!", le perso "You have deposited … You now have …".
            rule("bank-move", RuleAction.COMPACT,
                "^(?:You have (deposited|withdrawn) ([\\d,.]+[KMB]?) coins! You now have ([\\d,.]+[KMB]?) coins" +
                    "|(Deposited|Withdrew) ([\\d,.]+[KMB]?) coins!(?: There's now ([\\d,.]+[KMB]?) coins)?)",
                compact = {
                    val coop = it[1].isEmpty()
                    val verb = if (coop) it[4] else it[1]
                    val sign = if (verb == "deposited" || verb == "Deposited") "§a+" else "§c-"
                    val balance = it[3].ifEmpty { it[6] }
                    val head = if (coop && it.cfg.bankCoop) "§6Bank co-op" else "§6Bank"
                    "$head $sign${it[2].ifEmpty { it[5] }}" + if (balance.isEmpty()) "" else " §8· §7$balance"
                },
                sample = "§aYou have deposited 56.2M coins! You now have 56.2M coins in your account!",
                title = "Deposit / withdrawal")
            rule("bank-interest-away", RuleAction.COMPACT,
                "^Since you've been away you earned ([\\d,.]+) coins as interest",
                compact = { "§6Bank §a+${it[1]} §7interest" },
                sample = "§6Since you've been away you earned §a0 coins §6as interest in your personal bank account!",
                title = "Interest while away")
            // Venait des notifications Lobby, cachée, sous le même libellé que celle d'au-dessus :
            // deux pages pour deux phrases du même compte. Voir RuleSettings.MOVED_FROM.
            rule("bank-interest", RuleAction.COMPACT,
                "^You have just received ([\\d,]+) coins as interest",
                compact = { "§6Bank §a+${Fmt.shortNum(it[1])} §7interest" },
                sample = "§aYou have just received §612,000 coins §aas interest in your personal bank account!",
                title = "Interest received")
        } +
        rules(SACKS) {
            // Les sacs se vident aussi : un retrait arrive en "-12 items", en rouge plutôt qu'en vert.
            rule("sacks", RuleAction.GREY,
                "^\\[Sacks] [-+]",
                compact = {
                    val body = it.clean.removePrefix("[Sacks] ")
                    (if (body.startsWith("-")) "§c" else "§a") + body
                },
                sample = "§6[Sacks] §a+64 Cobblestone")
        } +
        rules(PICKUP_STASH) {
            rule("stash-item", RuleAction.COMPACT,
                "^From stash: (.+)$",
                compact = { "§bStash §7· ${Fmt.rawSpan(it.raw, it[1])}" },
                sample = "§eFrom stash: §fWild Rose",
                title = "Recovered item")
            rule("stash-picked-up", RuleAction.COMPACT,
                "^You picked up ([\\d,]+) items? from your (?:material|item) stash!$",
                compact = { "§bStash §7· §a+${it[1]} §f${if (it[1] == "1") "item" else "items"}" },
                sample = "§eYou picked up §a192 §eitems from your material stash!",
                title = "Recovered quantity")
            rule("stash-remaining", RuleAction.COMPACT,
                "^You still have ([\\d,]+) (materials?|items?) totalling ([\\d,]+) types? of (?:materials?|items?) in there!$",
                compact = { "§bStash §7· §a${it[1]} §f${it[2]} left §7· §b${it[3]} §f${if (it[3] == "1") "type" else "types"}" },
                sample = "§eYou still have §a6,117 materials §etotalling §b1 §etypes of materials in there!",
                title = "Remaining stash")
        } +
        rules(LOOT_SHARE) {
            // Hypixel dit soit « loot », soit ce qui est tombé (« 2 Puck Shards », des coins…).
            rule("loot-share", RuleAction.COMPACT,
                "^LOOT SHARE!? You received (.+?) for assisting (.+?)!*$",
                compact = {
                    val who = Fmt.rawSpan(it.raw, it[2])
                    if (it[1] == "loot") "§6Loot share §7· $who"
                    else "§6Loot share §7· ${Fmt.rawSpan(it.raw, it[1])} §8· $who"
                },
                sample = "§eLOOT SHARE §fYou received §b2 §9Puck §fShards for assisting §b__Anoteros__§f!",
                title = "Loot share")
            // Forme chasse : « … from <joueur> catching a <mob> ». Le mob est déjà dans le nom du
            // shard, on ne le répète pas.
            rule("loot-share-catch", RuleAction.COMPACT,
                "^LOOT SHARE!? You received (?:an? )?(.+?) from (.+?) catching an? .+?!*$",
                compact = { "§6Loot share §7· ${Fmt.rawSpan(it.raw, it[1])} §8· ${Fmt.rawSpan(it.raw, it[2])}" },
                sample = "§e§lLOOT SHARE! §7You received a §9Rockmite Shard§7 from §aROTOTO1213§7 catching a §9Rockmite§7!",
                title = "Loot share (catch)")
        } +
        rules(GEXP) {
            rule("gexp", RuleAction.COMPACT,
                "^You earned ([\\d,]+) GEXP \\+ ([\\d,]+) Event EXP from playing",
                compact = { "§2${it[1]} GEXP §a+ §e${it[2]} Event EXP" },
                sample = "You earned 211 GEXP + 633 Event EXP from playing SkyBlock!")
        } +
        rules(RARE_REWARD) {
            // Item pris dans le raw pour garder sa couleur de rareté.
            rule("rare-reward", RuleAction.COMPACT,
                "^RARE REWARD! (.+?) found a (.+?) in their (.+?) Chest!",
                compact = {
                    val item = Fmt.rawItem(it.raw, "in their") ?: "§f${it[2]}"
                    "§6§lRARE REWARD §r§f${it[1]} §7· §r$item §fin ${it[3]} Chest"
                },
                sample = "§6§lRARE REWARD! §fTioLDK §efound a §9Fuming Potato Book §ein their §aBedrock Chest§e!")
        }
}
