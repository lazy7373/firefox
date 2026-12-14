package com.cisco.wx2.android

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

class MainActivity : ComponentActivity() {
    companion object {
        @Volatile
        private var sharedRuntime: GeckoRuntime? = null
    }

    private var browserSession: GeckoSession? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val runtime = sharedRuntime ?: synchronized(GeckoRuntime::class.java) {
            sharedRuntime ?: GeckoRuntime.create(this).also { sharedRuntime = it }
        }

        val session = GeckoSession()
        session.setContentDelegate(object : GeckoSession.ContentDelegate {})
        session.open(runtime)
        browserSession = session
        session.loadUri("https://duckduckgo.com")

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    BrowserScreen(session)
                }
            }
        }
    }

    override fun onDestroy() {
        browserSession?.close()
        browserSession = null
        super.onDestroy()
    }
}

@Composable
private fun BrowserScreen(session: GeckoSession) {
    var address by remember { mutableStateOf("https://duckduckgo.com") }
    val context = LocalContext.current

    fun navigate() {
        val input = address.trim()
        if (input.isEmpty()) return

        val destination = when {
            input.startsWith("https://", ignoreCase = true) ||
                input.startsWith("http://", ignoreCase = true) -> input
            input.contains(" ") || !input.contains(".") ->
                "https://duckduckgo.com/?q=" + Uri.encode(input)
            else -> "https://$input"
        }
        session.loadUri(destination)
        address = destination
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                label = { Text("Search or enter address") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { navigate() })
            )
            Button(onClick = { navigate() }) {
                Text("Go")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = { session.goBack() }) { Text("Back") }
            Button(onClick = { session.goForward() }) { Text("Forward") }
            Button(onClick = { session.reload() }) { Text("Reload") }
        }

        AndroidView(
            factory = {
                GeckoView(context).apply {
                    setSession(session)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}
