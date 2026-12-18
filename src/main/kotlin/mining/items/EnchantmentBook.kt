package mining.items

import mining.*
import mining.enchantment.*
import mining.util.*
import org.bukkit.*
import org.bukkit.inventory.*
import org.bukkit.persistence.PersistentDataType.*

/** Book that raises one enchant by one level. Drag it over the pickaxe. */
object EnchantmentBook {
  private val key by lazy { key("book") }

  fun create(enchantment: Enchantment, amount: Int = 1) = ItemStack(Material.ENCHANTED_BOOK, amount).apply {
    editMeta {
      it.displayName(mm("${enchantment.color}${enchantment.name} 1"))
      it.lore(enchantment.bookDescription.map { line -> mm("<gray>$line") } + mm("") + mm("<white>Arraste-o sobre uma <gray>picareta<white>."))
      it.persistentDataContainer.set(key, STRING, enchantment.key)
    }
  }

  fun of(item: ItemStack?) = item?.persistentDataContainer?.get(key, STRING)?.let { EnchantmentManager[it] }
}
