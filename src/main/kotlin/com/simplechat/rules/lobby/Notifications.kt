package com.simplechat.rules.lobby

import com.simplechat.engine.RuleAction
import com.simplechat.rules.Category
import com.simplechat.rules.Fmt
import com.simplechat.rules.Group
import com.simplechat.rules.Section
import com.simplechat.rules.rules

/** Notifications de fond : pourboires, intérêts, captures, succès. */
object Notifications {

    val NOTIFICATIONS = Group("notifications", "Notifications", Category.LOBBY, Section.NONE, RuleAction.HIDE,
        description = "Tipped players, plasmaflux, bank interest, hunting catches, achievements, unclaimed rewards reminder")

    val NAGS = Group("lobbyNags", "Booster and cookie reminders", Category.LOBBY, Section.NONE, RuleAction.HIDE,
        description = "No booster active, Hype limit, Booster Cookie reminders, holiday and allowance bonuses")

    val nags = rules(NAGS) {
        rule("no-booster", RuleAction.HIDE,
            "^No one has a network booster active right now",
            compact = { "" },
            sample = "§cNo one has a network booster active right now! Try again later.",
            title = "No booster active")
        rule("hype-limit", RuleAction.HIDE,
            "^➤ You have reached your Hype limit!",
            compact = { "" },
            sample = "§e➤ You have reached your Hype limit! Add Hype to Prototype Lobby minigames by right-clicking with the Hype Diamond!",
            title = "Hype limit")
        rule("cookie-nag", RuleAction.HIDE,
            "^(?:Obtain a Booster Cookie from the community shop|You need the Cookie Buff|Booster Cookie expires in)",
            compact = { "" },
            sample = "§cYou need the Cookie Buff to use this feature!",
            title = "Cookie reminder")
        rule("holiday-bonus", RuleAction.OFF,
            "^HOLIDAYS! Temporarily earn (\\d+)% more (.+?)!$",
            compact = { "§e+${it[1]}% §7${it[2]}" },
            sample = "§eHOLIDAYS! Temporarily earn 30% more skill AND dungeon experience!",
            title = "Holiday bonus")
        rule("allowance", RuleAction.COMPACT,
            "^ALLOWANCE! You earned ([\\d,]+) coins!$",
            compact = { "§6+${Fmt.shortNum(it[1])} coins §8· allowance" },
            sample = "§6ALLOWANCE! §eYou earned 50,000 coins!",
            title = "Allowance")
    }

    val rules = rules(NOTIFICATIONS) {
        rule("tipped-players", RuleAction.HIDE,
            "^You tipped (\\d+) players? in (\\d+) .+!",
            compact = { "§aTipped §f${it[1]} §7(${it[2]} games)" },
            sample = "§aYou tipped 12 players in 4 games!",
            title = "Players tipped")
        rule("tipped-nobody", RuleAction.HIDE,
            "^You already tipped everyone that has boosters active",
            compact = { "§7Nobody left to tip" },
            sample = "§cYou already tipped everyone that has boosters active, so there isn't anybody to be tipped right now!",
            title = "Nobody left to tip")
        rule("plasmaflux-removed", RuleAction.HIDE,
            "Your previous Plasmaflux Power Orb was removed!",
            compact = { "§7Plasmaflux removed" },
            sample = "§cYour previous Plasmaflux Power Orb was removed!",
            title = "Plasmaflux orb removed")
        rule("bank-interest", RuleAction.HIDE,
            "^You have just received ([\\d,]+) coins as interest",
            compact = { "§6+${Fmt.shortNum(it[1])} coins §7(interest)" },
            sample = "You have just received 12,000 coins as interest in your personal bank account!",
            title = "Bank interest")
        rule("invisibug", RuleAction.HIDE,
            "^You caught yourself an invisibug!",
            compact = { "§a+ §fInvisibug" },
            sample = "§aYou caught yourself an invisibug!",
            title = "Invisibug caught")
        rule("mochibear", RuleAction.HIDE,
            "^Mochibear ate too much",
            compact = { "§a+ §fMochibear" },
            sample = "Mochibear ate too much and passed out! You caught it!",
            title = "Mochibear caught")
        rule("achievement", RuleAction.HIDE,
            "^Achievement Unlocked: (.+)$",
            compact = { "§eAchievement §7· ${Fmt.rawSpan(it.raw, it[1])}" },
            sample = "§eAchievement Unlocked: Bedwars Banker",
            title = "Achievement unlocked")
        rule("kernel-donation", RuleAction.HIDE,
            "Thanks for the donation! I've added a Kernel to your purse\\.",
            compact = { "§a+1 Kernel" },
            sample = "§aThanks for the donation! I've added a Kernel to your purse.",
            title = "Kernel donation")
        rule("unclaimed-rewards", RuleAction.HIDE,
            "You haven't claimed your .+ Rewards yet!",
            sample = "§cYou haven't claimed your Daily Rewards yet!",
            title = "Unclaimed rewards reminder")
    }
}
