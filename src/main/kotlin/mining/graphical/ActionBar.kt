package mining.graphical

import mining.mine.*
import net.kyori.adventure.text.*
import net.kyori.adventure.text.format.NamedTextColor.*
import org.bukkit.*
import java.util.*

/**
 * Always on bar: "Mina: 1 | XP: 16/250", or a blinking "/prestigio" at the max level.
 * Components are built without MiniMessage and only rebuilt when the XP changes.
 */
object ActionBar {
  private val prestige = listOf(WHITE, YELLOW, GOLD).map { Component.text("/prestigio", it) }
  private val cache = HashMap<UUID, Component>()
  private var frame = 0

  fun tick() {
    val blink = prestige[frame / 2 % prestige.size]
    val refresh = frame++ % 20 == 0
    for (player in Bukkit.getOnlinePlayers()) {
      val profile = MineLevel.profile(player)
      if (profile.level >= MineLevel.MAX) { player.sendActionBar(blink); continue }
      if (!profile.dirty && !refresh) continue
      if (profile.dirty) cache[player.uniqueId] = Component.text("Mina: ${profile.level} | XP: ${profile.xp}/${MineLevel.needed(player)}", WHITE)
      profile.dirty = false
      cache[player.uniqueId]?.let(player::sendActionBar)
    }
  }

  fun forget(player: org.bukkit.entity.Player) = cache.remove(player.uniqueId)
}
