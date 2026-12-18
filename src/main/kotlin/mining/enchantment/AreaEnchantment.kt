package mining.enchantment

import mining.mine.*
import org.bukkit.*
import org.bukkit.block.*
import org.bukkit.block.data.*
import org.bukkit.entity.*

/** Enchant that breaks extra blocks of the mine when it activates. */
abstract class AreaEnchantment(
  key: String, name: String, color: String, material: Material, slot: Int, chancePerLevel: Double,
) : Enchantment(key, name, color, material, slot, chancePerLevel) {

  /** Blocks broken together with [block]. */
  abstract fun area(mine: Mine, block: Block): List<Block>

  /** Visual effect played with the blocks that were broken. */
  open fun effect(player: Player, origin: Block, broken: List<Pair<Block, BlockData>>) {}
}
