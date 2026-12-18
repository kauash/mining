package mining.util

import net.kyori.adventure.text.*
import net.kyori.adventure.text.minimessage.*
import java.text.*
import java.util.*

private val numbers = NumberFormat.getIntegerInstance(Locale.of("pt", "BR"))

/** Parses MiniMessage without the default italic of item names. */
fun mm(text: String): Component = MiniMessage.miniMessage().deserialize("<!italic>$text")

/** 1000 -> "1.000". */
fun Number.format(): String = numbers.format(this)
