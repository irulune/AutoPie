package com.autosec.pie.launcher

import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private class App(val info: LauncherActivityInfo, val label: String, val icon: Bitmap)

/** Lists apps from every profile, so work apps appear with their badge. */
@Composable
fun AppDrawer(onLaunched: () -> Unit) {
    val context = LocalContext.current
    val service = remember { context.getSystemService(LauncherApps::class.java) }
    var query by remember { mutableStateOf("") }
    var version by remember { mutableIntStateOf(0) }
    DisposableEffect(service) {
        val callback = object : LauncherApps.Callback() {
            override fun onPackageAdded(p: String, u: UserHandle) { version++ }
            override fun onPackageRemoved(p: String, u: UserHandle) { version++ }
            override fun onPackageChanged(p: String, u: UserHandle) { version++ }
            override fun onPackagesAvailable(p: Array<out String>, u: UserHandle, replacing: Boolean) { version++ }
            override fun onPackagesUnavailable(p: Array<out String>, u: UserHandle, replacing: Boolean) { version++ }
        }
        service.registerCallback(callback, Handler(Looper.getMainLooper()))
        onDispose { service.unregisterCallback(callback) }
    }
    val apps by produceState(emptyList<App>(), version) {
        value = withContext(Dispatchers.IO) {
            service.profiles.flatMap { service.getActivityList(null, it) }.map {
                val icon = it.getBadgedIcon(0)
                val bitmap = Bitmap.createBitmap(144, 144, Bitmap.Config.ARGB_8888)
                icon.setBounds(0, 0, 144, 144)
                icon.draw(Canvas(bitmap))
                App(it, it.label.toString(), bitmap)
            }.sortedBy { it.label.lowercase() }
        }
    }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TextField(
            query, { query = it }, Modifier.fillMaxWidth(), singleLine = true,
            placeholder = { Text("Search apps") }, shape = CircleShape,
            colors = TextFieldDefaults.colors(focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent),
        )
        LazyVerticalGrid(GridCells.Adaptive(72.dp), Modifier.padding(top = 12.dp)) {
            items(apps.filter { it.label.contains(query.trim(), ignoreCase = true) },
                key = { "${it.info.componentName}${it.info.user}" }) { app ->
                Column(
                    Modifier.clip(RoundedCornerShape(20.dp)).clickable {
                        service.startMainActivity(app.info.componentName, app.info.user, null, null)
                        onLaunched()
                    }.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(app.icon.asImageBitmap(), null, Modifier.size(48.dp))
                    Text(app.label, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
