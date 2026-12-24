package ly.anoma.hex.languageswitch

import android.content.Context
import ly.anoma.hex.speech.DictationLanguage

/** Labs › Keyboard › Language key: whether the key is shown. Its own preferences file, so the feature stays in this
 * package. The languages it switches between are the ones last picked ([ly.anoma.hex.speech.SpeechPreferences.recentLanguages]). */
internal class LanguageSwitchStore(context: Context) {
    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** The lab, off by default: off, the keyboard has no language key. */
    var on: Boolean
        get() = prefs.getBoolean(ON, false)
        set(value) { prefs.edit().putBoolean(ON, value).apply() }

    companion object {
        const val FILE = "language_switch"
        private const val ON = "on"
    }
}

/** The language the key switches to from [current]: the most recent one picked that isn't it, or null while none has been. */
internal fun languageAfter(recent: List<DictationLanguage>, current: DictationLanguage) = recent.firstOrNull { it != current }

/** The key's width in the bottom row's tenths, taken from the space bar. */
internal const val LANGUAGE_KEY_WIDTH = 1f

/** The bottom row [keys] (every layout starts with ?123) with [key] after the first, [space] narrower by its width. */
internal fun <K> withLanguageKey(keys: List<Pair<K, Float>>, space: K, key: K): List<Pair<K, Float>> =
    keys.map { (k, width) -> if (k == space) k to width - LANGUAGE_KEY_WIDTH else k to width }
        .toMutableList().apply { add(1, key to LANGUAGE_KEY_WIDTH) }
