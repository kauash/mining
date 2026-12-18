package mining.enchantment.types

import mining.*
import mining.animation.*
import mining.enchantment.*
import mining.mine.*
import org.bukkit.*
import org.bukkit.entity.*
import org.joml.*

object Meteor : AreaEnchantment("meteor", "Meteoro", "<#FF7A1A>", Material.MAGMA_BLOCK, 21, 2.0) {
  override val description = listOf("Chance de cair um meteoro", "que abre uma cratera.")
  override val bookDescription = listOf("Use este livro para aumentar", "a chance de chamar meteoros.")

  private val ball = Offsets.of(-3..3, -3..3, -3..3) { x, y, z -> x * x + y * y + z * z <= 10 }
  private val magma by lazy { Material.MAGMA_BLOCK.createBlockData() }
  override fun shape(mine: Mine, x: Int, y: Int, z: Int) = ball

  /** A giant magma block falls from the sky, then the crater blows up. */
  override fun effect(player: Player, origin: Location, hits: Hits) {
    val center = origin.center()
    val sky = Vector3d(center).add(0.0, 30.0, 0.0)
    Animator.spawn(player, magma, sky, { t -> Vector3d(sky).sub(0.0, 33.0 * t, 0.0) }, 18, 2.5f)
    player.playSound(origin, Sound.ENTITY_BLAZE_SHOOT, 1f, 0.5f)
    val picked = hits.pick(12)
    Bukkit.getScheduler().runTaskLater(plugin, Runnable {
      player.spawnParticle(Particle.EXPLOSION, origin.clone().add(0.5, 0.5, 0.5), 4, 1.5, 1.0, 1.5)
      player.spawnParticle(Particle.LAVA, origin, 15, 2.0, 1.0, 2.0)
      player.playSound(origin, Sound.ENTITY_GENERIC_EXPLODE, 1f, 0.6f)
      for (i in picked) {
        val pos = hits.center(i)
        Animator.throwBlock(player, Blocks.data(hits.state(i)), pos, pos.away(center, 5.0).add(0.0, 9.0, 0.0))
      }
    }, 18)
  }
}
