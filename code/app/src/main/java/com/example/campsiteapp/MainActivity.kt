package com.example.campsiteapp

// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/*
 * Entry activity that displays the Compose app.
 * Applies the app theme and passes system bar padding to the root navigation.
 */

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.campsiteapp.ui.theme.CampsiteAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CampsiteAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CampSiteApp(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}