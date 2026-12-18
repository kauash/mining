package mine.enchantment.types

import mine.enchantment.*
import mine.mine.*
import mine.physics.*
import org.bukkit.*
import org.bukkit.block.*
import org.bukkit.block.data.*
import org.joml.*

object Earthquake : AreaEnchantment("earthquake", "Terremoto", "<#C8834A>", Material.CRACKED_STONE_BRICKS, 15, 3.0) {
  override val description = listOf("Chance de fazer o chão", "explodir para cima.")
  override val bookDescription = listOf("Use este livro para aumentar", "a chance de causar terremotos.")

  /** Disc of radius 4, two layers deep. */
  override fun area(mine: Mine, block: Block) =
    (-4..4).flatMap { x -> (-4..4).filter { z -> x * x + z * z <= 16 }.flatMap { z -> (0..1).map { y -> block.getRelative(x, -y, z) } } }

  /** Each block jumps up later the farther it is, like a wave. */
  override fun effect(origin: Block, broken: List<Pair<Block, BlockData>>) {
    origin.world.playSound(origin.location, Sound.ENTITY_WARDEN_SONIC_BOOM, 0.6f, 0.6f)
    broken.limit(MAX).forEach { (block, data) ->
      val pos = block.center()
      val wave = 14.0 - pos.distance(origin.center())
      Physics.spawn(block.world, data, pos, Vector3d(0.0, wave, 0.0).add(random(1.0)), random(3.0))
    }
  }
}
