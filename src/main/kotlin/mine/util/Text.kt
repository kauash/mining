package mine.util

import net.kyori.adventure.text.*
import net.kyori.adventure.text.minimessage.*
import java.text.*
import java.util.*

private val mini = MiniMessage.miniMessage()
private val numbers = NumberFormat.getIntegerInstance(Locale.of("pt", "BR"))

/** Parses a MiniMessage string, without the default italic of item names. */
fun mm(text: String): Component = mini.deserialize("<!italic>$text")

/** Formats a number with the Brazilian thousands separator (1.000). */
fun Number.format(): String = numbers.format(this)
