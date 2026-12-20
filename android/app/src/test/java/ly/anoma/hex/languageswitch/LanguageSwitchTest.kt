package ly.anoma.hex.languageswitch

import ly.anoma.hex.speech.DictationLanguage
import ly.anoma.hex.speech.DictationLanguage.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Labs › Keyboard › Language key: the cycle, what is saved, and the bottom row's room for the key. */
class LanguageSwitchTest {
    private val cycle = listOf(English, Spanish, German)

    @Test fun switchesToTheNextLanguageAndWrapsAtTheEnd() {
        assertEquals(Spanish, LanguageSwitchStore.next(cycle, English))
        assertEquals(German, LanguageSwitchStore.next(cycle, Spanish))
        assertEquals(English, LanguageSwitchStore.next(cycle, German))
    }

    @Test fun aLanguageNotInTheCycleStartsAtItsFirst() {
        // Automatic's language, or one turned off since.
        assertEquals(English, LanguageSwitchStore.next(cycle, Dutch))
    }

    @Test fun oneLanguageHasNothingToSwitchTo() {
        assertNull(LanguageSwitchStore.next(listOf(English), English))
        assertNull(LanguageSwitchStore.next(emptyList(), English))
    }

    @Test fun savedLanguagesRoundTripAndUnknownCodesAreSkipped() {
        assertEquals(setOf(Norwegian, Spanish), LanguageSwitchStore.decode(LanguageSwitchStore.encode(listOf(Norwegian, Spanish))))
        assertEquals(setOf(English, Polish), LanguageSwitchStore.decode("en,xx,,pl"))
        assertEquals(emptySet<Any>(), LanguageSwitchStore.decode(null))
    }

    @Test fun theCycleFollowsTheLanguageListNotTheOrderSaved() {
        val saved = LanguageSwitchStore.decode("de,en")
        assertEquals(German, LanguageSwitchStore.next(DictationLanguage.entries.filter { it in saved }, English))
    }

    @Test fun swiftKeysRowGetsTheKeyAfterModeToo() {
        val row = listOf("mode" to 1.5f, "emoji" to 1f, "comma" to 1f, "space" to 4f, "period" to 1f, "enter" to 1.5f)
        assertEquals(listOf("mode", "language", "emoji", "comma", "space", "period", "enter"),
            withLanguageKey(row, "space", "language").map { it.first })
    }

    @Test fun theKeyComesAfterModeAndTakesItsWidthFromSpace() {
        // Gboard's row: ?123, comma, emoji, space, period, enter.
        val row = listOf("mode" to 1.5f, "comma" to 1f, "emoji" to 1f, "space" to 4f, "period" to 1f, "enter" to 1.5f)
        val fitted = withLanguageKey(row, "space", "language")
        assertEquals(listOf("mode", "language", "comma", "emoji", "space", "period", "enter"), fitted.map { it.first })
        assertEquals(3f, fitted.first { it.first == "space" }.second, 0f)
        assertEquals(10f, fitted.sumOf { it.second.toDouble() }.toFloat(), 0f)
    }
}
