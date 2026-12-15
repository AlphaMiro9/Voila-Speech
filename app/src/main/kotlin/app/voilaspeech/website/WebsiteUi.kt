package app.voilaspeech.website

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import app.voilaspeech.R
import app.voilaspeech.donate.Way
import app.voilaspeech.donate.open

/** Voilà Speech's website. It chooses the visitor's language itself. */
private const val WEBSITE = "alphamiro9.github.io/voila"
private const val WEBSITE_URL = "https://$WEBSITE/"

/** The last line of the start page. */
@Composable
fun WebsiteButton() {
    val context = LocalContext.current
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        FilledTonalButton(onClick = { context.open(WEBSITE_URL) }) {
            Icon(painterResource(R.drawable.ic_globe), null, Modifier.size(ButtonDefaults.IconSize))
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            Text(WEBSITE)
        }
    }
}

/** The settings section's content, in the look of the donation ways above it. */
@Composable
fun WebsiteSettings() {
    val context = LocalContext.current
    Way(
        R.drawable.ic_globe,
        WEBSITE,
        address = null,
        onClick = { context.open(WEBSITE_URL) },
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.padding(12.dp))
    }
}
