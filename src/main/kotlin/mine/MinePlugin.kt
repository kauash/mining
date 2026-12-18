package mine

import mine.command.*
import mine.graphical.*
import mine.listener.*
import mine.mine.*
import org.bukkit.*
import org.bukkit.plugin.java.*

lateinit var plugin: MinePlugin

class MinePlugin : JavaPlugin() {

  override fun onEnable() {
    plugin = this
    Bukkit.getWorlds().forEach { it.setGameRule(GameRule.DO_MOB_SPAWNING, false) }
    MineManager.initialize()
    server.pluginManager.registerEvents(MineListener, this)
    getCommand("mine")!!.setExecutor(MineCommand)
    getCommand("prestige")!!.setExecutor(PrestigeCommand)
    server.scheduler.runTaskTimer(this, ActionBar::tick, 20, 20)
  }
}

/** Key in the plugin namespace. */
fun key(name: String) = NamespacedKey(plugin, name)
