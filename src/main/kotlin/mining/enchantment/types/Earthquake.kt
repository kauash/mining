package mining.enchantment.types

import mining.animation.*
import mining.enchantment.*
import mining.mine.*
import org.bukkit.*
import org.bukkit.entity.*
import org.joml.*

object Earthquake : AreaEnchantment("earthquake", "Terremoto", "<#C8834A>", Material.CRACKED_STONE_BRICKS, 15, 3.0) {
  override val description = listOf("Chance de fazer o chão", "explodir para cima.")
  override val bookDescription = listOf("Use este livro para aumentar", "a chance de causar terremotos.")

  /** Disc of radius 4, two layers deep. */
  private val disc = Offsets.of(-4..4, -1..0, -4..4) { x, _, z -> x * x + z * z <= 16 }
  override fun shape(mine: Mine, x: Int, y: Int, z: Int) = disc

  /** Blocks near the center jump higher, like a wave. */
  override fun effect(player: Player, origin: Location, hits: Hits) {
    if (hits.size == 0) return
    val center = origin.center()
    player.playSound(origin, Sound.ENTITY_WARDEN_SONIC_BOOM, 0.6f, 0.6f)
    player.spawnParticle(Particle.BLOCK, origin.clone().add(0.5, 1.0, 0.5), 60, 2.5, 0.2, 2.5, Blocks.data(hits.state(0)))
    for (i in hits.pick(10) { hits.center(it).distanceSquared(center) >= 4 }) {
      val pos = hits.center(i)
      Animator.throwBlock(player, Blocks.data(hits.state(i)), pos, Vector3d(0.0, 11.0 - pos.distance(center), 0.0))
    }
  }
}
