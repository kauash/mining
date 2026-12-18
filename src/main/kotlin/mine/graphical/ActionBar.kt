package mine.graphical

import mine.mine.*
import mine.util.*
import org.bukkit.*

/** Always on bar: "Mina: 1 | XP: 16/250", or a blinking "/prestigio" at the max level. */
object ActionBar {
  private val colors = listOf("<white>", "<yellow>", "<gold>")
  private var frame = 0

  fun tick() {
    val color = colors[frame++ / 2 % colors.size]
    Bukkit.getOnlinePlayers().forEach {
      it.sendActionBar(mm(if (MineLevel.isMax(it)) "$color/prestigio"
        else "<white>Mina: ${MineLevel.level(it)} | XP: ${MineLevel.xp(it).format()}/${MineLevel.needed(it).format()}"))
    }
  }
}
