package mining.enchantment.types

import mining.animation.*
import mining.enchantment.*
import mining.mine.*
import org.bukkit.*
import org.bukkit.entity.*

object Explosion : AreaEnchantment("explosion", "Explosão", "<#FF5555>", Material.TNT, 11, 4.0) {
  override val description = listOf("Chance de explodir uma", "área 5x5 na mineração.")
  override val bookDescription = listOf("Use este livro para aumentar", "a chance de explodir uma área.")

  private val cube = Offsets.of(-2..2, -2..2, -2..2)
  override fun shape(mine: Mine, x: Int, y: Int, z: Int) = cube

  /** A few blocks are thrown away from the center. */
  override fun effect(player: Player, origin: Location, hits: Hits) {
    player.spawnParticle(Particle.EXPLOSION, origin.clone().add(0.5, 0.5, 0.5), 3, 1.0, 1.0, 1.0)
    player.playSound(origin, Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 1f)
    for (i in hits.pick(14)) {
      val pos = hits.center(i)
      Animator.throwBlock(player, Blocks.data(hits.state(i)), pos, pos.away(origin.center(), 5.0).add(0.0, 8.0, 0.0))
    }
  }
}
