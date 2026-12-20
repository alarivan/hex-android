package ly.anoma.hex.languageswitch

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ly.anoma.hex.Card
import ly.anoma.hex.Label
import ly.anoma.hex.R
import ly.anoma.hex.Rule
import ly.anoma.hex.Toggle
import ly.anoma.hex.speech.DictationLanguage

/** Labs › Keyboard › Language key, inside the Keyboard group's card. */
@Composable
internal fun LanguageSwitchToggle() {
    val context = LocalContext.current
    val store = remember(context) { LanguageSwitchStore(context) }
    var on by remember { mutableStateOf(store.on) }
    Toggle(stringResource(R.string.language_key), stringResource(R.string.language_key_detail), on, noteLines = Int.MAX_VALUE) {
        on = it; store.on = it
    }
}

/** Settings › Dictation language, below its list while the lab is on: the languages the key switches between. */
@Composable
internal fun LanguageSwitchPicker() {
    val context = LocalContext.current
    val store = remember(context) { LanguageSwitchStore(context) }
    if (!store.on) return
    var languages by remember { mutableStateOf(store.languages) }
    Label(stringResource(R.string.language_key_languages), muted = true, size = 14, mod = Modifier.padding(start = 16.dp))
    Card {
        DictationLanguage.entries.forEachIndexed { i, language ->
            if (i != 0) Rule()
            Toggle(language.label, null, language in languages) { on ->
                languages = if (on) languages + language else languages - language
                store.languages = languages
            }
        }
    }
    if (languages.size < 2) Label(stringResource(R.string.language_key_needs_two), muted = true, size = 13, lines = Int.MAX_VALUE,
        mod = Modifier.padding(start = 16.dp))
}
