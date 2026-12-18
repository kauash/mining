package mine.physics

import org.bukkit.*
import org.bukkit.block.*
import org.bukkit.block.data.*
import org.bukkit.entity.*
import org.bukkit.util.*
import org.joml.*
import kotlin.math.*

/**
 * Small rigid body engine for block debris. Every corner of a cube is tested against the voxel grid,
 * pushed out through the nearest open face and solved with an impulse, bounce and friction.
 */
object Physics {
  private val bodies = ArrayList<Body>()
  private const val STEPS = 3
  private const val GRAVITY = 22.0
  private const val MAX_BODIES = 250

  fun spawn(world: World, data: BlockData, pos: Vector3d, vel: Vector3d, spin: Vector3d, size: Double = 1.0, swirl: Vector3d? = null) {
    if (bodies.size >= MAX_BODIES) bodies.removeFirst().display.remove()
    val display = world.spawn(Location(world, pos.x, pos.y, pos.z), BlockDisplay::class.java) {
      it.block = data
      it.isPersistent = false
      it.teleportDuration = 1
      it.displayWidth = (size * 2).toFloat()
      it.displayHeight = (size * 2).toFloat()
      it.brightness = Display.Brightness(0, 15)
    }
    bodies += Body(display, Vector3d(pos), vel, spin, size, swirl).also(::render)
  }

  /** Spawns and removes one body at startup, so the first real effect does not pay the class loading. */
  fun warmUp(world: World) {
    spawn(world, Material.STONE.createBlockData(), Vector3d(0.0, 300.0, 0.0), Vector3d(), Vector3d())
    repeat(3) { tick() }
    clear()
  }

  fun clear() = bodies.forEach { it.display.remove() }.also { bodies.clear() }

  fun tick() {
    val dt = 0.05 / STEPS
    repeat(STEPS) { bodies.forEach { step(it, dt) } }
    bodies.removeIf { body ->
      body.rest = if (body.vel.lengthSquared() < 0.1) body.rest + 1 else 0
      (body.rest > 40 || ++body.age > 200 || !body.pos.isFinite).also { if (it) body.display.remove() else render(body) }
    }
  }

  private fun step(body: Body, dt: Double) {
    body.swirl?.takeIf { body.age < 30 }?.let { center ->
      val arm = Vector3d(body.pos).sub(center).setComponent(1, 0.0)
      if (arm.lengthSquared() < 1e-6) arm.set(0.1, 0.0, 0.0)
      body.vel.fma(dt, Vector3d(-arm.z, 0.0, arm.x).normalize(18.0).fma(-2.0, arm).add(0.0, 14.0, 0.0))
    }
    body.vel.y -= GRAVITY * dt
    body.pos.fma(dt, body.vel)
    val w = body.spin.length()
    if (w > 1e-6) body.rot.premul(Quaterniond().fromAxisAngleRad(body.spin.x / w, body.spin.y / w, body.spin.z / w, w * dt)).normalize()
    collide(body)
  }

  private fun collide(body: Body) {
    val world = body.display.world
    val hits = body.corners().filter { world.getBlockAt(floor(it.x).toInt(), floor(it.y).toInt(), floor(it.z).toInt()).isSolid }
    for (corner in hits) {
      val block = world.getBlockAt(floor(corner.x).toInt(), floor(corner.y).toInt(), floor(corner.z).toInt())
      val (normal, depth) = exit(corner, block)
      val speed = body.velocityAt(corner).dot(normal)
      if (speed < 0) {
        val arm = Vector3d(corner).sub(body.pos).cross(normal)
        val j = -(1 + if (speed < -3) 0.3 else 0.0) * speed / (body.invMass + body.invInertia * arm.lengthSquared())
        body.push(corner, Vector3d(normal).mul(j))
        val slide = body.velocityAt(corner).let { it.fma(-it.dot(normal), normal) }
        if (slide.lengthSquared() > 1e-8) body.push(corner, slide.mul(-0.5 / (body.invMass * 2)))
      }
      body.pos.fma(depth * 0.8 / hits.size, normal)
    }
  }

  /** Nearest face of [block] that leads to air, and how deep [p] is inside it. */
  private fun exit(p: Vector3d, block: Block): Pair<Vector3d, Double> {
    val x = p.x - block.x; val y = p.y - block.y; val z = p.z - block.z
    return listOf(
      Triple(BlockFace.UP, Vector3d(0.0, 1.0, 0.0), 1 - y), Triple(BlockFace.DOWN, Vector3d(0.0, -1.0, 0.0), y),
      Triple(BlockFace.EAST, Vector3d(1.0, 0.0, 0.0), 1 - x), Triple(BlockFace.WEST, Vector3d(-1.0, 0.0, 0.0), x),
      Triple(BlockFace.SOUTH, Vector3d(0.0, 0.0, 1.0), 1 - z), Triple(BlockFace.NORTH, Vector3d(0.0, 0.0, -1.0), z),
    ).filter { !block.getRelative(it.first).isSolid }.minByOrNull { it.third }?.let { it.second to it.third }
      ?: (Vector3d(0.0, 1.0, 0.0) to 1 - y)
  }

  private fun render(body: Body) {
    val rot = Quaternionf(body.rot.x.toFloat(), body.rot.y.toFloat(), body.rot.z.toFloat(), body.rot.w.toFloat())
    val s = body.size.toFloat()
    body.display.teleport(Location(body.display.world, body.pos.x, body.pos.y, body.pos.z))
    body.display.interpolationDelay = 0
    body.display.interpolationDuration = 1
    body.display.transformation = Transformation(Vector3f(-s / 2).rotate(rot), rot, Vector3f(s), Quaternionf())
  }
}
