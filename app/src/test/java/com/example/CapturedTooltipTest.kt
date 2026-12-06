package com.example

import com.example.domain.EhtOcrParser
import com.example.domain.GearSlot
import com.example.domain.GearTier
import com.example.domain.ItemKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CapturedTooltipTest {
    private val hud = """
        DIFFICULRY
        Chaos
        Field Boss
        594,675K
        Detected Supreme Original Sword
    """.trimIndent()

    @Test
    fun `staff is identified from its tooltip and base weapon speed is excluded`() {
        val item = requireNotNull(EhtOcrParser.parseCaptured("""
            $hud
            OFF Supreme Original Staff
            Sorcerer only - Weapon
            Quality Poor
            Item Level 200
            ATK +124883
            ATK SPD 2.20
            Lifesteal 10% of total damage
            Increase HP 21%
            (Not stackable) 10% chance to transform
            into an Archangel when attacking
            Decrease Mood consumption by 11%
            Empty rune slot(s)
            Close
            Attack 99%
        """.trimIndent()))

        assertEquals("Supreme Original Staff", item.name)
        assertEquals(GearSlot.WEAPON, item.slot)
        assertEquals(GearTier.ORIGINAL, item.tier)
        assertEquals(10f, item.stats.lifesteal, 0f)
        assertEquals(21f, item.stats.hpPct, 0f)
        assertEquals(0f, item.stats.atkPct, 0f)
        assertEquals(0f, item.stats.atkSpd, 0f)
        assertTrue("Archangel" in item.rawOcrText)
    }

    @Test
    fun `armor gets its HP line and takes its tier from the title`() {
        val item = requireNotNull(EhtOcrParser.parseCaptured("""
            $hud
            Supreme Original Armor
            Armor Type
            Quality Uncommon
            Item Level 200
            DEF +70956
            Increase ATK SPD by 9%
            Increase HP 17%
            Increase 31% damage against Demon types
            Increase Movement Speed by 12%
            Empty rune slot(s)
        """.trimIndent()))

        assertEquals("Supreme Original Armor", item.name)
        assertEquals(GearSlot.ARMOR, item.slot)
        assertEquals(GearTier.ORIGINAL, item.tier)
        assertEquals(0.09f, item.stats.atkSpd, 0.0001f)
        assertEquals(17f, item.stats.hpPct, 0f)
        assertEquals(31f, item.stats.demonDmg, 0f)
        assertEquals(12f, item.stats.moveSpd, 0f)
        assertEquals(0f, item.stats.defPct, 0f)
    }

    @Test
    fun `a joined OCR line keeps the movement bonus and evasion penalty separate`() {
        val item = requireNotNull(EhtOcrParser.parseCaptured("""
            $hud
            Supreme Original Armor
            Armor Type
            Quality Uncommon
            Item Level 200
            Lifesteal 12% of total damage
            Increase 23% damage against Demon types
            Increase Movement Speed by 13%, Decrease Evasion by 6%
            Increase Against Boss type 22% damage
            Empty rune slot(s)
        """.trimIndent()))

        assertEquals(GearTier.ORIGINAL, item.tier)
        assertEquals(12f, item.stats.lifesteal, 0f)
        assertEquals(23f, item.stats.demonDmg, 0f)
        assertEquals(13f, item.stats.moveSpd, 0f)
        assertEquals(-6f, item.stats.evasion, 0f)
        assertEquals(22f, item.stats.bossDmg, 0f)
    }

    @Test
    fun `HUD text and cropped tooltips do not invent an item`() {
        assertNull(EhtOcrParser.parseCaptured("$hud\nAttack +10%\nIncrease HP 12%"))
        assertNull(EhtOcrParser.parseCaptured("Supreme Original Staff\nIncrease HP 21%"))
    }

    @Test
    fun `runes can be captured without gear metadata`() {
        val rune = requireNotNull(EhtOcrParser.parseCaptured("$hud\nRune of Attack\nAttack +10%\nClose"))
        assertEquals(ItemKind.RUNE, rune.kind)
        assertEquals(10f, rune.stats.atkPct, 0f)
    }
}
