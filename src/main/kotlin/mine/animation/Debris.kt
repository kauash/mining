package mine.animation

import org.bukkit.entity.*
import org.bukkit.util.*
import org.joml.*
import kotlin.math.*

/**
 * One flying block. The entity never moves: each keyframe only changes its transformation,
 * and the client interpolates between keyframes, so the motion is smooth and costs almost nothing.
 */
class Debris(
  val display: BlockDisplay,
  private val origin: Vector3d,
  private val path: (Double) -> Vector3d,
  private val spin: Vector3d,
  val life: Int,
  private val size: Float,
  private val lands: Boolean,
) {
  var age = 0
  private var landed: Vector3d? = null
  private var rotation = Quaternionf()

  /** Sends the pose at time [t] (seconds); [vanish] shrinks the block to nothing. */
  fun keyframe(t: Double, vanish: Boolean) {
    val pos = landed ?: path(t).also { if (lands) land(it, t) }
    if (landed == null && spin.lengthSquared() > 0) rotation = Quaternionf().rotateAxis((spin.length() * t).toFloat(), Vector3f(spin.normalize(Vector3d())))
    val s = if (vanish) 0f else size
    val offset = Vector3f((pos.x - origin.x).toFloat(), (pos.y - origin.y).toFloat(), (pos.z - origin.z).toFloat())
    display.interpolationDelay = 0
    display.interpolationDuration = Animator.STEP
    display.transformation = Transformation(offset.add(Vector3f(-s / 2).rotate(rotation)), rotation, Vector3f(s), Quaternionf())
  }

  /** Stops on top of the first solid block it falls into. */
  private fun land(pos: Vector3d, t: Double) {
    val below = display.world.getBlockAt(floor(pos.x).toInt(), floor(pos.y - size / 2).toInt(), floor(pos.z).toInt())
    if (t > 0.15 && below.isSolid) landed = Vector3d(pos.x, below.y + 1.0 + size / 2, pos.z)
  }
}
