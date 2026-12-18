package mine.world

import mine.progress.*
import org.bukkit.*
import org.bukkit.block.*
import org.bukkit.entity.*
import org.bukkit.generator.*
import org.bukkit.persistence.*
import org.bukkit.plugin.*

/**
 * Void world where every player has a private mine.
 * The mine grows by 2 blocks on each side for every prestige, with no limit.
 */
class MineWorld(plugin: Plugin, private val progress: Progress) {

  private val slotKey = NamespacedKey(plugin, "slot")
  private val builtKey = NamespacedKey(plugin, "built")

  val world: World = WorldCreator("mines").generator(object : ChunkGenerator() {}).createWorld()!!.apply {
    setGameRule(GameRule.DO_MOB_SPAWNING, false)
    setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false)
    setGameRule(GameRule.DO_WEATHER_CYCLE, false)
    setGameRule(GameRule.KEEP_INVENTORY, true)
    time = 6000
  }

  /** Mine area of a player. */
  inner class Mine(val centerX: Int, val radius: Int) {
    val top = TOP
    val bottom = TOP - DEPTH + 1

    fun contains(block: Block) = block.world == world && block.y in bottom..top &&
      block.x in centerX - radius..centerX + radius && block.z in -radius..radius

    /** Every block of the mine at height [y]. */
    fun layer(y: Int) = (centerX - radius..centerX + radius).flatMap { x -> (-radius..radius).map { z -> world.getBlockAt(x, y, z) } }

    val spawn get() = Location(world, centerX + 0.5, top + 1.0, -radius - 2.5)
  }

  fun mine(player: Player): Mine {
    val data = player.persistentDataContainer
    val slot = data.get(slotKey, PersistentDataType.INTEGER) ?: nextSlot().also { data.set(slotKey, PersistentDataType.INTEGER, it) }
    return Mine(slot * SPACING, 4 + 2 * progress.prestige(player))
  }

  /** Teleports the player to their mine, building it first if its size changed. */
  fun join(player: Player) {
    val mine = mine(player)
    if (player.persistentDataContainer.get(builtKey, PersistentDataType.INTEGER) != mine.radius) {
      build(mine)
      player.persistentDataContainer.set(builtKey, PersistentDataType.INTEGER, mine.radius)
    }
    player.teleport(mine.spawn)
  }

  /** Builds walls, floor and the standing platform, then fills the mine. */
  fun build(mine: Mine) {
    val r = mine.radius
    for (x in -r - PLATFORM..r + PLATFORM) for (z in -r - PLATFORM..r + PLATFORM) {
      val wall = x !in -r..r || z !in -r..r
      world.getBlockAt(mine.centerX + x, mine.top, z).setType(if (wall) Material.SMOOTH_STONE else Material.AIR, false)
      world.getBlockAt(mine.centerX + x, mine.bottom - 1, z).setType(Material.BEDROCK, false)
      if (wall) for (y in mine.bottom until mine.top) world.getBlockAt(mine.centerX + x, y, z).setType(Material.BEDROCK, false)
    }
    fill(mine)
  }

  /** Refills every block of the mine with stone and ores. */
  fun fill(mine: Mine) {
    for (y in mine.bottom..mine.top) mine.layer(y).forEach { it.setType(randomOre(), false) }
    world.players.filter { mine.contains(it.location.block) }.forEach { it.teleport(mine.spawn) }
  }

  private fun nextSlot(): Int {
    val data = world.persistentDataContainer
    val next = data.getOrDefault(slotKey, PersistentDataType.INTEGER, 0)
    data.set(slotKey, PersistentDataType.INTEGER, next + 1)
    return next
  }

  private fun randomOre(): Material {
    var roll = Math.random() * ORES.values.sum()
    for ((ore, weight) in ORES) { roll -= weight; if (roll <= 0) return ore }
    return Material.STONE
  }

  companion object {
    private const val TOP = 100
    private const val DEPTH = 30
    private const val PLATFORM = 4
    private const val SPACING = 10_000
    private val ORES = mapOf(
      Material.STONE to 55.0, Material.ANDESITE to 15.0, Material.COAL_ORE to 10.0, Material.IRON_ORE to 8.0,
      Material.GOLD_ORE to 5.0, Material.REDSTONE_ORE to 4.0, Material.DIAMOND_ORE to 2.0, Material.EMERALD_ORE to 1.0,
    )
  }
}
