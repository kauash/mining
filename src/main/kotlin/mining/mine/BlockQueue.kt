package mining.mine

/**
 * Spreads big block changes (building and refilling mines) over several ticks,
 * so a huge mine never freezes the server. Each job reports how many blocks it touches.
 */
object BlockQueue {
  private const val BUDGET = 6_000
  private val jobs = ArrayDeque<Pair<Int, () -> Unit>>()

  fun add(blocks: Int, job: () -> Unit) = jobs.addLast(blocks to job)

  fun tick() {
    var budget = BUDGET
    while (budget > 0) {
      val (blocks, job) = jobs.removeFirstOrNull() ?: return
      job()
      budget -= blocks
    }
  }
}
