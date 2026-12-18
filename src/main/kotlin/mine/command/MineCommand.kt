package mine.command

import mine.enchantment.*
import mine.items.*
import mine.mine.*
import mine.util.*
import org.bukkit.*
import org.bukkit.command.*
import org.bukkit.entity.*

/** /mina reset and /mine book <player> <book> <amount>. */
object MineCommand : TabExecutor {

  override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
    when (args.getOrNull(0)?.lowercase()) {
      "reset" -> (sender as? Player)?.let { MineManager.mine(it).fill() }
      "book" -> book(sender, label, args)
      else -> sender.sendMessage(mm("<red>Use: /$label reset."))
    }
    return true
  }

  private fun book(sender: CommandSender, label: String, args: Array<out String>) {
    if (!sender.hasPermission("mine.admin")) return
    val target = args.getOrNull(1)?.let(Bukkit::getPlayer)
    val enchantment = args.getOrNull(2)?.let { EnchantmentManager[it] }
    val amount = args.getOrNull(3)?.toIntOrNull()?.coerceIn(1, 64) ?: 1
    if (target == null || enchantment == null) return sender.sendMessage(mm("<red>Use: /$label book <jogador> <livro> <quantidade>."))
    target.inventory.addItem(EnchantmentBook.create(enchantment, amount)).values.forEach { target.world.dropItem(target.location, it) }
    sender.sendMessage(mm("${enchantment.color}Você enviou o encantamento ${enchantment.name} <bold>$amount</bold> para o jogador ${target.name} com sucesso!"))
  }

  override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<out String>) = when (args.size) {
    1 -> listOf("reset", "book")
    2 -> Bukkit.getOnlinePlayers().map { it.name }
    3 -> EnchantmentManager.registry.keys.toList()
    else -> emptyList()
  }.filter { it.startsWith(args.last(), true) }
}
