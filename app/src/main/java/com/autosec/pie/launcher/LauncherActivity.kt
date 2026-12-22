package com.autosec.pie.launcher

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.runtime.saveable.rememberSaveable
import android.os.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.termux.app.TermuxActivity
import java.util.Date
import kotlinx.coroutines.delay

class LauncherActivity : ComponentActivity() {
    private var homePresses by mutableIntStateOf(0)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) homePresses++
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LauncherTheme { Shell(homePresses) } }
    }
}

/** Wallpaper colours on Android 12+, Material defaults below. */
@Composable
fun LauncherTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
    val colors = when {
        Build.VERSION.SDK_INT >= 31 && dark -> dynamicDarkColorScheme(context)
        Build.VERSION.SDK_INT >= 31 -> dynamicLightColorScheme(context)
        dark -> darkColorScheme()
        else -> lightColorScheme()
    }
    MaterialTheme(colorScheme = colors, content = content)
}

@Composable
fun Shell(homePresses: Int = 0) {
    var drawer by rememberSaveable { mutableStateOf(false) }
    var dash by rememberSaveable { mutableStateOf(false) }
    BackHandler { drawer = false; dash = false }
    var seen by rememberSaveable { mutableIntStateOf(homePresses) }
    LaunchedEffect(homePresses) {
        if (homePresses != seen) { drawer = false; dash = false; seen = homePresses }
    }
    var drag by remember { mutableFloatStateOf(0f) }
    val threshold = with(LocalDensity.current) { 72.dp.toPx() }
    // Swipe up for apps, down for the dashboard.
    val swipes = Modifier.pointerInput(threshold) {
        detectVerticalDragGestures(
            onDragStart = { drag = 0f },
            onDragEnd = {
                if (drag < -threshold) { drawer = true; dash = false }
                else if (drag > threshold) { dash = true; drawer = false }
            },
        ) { _, amount -> drag += amount }
    }
    Row(Modifier.fillMaxSize().then(swipes).safeDrawingPadding()) {
        Bar(onApps = { drawer = !drawer; dash = false },
            onClock = { dash = drawer || !dash; drawer = false })
        AnimatedVisibility(dash, enter = expandVertically(spring(0.8f, 300f)), exit = shrinkVertically()) {
            Surface(Modifier.fillMaxWidth().padding(start = 8.dp), color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)) { Dashboard() }
        }
        // The panel grows out of the bar, as Caelestia's drawers do.
        AnimatedVisibility(drawer, enter = expandHorizontally(spring(0.8f, 300f)), exit = shrinkHorizontally()) {
            Surface(Modifier.fillMaxSize().padding(start = 8.dp), color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp)) {
                AppDrawer(onLaunched = { drawer = false })
            }
        }
    }
}

/** Caelestia's vertical edge bar, sized for touch. */
@Composable
fun Bar(onApps: () -> Unit, onClock: () -> Unit) {
    val context = LocalContext.current
    val now by produceState(Date()) {
        while (true) { value = Date(); delay(60_000 - System.currentTimeMillis() % 60_000) }
    }
    val hour = if (android.text.format.DateFormat.is24HourFormat(context)) "HH" else "hh"
    fun fmt(p: String) = android.text.format.DateFormat.format(p, now).toString()
    Surface(
        Modifier.fillMaxHeight().width(64.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
    ) {
        Column(Modifier.padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            FilledIconButton({ context.startActivity(Intent(context, TermuxActivity::class.java)) }, Modifier.size(48.dp)) {
                Icon(Icons.Rounded.Terminal, "Open terminal")
            }
            FilledTonalIconButton(onApps, Modifier.padding(top = 8.dp).size(48.dp)) {
                Icon(Icons.Rounded.Apps, "Show apps")
            }
            Spacer(Modifier.weight(1f))
            Surface(onClick = onClock, shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                Column(Modifier.width(48.dp).padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(fmt(hour), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(fmt("mm"), style = MaterialTheme.typography.titleLarge)
                    Text(fmt("EEE d"), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
