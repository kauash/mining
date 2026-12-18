package mine.enchantment.types

import mine.enchantment.*
import org.bukkit.*

object Experience : Enchantment("experience", "Experiência", "<#55FFFF>", Material.EXPERIENCE_BOTTLE, 31, 6.0) {
  override val description = listOf("Chance de ganhar XP em", "dobro na mineração.")
  override val bookDescription = listOf("Use este livro para aumentar", "seus ganhos de XP na mina.")
}
