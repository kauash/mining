package mining.mine

import net.minecraft.world.level.block.state.BlockState
import org.joml.*

/** Blocks broken by one action, kept in flat arrays so a 125 block explosion makes no objects per block. */
class Hits(capacity: Int = 128) {
  var size = 0; private set
  private var xyz = IntArray(capacity * 3)
  private var states = arrayOfNulls<BlockState>(capacity)

  fun add(x: Int, y: Int, z: Int, state: BlockState) {
    if (size == states.size) { xyz = xyz.copyOf(size * 6); states = states.copyOf(size * 2) }
    xyz[size * 3] = x; xyz[size * 3 + 1] = y; xyz[size * 3 + 2] = z
    states[size++] = state
  }

  fun x(i: Int) = xyz[i * 3]
  fun y(i: Int) = xyz[i * 3 + 1]
  fun z(i: Int) = xyz[i * 3 + 2]
  fun state(i: Int) = states[i]!!
  fun center(i: Int) = Vector3d(x(i) + 0.5, y(i) + 0.5, z(i) + 0.5)

  /** Up to [amount] random indexes, optionally only those that pass [filter]. */
  fun pick(amount: Int, filter: (Int) -> Boolean = { true }): List<Int> {
    val all = (0 until size).filter(filter)
    return if (all.size <= amount) all else all.shuffled(Random.rng).take(amount)
  }
}
