package pl.zpsm.firebaselab

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.Firebase
import com.google.firebase.messaging.messaging
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createLabChannel(this)
        setContent { MaterialTheme { DemoScreen() } }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DemoScreen(vm: ItemsViewModel = viewModel()) {
    val items by vm.items.collectAsStateWithLifecycle()
    var text by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("…") }
    val context = LocalContext.current

    // Demo FCM: zgoda na powiadomienia (Android 13+), temat i token
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> Log.d("FCM", "Zgoda na powiadomienia: $granted") }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        Firebase.messaging.subscribeToTopic(TOPIC).await()
        token = Firebase.messaging.token.await()
        Log.d("FCM", "Token: $token")
    }

    // Demo FCM: wiadomość z danymi action=refresh
    LaunchedEffect(Unit) {
        LabEvents.refresh.collect {
            Toast.makeText(context, "FCM: action=refresh", Toast.LENGTH_SHORT).show()
        }
    }

    Column(Modifier.fillMaxSize().systemBarsPadding().padding(16.dp)) {
        Text("Firebase Demo: Firestore + FCM", style = MaterialTheme.typography.titleLarge)
        Text("Token FCM: ${token.take(16)}…  (pełny w Logcat, tag FCM)",
            style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(12.dp))

        // Demo Firestore: zapis
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            OutlinedTextField(
                value = text, onValueChange = { text = it },
                label = { Text("Nowy element") }, modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = { vm.add(text); text = "" }) { Text("Dodaj") }
        }
        Spacer(Modifier.height(12.dp))

        // Demo Firestore: lista aktualizowana na żywo (klik = done, długie przytrzymanie = usuń)
        LazyColumn {
            items(items, key = { it.id }) { item ->
                ListItem(
                    headlineContent = { Text(item.name) },
                    supportingContent = {
                        Text(item.createdAt?.toDate()?.toString() ?: "oczekuje na serwer (offline)")
                    },
                    trailingContent = { Checkbox(checked = item.done, onCheckedChange = null) },
                    modifier = Modifier.combinedClickable(
                        onClick = { vm.toggle(item) },
                        onLongClick = { vm.remove(item) }
                    )
                )
            }
        }
    }
}
