package com.example

import com.example.data.CommandCatalog
import com.example.model.BotConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun commandCatalog_excludesForbiddenAndIncludesRequiredCommands() {
    val names = CommandCatalog.commands.map { it.name }.toSet()
    assertFalse(names.contains("laugh"))
    assertFalse(names.contains("play"))
    assertFalse(names.contains("pay"))
    assertTrue(names.contains("song"))
    assertTrue(names.contains("fortune"))
    assertTrue(names.contains("give"))
    assertTrue(names.contains("silentsavevv"))
    assertTrue(names.contains("silentsavestatus"))
    assertTrue(names.contains("vv"))
    assertTrue(names.contains("love"))
    assertEquals(41, CommandCatalog.commands.size)
  }

  @Test
  fun defaultBotConfig_matchesOwnerAndBrandRequirements() {
    val cfg = BotConfig()
    assertEquals("A€E-MD", cfg.botName)
    assertEquals("Diamond Tech Core", cfg.tagline)
    assertEquals("Tinashe Muchoza", cfg.ownerName)
    assertEquals("0776911186", cfg.ownerLocalNumber)
    assertEquals(".", cfg.prefix)
    assertFalse(cfg.privateMode)
    assertEquals("Africa/Harare", cfg.timezone)
  }
}
