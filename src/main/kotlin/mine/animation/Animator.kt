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

  fun spawn(player: Player, data: BlockData, at: Vector3d, path: (Double) -> Vector3d, life: Int, size: Float = 1f) {
    if (debris.size >= MAX) return
    val display = player.world.spawn(Location(player.world, at.x, at.y, at.z), BlockDisplay::class.java) {
      it.block = data
      it.isPersistent = false
      it.isVisibleByDefault = false
      it.brightness = Display.Brightness(0, 15)
      it.displayWidth = 64f
      it.displayHeight = 64f
    }
    player.showEntity(plugin, display)
    val spin = Vector3d(Math.random() - 0.5, Math.random() - 0.5, Math.random() - 0.5).normalize(4.0 + Math.random() * 6)
    debris += Debris(display, at, path, spin, life, size).also { it.keyframe(0.0, false) }
  }

  /** Thrown from [from] with [velocity]; vanishes when it falls back to the height it started. */
  fun throwBlock(player: Player, data: BlockData, from: Vector3d, velocity: Vector3d) =
    spawn(player, data, from, { t -> Vector3d(from).fma(t, velocity).sub(0.0, GRAVITY / 2 * t * t, 0.0) },
      (40 * velocity.y / GRAVITY).toInt().coerceIn(9, 40))

  fun tick() = debris.removeIf {
    val frame = it.age++
    if (frame % STEP == 0) it.keyframe((frame + STEP) / 20.0, frame + STEP >= it.life)
    (it.age > it.life + STEP).also { done -> if (done) it.display.remove() }
  }

  fun clear() = debris.forEach { it.display.remove() }.also { debris.clear() }
}
