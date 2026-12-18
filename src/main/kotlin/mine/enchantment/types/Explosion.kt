package mine.enchantment.types

import mine.enchantment.*
import mine.mine.*
import org.bukkit.*
import org.bukkit.block.*

object Explosion : AreaEnchantment("explosion", "Explosão", "<#FF5555>", Material.TNT, 20, 4.0) {
  override val description = listOf("Chance de explodir uma", "área 5x5 na mineração.")
  override val bookDescription = listOf("Use este livro para aumentar", "a chance de explodir uma área.")

  override fun area(mine: Mine, block: Block): List<Block> {
    block.world.spawnParticle(Particle.EXPLOSION, block.location.add(0.5, 0.5, 0.5), 3)
    block.world.playSound(block.location, Sound.ENTITY_GENERIC_EXPLODE, 0.6f, 1.2f)
    return (-2..2).flatMap { x -> (-2..2).flatMap { y -> (-2..2).map { z -> block.getRelative(x, y, z) } } }
  }
}
