package com.example.androidcontrol

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.androidcontrol.root.RootShell
import com.example.androidcontrol.system.DisplayControl
import com.example.androidcontrol.system.ThermalInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DashboardScreen()
                }
            }
        }
    }
}

@Composable
fun DashboardScreen() {
    val scope = rememberCoroutineScope()
    var rootOk by remember { mutableStateOf<Boolean?>(null) }
    var refreshInfo by remember { mutableStateOf("carregando...") }
    var zones by remember { mutableStateOf<List<ThermalInfo.Zone>>(emptyList()) }
    var status by remember { mutableStateOf("") }

    fun reload() {
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                Triple(
                    RootShell.isRootAvailable(),
                    DisplayControl.currentPeak(),
                    ThermalInfo.readZones()
                )
            }
            rootOk = result.first
            refreshInfo = result.second
            zones = result.third
        }
    }

    fun applyAndReload(action: () -> String) {
        scope.launch {
            status = withContext(Dispatchers.IO) { action() }
            reload()
        }
    }

    LaunchedEffect(Unit) { reload() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Android Control", style = MaterialTheme.typography.headlineMedium)

        Text("Aparelho: ${Build.MODEL}")
        Text("Android: ${Build.VERSION.RELEASE}")
        Text("Kernel: ${System.getProperty("os.version")}")

        Text(
            "Root: " + when (rootOk) {
                null -> "verificando..."
                true -> "disponível (uid 0)"
                false -> "não disponível"
            }
        )

        Text("Taxa de atualização (máximo atual): $refreshInfo Hz")

        Text("Definir taxa de atualização", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(60, 90, 120).forEach { hz ->
                Button(onClick = { applyAndReload { DisplayControl.setRefreshRate(hz) } }) {
                    Text("$hz Hz")
                }
            }
        }
        Button(onClick = { applyAndReload { DisplayControl.restoreDefault() } }) {
            Text("Restaurar padrão (120 / 60)")
        }

        Text("Temperaturas", style = MaterialTheme.typography.titleMedium)
        zones.forEach { zone ->
            Text("${zone.name}: ${"%.1f".format(zone.celsius)} °C")
        }

        Button(onClick = { reload() }) {
            Text("Atualizar")
        }

        if (status.isNotEmpty()) {
            Text(status)
        }
    }
}
