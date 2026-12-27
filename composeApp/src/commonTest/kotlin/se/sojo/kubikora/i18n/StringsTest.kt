package se.sojo.kubikora.i18n

import se.sojo.kubikora.game.ArenaId
import se.sojo.kubikora.game.ClearEvent
import se.sojo.kubikora.game.arenaById
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StringsTest {

    @Test
    fun languageSelectionFollowsSystemCode() {
        assertEquals(AppLanguage.Swedish, languageForCode("sv"))
        assertEquals(AppLanguage.Swedish, languageForCode("sv-SE"))
        assertEquals(AppLanguage.Swedish, languageForCode("sv_FI"))
        assertEquals(AppLanguage.English, languageForCode("en-US"))
        assertEquals(AppLanguage.English, languageForCode("de"))
        assertEquals(AppLanguage.English, languageForCode(null))
    }

    @Test
    fun titlesEndWithTheCorrectAttribution() {
        val english = AppStrings(AppLanguage.English)
        val swedish = AppStrings(AppLanguage.Swedish)

        assertTrue(english.title.endsWith("– by SOJO"))
        assertTrue(swedish.title.endsWith("– av SOJO"))
        assertEquals("Kubikora – by SOJO", english.title)
        assertEquals("Kubikora – av SOJO", swedish.title)
    }

    @Test
    fun clearToastIsLocalised() {
        val english = AppStrings(AppLanguage.English)
        val swedish = AppStrings(AppLanguage.Swedish)
        val event = ClearEvent(rows = 4, points = 1000, combo = 1)

        assertEquals("QUAD  +1000", english.clearToast(event))
        assertEquals("FYRVARV  +1000", swedish.clearToast(event))
    }

    @Test
    fun arenaNamesAreLocalised() {
        val english = AppStrings(AppLanguage.English)
        val swedish = AppStrings(AppLanguage.Swedish)

        assertEquals(
            "Classic 9×18",
            english.arenaName(arenaById(ArenaId.Classic)),
        )
        assertEquals(
            "Klassisk 9×18",
            swedish.arenaName(arenaById(ArenaId.Classic)),
        )
        assertEquals(
            "Cirkel",
            swedish.arenaName(arenaById(ArenaId.Circle)),
        )
    }
}
