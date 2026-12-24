package com.autosec.pie.launcher

import android.content.Intent
import android.os.BatteryManager
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.util.Date

private val shortcuts = listOf(
    Triple("Wi-Fi", Icons.Rounded.Wifi, Settings.ACTION_WIFI_SETTINGS),
    Triple("Bluetooth", Icons.Rounded.Bluetooth, Settings.ACTION_BLUETOOTH_SETTINGS),
    Triple("Display", Icons.Rounded.BrightnessMedium, Settings.ACTION_DISPLAY_SETTINGS),
    Triple("Home app", Icons.Rounded.Home, Settings.ACTION_HOME_SETTINGS),
)

/** Panel that drops from the top edge when the clock is tapped. */
@Composable
fun Dashboard() {
    val context = LocalContext.current
    val date = remember { android.text.format.DateFormat.getLongDateFormat(context).format(Date()) }
    val battery = remember {
        context.getSystemService(BatteryManager::class.java)
            .getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
    }
    Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(date, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary)
        Text("Battery $battery%", style = MaterialTheme.typography.titleMedium)
        LinearProgressIndicator({ battery / 100f }, Modifier.fillMaxWidth().height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            shortcuts.forEach { (label, icon, action) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FilledTonalIconButton({
                        // Some devices lack a settings screen; ignore rather than crash the home app.
                        runCatching { context.startActivity(Intent(action)) }
                    }, Modifier.size(48.dp)) { Icon(icon, label) }
                    Text(label, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
