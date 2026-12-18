package mine.progress

import org.bukkit.*
import org.bukkit.entity.*
import org.bukkit.persistence.*
import org.bukkit.plugin.*

/** Mine level (0 to 10), XP and prestige, stored on the player. */
class Progress(plugin: Plugin) {

  private val levelKey = NamespacedKey(plugin, "level")
  private val xpKey = NamespacedKey(plugin, "xp")
  private val prestigeKey = NamespacedKey(plugin, "prestige")

  fun level(player: Player) = player.get(levelKey)
  fun xp(player: Player) = player.get(xpKey)
  fun prestige(player: Player) = player.get(prestigeKey)
  fun isMax(player: Player) = level(player) >= MAX_LEVEL

  /** XP needed to reach the next level. */
  fun needed(player: Player) = 100 * (level(player) + 1) * (prestige(player) + 1)

  /** Adds [amount] XP and returns true if the player leveled up. */
  fun addXp(player: Player, amount: Int): Boolean {
    if (isMax(player)) return false
    var xp = xp(player) + amount
    var up = false
    while (!isMax(player) && xp >= needed(player)) {
      xp -= needed(player)
      player.set(levelKey, level(player) + 1)
      up = true
    }
    player.set(xpKey, if (isMax(player)) 0 else xp)
    return up
  }

  /** Raises the prestige and resets the level. */
  fun rankUp(player: Player) {
    player.set(prestigeKey, prestige(player) + 1)
    player.set(levelKey, 0)
    player.set(xpKey, 0)
  }

  private fun Player.get(key: NamespacedKey) = persistentDataContainer.getOrDefault(key, PersistentDataType.INTEGER, 0)
  private fun Player.set(key: NamespacedKey, value: Int) = persistentDataContainer.set(key, PersistentDataType.INTEGER, value)

  companion object {
    const val MAX_LEVEL = 10
  }
}
