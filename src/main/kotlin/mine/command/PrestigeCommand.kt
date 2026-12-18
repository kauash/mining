package mine.command

import mine.progress.*
import mine.util.*
import mine.world.*
import org.bukkit.*
import org.bukkit.command.*
import org.bukkit.entity.*

/** /prestigio: available at level 10, grows the mine and resets the level. */
class PrestigeCommand(private val progress: Progress, private val mines: MineWorld) : CommandExecutor {

  override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
    val player = sender as? Player ?: return true
    if (!progress.isMax(player)) {
      player.sendMessage(mm("<red>Você precisa chegar ao nível ${Progress.MAX_LEVEL} da mina."))
      return true
    }
    progress.rankUp(player)
    mines.join(player)
    player.sendMessage(mm("<light_purple>GG! <white>Prestígio <light_purple>${progress.prestige(player)}<white>: sua mina ficou maior."))
    player.playSound(player, Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f)
    return true
  }
}
