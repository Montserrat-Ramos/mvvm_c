package com.uniconet.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.uniconet.app.navigation.AppNavigation
import com.uniconet.app.presentation.theme.UniconetTheme

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val container = (application as UniconetApplication).container

        setContent {
            UniconetTheme {
                SolicitarPermisoNotificaciones()
                AppNavigation(container)
            }
        }
    }
}

/**
 * Android 13+ exige pedir POST_NOTIFICATIONS en tiempo de ejecución.
 * En versiones anteriores el permiso se concede al instalar.
 */
@Composable
private fun SolicitarPermisoNotificaciones() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Si se deniega, la app sigue funcionando sin notificaciones. */ }

    LaunchedEffect(Unit) {
        val concedido = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        if (!concedido) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
