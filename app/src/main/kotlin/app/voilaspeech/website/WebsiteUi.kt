package app.voilaspeech.website

import androidx.compose.foundation.clickable
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import app.voilaspeech.R
import app.voilaspeech.donate.open

/** Voilà Speech's website. It chooses the visitor's language itself. */
private const val WEBSITE = "https://alphamiro9.github.io/voila/"

/** The settings section's content: a plain row, so that only the donation ways above it stand out. */
@Composable
fun WebsiteSettings() {
    val context = LocalContext.current
    ListItem(
        modifier = Modifier.clickable { context.open(WEBSITE) },
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        leadingContent = { Icon(painterResource(R.drawable.ic_globe), null) },
        trailingContent = { Icon(painterResource(R.drawable.ic_chevron_right), null) },
    ) { Text(stringResource(R.string.app_name)) }
}
