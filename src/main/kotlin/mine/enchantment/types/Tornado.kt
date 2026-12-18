package mine.enchantment.types

import mine.animation.*
import mine.enchantment.*
import mine.mine.*
import org.bukkit.*
import org.bukkit.block.*
import org.bukkit.block.data.*
import org.bukkit.entity.*
import org.joml.*
import kotlin.math.*

object Tornado : AreaEnchantment("tornado", "Tornado", "<#D8E6F0>", Material.WIND_CHARGE, 23, 2.0) {
  override val description = listOf("Chance de puxar os blocos", "num tornado.")
  override val bookDescription = listOf("Use este livro para aumentar", "a chance de criar tornados.")

  /** Cylinder of radius 3 and height 3. */
  override fun area(mine: Mine, block: Block) =
    (-3..3).flatMap { x -> (-3..3).filter { z -> x * x + z * z <= 9 }.flatMap { z -> (-2..0).map { y -> block.getRelative(x, y, z) } } }

  /** Blocks spiral up around the center, wider as they rise. */
  override fun effect(player: Player, origin: Block, broken: List<Pair<Block, BlockData>>) {
    val center = origin.center()
    player.playSound(origin.location, Sound.ENTITY_BREEZE_WIND_BURST, 1f, 0.6f)
    player.spawnParticle(Particle.GUST_EMITTER_LARGE, origin.location.add(0.5, 2.0, 0.5), 1)
    broken.pick(14).forEach { (block, data) ->
      val pos = block.center()
      val start = atan2(pos.z - center.z, pos.x - center.x)
      val radius = hypot(pos.x - center.x, pos.z - center.z) + 0.5
      val path = { t: Double ->
        val angle = start + 7 * t
        val r = radius + 1.5 * t
        Vector3d(center.x + r * cos(angle), pos.y + 5 * t, center.z + r * sin(angle))
      }
      Animator.spawn(player, data, pos, path, random(4.0), 40, 0.8f, lands = false)
    }
  }
}
