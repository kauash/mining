package mine.listener

import debris.*
import mine.enchant.*
import mine.item.*
import mine.progress.*
import mine.util.*
import mine.world.*
import org.bukkit.*
import org.bukkit.block.*
import org.bukkit.entity.*
import org.bukkit.event.*
import org.bukkit.event.block.*
import org.bukkit.event.entity.*
import org.bukkit.event.inventory.*
import org.bukkit.event.player.*

/** Mining rewards, enchant activation, books and the rules of the mine world. */
class MiningListener(
  private val items: Items,
  private val progress: Progress,
  private val mines: MineWorld,
  private val debris: DebrisPlugin,
) : Listener {

  @EventHandler
  fun onJoin(event: PlayerJoinEvent) {
    val player = event.player
    if (player.inventory.none { items.isPickaxe(it) }) player.inventory.addItem(items.pickaxe())
    mines.join(player)
  }

  @EventHandler
  fun onRespawn(event: PlayerRespawnEvent) {
    event.respawnLocation = mines.mine(event.player).spawn
  }

  @EventHandler
  fun onSpawn(event: CreatureSpawnEvent) {
    event.isCancelled = true
  }

  @EventHandler
  fun onDrop(event: PlayerDropItemEvent) {
    if (items.isPickaxe(event.itemDrop.itemStack)) event.isCancelled = true
  }

  @EventHandler
  fun onPlace(event: BlockPlaceEvent) {
    if (event.block.world == mines.world && event.player.gameMode != GameMode.CREATIVE) event.isCancelled = true
  }

  @EventHandler(ignoreCancelled = true)
  fun onBreak(event: BlockBreakEvent) {
    val player = event.player
    if (event.block.world != mines.world) return
    val pickaxe = player.inventory.itemInMainHand
    val mine = mines.mine(player)
    if (!items.isPickaxe(pickaxe) || !mine.contains(event.block)) {
      event.isCancelled = player.gameMode != GameMode.CREATIVE
      return
    }
    event.isDropItems = false
    event.expToDrop = 0

    var blocks = 1
    if (Enchant.EXPLOSION.roll(items.level(pickaxe, Enchant.EXPLOSION))) {
      val area = cube(event.block, 2).filter { mine.contains(it) && !it.type.isAir && it != event.block }
      blocks += area.size
      debris.debris.blast(event.block.location.add(0.5, 0.5, 0.5), area, 3.5)
    }
    if (Enchant.DRILL.roll(items.level(pickaxe, Enchant.DRILL))) {
      val layer = mine.layer(event.block.y).filter { !it.type.isAir && it != event.block }
      blocks += layer.size
      layer.forEach { it.setType(Material.AIR, false) }
      player.playSound(player, Sound.BLOCK_ANVIL_LAND, 0.6f, 1.6f)
    }
    val xp = if (Enchant.EXPERIENCE.roll(items.level(pickaxe, Enchant.EXPERIENCE))) blocks * 2 else blocks
    if (Enchant.MINER.roll(items.level(pickaxe, Enchant.MINER))) {
      val enchant = Enchant.entries.random()
      player.inventory.addItem(items.book(enchant)).values.forEach { player.world.dropItem(player.location, it) }
      player.sendMessage(mm("<light_purple>GG! <white>Você encontrou um livro de ${enchant.color}${enchant.display}<white>."))
      player.playSound(player, Sound.ENTITY_PLAYER_LEVELUP, 0.7f, 1.8f)
    }
    if (progress.addXp(player, xp)) {
      player.sendMessage(mm("<light_purple>GG! <white>Sua mina subiu para o nível <light_purple>${progress.level(player)}<white>."))
      player.playSound(player, Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.6f, 1.2f)
    }
    player.sendActionBar(mm(actionBar(player, blocks, xp)))
  }

  /** Drag a book over the pickaxe to enchant it. */
  @EventHandler
  fun onBook(event: InventoryClickEvent) {
    val player = event.whoClicked as? Player ?: return
    val enchant = items.bookOf(event.cursor) ?: return
    val target = event.currentItem ?: return
    if (target.type.isAir || items.bookOf(target) != null) return
    event.isCancelled = true
    if (!items.isPickaxe(target)) {
      player.sendMessage(mm("<red>Você só pode adicionar este livro em uma picareta de mineração."))
      return
    }
    val level = items.level(target, enchant)
    if (level >= Enchant.MAX_LEVEL) {
      player.sendMessage(mm("<red>Você já atingiu o nível <bold>máximo</bold> deste encantamento."))
      return
    }
    val cursor = event.cursor
    val added = minOf(cursor.amount, Enchant.MAX_LEVEL - level)
    items.setLevel(target, enchant, level + added)
    cursor.amount -= added
    player.setItemOnCursor(cursor.takeIf { it.amount > 0 })
    player.sendMessage(mm("<light_purple>GG! Você adicionou ${added}x do encantamento de ${enchant.display} na picareta."))
    player.playSound(player, Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1f, 1.2f)
  }

  @EventHandler
  fun onMenuClick(event: InventoryClickEvent) {
    if (event.inventory.holder is EnchantMenu) event.isCancelled = true
  }

  @EventHandler
  fun onRightClick(event: PlayerInteractEvent) {
    if (!event.action.isRightClick || !items.isPickaxe(event.item)) return
    event.isCancelled = true
    EnchantMenu(items).open(event.player, event.item!!)
  }

  /** Same layout as the mining bar of Overpower: "+14 BLOCOS ▪ +25 XP ▪ NÍVEL 3 (45/400)". */
  fun actionBar(player: Player, blocks: Int, xp: Int): String {
    val gain = "<white>+<#d0d3d7>${blocks.format()} ${if (blocks == 1) "BLOCO" else "BLOCOS"} <dark_gray>▪ <white>+<#55FFFF>${xp.format()} XP <dark_gray>▪ "
    return gain + if (progress.isMax(player)) "<light_purple>NÍVEL MÁXIMO <dark_gray>▪ <white>Use <light_purple>/prestigio"
    else "<white>NÍVEL <#FFD84A>${progress.level(player)} <gray>(${progress.xp(player).format()}/${progress.needed(player).format()})"
  }

  private fun cube(center: Block, r: Int) =
    (-r..r).flatMap { x -> (-r..r).flatMap { y -> (-r..r).map { z -> center.getRelative(x, y, z) } } }
}
