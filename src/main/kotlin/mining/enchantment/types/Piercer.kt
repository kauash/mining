package mining.enchantment.types

import mining.enchantment.*
import mining.mine.*
import org.bukkit.*
import org.bukkit.block.*

object Piercer : AreaEnchantment("piercer", "Perfurador", "<#FFD84A>", Material.GOLDEN_PICKAXE, 13, 3.0) {
  override val description = listOf("Chance de quebrar a camada", "da mina ao seu redor.")
  override val bookDescription = listOf("Use este livro para aumentar", "a chance de quebrar camadas.")

  /** The layer around the block, up to 12 blocks away, so a huge mine never breaks thousands at once. */
  override fun area(mine: Mine, block: Block) = mine.layer(block.y, block.x, block.z, 12)
}
