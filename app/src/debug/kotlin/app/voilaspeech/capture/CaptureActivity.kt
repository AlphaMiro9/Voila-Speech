package app.voilaspeech.capture

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import app.voilaspeech.ui.theme.VoilaTheme

/**
 * A plain note to show the keyboard over in store screenshots, without opening anyone's real notes:
 * `adb shell am start -n app.voilaspeech/.capture.CaptureActivity --es title … --es text …`
 */
class CaptureActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val title = intent.getStringExtra("title").orEmpty()
        val text = intent.getStringExtra("text").orEmpty()
        setContent {
            VoilaTheme {
                val focus = remember { FocusRequester() }
                var value by remember { mutableStateOf(TextFieldValue(text, TextRange(text.length))) }
                LaunchedEffect(Unit) { focus.requestFocus() }
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.safeDrawingPadding().imePadding().padding(horizontal = 24.dp, vertical = 16.dp)) {
                        Text(title, style = MaterialTheme.typography.headlineMedium)
                        BasicTextField(
                            value = value,
                            onValueChange = { value = it },
                            textStyle = MaterialTheme.typography.headlineSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.padding(top = 16.dp).focusRequester(focus),
                        )
                    }
                }
            }
        }
    }
}
