package ly.anoma.hex.languageswitch

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import ly.anoma.hex.R
import ly.anoma.hex.Toggle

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
