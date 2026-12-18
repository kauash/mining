package mining.items

import io.papermc.paper.datacomponent.*
import io.papermc.paper.datacomponent.item.*
import mining.*
import mining.util.*
import org.bukkit.*
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.*
import org.bukkit.persistence.PersistentDataType.*

/** Unbreakable pickaxe with infinite efficiency. It can't be dropped. */
@Suppress("UnstableApiUsage")
object Pickaxe {
  private val key by lazy { key("pickaxe") }

  fun create() = ItemStack(Material.DIAMOND_PICKAXE).apply {
    editMeta {
      it.displayName(mm("<aqua>Picareta"))
      it.lore(listOf(mm("<gray>Eficiência <white>∞"), mm(""), mm("<aqua>Clique com direito.")))
      it.addEnchant(Enchantment.EFFICIENCY, 255, true)
      it.isUnbreakable = true
      it.persistentDataContainer.set(key, BOOLEAN, true)
    }
    setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay().addHiddenComponents(
      DataComponentTypes.ATTRIBUTE_MODIFIERS, DataComponentTypes.ENCHANTMENTS, DataComponentTypes.UNBREAKABLE).build())
  }

  fun isPickaxe(item: ItemStack?) = item?.persistentDataContainer?.has(key) == true
}
