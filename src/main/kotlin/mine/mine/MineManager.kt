package mine.mine

import mine.*
import org.bukkit.*
import org.bukkit.entity.*
import org.bukkit.generator.*
import org.bukkit.persistence.PersistentDataType.*
import java.util.*

/** Void world where each player owns a mine. Every prestige adds 2 blocks on each side, with no limit. */
object MineManager {
  lateinit var world: World
  private val mines = HashMap<UUID, Mine>()
  private val slotKey by lazy { key("slot") }
  private val builtKey by lazy { key("built") }

  fun initialize() {
    world = WorldCreator("mines").generator(object : ChunkGenerator() {}).createWorld()!!.apply {
      setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false)
      setGameRule(GameRule.DO_WEATHER_CYCLE, false)
      setGameRule(GameRule.KEEP_INVENTORY, true)
      time = 6000
    }
  }

  /** The player's mine. It is only built when its size changes; the world keeps it between restarts. */
  fun mine(player: Player): Mine {
    val radius = 4 + 2 * MineLevel.prestige(player)
    mines[player.uniqueId]?.takeIf { it.radius == radius }?.let { return it }
    val mine = Mine(world, slot(player) * SPACING, radius).apply { tier = MineLevel.tier(player) }
    if (player.persistentDataContainer.get(builtKey, INTEGER) != radius) {
      mine.build()
      player.persistentDataContainer.set(builtKey, INTEGER, radius)
    }
    return mine.also { mines[player.uniqueId] = it }
  }

  fun join(player: Player) {
    player.teleport(mine(player).spawn)
    player.allowFlight = true
    player.isFlying = true
  }

  fun quit(player: Player) {
    mines.remove(player.uniqueId)
    MineLevel.unload(player)
  }

  private fun slot(player: Player) = player.persistentDataContainer.get(slotKey, INTEGER) ?: run {
    val next = world.persistentDataContainer.getOrDefault(slotKey, INTEGER, 0)
    world.persistentDataContainer.set(slotKey, INTEGER, next + 1)
    player.persistentDataContainer.set(slotKey, INTEGER, next)
    next
  }

  private const val SPACING = 10_000
}
