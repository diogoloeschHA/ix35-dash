package com.irvingguerra.litedash.feature.music

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.irvingguerra.litedash.core.ui.IconButton
import com.irvingguerra.litedash.core.ui.Icons
import com.irvingguerra.litedash.core.ui.Label
import com.irvingguerra.litedash.core.ui.LocalColors
import com.irvingguerra.litedash.core.ui.Typography
import java.util.Locale

private data class FmMemory(val frequency: Int, val name: String)

private fun MusicRepository.readMemory(index: Int): FmMemory? {
    val f = store.getInt("ix35_fm_${index}_frequency", 0)
    if (f !in 7600..10800 || f % 10 != 0) return null
    return FmMemory(f, store.getString("ix35_fm_${index}_name", "").orEmpty())
}

private fun MusicRepository.saveMemory(index: Int, memory: FmMemory) {
    store.edit().putInt("ix35_fm_${index}_frequency", memory.frequency)
        .putString("ix35_fm_${index}_name", memory.name).apply()
}

private fun frequencyText(frequency: Int) = String.format(Locale.US, "%.1f", frequency / 100.0)

/** IX35's local FM console. Uses confirmed native tuner metadata, not a fabricated radio or streaming station list. */
@Composable
internal fun Ix35FmPanel(repo: MusicRepository, modifier: Modifier, onSettings: () -> Unit) {
    val c = LocalColors.current
    val context = LocalContext.current
    val song = repo.radio.song
    val tuner = repo.factoryFor(repo.radio) as? TopWayRadio
    val current = tuner?.fmDisplayFrequency
    val seeking = tuner?.fmSeeking == true
    val playing = song?.playing == true
    val rds = tuner?.name.orEmpty().trim()
    var memories by remember(repo) { mutableStateOf(List(6) { repo.readMemory(it) }) }
    fun report(message: String) = Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    // Fetch the current profile again on each action: a source may change while the screen is open.
    fun live() = repo.factoryFor(repo.radio) as? TopWayRadio
    fun save(index: Int) {
        val radio = live()
        if (radio?.fmSeeking == true) { report("Aguarde a busca terminar."); return }
        val frequency = radio?.fmFrequency
        if (radio == null || frequency == null) {
            report("Aguardando a frequência FM da central.")
            return
        }
        val memory = FmMemory(frequency, radio.name.trim())
        repo.saveMemory(index, memory)
        memories = memories.toMutableList().also { it[index] = memory }
        report("Memória ${index + 1} salva.")
    }
    fun tune(memory: FmMemory) {
        if (live()?.fmSeeking == true) { report("Aguarde a busca terminar."); return }
        if (live()?.tuneFm(memory.frequency) != true) report("Sintonia direta indisponível. Abra o rádio original.")
    }
    fun step(up: Boolean) {
        if (live()?.fmSeeking == true) { report("Aguarde a busca terminar."); return }
        if (live()?.stepFm(up) != true) report("A frequência não pode ser alterada.")
    }
    fun seek(up: Boolean) {
        if (live()?.fmSeeking == true) return
        if (!repo.radio.playingNow()) {
            report("Dê play para buscar uma emissora.")
            return
        }
        if (live()?.seekFm(up) != true) report("Busca indisponível. Use o rádio original.")
    }

    BoxWithConstraints(modifier) {
        val tunerWidth = (maxWidth - 18.dp) * 0.43f
        val numberSize = if (tunerWidth < 215.dp) 28 else if (maxHeight < 220.dp) 34 else 46
        val stepSize = if (tunerWidth < 215.dp) 40.dp else 48.dp
        // In the unlikely case of a very narrow/short window, keep access to the OEM and playback controls.
        if (maxWidth < 390.dp || maxHeight < 154.dp) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Label(if (seeking) "Buscando emissora…" else song?.title ?: "Rádio FM", Typography.title, maxLines = 1)
                RadioControls(repo, song, onSettings, size = 48.dp, playSize = 48.dp, gap = 8.dp)
                Label("Gire a tela para acessar as memórias.", Typography.small, c.textMuted, 1)
            }
        } else {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                Column(Modifier.weight(0.43f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Label(if (seeking) "Buscando emissora…" else if (rds.isNotBlank()) rds else if (current != null) "Rádio FM" else song?.title ?: "Rádio FM",
                        Typography.subtitle, if (seeking) c.accent else c.text, maxLines = 1)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(Icons.minus, { step(false) }, size = stepSize, background = c.surfaceHigh, label = "Diminuir frequência 0,1 MHz")
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Label(current?.let(::frequencyText) ?: "—", Typography.clock.copy(fontSize = numberSize.sp, lineHeight = (numberSize + 2).sp), c.text, 1)
                            Label("MHz", Typography.small, c.textMuted, 1)
                        }
                        IconButton(Icons.plus, { step(true) }, size = stepSize, background = c.surfaceHigh, label = "Aumentar frequência 0,1 MHz")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(Icons.previous, { seek(false) }, size = 48.dp, background = c.surfaceHigh, label = "Buscar emissora anterior")
                        IconButton(if (playing) Icons.pause else Icons.play, { repo.radio.toggle(playing) }, size = 48.dp,
                            background = c.primary, color = c.onPrimary, label = if (playing) "Pausar rádio" else "Tocar rádio")
                        IconButton(Icons.next, { seek(true) }, size = 48.dp, background = c.surfaceHigh, label = "Buscar próxima emissora")
                    }
                }
                Column(Modifier.weight(0.57f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Label("MEMÓRIAS FM", Typography.label, c.textMuted, 1)
                    for (row in 0..1) {
                        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            for (col in 0..2) {
                                val index = row * 3 + col
                                val memory = memories[index]
                                FmMemoryButton(index, memory, memory != null && current == memory.frequency,
                                    { if (memory == null) save(index) else tune(memory) }, { save(index) }, Modifier.weight(1f).fillMaxHeight())
                            }
                        }
                    }
                    Label(
                        if (current == null) "Aguardando sintonia FM · rádio original na seta."
                        else "Toque para sintonizar · segure para salvar",
                        Typography.small, c.textMuted, 2,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FmMemoryButton(index: Int, memory: FmMemory?, active: Boolean, tap: () -> Unit, hold: () -> Unit, modifier: Modifier) {
    val c = LocalColors.current
    val shape = RoundedCornerShape(9.dp)
    Box(modifier.heightIn(min = 45.dp).clip(shape)
        .background(if (active) c.accent.copy(alpha = 0.17f) else c.surfaceHigh)
        .border(1.dp, if (active) c.accent else c.textMuted.copy(alpha = 0.22f), shape)
        .combinedClickable(onClick = tap, onLongClick = hold)
        .padding(5.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Label("P${index + 1}", Typography.label.copy(fontSize = 10.sp), if (active) c.accent else c.textMuted, 1)
            Label(memory?.name?.takeIf { it.isNotBlank() } ?: if (memory == null) "Salvar" else "FM",
                Typography.subtitle.copy(fontSize = 14.sp, textAlign = TextAlign.Center), c.text, 1)
            Label(memory?.let { frequencyText(it.frequency) } ?: "—",
                Typography.small.copy(fontSize = 12.sp), c.textMuted, 1)
        }
    }
}
