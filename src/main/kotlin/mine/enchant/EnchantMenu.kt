package mine.enchant

import mine.item.*
import mine.util.*
import org.bukkit.*
import org.bukkit.entity.*
import org.bukkit.inventory.*

/** Read only menu that shows every enchant of a pickaxe. */
class EnchantMenu(private val items: Items) : InventoryHolder {

  private val inventory = Bukkit.createInventory(this, 45, mm("Encantamentos"))

  override fun getInventory() = inventory

  fun open(player: Player, pickaxe: ItemStack) {
    for (enchant in Enchant.entries) {
      val level = items.level(pickaxe, enchant)
      inventory.setItem(enchant.slot, ItemStack(enchant.icon).apply {
        editMeta {
          it.displayName(mm("${enchant.color}${enchant.display} <gray>[${"%.1f".format(enchant.chance(level))}%]"))
          it.lore(listOf(
            mm("<white>${enchant.effect}"),
            mm(""),
            mm("<white>Nível: <gray>$level/${Enchant.MAX_LEVEL}"),
          ))
          it.addItemFlags(*ItemFlag.entries.toTypedArray())
        }
      })
    }
    player.openInventory(inventory)
  }
}
