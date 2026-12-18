package mining.mine

import net.minecraft.world.level.block.state.BlockState
import org.bukkit.*

/** Private mine of one player. It refills itself when 70% of it is broken. */
class Mine(val world: World, val center: Int, val radius: Int) {
  private val top = 100
  private val bottom = top - DEPTH + 1
  private val size = (radius * 2 + 1).let { it * it * DEPTH }
  private val blocks = Blocks(world)
  private var broken = 0

  /** Ores the next refill uses, set from the owner's level. */
  var tier = 0

  val spawn get() = Location(world, center + 0.5, top + 1.0, -radius - 2.5)

  fun contains(x: Int, y: Int, z: Int) = y in bottom..top && x - center in -radius..radius && z in -radius..radius

  /** Breaks every block of [shape] around [x], [y], [z] that is inside the mine and not air, adding them to [hits]. */
  fun breakAll(x: Int, y: Int, z: Int, shape: Offsets, hits: Hits = Hits(shape.size)): Hits {
    val o = shape.xyz
    var i = 0
    while (i < o.size) {
      breakAt(x + o[i], y + o[i + 1], z + o[i + 2], hits)
      i += 3
    }
    refillIfNeeded()
    return hits
  }

  /** Breaks one block; returns false when it is outside the mine or already air. */
  fun breakAt(x: Int, y: Int, z: Int, hits: Hits): Boolean {
    if (!contains(x, y, z)) return false
    val old = blocks.set(x, y, z, AIR, light = true)
    if (old.isAir) return false
    hits.add(x, y, z, old)
    broken++
    return true
  }

  fun refillIfNeeded() { if (broken >= size * REFILL_AT) fill() }

  /** True when the wall of this size is in the world and the edge inside it is not a wall of a smaller mine. */
  val built get() = blocks.get(center + radius + 1, bottom, 0) === BEDROCK && blocks.get(center + radius, bottom, 0) !== BEDROCK

  /** Walls, floor and the platform around the mine, then the ores. */
  fun build() {
    val edge = radius + PLATFORM
    for (x in -edge..edge) BlockQueue.add((edge * 2 + 1) * (DEPTH + 1)) {
      for (z in -edge..edge) {
        blocks.set(center + x, bottom - 1, z, BEDROCK)
        if (x in -radius..radius && z in -radius..radius) continue
        for (y in bottom until top) blocks.set(center + x, y, z, BEDROCK)
        blocks.set(center + x, top, z, SMOOTH_STONE)
      }
    }
    fill()
  }

  /** Refills the mine over the next ticks and lifts the players inside it to the top. */
  fun fill() {
    broken = 0
    val palette = ORES.copyOfRange(0, minOf(1 + tier, ORES.size))
    val rng = Random.rng
    for (y in bottom..top) for (x in -radius..radius) BlockQueue.add(radius * 2 + 1) {
      for (z in -radius..radius)
        blocks.set(center + x, y, z, if (rng.nextBoolean()) palette[0] else palette[rng.nextInt(palette.size)])
    }
    world.players.filter { it.location.y < top + 2 && contains(it.location.blockX, top, it.location.blockZ) }
      .forEach { it.teleport(Location(world, center + 0.5, top + 4.0, 0.5)) }
  }

  /** The layer at [y] within [reach] of the column [x], [z], as offsets from that point. */
  fun layer(x: Int, y: Int, z: Int, reach: Int): Offsets {
    val xs = maxOf(x - reach, center - radius)..minOf(x + reach, center + radius)
    val zs = maxOf(z - reach, -radius)..minOf(z + reach, radius)
    return Offsets.of(xs.first - x..xs.last - x, 0..0, zs.first - z..zs.last - z)
  }

  companion object {
    private const val DEPTH = 30
    private const val PLATFORM = 4
    private const val REFILL_AT = 0.7
    private val AIR = Blocks.state(Material.AIR)
    private val BEDROCK = Blocks.state(Material.BEDROCK)
    private val SMOOTH_STONE = Blocks.state(Material.SMOOTH_STONE)
    private val ORES: Array<BlockState> = arrayOf(
      Material.STONE, Material.COBBLESTONE, Material.COAL_ORE, Material.COPPER_ORE, Material.IRON_ORE, Material.LAPIS_ORE,
      Material.REDSTONE_ORE, Material.GOLD_ORE, Material.DIAMOND_ORE, Material.EMERALD_ORE, Material.ANCIENT_DEBRIS,
    ).map(Blocks::state).toTypedArray()
  }
}
