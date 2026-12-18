package mining.mine

import net.minecraft.core.*
import net.minecraft.server.level.*
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.*
import org.bukkit.*
import org.bukkit.block.data.*
import org.bukkit.craftbukkit.*
import org.bukkit.craftbukkit.block.data.*

/**
 * Writes blocks straight into chunk sections: no Bukkit objects, no physics, no neighbour updates.
 * Clients get one packet per changed section (batched by the server at the end of the tick)
 * and light is only rechecked where a block was opened to the air.
 */
class Blocks(world: World) {
  val level: ServerLevel = (world as CraftWorld).handle
  private val pos = BlockPos.MutableBlockPos()
  private var chunk: LevelChunk? = null

  /** Chunk of the column [x], [z]; the last one is reused, since mines touch only a few. */
  fun chunk(x: Int, z: Int): LevelChunk {
    val last = chunk
    if (last != null && last.pos.x == x shr 4 && last.pos.z == z shr 4) return last
    return level.getChunk(x shr 4, z shr 4).also { chunk = it }
  }

  fun get(x: Int, y: Int, z: Int): BlockState =
    chunk(x, z).getSection(level.getSectionIndex(y)).getBlockState(x and 15, y and 15, z and 15)

  /**
   * Sets one block and returns the old one. [light] rechecks light here, needed when the block
   * becomes air in an open mine; full refills skip it because the blocks are solid.
   */
  fun set(x: Int, y: Int, z: Int, state: BlockState, light: Boolean = false): BlockState {
    val chunk = chunk(x, z)
    val old = chunk.getSection(level.getSectionIndex(y)).setBlockState(x and 15, y and 15, z and 15, state, false)
    if (old === state) return old
    pos.set(x, y, z)
    level.chunkSource.blockChanged(pos)
    if (light) level.chunkSource.lightEngine.checkBlock(pos)
    chunk.markUnsaved()
    return old
  }

  companion object {
    fun state(material: Material): BlockState = (material.createBlockData() as CraftBlockData).state
    fun data(state: BlockState): BlockData = CraftBlockData.fromData(state)
  }
}
