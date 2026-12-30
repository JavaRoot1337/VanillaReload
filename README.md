# VanillaReload

Vanilla+ feature suite for Paper and Folia servers with zero resource packs required. Gives new purpose to forgotten vanilla items, blocks, and mobs through 12 modular systems and an interactive `/vr` codex menu.

## Modules

- **Spyglass:** live target scanner (HP bar, horse stats, villager level), 3D `TextDisplay` team pings, and Echo Shard cone scan.
- **Goat Horn:** unique abilities for all 8 vanilla instruments (`Ponder`, `Sing`, `Seek`, `Feel`, `Admire`, `Call`, `Yearn`, `Dream`).
- **Brush:** restore cracked/mossy blocks with relics (anti-abuse placed block tracking) and brush mobs.
- **Sniffer:** biome-based relic loot tables including Echo Shards below `y = 0`.
- **Copper Tech:** lightning-charged rods, amethyst crop resonance, copper ingot discharge, and lit Copper Bulb anti-phantom beacons.
- **Campfire:** warm rest regeneration, Soul Campfire debuff cleansing, dyeable colored smoke, and Shift+right-click food placement.
- **Bell & Amethyst:** bell threat radar and PDC-bound amethyst compass shards pointing back home.
- **Decor:** invisible item frames via Shift+shears and feather sign copy/paste.
- **Companions:** pet petting/healing, owner friendly-fire protection, and configurable villager leashing.
- **Forgotten Mobs:** offhand rabbit foot loot/fall bonuses, turtle helmet water grace, phantom membrane emergency parachute, and glow-berry bat scouting.
- **Ocean:** messages in bottles (boosted in storms) and nautilus shell ocean radar.
- **Codex GUI:** `/vr` interactive menu with per-player toggles and admin runtime module switches.

## Commands & Permissions

| Command | Permission | Description |
| --- | --- | --- |
| `/vr` (alias `/vanillareload`) | `vanillareload.use` | Open the interactive codex GUI |
| `/vr settings` | `vanillareload.use` | Open personal settings menu |
| `/vr toggle <actionbar\|sounds\|pings>` | `vanillareload.use` | Toggle personal preferences |
| `/vr module <id>` | `vanillareload.admin` | Toggle a module at runtime |
| `/vr reload` | `vanillareload.admin` | Reload `config.yml` and `message.yml` |

## Requirements

- Paper or Folia `26.2`
- Java `25+`

[Русская документация](READMERU.md)
