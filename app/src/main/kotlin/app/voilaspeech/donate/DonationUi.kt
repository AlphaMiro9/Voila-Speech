package app.voilaspeech.donate

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import app.voilaspeech.R
import app.voilaspeech.ime.bottomSpace
import kotlinx.coroutines.delay

/** The request in place of the voice keyboard, with the keyboard's look. */
@Composable
fun DonationPanel(onClose: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.extraLarge.copy(
            bottomStart = MaterialTheme.shapes.extraSmall.bottomStart,
            bottomEnd = MaterialTheme.shapes.extraSmall.bottomEnd,
        ),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = bottomSpace()),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_favorite), null, Modifier.size(28.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.donate_title), style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.donate_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                Column { DonationWays(MaterialTheme.colorScheme.surfaceContainerHighest) }
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = onClose, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                Text(stringResource(R.string.later), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/** The settings section's content. */
@Composable
fun DonationSettings() {
    val context = LocalContext.current
    val background = MaterialTheme.colorScheme.surfaceContainerLow
    Text(
        stringResource(R.string.donate_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
    )
    DonationWays(background)
    // debug builds only: nobody can wait two months to see the request
    if (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) {
        var due by remember { mutableStateOf(false) }
        ListItem(
            modifier = Modifier.clickable { DonationReminder(context).makeDue(); due = true },
            colors = ListItemDefaults.colors(containerColor = background),
            supportingContent = {
                Text(stringResource(if (due) R.string.donate_test_done else R.string.donate_test_body))
            },
        ) { Text(stringResource(R.string.donate_test)) }
    }
}

/** Buy Me a Coffee opens in the browser; the Lightning address is copied, for whichever wallet the user has. */
@Composable
private fun DonationWays(background: Color) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    if (copied) {
        LaunchedEffect(Unit) {
            delay(COPIED_MS)
            copied = false
        }
    }
    Way("Buy Me a Coffee", Donations.COFFEE, R.drawable.ic_chevron_right, background) { context.openCoffeePage() }
    Way(
        "Lightning",
        if (copied) stringResource(R.string.copied) else Donations.LIGHTNING,
        if (copied) R.drawable.ic_check else R.drawable.ic_copy,
        background,
    ) {
        context.getSystemService(ClipboardManager::class.java)
            ?.setPrimaryClip(ClipData.newPlainText("Lightning", Donations.LIGHTNING))
        copied = true
    }
}

@Composable
private fun Way(name: String, address: String, icon: Int, background: Color, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clip(MaterialTheme.shapes.large).clickable(onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = background),
        supportingContent = { Text(address) },
        trailingContent = { Icon(painterResource(icon), null) },
    ) { Text(name) }
}

private fun Context.openCoffeePage() {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, "https://${Donations.COFFEE}".toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
        // no browser: the address is on screen
    }
}

private const val COPIED_MS = 2_000L
