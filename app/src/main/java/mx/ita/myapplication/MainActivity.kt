package mx.ita.myapplication

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.google.firebase.messaging.FirebaseMessaging
import mx.ita.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                PingScreen()
            }
        }
    }
}

@Composable
fun PingScreen() {
    val context = LocalContext.current
    var token by remember { mutableStateOf("Obteniendo token...") }
    var status by remember { mutableStateOf("Listo para probar Firebase Cloud Messaging") }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        status = if (granted) {
            "Permiso de notificaciones concedido"
        } else {
            "Sin permiso de notificaciones. En Android 13+ no verán banners si la app está en segundo plano."
        }
    }

    LaunchedEffect(Unit) {
        runCatching {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                token = if (task.isSuccessful) {
                    status = "Token listo para copiar y pegar en Firebase Console"
                    task.result
                } else {
                    val errorMessage = task.exception?.message ?: "error desconocido"
                    status = "No se pudo obtener el token: $errorMessage"
                    "No disponible"
                }
            }
        }.onFailure { throwable ->
            token = "No disponible"
            status = "Firebase no está inicializado todavía. Agrega google-services.json para activar FCM."
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(20.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Ping FCM",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Práctica básica para recibir una notificación enviada desde Firebase sin backend ni base de datos.",
                style = MaterialTheme.typography.bodyLarge
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "Pasos rápidos", style = MaterialTheme.typography.titleMedium)
                    Text("1. Copia el token del dispositivo.")
                    Text("2. Pega ese token en la consola de Firebase para hacer la prueba.")
                    Text("3. Si la app está abierta, mira Logcat y la notificación local.")
                    Text("4. Si está cerrada o en segundo plano, Android la mostrará en la barra.")
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Button(
                    onClick = { notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Pedir permiso de notificaciones")
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "Token del dispositivo", style = MaterialTheme.typography.titleMedium)
                    SelectionContainer {
                        Text(
                            text = token,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp
                        )
                    }
                    Button(
                        onClick = {
                            copyTokenToClipboard(context, token)
                            status = "Token copiado al portapapeles"
                        },
                        enabled = token.isNotBlank() && token != "No disponible",
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Copiar token")
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "Estado", style = MaterialTheme.typography.titleMedium)
                    Text(text = status)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Divider()
            Text(
                text = "Cuando mandes un mensaje desde Firebase Console: con la app cerrada aparece automáticamente; con la app abierta se procesa en MiFirebaseMessagingService.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private fun copyTokenToClipboard(context: Context, token: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("FCM token", token))
}

@Preview(showBackground = true)
@Composable
fun PingScreenPreview() {
    MyApplicationTheme {
        PingScreen()
    }
}