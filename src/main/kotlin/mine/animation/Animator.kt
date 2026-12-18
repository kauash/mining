package mine.animation

import mine.*
import org.bukkit.*
import org.bukkit.block.data.*
import org.bukkit.entity.*
import org.joml.*

/** Runs every flying block. Displays are only shown to the player that caused the effect. */
object Animator {
  const val STEP = 3
  private const val GRAVITY = 22.0
  private const val MAX = 120
  private val debris = ArrayList<Debris>()

  fun spawn(player: Player, data: BlockData, at: Vector3d, path: (Double) -> Vector3d, spin: Vector3d, life: Int = 50, size: Float = 1f, lands: Boolean = true) {
    if (debris.size >= MAX) return
    val display = player.world.spawn(Location(player.world, at.x, at.y, at.z), BlockDisplay::class.java) {
      it.block = data
      it.isPersistent = false
      it.isVisibleByDefault = false
      it.brightness = Display.Brightness(0, 15)
      it.displayWidth = 8f
      it.displayHeight = 8f
    }
    player.showEntity(plugin, display)
    debris += Debris(display, at, path, spin, life, size, lands).also { it.keyframe(0.0, false) }
  }

  /** Thrown from [from] with [velocity], falling with gravity. */
  fun arc(from: Vector3d, velocity: Vector3d): (Double) -> Vector3d =
    { t -> Vector3d(from).fma(t, velocity).sub(0.0, GRAVITY / 2 * t * t, 0.0) }

  fun tick() = debris.removeIf {
    val frame = it.age++
    if (frame % STEP == 0) it.keyframe((frame + STEP) / 20.0, frame + STEP >= it.life)
    (it.age > it.life + STEP).also { done -> if (done) it.display.remove() }
  }

  fun clear() = debris.forEach { it.display.remove() }.also { debris.clear() }
}
