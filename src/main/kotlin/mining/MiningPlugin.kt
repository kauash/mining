package mining

import mining.command.*
import mining.graphical.*
import mining.listener.*
import mining.mine.*
import mining.animation.*
import org.bukkit.*
import org.bukkit.plugin.java.*

lateinit var plugin: MiningPlugin

class MiningPlugin : JavaPlugin() {

  override fun onEnable() {
    plugin = this
    Bukkit.getWorlds().forEach { it.setGameRule(GameRule.DO_MOB_SPAWNING, false) }
    MineManager.initialize()
    server.pluginManager.registerEvents(MineListener, this)
    getCommand("mine")!!.setExecutor(MineCommand)
    getCommand("prestige")!!.setExecutor(PrestigeCommand)
    server.scheduler.runTaskTimer(this, ActionBar::tick, 2, 2)
    server.scheduler.runTaskTimer(this, Animator::tick, 1, 1)
    server.scheduler.runTaskTimer(this, BlockQueue::tick, 1, 1)
  }

  override fun onDisable() {
    Animator.clear()
    Bukkit.getOnlinePlayers().forEach(MineLevel::save)
  }
}

/** Key in the plugin namespace. */
fun key(name: String) = NamespacedKey(plugin, name)
