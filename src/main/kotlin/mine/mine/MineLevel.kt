package mine.mine

import mine.*
import org.bukkit.entity.*
import org.bukkit.persistence.PersistentDataType.*

/** Mine level (0 to 10), XP and prestige, stored on the player. */
object MineLevel {
  const val MAX = 10
  private val levelKey by lazy { key("level") }
  private val xpKey by lazy { key("xp") }
  private val prestigeKey by lazy { key("prestige") }

  fun level(player: Player) = player[levelKey]
  fun xp(player: Player) = player[xpKey]
  fun prestige(player: Player) = player[prestigeKey]
  fun isMax(player: Player) = level(player) >= MAX
  fun tier(player: Player) = level(player) + prestige(player)
  fun needed(player: Player) = 100 * (level(player) + 1) * (prestige(player) + 1)

  /** Adds XP and returns true on level up. */
  fun addXp(player: Player, amount: Int): Boolean {
    val start = level(player)
    var xp = xp(player) + amount
    while (!isMax(player) && xp >= needed(player)) {
      xp -= needed(player)
      player[levelKey] = level(player) + 1
    }
    player[xpKey] = if (isMax(player)) 0 else xp
    return level(player) > start
  }

  fun rankUp(player: Player) {
    player[prestigeKey] = prestige(player) + 1
    player[levelKey] = 0
    player[xpKey] = 0
  }

  private operator fun Player.get(key: org.bukkit.NamespacedKey) = persistentDataContainer.getOrDefault(key, INTEGER, 0)
  private operator fun Player.set(key: org.bukkit.NamespacedKey, value: Int) = persistentDataContainer.set(key, INTEGER, value)
}
