package mine.enchantment.types

import mine.*
import mine.animation.*
import mine.enchantment.*
import mine.mine.*
import org.bukkit.*
import org.bukkit.block.*
import org.bukkit.block.data.*
import org.bukkit.entity.*
import org.joml.*

object Meteor : AreaEnchantment("meteor", "Meteoro", "<#FF7A1A>", Material.MAGMA_BLOCK, 21, 2.0) {
  override val description = listOf("Chance de cair um meteoro", "que abre uma cratera.")
  override val bookDescription = listOf("Use este livro para aumentar", "a chance de chamar meteoros.")

  override fun area(mine: Mine, block: Block) =
    (-3..3).flatMap { x -> (-3..3).flatMap { y -> (-3..3).map { z -> block.getRelative(x, y, z) } } }
      .filter { it.location.distanceSquared(block.location) <= 10.0 }

  /** A giant magma block falls from the sky, then the crater blows up. */
  override fun effect(player: Player, origin: Block, broken: List<Pair<Block, BlockData>>) {
    val center = origin.center()
    val sky = Vector3d(center).add(0.0, 30.0, 0.0)
    Animator.spawn(player, Material.MAGMA_BLOCK.createBlockData(), sky, { t -> Vector3d(sky).sub(0.0, 33.0 * t, 0.0) }, Vector3d(2.0, 3.0, 1.0), 18, 2.5f, lands = false)
    player.playSound(origin.location, Sound.ENTITY_BLAZE_SHOOT, 1f, 0.5f)
    Bukkit.getScheduler().runTaskLater(plugin, Runnable {
      player.spawnParticle(Particle.EXPLOSION_EMITTER, origin.location, 1)
      player.spawnParticle(Particle.LAVA, origin.location, 30, 2.0, 1.0, 2.0)
      player.playSound(origin.location, Sound.ENTITY_GENERIC_EXPLODE, 1f, 0.6f)
      broken.pick(16).forEach { (block, data) ->
        val pos = block.center()
        Animator.spawn(player, data, pos, Animator.arc(pos, pos.away(center, 6.0).add(0.0, 10.0, 0.0)), random(8.0))
      }
    }, 18)
  }
}
