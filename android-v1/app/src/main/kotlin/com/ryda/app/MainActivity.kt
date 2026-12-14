package com.ryda.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ryda.app.core.sync.SyncManager
import com.ryda.app.ui.navigation.AppNavigation
import com.ryda.app.ui.theme.RydaTheme

class MainActivity : ComponentActivity() {

    private var initialDeepLinkUri by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SyncManager.schedulePeriodicSync(this)
        enableEdgeToEdge()

        initialDeepLinkUri = intent?.dataString

        setContent {
            RydaTheme {
                AppNavigation(
                    deepLinkUri = initialDeepLinkUri,
                    onDeepLinkConsumed = { initialDeepLinkUri = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.dataString?.let { uri ->
            initialDeepLinkUri = uri
        }
    }
}
