# Changelog

All notable changes to SkyBlock Simple Chat.

## [1.15] - 2026-12-02

### Fixed
- The bars around an auction sale are gone. Hypixel frames `collected an auction for N coins!`, the `[Auction] … bought …` notice and `You collected … in an auction!` with a long dash bar above and below, and those stayed in the chat on their own once the line between them was shortened. Each of those lines now claims the bar above it and swallows the one below; the line itself is left to its own setting.
- A BIN announcement with no opening line stayed raw, bars included. Putting an item up for sale sends three messages — a bar, `Player created a BIN auction for Item at N coins!`, a bar — with no `BIN Auction started for X!` ahead of them, and the merge waited for that line before it did anything. The announcement is now recognised by its own line, which claims the bar above it and swallows the one below.
- `Bank deposit / withdrawal` covers the co-op account. It says the same thing in other words — `Deposited 15.7M coins! There's now 47.4M coins in the account!`, and a `left` slipped in before the count on a withdrawal — where the personal account writes `You have deposited … You now have …`. Neither matched, so a co-op profile saw its `Depositing coins...` hidden and the result go by untouched: the setting looked dead. Both now read `Bank +15.7M · 47.4M`, the same line the personal account gets.
- Ctrl+V pastes into the settings text fields. `Contains text` under `Custom rules`, the search box and the color fields swallowed every key they did not already know, so the only way to fill a rule with a line read in chat was to retype it. The clipboard is trimmed to what a one-line field holds — no line break, no `§`, which a custom rule strips from the message before comparing anyway.
- Every Bazaar line a book order produces was hidden, whatever its own setting said. Hypixel now prefixes `Buy Order Setup!` and `Sell Offer Setup!` with `[Bazaar]` and writes the price after the item, claims a filled buy order as `Claimed 24x Nessie Shard worth 4.8M coins bought for 202k each!` rather than with the wording a sell offer uses, and slips `Cancelling order...` and `Putting goods in escrow...` among its waiting lines. None of it matched any more, so all of it fell into `Other Bazaar lines`, hidden by default: a player who trades through orders instead of instant buys saw nothing left of their Bazaar, and setting `Instant buy filled` or `Order claimed` to COMPACT changed nothing. The older wording, unprefixed and without a price, still matches — Hypixel has not dropped it everywhere.

### Added
- A `Bank` group under ECONOMY in the Economy page gathers what was scattered: `Deposit / withdrawal` and `Interest while away` came out of `Coins and purchases`, and `Interest received` came from the Lobby notifications, where it sat hidden by default under the same `Bank interest` label as the other one — two pages, two defaults, one subject. What each was set to carries over, the one that changed page included.
- `Mark the co-op bank` under ECONOMY in the Economy page: a co-op account move reads `Bank co-op +15.7M · 47.4M`, the personal one stays `Bank +15.7M · 112.4M`. On a co-op profile both accounts move and the two lines were telling apart only by their balance. On by default; off gives every move the same `Bank` head as before.
- `Auction sold (notice)` and `Auction sale collected` under ECONOMY: a sale cashed in arrives in two messages Hypixel never formatted for us — `[Auction] emwo bought Washed-up Souvenir for 150,000 coins`, which carries the button to collect, and `You collected 150,000 coins from selling Washed-up Souvenir to [MVP+] emwo in an auction!`. They read `Auction Washed-up Souvenir · 150.0k · emwo` and `+150.0k · Washed-up Souvenir · [MVP+] emwo`, the button kept on the first.
- `Order flipped` and `Order cancelled` under `Bazaar / Auction House`: `Order Flipped! 5x Coal for 13.0 coins of total expected profit.` and `Cancelled! Refunded 12,345 coins from cancelling Buy Order!` had no setting of their own and were swallowed by the net that catches the rest. Hidden by default like the whole group; COMPACT keeps the item, the count, and what the flip expects or the cancel gives back.

### Changed
- `Claim reminder` is OFF by default instead of hidden. The `>>> CLICK HERE to claim! <<<` line is the button that opens the event rewards, so hiding it out of the box took the button away with the spam. `Unclaimed rewards` right above it stays hidden, and the `Event rewards` bar still sets both at once. Nothing changes for a profile that already has the setting written.
- `BIN auction announcement` sits under `Coins and purchases` instead of having a group to itself. The menu is a flat list: a group that covers several phrases opens with an arrow and a count and its phrases follow, so a one-phrase group landing right after them read as one more phrase of whatever came before it — unfolding `Bank` made the BIN setting look like a bank line. It belongs with the auctions anyway, next to `Auction collected` and the two sale lines. What it was set to carries over.
- `Order set up` reads `Bz ✔ 64x Enchanted Cobblestone · 20.0k`: the quantity in white and the price at the end, like `Instant buy filled` and `Instant sell filled` right next to it. It used to keep Hypixel's green on the quantity and had no price to show.

## [1.14] - 2026-11-30

### Fixed
- The Tree Gift came back in full. Hypixel now tells it as a block — a bar, `TREE GIFT`, the share you cut, the rewards, then `BONUS GIFT` with its perk and what fell from the tree — where it used to be one line, so nothing matched it any more. The block is back to one line. It folds into `(xN)` on the gift alone, so a lucky swing no longer breaks the count of all the others: the line on screen is the gift that just happened, the counter keeps running under it. Everything the bonus gives is counted on hover with the rest of the session, and `/ssc treegift` lists it; only a legendary or better stays on the line, since a 10% perk drops all day and a Chameleon Shard does not. The one-line wording Hypixel used before is matched by the same rule: it is what SkyHanni rebuilds the block into, so the gift stays formatted either way without the player having a second setting to find. The rare drops SkyHanni lists under it (`- Chameleon`, `- A wild Phanpyre appeared!`) are attached to that gift, counted on hover like the rest. A rare drop whose tail reads `(+1 ✴ SkyHanni User Luck)` instead of a Magic Find is now compacted too.

### Added
- The `BESTIARY` block — a bar, the header, the mob and its new tier, five reward lines that only ever repeat that tier, sometimes a `BESTIARY MILESTONE`, then the closing bar — is merged into one line under `Bestiary milestones` in the Combat page. The mob, its tier, the SkyBlock XP and the milestone are kept on the line; the whole block, rewards included, goes to its hover, so nothing is lost. A blank line between an opening bar and its header no longer stays behind when a block is merged. SkyHanni folds the same block its own way, into a `BESTIARY <mob> <tier>` line preceded by a `BESTIARY MILESTONE` one: those two are merged into the same single line, so the format holds either way.
- `Arachne summons` under COMBAT: `☄ Player placed an Arachne's Calling! (2/4)`, the `Something is awakening!` of the fourth, and the Crystal, which Hypixel writes without the apostrophe and without a count since it wakes her on its own. Hidden by default; COMPACT keeps who placed it, which item and the count when there is one.
- `Magic Find color` sits under `Prefix` and `Magic Find` in the RARE DROPS settings: the tail after the item takes the color you pick, dark grey as before by default, and the preview follows as you drag the picker.
- `BIN auction announcements` under ECONOMY: Hypixel sends one in four messages — `BIN Auction started for X!`, a bar, the seller and the price, a bar — and the two bars stayed behind on their own, piling up in `(xN)` as the same item sold again and again. The four become one line, the item, its price and who put it up.
- The Dungeons page had one setting for its twenty-five phrases. It is split into `Dungeon dialogue`, `Doors and keys`, `Rooms and refusals`, `Puzzles` and `Blessings and drops`, each under its own header, each settable in one go. What a player had set on the old `Dungeons` setting carries over to all five, and the per-phrase settings never moved.
- `/ssc <word>` opens the settings already filtered on that word: `/ssc drop` lands on the rare drops, `/ssc key` on the dungeon keys. The sub-commands still win, so `/ssc trophy` keeps reporting the session's trophies. A search that matches nothing says so instead of showing an empty page.
- A group that covers several phrases shows up in the settings search. Searching `doors` listed its phrases and left behind the bar that sets them all at once, since such a group has no setting of its own.
- `Click to copy a message` chooses which click copies a line of the open chat: OFF, Ctrl+click, Shift+click or right click. It used to be the right click with no way to give it back, which is one of the two clicks the game already has. OFF is the default, and the modifier ones leave a plain left click to its clickable links.

### Fixed
- The hover of a merged block no longer carries Hypixel's centering: it pads its blocks with a `§f` followed by spaces, which `trim` leaves behind since they sit after a color code, so the tooltip opened with a wide empty margin to the left of its text.
- The stash reminder went through untouched when it came alone. Hypixel repeats `>>> CLICK HERE to pick them up! <<<` every minute, but only sends the total that precedes it the first time, so the merge had nothing to hold on to and left its centered banner in the chat. On its own it now reads `Stash · [PICK UP]`, the button and nothing else.
- A collapsed group previewed its first rule even when that rule was hidden, so hiding ordinary rare drops left a struck-through line to speak for the two tiers that still show. It now previews a rule that still shows, and falls back to the struck line only when the whole group is hidden.

### Changed
- What another client mod says in its own name is left alone. A line carrying its signature — a `[SkyHanni]`, `[Skytils]` or `[NEU]` prefix, or the name written anywhere in the line, as in `(+1 ✴ SkyHanni User Luck)` — goes through untouched, rules and merged blocks alike. The signature only counts on a line the client injected itself: what comes from the server is the game, so a player who writes the name of a mod, or is called after one, changes nothing. Those lines hold what Hypixel never wrote: a drop's price, a counter, the mod's own luck. Several also repeat a Hypixel sentence word for word, and a rule that does not anchor to the start of the line was hiding their copy of it. The Wither Essence bonus rule is anchored on top of that.

## [1.12] - 2026-11-29

### Changed
- Chat processing stops recompiling its regexes on every message, and the cleaned text of a line is kept on the line itself: the tab filter and `Ctrl+F` re-read the whole history on each keystroke.
- `Custom hidden messages` is gone. Its entries were already being migrated into Custom Rules, which does the same thing per channel and with highlighting.
- Renamed to **Skyblock Simple Chat**. The command is `/ssc`, with `/skyblocksimplechat` and the old `/hsc` as aliases; `/gz` is gone. The jar is now `SkyblockSimpleChat-<version>.jar` and the mod icon is the one used on Modrinth. The mod id stays `simplechat`, so existing settings are kept. Modrinth links follow the renamed project at `skyblocksimplechat`. The footer keeps the version alone: the GitHub link is gone, and so is its unused icon.

### Added
- The settings menu is built around SkyBlock: its seven pages are the navigation itself, down the left side, each keeping its own tint. Chat formatting, custom rules, lobby and system cleanup sit below under two quieter headers. The row of tabs above the settings list is gone — it wrapped onto two lines once a fifth tab was added, and said in one place what the sidebar said in another. The menu opens on SkyBlock.
- Hovering a setting lights up the lines it produces in the preview, so a page of forty rules stays readable: a preview line remembers which settings speak for it. They are drawn as one tinted block, scrolled to the height of the row under the cursor — reading the example of a setting in the middle of a page meant finding it at the bottom right. A setting that only dresses other rules' lines attaches to them when they are already on the page, instead of printing the same drop three times.
- Six families that went through untouched now have rules, found by re-reading the chat logs with numbers normalised: teleport pads (`→ White Teleport Pad`), hearts taken and self-heal, slayer spawns / maxed levels / failed quests, shards and creature size, equipment loadouts, and the mining compactor.
- Coins and purchases get their own setting under Economy: coins received, items bought, bank deposits and withdrawals, interest, auctions collected, coins lost on death, and the `Withdrawing…` progress lines.
- The 31 longest messages whose COMPACT did nothing now have a short version: potion effects paused, command cooldown, Redstone Pigmen, inventory full, dungeon key and room restrictions, guard shouts, bone plating, and the rest. 51 rules still have none, all of them already too short to shorten.
- Lobby booster and cookie reminders, holiday and allowance bonuses, the RNG meter, and the `[To PARTY chat] or [To ALL chat]` button rows.
- Combat and Economy get their own pages in the SkyBlock settings. `General` was holding 24 of the 58 groups and 99 of the rules; it is down to 7 groups and 22 rules, and each page now covers one subject.
- A collapsed group row says how many settings it hides, so `Dungeons` no longer reads as a single setting when it holds 25.
- Fishing tab in the SkyBlock settings: trophy catches (`TROPHY FISH!` / `TROPHY FROG!`, species and tier kept), `GOOD CATCH!`, double hooks, hotspots fading, and the five steps of a Golden Fish fight in the Crimson Isle lava, each with its own setting.
- The Exploding Frog block (bar, `LILY-SPLOSION!`, `REWARDS`, its items and the fishing XP) is merged into one line.
- `/ssc trophy` reports the trophies caught this session, one line per species with its tiers; `/ssc trophy reset` clears them.

### Fixed
- Weather alerts missed the wording Hypixel actually uses in the Dwarven Mines: `in the` instead of `on the`, and an article before the weather. Both are handled, and the article no longer ends up in the weather name.
- `✆ Professor Wynd ✆` kept its two phone glyphs and nothing else. It reads as `✆ Professor Wynd` now, and has its own setting instead of depending on the weather one. It is the caller announcing itself before the rings; Hypixel sends nothing when you pick up, so the first line of the dialogue is what tells you the call went through.
- Hiding the weather introduction left a gap with nothing on screen between the pickup and the forecast. It now shows `Weather · incoming…` while the call is in progress.
- Four settings showed an empty preview: the two rare drop options, the second Bazaar color, the solo class compact and the Hoppity merge. A display option that is not a rule has no sample of its own, so it borrows the line it dresses. A test now fails if any menu setting previews nothing.
- The rare drop rule read the Magic Find as `(+130 Magic Find)`, the shape the chat logs showed. In game Hypixel writes `(+152✯ Magic Find)` with a glyph from its own font, so the Magic Find was never recognised and its closing bracket was swallowed into the item name. Both shapes are handled now, and an item carrying its own bracket is left untouched rather than cut in the wrong place.
- Rare drops split per tier: `Rare drop`, `Very rare drop` and `Crazy rare drop` each get their own setting, so the ordinary ones can be hidden while the rare ones stay.
- `Prefix` sets the head of a compacted drop (FULL keeps `RARE DROP!`, SHORT writes one `+` per tier, ITEM writes nothing) and `Magic Find` sets the tail (OFF, STAR `(+152✯)`, TEXT `(+152 Magic Find)`). Both only apply when the rule's action is COMPACT, and no value name is shared between the two. They sit under the RARE DROPS header with the three tiers they shape.
- Rare drops were barely covered: the rule only matched two hardcoded items, so `RARE DROP! Enchanted Rotten Flesh (+130 Magic Find)` and every other drop went through untouched. It now covers `RARE`, `VERY RARE` and `CRAZY RARE`, the parenthesised and the `You dropped Nx` wordings, keeps the item's rarity color and drops the `(+N Magic Find)` tail. Its setting is `rare-drop`, defaulting to COMPACT; the old `rare-drop-notice` key is gone.
- Muting a player now also hides their Co-op chat. `Co-op > ...` had no author parsing, so the mute never applied there.
- `Ctrl+F` no longer throws away the message being typed: the draft goes back in the input when you leave the search.
- `Max chat history` is held to the 100-2048 range it advertises, instead of taking any number typed into the menu.
- A clickable rank at the head of a message (`[MVP+]`) is no longer re-attached as a button to the compact line.
- `[GUARD]` speakers (Goblin guards) count as system lines, so they follow their cleanup setting instead of player formatting.
- Compact solo class stats follows the SkyBlock `Enable` switch.
- Only the Abiphone's own `[PICK UP]` escapes a `HIDE` setting; a clickable name or notification no longer cancels it.
- The Modrinth links in the README and in the mod metadata pointed at a slug that 404s; they now match the one the update checker uses.
- A category's sidebar label was also its key in the config file, so renaming a label would have wiped everyone's settings for it. The two are separate now.
- The Fishing tab's section headers were grey; they get their own tints, like Foraging and Mining.
- `Rewards / drops` had become a dumping ground: seventeen rules covering essence, rare drops, XP, a kill combo, a radio and the Redstone Pigmen. It is split into Essence, Shard charmed, Rare drops, XP and bonuses and Event rewards, under four headers — DROPS, RARE DROPS, XP, ECONOMY. The combo expired joins the combo itself in Combat, the radio joins Misc, the Pigmen join Mining. Rule ids do not move, so every per-phrase setting is kept.

## [1.11] - 2026-11-14

Covers the 1.9.7 and 1.9.9 work, which never got its own entry.

### Added
- Chat tabs above the input: `All` / `Local` / `Party` / `Guild`. They route what you send, or filter the view, and carry unread counters on Party and Guild.
- `Ctrl+F` live search over the chat history, with a match count.
- Custom Rules: your own rules that highlight or hide a message on a text match, scoped to a channel, with color, bold, italic and underline.
- Mute a player: `/hsc mute`, `/hsc unmute`, applied everywhere including bridge relays and whispers.
- Highlight your own name in chat.
- One line per Bazaar batch, item detail on hover, with its own colors for the item and order counts.
- Mining: chest summaries and a Mining tab in the SkyBlock settings.
- Safari captures, Birdfeeder, weather alerts, reward summaries.
- Tree gift session totals, with `/hsc treegift` and `/hsc treegift reset`.
- Compact color theme: recolor the white words of compact lines.

### Changed
- Repeats are grouped across the whole history, not only against the line just above.
- Autopet folds to one line; SkyBlock XP keeps its indent inside Hypixel's blocks.
- Right-click copy strips the color codes.
- Settings are written to disk as soon as they change.
- Extended history composes with Skysoft instead of fighting it for the same constant.

### Fixed
- Decoration bars no longer collapse into a `(xN)`, which tore the frame off Hypixel's announcement blocks.
- Messages outside the selected tab were kept out of the history for good; they are only hidden from the view now.

## [1.2.0] - 2026-08-13

### Added
- Foraging tab: its own page in SkyBlock settings, split into `General`, `Torrhus`, `Hunting` and `Safari`, with colored section headers.
- Foraging messages: tree gifts, floor drops, `PETALFALL!` / `WOODPECKER!`, Beeheemoth (spawn, progress, escape), honeyhive loot, honey tree, caught shards, escaped mobs.
- Safari: one-line end-of-run reward summary merged from the seven-line block, entry lines, Safari Manager dialog, unclaimed milestones.
- SkyBlock XP: `+2 SkyBlock XP (Bag Upgrades) (69/100)` is shortened to `+2 SB XP (Bag Upgrades)`. A guard rule keeps any XP gain from being swallowed by a generic rule.
- `/hsc debug`, which logs each message with its verdict, the rule that matched, and why a guard kept it as-is.

### Changed
- Hypixel's own colors are kept. Words copied from a message keep the color the server gave them: item rarity, player rank (including the `+` inside `[MVP+]`), SkyBlock level, and the red percentage that warns a tree gift is below the 10% threshold.
- Compacted messages stay clickable and keep their tooltip. Buttons such as `[PICK UP]` are re-attached instead of the reformat being abandoned.
- XP gains are shortened, never hidden by default.
- Loot share covers all three of Hypixel's wordings, including the hunting one.
- Sacks notifications also match withdrawals (`-12 items`).

### Fixed
- Colors outside Minecraft's 16-color palette were dropped when converting a message. They now survive as `§#RRGGBB`.
- The Modrinth project slug used by the update checker was wrong, so `/hsc update` always reported a connection failure.

## [1.0.0] - 2026-07-18

Initial release.

### Added
- Per-channel formatting for Public / Party / Guild / Officer, each with `Vanilla` or `Compact` mode, rank-colored names, toggleable Hypixel & guild ranks, custom prefixes and colors.
- Guild Discord bridge cleanup: short alias for the relay bot, clear Discord username, optional `V1/V2/V3` version tags and custom name color.
- Auto-collapse: repeated messages fold into one line with a `(xN)` counter. Smart collapse also merges repeats that differ only by numbers.
- Per-message / per-group cleanup: `OFF` / `GREY` / `COMPACT` / `COMPACT_GREY` / `HIDE` across Lobby, SkyBlock and System categories, plus custom hidden patterns.
- Compact reformats for damage numbers, kill combos, mob abilities, sacks, loot share, NPC dialog, boss lines, boosters, daily/mystery rewards, rare rewards, GEXP, server routing, profile ID, and more.
- Custom config menu: glass UI (rounded corners, blurred background), sidebar navigation, live preview, tooltips and an HSV color picker. Same menu on both MC versions. Mod Menu integration.
- Chat tabs (All / Party / Guild) above the chat input. Route what you send to the selected channel, or filter the view to it.
- Ctrl+F search to live-filter the chat history from the chat input.
- Right-click to copy any chat line ("Copied!" feedback).
- Extended chat history, up to 2048 messages instead of vanilla's 100.
- Optional `[HH:MM]` timestamps.
- Update checker (`/hsc update`).

### Supported
- Minecraft 26.1.2 and 26.2 (Fabric), one universal jar.
