package app.voilaspeech.donate

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = bottomSpace()),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_favorite), null, Modifier.size(28.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.donate_title), Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = onClose) { Icon(painterResource(R.drawable.ic_close), stringResource(R.string.dismiss)) }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.donate_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            DonationWays()
        }
    }
}

/** The settings section's content. */
@Composable
fun DonationSettings() {
    val context = LocalContext.current
    Text(
        stringResource(R.string.donate_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
    )
    DonationWays(Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
    // debug builds only: nobody can wait two months to see the request
    if (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) {
        var due by remember { mutableStateOf(false) }
        ListItem(
            modifier = Modifier.clickable { DonationReminder(context).makeDue(); due = true },
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            supportingContent = {
                Text(stringResource(if (due) R.string.donate_test_done else R.string.donate_test_body))
            },
        ) { Text(stringResource(R.string.donate_test)) }
    }
}

/** Both open where one can pay: the page in the browser, the address in a Lightning wallet. Without one it is copied. */
@Composable
private fun DonationWays(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    if (copied) {
        LaunchedEffect(Unit) {
            delay(COPIED_MS)
            copied = false
        }
    }
    fun copy() {
        context.getSystemService(ClipboardManager::class.java)
            ?.setPrimaryClip(ClipData.newPlainText("Lightning", Donations.LIGHTNING))
        copied = true
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Way(R.drawable.ic_coffee, "Buy Me a Coffee", Donations.COFFEE, onClick = { context.open("https://${Donations.COFFEE}") }) {
            Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.padding(12.dp))
        }
        Way(
            R.drawable.ic_bolt,
            "Lightning",
            if (copied) stringResource(R.string.copied) else Donations.LIGHTNING,
            onClick = { if (!context.open("lightning:${Donations.LIGHTNING}")) copy() },
        ) {
            IconButton(onClick = ::copy) {
                Icon(painterResource(if (copied) R.drawable.ic_check else R.drawable.ic_copy), stringResource(R.string.copy))
            }
        }
    }
}

@Composable
private fun Way(icon: Int, name: String, address: String, onClick: () -> Unit, trailing: @Composable () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(icon), null, tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
                Text(name, style = MaterialTheme.typography.titleMedium)
                Text(address, style = MaterialTheme.typography.bodyMedium)
            }
            trailing()
        }
    }
}

/** Whether an app took it. */
private fun Context.open(uri: String): Boolean =
    try {
        startActivity(Intent(Intent.ACTION_VIEW, uri.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }

private const val COPIED_MS = 2_000L
