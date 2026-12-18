# Mine

A small mining system for Paper, written in Kotlin, built on top of [Debris](https://github.com/kauashtorress/debris).

- Every player gets a private mine and an unbreakable pickaxe with infinite efficiency. The pickaxe cannot be dropped.
- Mining gives XP. The mine goes from level 0 to 10, and `/prestigio` at level 10 makes the mine bigger, with no size limit.
- Books drop while mining. Drag a book over the pickaxe to raise an enchant, up to level 10.
- Mob spawning is disabled.

| Enchant | Effect |
|---|---|
| Explosão | Chance to blow up a 5x5 area. The blocks fly with real physics (Debris). |
| Perfurador | Chance to break the whole layer of the mine. |
| Minerador | Chance to find enchant books. |
| Experiência | Chance to double the mining XP. |

## Commands

| Command | Description |
|---|---|
| `/mina reset` | Refill your mine |
| `/prestigio` | Grow the mine at level 10 |
| `/mine book <player> <book> <amount>` | Give enchant books (`mine.admin`) |

## Packages

| Package | Contents |
|---|---|
| `mine.command` | Commands |
| `mine.enchant` | Enchant definitions and the enchant menu |
| `mine.item` | Pickaxe and books |
| `mine.listener` | Mining, books and world rules |
| `mine.progress` | Level, XP and prestige, stored on the player |
| `mine.world` | Void world and private mines |
| `mine.util` | Text helpers |

Requires Paper 1.21.11+, Java 21 and the Debris plugin.
