package mine.enchantment.types

import mine.enchantment.*
import mine.mine.*
import org.bukkit.*
import org.bukkit.block.*

object Piercer : AreaEnchantment("piercer", "Perfurador", "<#FFD84A>", Material.GOLDEN_PICKAXE, 13, 3.0) {
  override val description = listOf("Chance de quebrar a camada", "inteira da mina.")
  override val bookDescription = listOf("Use este livro para aumentar", "a chance de quebrar camadas.")

  override fun area(mine: Mine, block: Block) = mine.layer(block.y)
}
