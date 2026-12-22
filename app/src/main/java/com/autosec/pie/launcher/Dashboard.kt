package com.autosec.pie.launcher

import android.os.BatteryManager
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.util.Date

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
    }
}
