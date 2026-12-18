# Mine

A small mining system for Paper, written in Kotlin.

- Every player gets a private mine and an unbreakable pickaxe with infinite efficiency. The pickaxe cannot be dropped.
- Mining gives XP. The mine goes from level 0 to 10, and `/prestigio` at level 10 makes the mine bigger, with no size limit.
- Books drop while mining. Drag a book over the pickaxe to raise an enchant, up to level 10.
- The mine starts as stone and unlocks a new ore at every level.
- 70% of the mine broken refills it. Players fly, never get hungry and mobs never spawn.

| Enchant | Effect |
|---|---|
| Explosão | Blows up a 5x5 area and throws the blocks away |
| Perfurador | Breaks the layer around you, up to 12 blocks away |
| Terremoto | The ground around you jumps up in a wave |
| Meteoro | A giant magma block falls from the sky and opens a crater |
| Tornado | Blocks spiral up around you and fly away |

Flying blocks are block displays shown only to the miner. The server sends a keyframe every 3 ticks and the client interpolates between them, so effects stay smooth without per-tick updates.

## Commands

| Command | Description |
|---|---|
| `/mina reset` | Refill your mine |
| `/prestigio` | Grow the mine at level 10 |
| `/mine book <player> <book> <amount>` | Give enchant books (`mine.admin`) |
| `/mine start <enchant>` | Play an enchant on the block you look at (`mine.admin`) |

## Packages

| Package | Contents |
|---|---|
| `mine.command` | Commands |
| `mine.enchantment` | Enchantment base, area enchantments and the registry |
| `mine.enchantment.types` | One object per enchantment |
| `mine.items` | Pickaxe and enchantment books |
| `mine.graphical` | Enchantments menu and action bar |
| `mine.listener` | Mining, books and world rules |
| `mine.mine` | Void world, private mines, level and prestige |
| `mine.animation` | Keyframed flying blocks |
| `mine.util` | Text helpers |

Requires Paper 1.21.11+ and Java 21.
