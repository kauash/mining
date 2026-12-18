package mining.enchantment.types

import mining.animation.*
import mining.enchantment.*
import mining.mine.*
import org.bukkit.*
import org.bukkit.block.*
import org.bukkit.block.data.*
import org.bukkit.entity.*
import org.joml.*

object Explosion : AreaEnchantment("explosion", "Explosão", "<#FF5555>", Material.TNT, 11, 4.0) {
  override val description = listOf("Chance de explodir uma", "área 5x5 na mineração.")
  override val bookDescription = listOf("Use este livro para aumentar", "a chance de explodir uma área.")

  override fun area(mine: Mine, block: Block) =
    (-2..2).flatMap { x -> (-2..2).flatMap { y -> (-2..2).map { z -> block.getRelative(x, y, z) } } }

  /** A few blocks are thrown away from the center. */
  override fun effect(player: Player, origin: Block, broken: List<Pair<Block, BlockData>>) {
    player.spawnParticle(Particle.EXPLOSION, origin.location.add(0.5, 0.5, 0.5), 3, 1.0, 1.0, 1.0)
    player.playSound(origin.location, Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 1f)
    broken.pick(14).forEach { (block, data) ->
      val pos = block.center()
      Animator.throwBlock(player, data, pos, pos.away(origin.center(), 5.0).add(0.0, 8.0, 0.0))
    }
  }
}

fun Block.center() = Vector3d(x + 0.5, y + 0.5, z + 0.5)

/** Direction from [from] to this point with length [length]; straight up when both points are the same. */
fun Vector3d.away(from: Vector3d, length: Double): Vector3d {
  val dir = Vector3d(this).sub(from).setComponent(1, 0.0)
  return if (dir.lengthSquared() < 1e-6) Vector3d(0.0, length, 0.0) else dir.normalize(length)
}

/** [amount] random entries. */
fun <T> List<T>.pick(amount: Int) = if (size <= amount) this else shuffled().take(amount)
