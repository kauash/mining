package mining.enchantment

import mining.mine.*
import org.bukkit.*
import org.bukkit.entity.*
import org.joml.*

/** Enchant that breaks extra blocks of the mine when it activates. */
abstract class AreaEnchantment(
  key: String, name: String, color: String, material: Material, slot: Int, chancePerLevel: Double,
) : Enchantment(key, name, color, material, slot, chancePerLevel) {

  /** Shape broken around the block at [x], [y], [z]. */
  abstract fun shape(mine: Mine, x: Int, y: Int, z: Int): Offsets

  /** Visual effect played at [origin] with the blocks that were broken. */
  open fun effect(player: Player, origin: Location, hits: Hits) {}
}

/** Center of the block at this location. */
fun Location.center() = Vector3d(blockX + 0.5, blockY + 0.5, blockZ + 0.5)

/** Direction from [from] to this point with length [length]; straight up when both points are the same. */
fun Vector3d.away(from: Vector3d, length: Double): Vector3d {
  val dir = Vector3d(this).sub(from).setComponent(1, 0.0)
  return if (dir.lengthSquared() < 1e-6) Vector3d(0.0, length, 0.0) else dir.normalize(length)
}
