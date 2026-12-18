package mining.mine

import mining.*
import org.bukkit.*
import org.bukkit.entity.*
import org.bukkit.persistence.PersistentDataType.*
import java.util.*

/** Mine level (0 to 10), XP and prestige. Kept in memory while online, saved on the player. */
object MineLevel {
  const val MAX = 10
  private val levelKey by lazy { key("level") }
  private val xpKey by lazy { key("xp") }
  private val prestigeKey by lazy { key("prestige") }
  private val profiles = HashMap<UUID, Profile>()

  class Profile(var level: Int, var xp: Int, var prestige: Int) {
    /** True when the action bar must be rebuilt. */
    var dirty = true
  }

  fun profile(player: Player) = profiles.getOrPut(player.uniqueId) {
    Profile(player[levelKey], player[xpKey], player[prestigeKey])
  }

  fun level(player: Player) = profile(player).level
  fun xp(player: Player) = profile(player).xp
  fun prestige(player: Player) = profile(player).prestige
  fun isMax(player: Player) = level(player) >= MAX
  fun tier(player: Player) = level(player) + prestige(player)
  fun needed(player: Player) = 100 * (level(player) + 1) * (prestige(player) + 1)

  /** Adds XP and returns true on level up. */
  fun addXp(player: Player, amount: Int): Boolean = with(profile(player)) {
    if (level >= MAX) return false
    val start = level
    xp += amount
    while (level < MAX && xp >= needed(player)) xp -= needed(player).also { level++ }
    if (level >= MAX) xp = 0
    dirty = true
    if (level > start) save(player)
    return level > start
  }

  fun rankUp(player: Player) = with(profile(player)) {
    prestige++; level = 0; xp = 0; dirty = true
    save(player)
  }

  fun save(player: Player) = profiles[player.uniqueId]?.let {
    player[levelKey] = it.level; player[xpKey] = it.xp; player[prestigeKey] = it.prestige
  }

  fun unload(player: Player) = save(player).also { profiles.remove(player.uniqueId) }

  private operator fun Player.get(key: NamespacedKey) = persistentDataContainer.getOrDefault(key, INTEGER, 0)
  private operator fun Player.set(key: NamespacedKey, value: Int) = persistentDataContainer.set(key, INTEGER, value)
}
