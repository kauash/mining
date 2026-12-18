package mine.mine

import org.bukkit.*
import org.bukkit.block.*

/** Private mine of one player. It refills itself when 70% of it is broken. */
class Mine(val world: World, private val centerX: Int, val radius: Int) {
  private val top = 100
  private val bottom = top - DEPTH + 1
  private val size = (radius * 2 + 1).let { it * it * DEPTH }
  private var broken = 0

  val spawn get() = Location(world, centerX + 0.5, top + 1.0, -radius - 2.5)

  fun contains(block: Block) = block.world == world && block.y in bottom..top &&
    block.x in centerX - radius..centerX + radius && block.z in -radius..radius

  fun layer(y: Int) = (-radius..radius).flatMap { x -> (-radius..radius).map { z -> world.getBlockAt(centerX + x, y, z) } }

  /** Breaks every block of [blocks] that is inside the mine and returns how many were broken. */
  fun breakAll(blocks: Collection<Block>): Int {
    val inside = blocks.filter { contains(it) && !it.type.isAir }
    inside.forEach { it.setType(Material.AIR, false) }
    broken += inside.size
    if (broken >= size * REFILL_AT) fill()
    return inside.size
  }

  /** Walls, floor and the platform around the mine, then the ores. */
  fun build() {
    val edge = radius + PLATFORM
    for (x in -edge..edge) for (z in -edge..edge) {
      val wall = x !in -radius..radius || z !in -radius..radius
      world.getBlockAt(centerX + x, bottom - 1, z).setType(Material.BEDROCK, false)
      if (wall) for (y in bottom..top) world.getBlockAt(centerX + x, y, z).setType(if (y == top) Material.SMOOTH_STONE else Material.BEDROCK, false)
    }
    fill()
  }

  /** Refills the mine and moves the players inside it to the top. */
  fun fill() {
    for (y in bottom..top) layer(y).forEach { it.setType(ore(), false) }
    broken = 0
    world.players.filter { it.location.y < top + 2 && contains(world.getBlockAt(it.location.blockX, top, it.location.blockZ)) }
      .forEach { it.teleport(Location(world, centerX + 0.5, top + 4.0, 0.5)) }
  }

  private fun ore(): Material {
    var roll = Math.random() * ORES.values.sum()
    return ORES.entries.first { roll -= it.value; roll <= 0 }.key
  }

  companion object {
    private const val DEPTH = 30
    private const val PLATFORM = 4
    private const val REFILL_AT = 0.7
    private val ORES = mapOf(
      Material.STONE to 55.0, Material.ANDESITE to 15.0, Material.COAL_ORE to 10.0, Material.IRON_ORE to 8.0,
      Material.GOLD_ORE to 5.0, Material.REDSTONE_ORE to 4.0, Material.DIAMOND_ORE to 2.0, Material.EMERALD_ORE to 1.0,
    )
  }
}
