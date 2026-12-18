# Mining

![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![Paper](https://img.shields.io/badge/Paper-1.21.11-F7CF0D)
![License](https://img.shields.io/badge/license-MIT-blue)

A compact mining plugin for Paper. Every player gets a private mine that grows forever,
and pickaxe enchantments turn the blocks into effects that fly, spin and fall.

## Features

- **Private mines.** One per player, in a void world. Stone at first, then a new ore at every level.
- **Levels and prestige.** Levels 0 to 10. `/prestigio` makes the mine bigger, with no size limit.
- **Enchantment books.** Books drop while mining. Drag a book over the pickaxe to level up an enchantment, up to level 10.
- **Visual enchantments.** Explosion, Piercer, Earthquake, Meteor and Tornado.
- **Built to scale.** Tested with 400 mines building and 400 blocks broken per tick, averaging under 4 ms per tick.

## Quick start

Requires Java 21 and a Paper 1.21.11 server. The plugin writes blocks with server internals, so it is built for this exact version.

[Download the latest release](https://github.com/kauash/mining/releases/latest) and copy `Mining-1.0.0.jar` to `plugins/`.

To build it yourself, run `./gradlew build` and use `build/libs/Mining-1.0.0.jar`.

| Command | Description |
|---|---|
| `/mina reset` | Refill your mine |
| `/prestigio` | Grow the mine at level 10 |
| `/mine book <player> <book> <amount>` | Give enchantment books (`mining.admin`) |
| `/mine start <enchantment>` | Play an enchantment on the block you look at (`mining.admin`) |

## How it works, in short

1. **Mines** live in a void world, one slot per player. Building and refilling go through a block queue capped at 6,000 blocks per tick, so even a huge mine never freezes the server.
2. **Enchantments** are objects in `enchantment/types`. An `AreaEnchantment` returns the blocks it breaks and plays its effect with them.
3. **Flying blocks** are block displays shown only to the miner. The server sends a keyframe every 3 ticks and the client interpolates the motion, so effects stay smooth at almost no cost.
4. **Progress** is kept in memory while the player is online and saved on the player when they level up or leave.

## License

MIT
