package mining.enchantment.types

import mining.animation.*
import mining.enchantment.*
import mining.mine.*
import org.bukkit.*
import org.bukkit.entity.*
import org.joml.*
import kotlin.math.*

object Tornado : AreaEnchantment("tornado", "Tornado", "<#D8E6F0>", Material.WIND_CHARGE, 23, 2.0) {
  override val description = listOf("Chance de puxar os blocos", "num tornado.")
  override val bookDescription = listOf("Use este livro para aumentar", "a chance de criar tornados.")

  /** Cylinder of radius 3 and height 3. */
  private val cylinder = Offsets.of(-3..3, -2..0, -3..3) { x, _, z -> x * x + z * z <= 9 }
  override fun shape(mine: Mine, x: Int, y: Int, z: Int) = cylinder

  /** Blocks spiral up around the center, wider as they rise. */
  override fun effect(player: Player, origin: Location, hits: Hits) {
    val center = origin.center()
    player.playSound(origin, Sound.ENTITY_BREEZE_WIND_BURST, 1f, 0.6f)
    player.spawnParticle(Particle.GUST_EMITTER_LARGE, origin.clone().add(0.5, 2.0, 0.5), 1)
    for (i in hits.pick(10)) {
      val pos = hits.center(i)
      val start = atan2(pos.z - center.z, pos.x - center.x)
      val radius = hypot(pos.x - center.x, pos.z - center.z) + 0.5
      val path = { t: Double ->
        val angle = start + 7 * t
        val r = radius + 1.5 * t
        Vector3d(center.x + r * cos(angle), pos.y + 5 * t, center.z + r * sin(angle))
      }
      Animator.spawn(player, Blocks.data(hits.state(i)), pos, path, 36, 0.8f)
    }
  }
}
