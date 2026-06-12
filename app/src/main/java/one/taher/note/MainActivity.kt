package one.taher.note

import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.google.firebase.auth.FirebaseAuth
import one.taher.note.navigation.AppNavigation
import one.taher.note.screens.AuthScreen
import one.taher.note.ui.theme.NoteTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import java.util.jar.Manifest

class MainActivity : ComponentActivity() {
    val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        Log.d("FCM", "Notification permission granted: $isGranted")
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        enableEdgeToEdge()
        setContent {
            NoteTheme {
                var isLoggedIn by remember {
                    mutableStateOf(FirebaseAuth.getInstance().currentUser != null)
                }

                if (isLoggedIn) {
                    getFCMToken()
                    AppNavigation(onSignOut = {isLoggedIn = false})
                } else {
                    AuthScreen(
                        onSignInSuccess = { isLoggedIn = true }
                    )
                }
            }
        }
    }
}