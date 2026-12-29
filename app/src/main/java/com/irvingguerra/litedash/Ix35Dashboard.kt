package com.irvingguerra.litedash

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.irvingguerra.litedash.core.ui.Card
import com.irvingguerra.litedash.core.ui.Icon
import com.irvingguerra.litedash.core.ui.Icons
import com.irvingguerra.litedash.core.ui.Label
import com.irvingguerra.litedash.core.ui.LocalColors
import com.irvingguerra.litedash.core.ui.Typography
import com.irvingguerra.litedash.feature.apps.App
import com.irvingguerra.litedash.feature.apps.AppIcon
import com.irvingguerra.litedash.feature.apps.AppRepository
import com.irvingguerra.litedash.feature.dashboard.longPress

/** Static background: no animated wallpaper or extra render loop. */
@Composable
internal fun Ix35Backdrop() {
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Brush.linearGradient(listOf(Color(0xFF0B141D), Color(0xFF0A1016), Color(0xFF111E28), Color(0xFF080D12))))
        val streak = Path().apply {
            moveTo(-size.width * 0.04f, size.height * 0.40f)
            cubicTo(size.width * 0.18f, size.height * 0.16f, size.width * 0.55f, -size.height * 0.01f, size.width * 0.80f, -size.height * 0.02f)
        }
        for (i in 12 downTo 1) drawPath(streak, Color(0xFF169BD3).copy(alpha = 0.012f), style = Stroke(i * 2.dp.toPx()))
        drawPath(streak, Color(0xFF258DB6).copy(alpha = 0.30f), style = Stroke(1.dp.toPx()))
    }
}

/** Five labeled actions, with full-width touch targets and smaller glyphs on a 7-inch unit. */
@Composable
internal fun Ix35Dock(prefs: Preferences, actions: BarActions) {
    val c = LocalColors.current
    val buttons = listOf(
        Triple(Icons.radio, "Rádio", actions.onRadio),
        Triple(Icons.music, "Música", actions.onMusic),
        Triple(Icons.apps, "Apps", actions.onApps),
        Triple(Icons.bluetooth, "Bluetooth", actions.onBluetooth),
        Triple(Icons.settings, "Ajustes", actions.onSettings),
    )
    Box(Modifier.fillMaxWidth().height(barThickness(prefs, false)).background(c.background).longPress(actions.onEdit)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.accent.copy(alpha = 0.25f)))
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            for ((icon, label, action) in buttons) {
                Column(Modifier.weight(1f).fillMaxHeight().clickable(onClick = action),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(icon, c.text, 24.dp)
                    Label(label, Typography.small.copy(fontSize = 11.sp), c.text, maxLines = 1)
                }
            }
        }
    }
}

/** Fits in a one-row card; uses the app selected by the original projection resolver. */
@Composable
internal fun Ix35Projection(app: App?, repo: AppRepository, onClick: () -> Unit) {
    val c = LocalColors.current
    Card(Modifier.fillMaxSize(), onClick = onClick) {
        Row(Modifier.fillMaxSize().padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (app != null) AppIcon(repo, app, 28.dp)
            else Icon(Icons.phoneCar, c.accent, 28.dp)
            Label("Android Auto", Typography.subtitle.copy(fontSize = 16.sp), maxLines = 1)
        }
    }
}
