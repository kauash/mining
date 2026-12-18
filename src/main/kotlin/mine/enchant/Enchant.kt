package mine.enchant

import org.bukkit.*

/**
 * Every custom pickaxe enchant.
 *
 * @param display Name shown to players.
 * @param color MiniMessage color tag.
 * @param icon Item shown in the enchant menu.
 * @param slot Menu slot.
 * @param chancePerLevel Activation chance added by each level, in percent.
 * @param baseChance Activation chance at level 0, in percent.
 * @param effect What the enchant does, shown in the menu.
 * @param book What the book does, shown on the book.
 */
enum class Enchant(
  val display: String,
  val color: String,
  val icon: Material,
  val slot: Int,
  val chancePerLevel: Double,
  val baseChance: Double,
  val effect: String,
  val book: String,
) {
  EXPLOSION("Explosão", "<#FF5555>", Material.TNT, 20, 4.0, 0.0,
    "Chance de explodir uma área 5x5 na mineração.", "a chance de explodir uma área."),
  DRILL("Perfurador", "<#FFD84A>", Material.GOLDEN_PICKAXE, 22, 3.0, 0.0,
    "Chance de quebrar a camada inteira da mina.", "a chance de quebrar camadas."),
  MINER("Minerador", "<#FFAA00>", Material.EMERALD_ORE, 24, 1.5, 3.0,
    "Aumenta a chance de encontrar livros na mineração.", "a chance de encontrar livros."),
  EXPERIENCE("Experiência", "<#55FFFF>", Material.EXPERIENCE_BOTTLE, 31, 6.0, 0.0,
    "Chance de ganhar XP em dobro na mineração.", "seus ganhos de XP na mina.");

  /** Activation chance in percent for [level]. */
  fun chance(level: Int) = baseChance + chancePerLevel * level

  /** Rolls the activation chance for [level]. */
  fun roll(level: Int) = Math.random() * 100 < chance(level)

  companion object {
    const val MAX_LEVEL = 10

    fun find(name: String) = entries.find { it.name.equals(name, true) || it.display.equals(name, true) }
  }
}
