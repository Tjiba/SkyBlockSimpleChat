<div align="center">

<img src="src/main/resources/assets/simplechat/icon.png" width="128" alt="SkyBlock Simple Chat icon">

# SkyBlock Simple Chat

**Client-side Fabric mod that reformats Hypixel chat (lobbies + SkyBlock) so it stays readable.**

[![Minecraft](https://img.shields.io/badge/Minecraft-26.2%20%7C%2026.3-brightgreen)](#)
[![Loader](https://img.shields.io/badge/Loader-Fabric-blue)](https://fabricmc.net/)
[![Language](https://img.shields.io/badge/Kotlin-2.2-purple)](https://kotlinlang.org/)
[![License](https://img.shields.io/badge/License-LGPL--3.0-blue)](LICENSE)

[Modrinth](https://modrinth.com/mod/skyblocksimplechat) · [Discord](https://discord.gg/AbyVvwqmUF)

</div>

---

## What it does

Hypixel chat is noisy: level brackets, emblems, guild bridge relays, SkyBlock spam, repeated damage lines. Simple Chat rewrites it client-side while you play. Messages stay clickable and keep their hover text, and nothing is dropped unless you ask for it.

Master switch off = chat 100% untouched.

## Features

| Feature | What it does |
|---|---|
| **Compact the spam** | Damage, combos, sacks, boss, rewards… shrunk to one-liners. |
| **Settings by subject** | Combat, Economy, Dungeons, Foraging, Mining and Fishing each get their own page. |
| **You choose, per message** | `OFF` · `GREY` · `COMPACT` · `HIDE` for every message type. |
| **Cleaner channels** | Guild, Party & Public with your own colors, ranks and prefixes. |
| **Guild Discord bridge** | Tidies Discord messages relayed into guild chat. |
| **Auto-collapse** | Repeated lines fold into one with a `(xN)` counter. |
| **Chat tabs** | All / Local / Party / Guild above the input. Route your messages, or filter the view. |
| **Ctrl+F search** | Live-filter your chat history right from the chat input. |
| **Right-click to copy** | Right-click any chat line to copy it. |
| **Extended history** | Keep up to 2048 messages instead of vanilla's 100. |
| **Live preview** | Watch your chat change as you tweak the settings. |
| **Timestamps** | Optional `[HH:MM]` on every line. |
| **Mute a player** | Hide someone's messages everywhere: public, party, guild, co-op, bridge relays and whispers. |
| **Your own rules** | Highlight or hide any message on a text match, per channel, with your own color and style. |

## Commands

| Command | Action |
|---|---|
| `/ssc` | Open the settings screen |
| `/ssc update` | Check for a newer version |
| `/ssc mute <name>` | Hide everything a player says (`/ssc mute` lists them) |
| `/ssc unmute <name>` | Let them through again |
| `/ssc trophy` | Trophies caught this session (`/ssc trophy reset` clears them) |
| `/ssc treegift` | Tree gift totals this session (`/ssc treegift reset` clears them) |

Settings are also reachable through **Mod Menu**, and there's a **Discord** button right in the menu.

## Requirements

- Minecraft **26.2** or **26.3**
- [Fabric Loader](https://fabricmc.net/) `>= 0.19.5`
- [Fabric API](https://modrinth.com/mod/fabric-api)
- [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin)

## License

[LGPL-3.0](LICENSE) © Tjiba
