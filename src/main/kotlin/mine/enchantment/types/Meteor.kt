package mine.enchantment.types

import mine.*
import mine.enchantment.*
import mine.mine.*
import mine.physics.*
import org.bukkit.*
import org.bukkit.block.*
import org.bukkit.block.data.*
import org.joml.*

object Meteor : AreaEnchantment("meteor", "Meteoro", "<#FF7A1A>", Material.MAGMA_BLOCK, 21, 2.0) {
  override val description = listOf("Chance de cair um meteoro", "que abre uma cratera.")
  override val bookDescription = listOf("Use este livro para aumentar", "a chance de chamar meteoros.")

  override fun area(mine: Mine, block: Block) =
    (-3..3).flatMap { x -> (-3..3).flatMap { y -> (-3..3).map { z -> block.getRelative(x, y, z) } } }
      .filter { it.location.distance(block.location) <= 3.2 }

  /** A giant magma block falls from the sky; the crater blows up when it hits. */
  override fun effect(origin: Block, broken: List<Pair<Block, BlockData>>) {
    val sky = origin.center().add(0.0, 30.0, 0.0)
    Physics.spawn(origin.world, Material.MAGMA_BLOCK.createBlockData(), sky, Vector3d(0.0, -25.0, 0.0), random(2.0), 2.5)
    origin.world.playSound(origin.location, Sound.ENTITY_BLAZE_SHOOT, 1f, 0.5f)
    Bukkit.getScheduler().runTaskLater(plugin, Runnable {
      origin.world.spawnParticle(Particle.EXPLOSION_EMITTER, origin.location, 2)
      origin.world.spawnParticle(Particle.LAVA, origin.location, 40, 2.0, 1.0, 2.0)
      origin.world.playSound(origin.location, Sound.ENTITY_GENERIC_EXPLODE, 1f, 0.6f)
      broken.limit(MAX).forEach { (block, data) ->
        val out = block.center().away(origin.center(), 6.0).add(0.0, 10.0, 0.0)
        Physics.spawn(block.world, data, block.center(), out, random(8.0))
      }
    }, 18)
  }
}
