package com.simplechat.rules.common

import com.simplechat.engine.RuleAction
import com.simplechat.rules.Category
import com.simplechat.rules.Fmt
import com.simplechat.rules.Group
import com.simplechat.rules.Section
import com.simplechat.rules.rules

/** Rappels sans action possible : inventaire plein, items legacy, grenouille fatiguée. */
object Misc {

    val MISC = Group(
        id = "misc",
        title = "Misc",
        category = Category.SKYBLOCK,
        section = Section.WORLD,
        default = RuleAction.HIDE,
        description = "Inventory full, Legacy Items notice, exhausted Frog",
    )

    val TELEPORT_PAD = Group("teleportPad", "Teleport pads", Category.SKYBLOCK, Section.WORLD, RuleAction.HIDE,
        description = "'→ White Teleport Pad' each time you step on one")
    val LOADOUT = Group("loadout", "Loadout equipped", Category.SKYBLOCK, Section.GENERAL, RuleAction.COMPACT,
        description = "'You equipped <name>!' from the wardrobe or an equipment loadout")

    val pads = rules(TELEPORT_PAD) {
        rule("teleport-pad", RuleAction.HIDE,
            "^→ (.+) Teleport Pad$",
            compact = { "§7→ ${Fmt.rawSpan(it.raw, it[1])}" },
            sample = "§7→ §fWhite §7Teleport Pad")
    } + rules(LOADOUT) {
        rule("loadout-equipped", RuleAction.COMPACT,
            "^You equipped (.+)!$",
            compact = { "§7Equipped §8· ${Fmt.rawSpan(it.raw, it[1])}" },
            sample = "§aYou equipped §fTankF7§a!")
    }

    val rules = rules(MISC) {
        rule("inventory-full", RuleAction.HIDE,
            "^(?:Inventory full\\? Don't forget to check out your Storage inside the SkyBlock Menu!|You don't have any inventory space!)",
            compact = { "§cInventory full" },
            sample = "§cInventory full? Don't forget to check out your Storage inside the SkyBlock Menu!",
            title = "Inventory full")
        rule("legacy-items", RuleAction.HIDE,
            "^One or more Legacy Items in your inventory",
            compact = { "§7Legacy items removed" },
            sample = "§cOne or more Legacy Items in your inventory have been removed.",
            title = "Legacy items notice")
        rule("frog-exhausted", RuleAction.HIDE,
            "^The Frog is exhausted",
            sample = "§eThe Frog is exhausted and needs to rest.",
            title = "Frog exhausted")
        rule("radio-signal", RuleAction.HIDE,
            "Your radio(?: is weak\\. Find another enjoyer to boost it\\.| signal is strong!| lost signal\\. There's too many enjoyers on this channel\\.)",
            compact = { "§7Radio weak" },
            sample = "§cYour radio is weak. Find another enjoyer to boost it.",
            title = "Radio signal")
    }
}
