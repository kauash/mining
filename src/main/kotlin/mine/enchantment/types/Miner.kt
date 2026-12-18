package mine.enchantment.types

import mine.enchantment.*
import org.bukkit.*

object Miner : Enchantment("miner", "Minerador", "<#FFAA00>", Material.EMERALD_ORE, 24, 0.5, 1.0) {
  override val description = listOf("Aumenta a chance de encontrar", "livros na mineração.")
  override val bookDescription = listOf("Use este livro para aumentar", "a chance de encontrar livros.")
}
