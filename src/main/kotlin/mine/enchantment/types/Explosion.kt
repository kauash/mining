package mine.enchantment.types

import mine.enchantment.*
import mine.mine.*
import mine.physics.*
import org.bukkit.*
import org.bukkit.block.*
import org.bukkit.block.data.*
import org.joml.*

object Explosion : AreaEnchantment("explosion", "Explosão", "<#FF5555>", Material.TNT, 11, 4.0) {
  override val description = listOf("Chance de explodir uma", "área 5x5 na mineração.")
  override val bookDescription = listOf("Use este livro para aumentar", "a chance de explodir uma área.")

  override fun area(mine: Mine, block: Block) =
    (-2..2).flatMap { x -> (-2..2).flatMap { y -> (-2..2).map { z -> block.getRelative(x, y, z) } } }

  /** Throws every block away from the center. */
  override fun effect(origin: Block, broken: List<Pair<Block, BlockData>>) {
    val center = origin.center()
    origin.world.spawnParticle(Particle.EXPLOSION_EMITTER, origin.location, 1)
    origin.world.playSound(origin.location, Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 1f)
    broken.forEach { (block, data) ->
      val pos = block.center()
      val out = Vector3d(pos).sub(center).normalize(9.0).add(0.0, 5.0, 0.0)
      Physics.spawn(block.world, data, pos, out, random(6.0))
    }
  }
}

fun Block.center() = Vector3d(x + 0.5, y + 0.5, z + 0.5)

fun random(scale: Double) = Vector3d(Math.random() - 0.5, Math.random() - 0.5, Math.random() - 0.5).mul(scale * 2)
