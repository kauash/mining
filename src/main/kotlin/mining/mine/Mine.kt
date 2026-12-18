package mining.mine

import org.bukkit.*
import org.bukkit.block.*
import org.bukkit.block.data.*

/** Private mine of one player. It refills itself when 70% of it is broken. */
class Mine(val world: World, private val centerX: Int, val radius: Int) {
  private val top = 100
  private val bottom = top - DEPTH + 1
  private val size = (radius * 2 + 1).let { it * it * DEPTH }
  private var broken = 0

  /** Ores the next refill uses, set from the owner's level. */
  var tier = 0

  val spawn get() = Location(world, centerX + 0.5, top + 1.0, -radius - 2.5)

  fun contains(block: Block) = block.y in bottom..top && block.x - centerX in -radius..radius && block.z in -radius..radius && block.world == world

  /** Blocks of the layer at [y] within [reach] of the center column of [x], [z]. */
  fun layer(y: Int, x: Int = centerX, z: Int = 0, reach: Int = radius) = buildList {
    for (bx in maxOf(x - reach, centerX - radius)..minOf(x + reach, centerX + radius))
      for (bz in maxOf(z - reach, -radius)..minOf(z + reach, radius)) add(world.getBlockAt(bx, y, bz))
  }

  /** Breaks the blocks that are inside the mine and returns them with their old data. */
  fun breakAll(blocks: Collection<Block>): List<Pair<Block, BlockData>> {
    val inside = blocks.filter { contains(it) && !it.type.isAir }.map { it to it.blockData }
    inside.forEach { it.first.setType(Material.AIR, false) }
    broken += inside.size
    if (broken >= size * REFILL_AT) fill()
    return inside
  }

  /** True when the wall of this size is in the world and the edge inside it is not a wall of a smaller mine. */
  val built get() = world.getBlockAt(centerX + radius + 1, bottom, 0).type == Material.BEDROCK &&
    world.getBlockAt(centerX + radius, bottom, 0).type != Material.BEDROCK

  /** Walls, floor and the platform around the mine, then the ores. */
  fun build() {
    val edge = radius + PLATFORM
    for (x in -edge..edge) BlockQueue.add((edge * 2 + 1) * (DEPTH + 1)) {
      for (z in -edge..edge) {
        world.getBlockAt(centerX + x, bottom - 1, z).setType(Material.BEDROCK, false)
        if (x in -radius..radius && z in -radius..radius) continue
        for (y in bottom..top) world.getBlockAt(centerX + x, y, z).setType(if (y == top) Material.SMOOTH_STONE else Material.BEDROCK, false)
      }
    }
    fill()
  }

  /** Refills the mine over the next ticks and lifts the players inside it to the top. */
  fun fill() {
    broken = 0
    val palette = ORES.take(1 + tier)
    for (y in bottom..top) for (x in -radius..radius) BlockQueue.add(radius * 2 + 1) {
      for (z in -radius..radius) world.getBlockAt(centerX + x, y, z).setType(if (Math.random() < 0.5) palette[0] else palette.random(), false)
    }
    world.players.filter { it.location.y < top + 2 && contains(world.getBlockAt(it.location.blockX, top, it.location.blockZ)) }
      .forEach { it.teleport(Location(world, centerX + 0.5, top + 4.0, 0.5)) }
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
