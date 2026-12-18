package mine.graphical

import mine.enchantment.*
import mine.util.*
import org.bukkit.*
import org.bukkit.entity.*
import org.bukkit.inventory.*

/** Read only menu with the enchants of a pickaxe. */
class Enchantments(pickaxe: ItemStack) : InventoryHolder {
  private val inventory = Bukkit.createInventory(this, 45, mm("Encantamentos")).apply {
    EnchantmentManager.registry.values.forEach { setItem(it.slot, it.icon(pickaxe)) }
  }

  override fun getInventory() = inventory

  fun open(player: Player) = player.openInventory(inventory)
}
