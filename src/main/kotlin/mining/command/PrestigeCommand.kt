package mining.command

import mining.mine.*
import mining.util.*
import org.bukkit.command.*
import org.bukkit.entity.*

/** /prestigio at level 10: the mine grows and the level resets. */
object PrestigeCommand : CommandExecutor {

  override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
    val player = sender as? Player ?: return true
    if (!MineLevel.isMax(player)) return player.sendMessage(mm("<red>Você precisa chegar ao nível ${MineLevel.MAX} da mina.")).let { true }
    MineLevel.rankUp(player)
    MineManager.join(player)
    player.sendMessage(mm("<light_purple><bold>GG!</bold> Prestígio ${MineLevel.prestige(player)}: sua mina ficou maior."))
    return true
  }
}
