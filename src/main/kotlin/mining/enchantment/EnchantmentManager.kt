package mining.enchantment

import mining.enchantment.types.*

object EnchantmentManager {
  val registry = listOf(Explosion, Piercer, Earthquake, Meteor, Tornado).associateBy { it.key }

  operator fun get(key: String) = registry[key.lowercase()]
}
