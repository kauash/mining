package mine.enchantment.types

import mine.enchantment.*
import mine.mine.*
import mine.physics.*
import org.bukkit.*
import org.bukkit.block.*
import org.bukkit.block.data.*

object Tornado : AreaEnchantment("tornado", "Tornado", "<#D8E6F0>", Material.WIND_CHARGE, 23, 2.0) {
  override val description = listOf("Chance de puxar os blocos", "num tornado.")
  override val bookDescription = listOf("Use este livro para aumentar", "a chance de criar tornados.")

  /** Cylinder of radius 3 and height 3. */
  override fun area(mine: Mine, block: Block) =
    (-3..3).flatMap { x -> (-3..3).filter { z -> x * x + z * z <= 9 }.flatMap { z -> (-2..0).map { y -> block.getRelative(x, y, z) } } }

  /** Blocks spiral up around the center and get thrown away. */
  override fun effect(origin: Block, broken: List<Pair<Block, BlockData>>) {
    origin.world.playSound(origin.location, Sound.ENTITY_BREEZE_WIND_BURST, 1f, 0.6f)
    origin.world.spawnParticle(Particle.GUST_EMITTER_LARGE, origin.location.add(0.5, 2.0, 0.5), 1)
    broken.limit(MAX).forEach { (block, data) -> Physics.spawn(block.world, data, block.center(), random(1.0), random(5.0), swirl = origin.center()) }
  }
}
