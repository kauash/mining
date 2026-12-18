package mining.enchantment

import mining.*
import mining.util.*
import org.bukkit.*
import org.bukkit.inventory.*
import org.bukkit.persistence.PersistentDataType.*

/** Pickaxe enchant. The level lives on the pickaxe; the chance grows with each level. */
abstract class Enchantment(
  val key: String,
  val name: String,
  val color: String,
  val material: Material,
  val slot: Int,
  private val chancePerLevel: Double,
  private val baseChance: Double = 0.0,
) {
  abstract val description: List<String>
  abstract val bookDescription: List<String>

  private val levelKey by lazy { key(key) }

  fun level(pickaxe: ItemStack) = pickaxe.persistentDataContainer.getOrDefault(levelKey, INTEGER, 0)

  fun enchant(pickaxe: ItemStack, level: Int) = pickaxe.editPersistentDataContainer { it.set(levelKey, INTEGER, level) }

  fun chance(level: Int) = baseChance + chancePerLevel * level

  fun roll(pickaxe: ItemStack) = mining.mine.Random.rng.nextDouble() * 100 < chance(level(pickaxe))

  fun icon(pickaxe: ItemStack) = ItemStack(material).apply {
    val level = level(pickaxe)
    editMeta {
      it.displayName(mm("$color$name <gray>[${"%.1f".format(chance(level))}%]"))
      it.lore(description.map { line -> mm("<gray>$line") } + mm("") + mm(" <white>Nível: <gray>$level/$MAX_LEVEL") + mm(""))
      it.addItemFlags(*ItemFlag.entries.toTypedArray())
    }
  }

  companion object {
    const val MAX_LEVEL = 10
  }
}
