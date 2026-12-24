package ly.anoma.hex.languageswitch

import ly.anoma.hex.speech.DictationLanguage.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Labs › Keyboard › Language key: where a tap goes, and the bottom row's room for the key. */
class LanguageSwitchTest {
    @Test fun goesToTheLanguagePickedBeforeTheCurrentOne() {
        assertEquals(Spanish, languageAfter(listOf(English, Spanish, German), English))
        assertEquals(English, languageAfter(listOf(English, Spanish, German), Spanish))
    }

    @Test fun aCurrentLanguageNotYetPickedGoesToTheNewest() {
        // Automatic's language, or one set in Settings.
        assertEquals(Spanish, languageAfter(listOf(Spanish, German), English))
    }

    @Test fun nothingToSwitchToUntilASecondLanguageWasPicked() {
        assertNull(languageAfter(emptyList(), English))
        assertNull(languageAfter(listOf(English), English))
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
