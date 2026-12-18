package mine

import debris.*
import mine.command.*
import mine.item.*
import mine.listener.*
import mine.progress.*
import mine.util.*
import mine.world.*
import org.bukkit.*
import org.bukkit.plugin.java.*

class MinePlugin : JavaPlugin() {

  override fun onEnable() {
    val items = Items(this)
    val progress = Progress(this)
    val mines = MineWorld(this, progress)
    val listener = MiningListener(items, progress, mines, getPlugin(DebrisPlugin::class.java))

    Bukkit.getWorlds().forEach { it.setGameRule(GameRule.DO_MOB_SPAWNING, false) }
    server.pluginManager.registerEvents(listener, this)
    getCommand("mine")!!.setExecutor(MineCommand(items, mines))
    getCommand("prestige")!!.setExecutor(PrestigeCommand(progress, mines))

    // Keeps "/prestigio" on screen for players at the max level.
    server.scheduler.runTaskTimer(this, Runnable {
      mines.world.players.filter { progress.isMax(it) }.forEach {
        it.sendActionBar(mm("<light_purple>NÍVEL MÁXIMO <dark_gray>▪ <white>Use <light_purple>/prestigio"))
      }
    }, 40L, 40L)
  }
}
