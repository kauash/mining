package mining.mine

/** One fast, unsynchronised generator; everything here runs on the main thread. */
object Random {
  val rng = kotlin.random.Random(System.nanoTime())
  fun chance(p: Double) = rng.nextDouble() < p
}
