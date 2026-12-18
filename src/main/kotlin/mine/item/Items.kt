package mine.item

import mine.enchant.*
import mine.util.*
import org.bukkit.*
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.*
import org.bukkit.persistence.*
import org.bukkit.plugin.*

/** Creates and reads the mining pickaxe and the enchant books. */
class Items(plugin: Plugin) {

  private val pickaxeKey = NamespacedKey(plugin, "pickaxe")
  private val bookKey = NamespacedKey(plugin, "book")
  private val levelKeys = Enchant.entries.associateWith { NamespacedKey(plugin, it.name.lowercase()) }

  fun pickaxe() = ItemStack(Material.DIAMOND_PICKAXE).apply {
    editMeta {
      it.displayName(mm("<#55FFFF>Picareta de Mineração"))
      it.lore(listOf(mm("<gray>Eficiência <white>∞"), mm(""), mm("<white>Clique direito para ver os encantamentos.")))
      it.addEnchant(Enchantment.EFFICIENCY, 255, true)
      it.isUnbreakable = true
      it.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_UNBREAKABLE)
      it.persistentDataContainer.set(pickaxeKey, PersistentDataType.BOOLEAN, true)
    }
  }

  fun isPickaxe(item: ItemStack?) = item?.persistentDataContainer?.has(pickaxeKey) == true

  fun level(pickaxe: ItemStack, enchant: Enchant) =
    pickaxe.persistentDataContainer.getOrDefault(levelKeys.getValue(enchant), PersistentDataType.INTEGER, 0)

  fun setLevel(pickaxe: ItemStack, enchant: Enchant, level: Int) =
    pickaxe.editPersistentDataContainer { it.set(levelKeys.getValue(enchant), PersistentDataType.INTEGER, level) }

  fun book(enchant: Enchant, amount: Int = 1) = ItemStack(Material.ENCHANTED_BOOK, amount).apply {
    editMeta {
      it.displayName(mm("<light_purple>${enchant.display} 1"))
      it.lore(listOf(
        mm("<white>Use este livro para aumentar"),
        mm("<white>${enchant.book}"),
        mm(""),
        mm("<white>Arraste-o sobre uma <light_purple>picareta<white>."),
      ))
      it.persistentDataContainer.set(bookKey, PersistentDataType.STRING, enchant.name)
    }
  }

  fun bookOf(item: ItemStack?) =
    item?.persistentDataContainer?.get(bookKey, PersistentDataType.STRING)?.let { Enchant.valueOf(it) }
}
