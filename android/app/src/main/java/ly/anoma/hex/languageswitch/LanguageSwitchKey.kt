package ly.anoma.hex.languageswitch

import android.content.Context
import android.view.View
import ly.anoma.hex.R
import ly.anoma.hex.keyboard.HexKeyboard
import ly.anoma.hex.keyboard.KeyCap
import ly.anoma.hex.keyboard.KeyCaps
import ly.anoma.hex.keyboard.KeyboardPage

/** Labs › Keyboard › Language key: a key after ?123 on the letters that switches the dictation language, and with it the
 * keys and their typing model, to the next of the languages turned on in Settings › Dictation language. The keys
 * ([KeyPlaneView]) only mount it, place it ([fit]) and hand it the bar's refresh. */
internal class LanguageSwitchKey(private val context: Context, caps: KeyCaps, private val ime: HexKeyboard,
                                 /** False while a dictation is in flight: its language is the one it started with. */
                                 private val idle: () -> Boolean, private val switched: () -> Unit) {
    private val store = LanguageSwitchStore(context)
    val cap: KeyCap = caps.icon(R.drawable.ic_language, context.getString(R.string.keyboard_language_key), caps.modifier,
        ::advance).also { it.textEntry = false; it.visibility = View.GONE }

    /** Whether the letters show the key: the lab is on and two languages are turned on. */
    val shown get() = store.keyShown

    /** [keys] with the key in them on the letters while [shown]; the symbol pages have no language to switch. */
    fun fit(page: KeyboardPage, space: KeyCap, keys: List<Pair<KeyCap, Float>>): List<Pair<KeyCap, Float>> {
        if (page.symbols || !shown) return keys
        describe()
        return withLanguageKey(keys, space, cap)
    }

    /** What TalkBack says: where a tap goes, and the language the keyboard is in now. Redone after every switch (the
     * keys are not always drawn again for one). */
    fun describe() {
        if (!shown) return
        val spoken = ime.preferences.spoken
        cap.contentDescription = context.getString(R.string.keyboard_language_key_to, store.next(spoken)?.label.orEmpty())
        cap.stateDescription = spoken.label
    }

    private fun advance() {
        // The key can outlast the lab being turned off until the keys are next drawn.
        if (!idle() || !shown) return
        val next = store.next(ime.preferences.spoken) ?: return
        ime.preferences.language = next
        // A pinned Keyboard layout moves with the language, to its layout or, with none (Nederlands), back to following.
        ime.feedback.layout?.let { ime.feedback.layout = next.layout }
        ime.nextEnglish = null
        ime.engine.configureTyping(keepWord = true)
        switched()
    }
}
