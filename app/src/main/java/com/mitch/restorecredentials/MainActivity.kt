package com.mitch.restorecredentials

import android.credentials.CredentialManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.gms.auth.blockstore.Blockstore
import com.google.android.gms.auth.blockstore.BlockstoreClient
import com.mitch.restorecredentials.data.securestorage.SecureStorage
import com.mitch.restorecredentials.data.securestorage.blockstore.BlockstoreSecureStorage
import com.mitch.restorecredentials.ui.theme.RestoreCredentialsTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val secureStorage: SecureStorage = BlockstoreSecureStorage(blockstoreClient = Blockstore.getClient(this))
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                val token = secureStorage.getAuthToken()
                Log.d("MainActivity", "Token: $token")
            }
        }

        setContent {
            RestoreCredentialsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                        Button(
                            onClick = {
                                lifecycleScope.launch {
                                    secureStorage.saveAuthToken("token")
                                }
                            }
                        ) {
                            Text("Save token")
                        }
                    }
                }
            }
        }
    }
}
