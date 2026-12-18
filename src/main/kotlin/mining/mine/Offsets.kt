package mining.mine

/** Relative positions as packed x, y, z triples, built once per shape. */
class Offsets(val xyz: IntArray) {
  val size get() = xyz.size / 3

  companion object {
    fun of(xs: IntRange, ys: IntRange, zs: IntRange, keep: (Int, Int, Int) -> Boolean = { _, _, _ -> true }): Offsets {
      val out = ArrayList<Int>()
      for (x in xs) for (y in ys) for (z in zs) if (keep(x, y, z)) { out += x; out += y; out += z }
      return Offsets(out.toIntArray())
    }
  }
}
