package mine.mine

import org.bukkit.*
import org.bukkit.block.*
import org.bukkit.block.data.*
import java.util.*

/** Private mine of one player. It refills itself when 70% of it is broken. */
class Mine(val world: World, private val owner: UUID, private val centerX: Int, val radius: Int) {
  private val top = 100
  private val bottom = top - DEPTH + 1
  private val size = (radius * 2 + 1).let { it * it * DEPTH }
  private var broken = 0

  val spawn get() = Location(world, centerX + 0.5, top + 1.0, -radius - 2.5)

  fun contains(block: Block) = block.world == world && block.y in bottom..top &&
    block.x in centerX - radius..centerX + radius && block.z in -radius..radius

  fun layer(y: Int) = (-radius..radius).flatMap { x -> (-radius..radius).map { z -> world.getBlockAt(centerX + x, y, z) } }

  /** Breaks the blocks of [blocks] that are inside the mine and returns them with their old data. */
  fun breakAll(blocks: Collection<Block>): List<Pair<Block, BlockData>> {
    val inside = blocks.distinct().filter { contains(it) && !it.type.isAir }.map { it to it.blockData }
    inside.forEach { it.first.setType(Material.AIR, false) }
    broken += inside.size
    if (broken >= size * REFILL_AT) fill()
    return inside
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

  /** Stone, plus one new ore for every level the owner has reached. */
  private fun ore(): Material {
    val unlocked = ORES.take(1 + (Bukkit.getPlayer(owner)?.let(MineLevel::tier) ?: 0))
    return if (Math.random() < 0.5) unlocked.first() else unlocked.random()
  }

  companion object {
    private const val DEPTH = 30
    private const val PLATFORM = 4
    private const val REFILL_AT = 0.7
    private val ORES = listOf(
      Material.STONE, Material.COBBLESTONE, Material.COAL_ORE, Material.COPPER_ORE, Material.IRON_ORE, Material.LAPIS_ORE,
      Material.REDSTONE_ORE, Material.GOLD_ORE, Material.DIAMOND_ORE, Material.EMERALD_ORE, Material.ANCIENT_DEBRIS,
    )
  }
}
