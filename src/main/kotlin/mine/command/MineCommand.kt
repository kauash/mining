package mine.command

import mine.enchant.*
import mine.item.*
import mine.util.*
import mine.world.*
import org.bukkit.*
import org.bukkit.command.*
import org.bukkit.entity.*

/** /mine reset and /mine book <player> <book> <amount>. */
class MineCommand(private val items: Items, private val mines: MineWorld) : TabExecutor {

  override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
    when (args.getOrNull(0)?.lowercase()) {
      "reset" -> {
        val player = sender as? Player ?: return true
        mines.fill(mines.mine(player))
        player.sendMessage(mm("<light_purple>GG! <white>Sua mina foi resetada."))
      }
      "book" -> {
        if (!sender.hasPermission("mine.admin")) return true
        val target = args.getOrNull(1)?.let { Bukkit.getPlayer(it) }
        val enchant = args.getOrNull(2)?.let { Enchant.find(it) }
        val amount = args.getOrNull(3)?.toIntOrNull()?.coerceIn(1, 64) ?: 1
        if (target == null || enchant == null) {
          sender.sendMessage(mm("<red>Use: /$label book <jogador> <livro> <quantidade>."))
          return true
        }
        target.inventory.addItem(items.book(enchant, amount)).values.forEach { target.world.dropItem(target.location, it) }
        sender.sendMessage(mm("<light_purple>Você enviou o encantamento ${enchant.display} <bold>$amount</bold> para o jogador ${target.name} com sucesso!"))
      }
      else -> sender.sendMessage(mm("<red>Use: /$label reset."))
    }
    return true
  }

  override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<out String>) = when (args.size) {
    1 -> listOf("reset", "book")
    2 -> if (args[0] == "book") null else emptyList()
    3 -> Enchant.entries.map { it.name.lowercase() }
    else -> emptyList()
  }?.filter { it.startsWith(args.last(), true) }
}
