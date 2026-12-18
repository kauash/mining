package mine.physics

import org.bukkit.entity.*
import org.joml.*

/** Flying cube rendered by a block display. A cube has the same inertia on every axis, so it is a single number. */
class Body(val display: BlockDisplay, val pos: Vector3d, val vel: Vector3d, val spin: Vector3d, val size: Double, val swirl: Vector3d?) {
  val rot = Quaterniond()
  val half = size / 2
  val invMass = 1 / (size * size * size)
  val invInertia = 6 * invMass / (size * size)
  var age = 0
  var rest = 0

  fun corners() = listOf(-half, half).flatMap { x -> listOf(-half, half).flatMap { y -> listOf(-half, half).map { z ->
    rot.transform(Vector3d(x, y, z)).add(pos) } } }

  /** Applies [impulse] at the world point [at]. */
  fun push(at: Vector3d, impulse: Vector3d) {
    vel.fma(invMass, impulse)
    spin.fma(invInertia, Vector3d(at).sub(pos).cross(impulse))
  }

  fun velocityAt(at: Vector3d): Vector3d = Vector3d(spin).cross(Vector3d(at).sub(pos)).add(vel)
}
