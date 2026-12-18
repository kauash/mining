package mining.enchantment.types

import mining.animation.*
import mining.enchantment.*
import mining.mine.*
import org.bukkit.*
import org.bukkit.block.*
import org.bukkit.block.data.*
import org.bukkit.entity.*
import org.joml.*

object Earthquake : AreaEnchantment("earthquake", "Terremoto", "<#C8834A>", Material.CRACKED_STONE_BRICKS, 15, 3.0) {
  override val description = listOf("Chance de fazer o chão", "explodir para cima.")
  override val bookDescription = listOf("Use este livro para aumentar", "a chance de causar terremotos.")

  /** Disc of radius 4, two layers deep. */
  override fun area(mine: Mine, block: Block) =
    (-4..4).flatMap { x -> (-4..4).filter { z -> x * x + z * z <= 16 }.flatMap { z -> (0..1).map { y -> block.getRelative(x, -y, z) } } }

  /** Blocks near the center jump higher, like a wave. */
  override fun effect(player: Player, origin: Block, broken: List<Pair<Block, BlockData>>) {
    player.playSound(origin.location, Sound.ENTITY_WARDEN_SONIC_BOOM, 0.6f, 0.6f)
    player.spawnParticle(Particle.BLOCK, origin.location.add(0.5, 1.0, 0.5), 60, 2.5, 0.2, 2.5, origin.blockData)
    broken.filter { it.first.location.distanceSquared(origin.location) >= 4 }.pick(10).forEach { (block, data) ->
      val pos = block.center()
      Animator.throwBlock(player, data, pos, Vector3d(0.0, 11.0 - pos.distance(origin.center()), 0.0))
    }
  }
}
