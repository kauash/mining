package mining.command

import mining.enchantment.*
import mining.items.*
import mining.mine.*
import mining.util.*
import org.bukkit.*
import org.bukkit.command.*
import org.bukkit.entity.*

/** /mina reset, /mine book <player> <book> <amount> and /mine start <enchant>. */
object MineCommand : TabExecutor {

  override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
    when (args.getOrNull(0)?.lowercase()) {
      "reset" -> (sender as? Player)?.let { MineManager.mine(it).fill() }
      "book" -> book(sender, label, args)
      "start" -> start(sender, args)
      else -> sender.sendMessage(mm("<red>Use: /$label reset."))
    }
    return true
  }

  private fun book(sender: CommandSender, label: String, args: Array<out String>) {
    if (!sender.hasPermission("mining.admin")) return
    val target = args.getOrNull(1)?.let(Bukkit::getPlayer)
    val enchantment = args.getOrNull(2)?.let { EnchantmentManager[it] }
    val amount = args.getOrNull(3)?.toIntOrNull()?.coerceIn(1, 64) ?: 1
    if (target == null || enchantment == null) return sender.sendMessage(mm("<red>Use: /$label book <jogador> <livro> <quantidade>."))
    target.inventory.addItem(EnchantmentBook.create(enchantment, amount)).values.forEach { target.world.dropItem(target.location, it) }
    sender.sendMessage(mm("${enchantment.color}Você enviou o encantamento ${enchantment.name} <bold>$amount</bold> para o jogador ${target.name} com sucesso!"))
  }

  /** Plays an area enchant on the block the player is looking at. */
  private fun start(sender: CommandSender, args: Array<out String>) {
    val player = sender as? Player ?: return
    if (!player.hasPermission("mining.admin")) return
    val enchantment = args.getOrNull(1)?.let { EnchantmentManager[it] } as? AreaEnchantment
      ?: return player.sendMessage(mm("<red>Use: /mine start <${EnchantmentManager.registry.keys.joinToString("|")}>."))
    val block = player.getTargetBlockExact(64) ?: return player.sendMessage(mm("<red>Olhe para um bloco da mina."))
    val mine = MineManager.mine(player)
    val hits = mine.breakAll(block.x, block.y, block.z, enchantment.shape(mine, block.x, block.y, block.z))
    enchantment.effect(player, block.location, hits)
  }

  override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<out String>) = when (args.size) {
    1 -> listOf("reset", "book", "start")
    2 -> if (args[0] == "start") EnchantmentManager.registry.keys.toList() else Bukkit.getOnlinePlayers().map { it.name }
    3 -> EnchantmentManager.registry.keys.toList()
    else -> emptyList()
  }.filter { it.startsWith(args.last(), true) }
}
