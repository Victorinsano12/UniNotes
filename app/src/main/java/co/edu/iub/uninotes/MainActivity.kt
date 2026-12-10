package co.edu.iub.uninotes

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import co.edu.iub.uninotes.navigation.AppNavigation
import co.edu.iub.uninotes.ui.screens.splash.SplashScreen
import co.edu.iub.uninotes.ui.theme.UniNotesTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UniNotesTheme {
                var mostrarSplash by rememberSaveable { mutableStateOf(true) }

                val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= 33) pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                }

                Box {
                    AppNavigation()
                    AnimatedVisibility(visible = mostrarSplash, exit = fadeOut(tween(400))) {
                        SplashScreen(onTerminar = { mostrarSplash = false })
                    }
                }
            }
        }
    }
}
