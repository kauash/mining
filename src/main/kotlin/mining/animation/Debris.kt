package mining.animation

import org.bukkit.entity.*
import org.bukkit.util.*
import org.joml.*

/**
 * One flying block. The entity never moves: each keyframe only changes its transformation,
 * and the client interpolates between keyframes, so the motion is smooth and costs almost nothing.
 */
class Debris(
  val display: BlockDisplay,
  val owner: java.util.UUID,
  private val origin: Vector3d,
  private val path: (Double) -> Vector3d,
  private val spin: Vector3d,
  val life: Int,
  private val size: Float,
) {
  var age = 0

  /** Sends the pose at time [t] (seconds); [vanish] shrinks the block to nothing. */
  fun keyframe(t: Double, vanish: Boolean) {
    val pos = path(t)
    val rotation = Quaternionf().rotateAxis((spin.length() * t).toFloat(), Vector3f(spin).normalize())
    val s = if (vanish) 0f else size
    val offset = Vector3f((pos.x - origin.x).toFloat(), (pos.y - origin.y).toFloat(), (pos.z - origin.z).toFloat())
    display.interpolationDelay = 0
    display.interpolationDuration = Animator.STEP
    display.transformation = Transformation(offset.add(Vector3f(-s / 2).rotate(rotation)), rotation, Vector3f(s), Quaternionf())
  }
}
