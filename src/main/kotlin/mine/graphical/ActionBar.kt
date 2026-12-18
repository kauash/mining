package mine.graphical

import mine.mine.*
import mine.util.*
import org.bukkit.entity.*
import java.util.*

/** Mining bar, same layout as Overpower: "+14 BLOCOS ▪ +25 XP ▪ NÍVEL 3 (45/400)". */
object ActionBar {
  private val lastMined = HashMap<UUID, Long>()

  fun mined(player: Player, blocks: Int, xp: Int) {
    lastMined[player.uniqueId] = System.currentTimeMillis()
    val gain = "<white>+<#d0d3d7>${blocks.format()} ${if (blocks == 1) "BLOCO" else "BLOCOS"} <dark_gray>▪ <white>+<#55FFFF>${xp.format()} XP <dark_gray>▪ "
    player.sendActionBar(mm(gain + if (MineLevel.isMax(player)) PRESTIGE else
      "<white>NÍVEL <#FFD84A>${MineLevel.level(player)} <gray>(${MineLevel.xp(player).format()}/${MineLevel.needed(player).format()})"))
  }

  /** Runs every second: shows "/prestigio" at the max level, or a hint while idle. */
  fun tick() = MineManager.world.players.forEach {
    if (System.currentTimeMillis() - (lastMined[it.uniqueId] ?: 0) < 3000) return@forEach
    it.sendActionBar(mm(if (MineLevel.isMax(it)) PRESTIGE else "<gray>Comece a minerar"))
  }

  private const val PRESTIGE = "<light_purple>NÍVEL MÁXIMO <dark_gray>▪ <white>Use <light_purple>/prestigio"
}
