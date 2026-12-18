package mining.listener

import mining.enchantment.*
import mining.graphical.*
import mining.items.*
import mining.mine.*
import mining.util.*
import org.bukkit.*
import org.bukkit.entity.*
import org.bukkit.event.*
import org.bukkit.event.block.*
import org.bukkit.event.entity.*
import org.bukkit.event.inventory.*
import org.bukkit.event.player.*

object MineListener : Listener {
  private const val BOOK_CHANCE = 0.015
  private val areas = EnchantmentManager.registry.values.filterIsInstance<AreaEnchantment>()

  @EventHandler
  fun onJoin(event: PlayerJoinEvent) {
    val player = event.player
    if (player.inventory.none { Pickaxe.isPickaxe(it) }) player.inventory.addItem(Pickaxe.create())
    MineManager.join(player)
  }

  @EventHandler
  fun onQuit(event: PlayerQuitEvent) {
    MineManager.quit(event.player)
    ActionBar.forget(event.player)
  }

  @EventHandler
  fun onRespawn(event: PlayerRespawnEvent) {
    event.respawnLocation = MineManager.mine(event.player).spawn
  }

  @EventHandler
  fun onGameMode(event: PlayerGameModeChangeEvent) {
    event.player.server.scheduler.runTask(mining.plugin, Runnable { event.player.allowFlight = true })
  }

  @EventHandler fun onSpawn(event: CreatureSpawnEvent) { event.isCancelled = true }
  @EventHandler fun onHunger(event: FoodLevelChangeEvent) { event.isCancelled = true; event.entity.foodLevel = 20 }
  @EventHandler fun onDamage(event: EntityDamageEvent) { if (event.entity is Player) event.isCancelled = true }
  @EventHandler fun onDrop(event: PlayerDropItemEvent) { if (Pickaxe.isPickaxe(event.itemDrop.itemStack)) event.isCancelled = true }
  @EventHandler fun onPlace(event: BlockPlaceEvent) { if (event.player.gameMode != GameMode.CREATIVE) event.isCancelled = true }
  @EventHandler fun onMenu(event: InventoryClickEvent) { if (event.inventory.holder is Enchantments) event.isCancelled = true }

  @EventHandler
  fun onRightClick(event: PlayerInteractEvent) {
    if (!event.action.isRightClick || !Pickaxe.isPickaxe(event.item)) return
    event.isCancelled = true
    Enchantments(event.item!!).open(event.player)
  }

  @EventHandler(ignoreCancelled = true)
  fun onBreak(event: BlockBreakEvent) {
    val player = event.player
    val pickaxe = player.inventory.itemInMainHand
    val mine = MineManager.mine(player)
    val b = event.block
    if (!Pickaxe.isPickaxe(pickaxe) || b.world != mine.world || !mine.contains(b.x, b.y, b.z)) {
      event.isCancelled = player.gameMode != GameMode.CREATIVE
      return
    }
    event.isCancelled = true
    var count = if (mine.breakAt(b.x, b.y, b.z, Hits(1))) 1 else 0
    for (it in areas) {
      if (!it.roll(pickaxe)) continue
      val hit = mine.breakAll(b.x, b.y, b.z, it.shape(mine, b.x, b.y, b.z), Hits())
      it.effect(player, b.location, hit)
      count += hit.size
    }
    mine.refillIfNeeded()

    if (Random.chance(BOOK_CHANCE)) {
      val enchantment = EnchantmentManager.registry.values.random(Random.rng)
      player.inventory.addItem(EnchantmentBook.create(enchantment)).values.forEach { player.world.dropItem(player.location, it) }
      player.sendMessage(mm("${enchantment.color}+1 livro de ${enchantment.name}."))
    }
    if (MineLevel.addXp(player, count)) {
      mine.tier = MineLevel.tier(player)
      player.sendMessage(mm("<light_purple><bold>GG!</bold> Sua mina subiu para o nível ${MineLevel.level(player)}."))
    }
  }

  /** Drag a book over the pickaxe to enchant it. */
  @EventHandler
  fun onBook(event: InventoryClickEvent) {
    val player = event.whoClicked as? Player ?: return
    val enchantment = EnchantmentBook.of(event.cursor) ?: return
    val target = event.currentItem?.takeIf { !it.type.isAir && EnchantmentBook.of(it) == null } ?: return
    event.isCancelled = true
    val level = enchantment.level(target)
    val error = when {
      !Pickaxe.isPickaxe(target) -> "Você só pode adicionar este livro em uma picareta de mineração."
      level >= Enchantment.MAX_LEVEL -> "Você já atingiu o nível <bold>máximo</bold> deste encantamento."
      else -> null
    }
    if (error != null) return player.sendMessage(mm("<red>$error"))

    val cursor = event.cursor
    val added = minOf(cursor.amount, Enchantment.MAX_LEVEL - level)
    enchantment.enchant(target, level + added)
    cursor.amount -= added
    player.setItemOnCursor(cursor.takeIf { it.amount > 0 })
    player.sendMessage(mm("${enchantment.color}<bold>GG!</bold> Você adicionou ${added}x do encantamento de ${enchantment.name} na picareta."))
  }
}
