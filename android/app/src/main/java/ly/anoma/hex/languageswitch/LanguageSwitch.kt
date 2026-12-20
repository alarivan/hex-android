package ly.anoma.hex.languageswitch

import android.content.Context
import ly.anoma.hex.speech.DictationLanguage

/** Labs › Keyboard › Language key: the languages the keyboard's language key switches between, and whether the key is
 * shown. Its own preferences file, so the feature stays in this package: nothing else stores or reads it. */
internal class LanguageSwitchStore(context: Context) {
    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** The lab, off by default: off, the keyboard has no language key and Dictation language has no language list. */
    var on: Boolean
        get() = prefs.getBoolean(ON, false)
        set(value) { prefs.edit().putBoolean(ON, value).apply() }

    /** The languages turned on in Settings › Dictation language, kept while the lab is off. */
    var languages: Set<DictationLanguage>
        get() = decode(prefs.getString(LANGUAGES, null))
        set(value) { prefs.edit().putString(LANGUAGES, encode(value)).apply() }

    /** The key's order: [DictationLanguage]'s, the order of the list the languages are turned on in. */
    private val cycle get() = DictationLanguage.entries.filter { it in languages }

    /** One language alone has nothing to switch to, so the key needs two. */
    val keyShown get() = on && cycle.size >= 2

    fun next(current: DictationLanguage) = next(cycle, current)

    companion object {
        const val FILE = "language_switch"
        private const val ON = "on"
        private const val LANGUAGES = "languages"

        fun encode(languages: Collection<DictationLanguage>) = languages.joinToString(",") { it.code }

        /** Unknown codes (a language a later version dropped) are skipped, never an error. */
        fun decode(saved: String?): Set<DictationLanguage> =
            saved?.split(',')?.mapNotNull(DictationLanguage::matching)?.toSet().orEmpty()

        /** The language after [current] in [cycle], wrapping at the end; the first when [current] isn't in it (Automatic's
         * language, or one turned off). Null when the cycle has nothing to switch to. */
        fun next(cycle: List<DictationLanguage>, current: DictationLanguage): DictationLanguage? =
            if (cycle.size < 2) null else cycle[(cycle.indexOf(current) + 1) % cycle.size]
    }
}

/** The key's width in the bottom row's tenths, taken from the space bar. */
internal const val LANGUAGE_KEY_WIDTH = 1f

/** The bottom row [keys] (every layout starts with ?123) with [key] after the first, [space] narrower by its width. */
internal fun <K> withLanguageKey(keys: List<Pair<K, Float>>, space: K, key: K): List<Pair<K, Float>> =
    keys.map { (k, width) -> if (k == space) k to width - LANGUAGE_KEY_WIDTH else k to width }
        .toMutableList().apply { add(1, key to LANGUAGE_KEY_WIDTH) }
