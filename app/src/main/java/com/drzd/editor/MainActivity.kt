package com.drzd.editor

import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Brightness
import androidx.media3.effect.Contrast
import androidx.media3.effect.HslAdjustment
import androidx.media3.effect.RgbAdjustment
import androidx.media3.effect.RgbFilter
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.roundToInt

val Bg = Color(0xFF0E0E10)
val Card = Color(0xFF1C1C20)
val Accent = Color(0xFF00E5FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme()) { HomeScreen() } }
    }
}

// ================= HOME =================

@Composable
fun HomeScreen() {
    val ctx = LocalContext.current
    val soon = { Toast.makeText(ctx, "Segera hadir", Toast.LENGTH_SHORT).show() }
    var tab by remember { mutableIntStateOf(0) }
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) videoUri = uri }

    val current = videoUri
    if (current != null) {
        EditorScreen(current) { videoUri = null }
        return
    }
    Scaffold(containerColor = Bg, bottomBar = { BottomBar(tab) { tab = it } }) { pad ->
        if (tab != 0) {
            Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Segera hadir", color = Color.Gray, fontSize = 16.sp)
            }
            return@Scaffold
        }
        Column(Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState())) {
            Header()
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BigButton("Video baru", Icons.Outlined.Add, Modifier.weight(1f)) {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                }
                BigButton("Edit foto", Icons.Outlined.Image, Modifier.weight(1f)) { soon() }
            }
            Text("Proyek", color = Color.White, fontSize = 16.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
            LazyRow(contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Proyek 1", "Proyek 2", "Proyek 3")) {
                    Box(
                        Modifier.size(84.dp).clip(RoundedCornerShape(12.dp)).background(Card).clickable { soon() },
                        contentAlignment = Alignment.BottomStart
                    ) { Text(it, color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(6.dp)) }
                }
            }
            ToolGrid(soon)
        }
    }
}

@Composable
fun Header() {
    Box(Modifier.fillMaxWidth().height(220.dp)
        .background(Brush.verticalGradient(listOf(Color(0xFF1E5F8C), Bg)))) {
        Row(Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(50), color = Color(0x55000000)) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Diamond, null, tint = Accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Standar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0x55000000)),
                contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Search, null, tint = Color.White) }
        }
        Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
            Text("DRZD Editor", color = Color.White.copy(alpha = .8f), fontSize = 14.sp)
            Text("Edit video lebih mudah", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BigButton(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.height(110.dp).clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF2A3A4A)).clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(32.dp))
        Spacer(Modifier.height(8.dp))
        Text(label, color = Color.White, fontSize = 16.sp)
    }
}

@Composable
fun ToolGrid(soon: () -> Unit) {
    val tools = listOf(
        "AutoCut" to Icons.Outlined.PlayCircle, "Retouch" to Icons.Outlined.Face,
        "Pembuat AI" to Icons.Outlined.AutoAwesome, "Alat foto" to Icons.Outlined.Image,
        "Ambil gambar\ndan rekam" to Icons.Outlined.CameraAlt,
        "Sempurnakan\notomatis" to Icons.Outlined.AutoFixHigh
    )
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        tools.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { (name, icon) ->
                    Column(Modifier.weight(1f).clickable { soon() },
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(icon, null, tint = Color.White, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(name, color = Color.White, fontSize = 13.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
    val items = listOf(
        "Edit" to Icons.Outlined.ContentCut, "Template" to Icons.Outlined.ViewCarousel,
        "Lab AI" to Icons.Outlined.Hub, "Pustaka" to Icons.Outlined.Folder,
        "Saya" to Icons.Outlined.Person
    )
    NavigationBar(containerColor = Bg) {
        items.forEachIndexed { i, (label, icon) ->
            NavigationBarItem(
                selected = selected == i, onClick = { onSelect(i) },
                icon = { Icon(icon, null) }, label = { Text(label, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White, selectedTextColor = Color.White,
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray
                )
            )
        }
    }
}

// ================= FILTER =================

@androidx.annotation.OptIn(UnstableApi::class)
fun rgb(r: Float, g: Float, b: Float): Effect =
    RgbAdjustment.Builder().setRedScale(r).setGreenScale(g).setBlueScale(b).build()

@androidx.annotation.OptIn(UnstableApi::class)
fun sat(v: Float): Effect = HslAdjustment.Builder().adjustSaturation(v).build()

@androidx.annotation.OptIn(UnstableApi::class)
fun hue(v: Float): Effect = HslAdjustment.Builder().adjustHue(v).build()

@androidx.annotation.OptIn(UnstableApi::class)
fun allFilters(): LinkedHashMap<String, List<Effect>> = linkedMapOf(
    "Asli" to emptyList(),
    "Hitam Putih" to listOf(RgbFilter.createGrayscaleFilter()),
    "Negatif" to listOf(RgbFilter.createInvertedColorsFilter()),
    "Hangat" to listOf(rgb(1.2f, 1f, 0.85f)),
    "Dingin" to listOf(rgb(0.85f, 1f, 1.2f)),
    "Vivid" to listOf(sat(45f), Contrast(0.15f)),
    "Pudar" to listOf(sat(-45f)),
    "Kontras" to listOf(Contrast(0.4f)),
    "Terang" to listOf(Brightness(0.2f)),
    "Gelap" to listOf(Brightness(-0.2f)),
    "Sinema" to listOf(rgb(0.9f, 1f, 1.1f), Contrast(0.25f), sat(-15f)),
    "Vintage" to listOf(rgb(1.15f, 1f, 0.8f), sat(-30f), Contrast(0.1f)),
    "Sunset" to listOf(rgb(1.3f, 0.95f, 0.75f), sat(20f)),
    "Neon" to listOf(sat(80f), Contrast(0.3f), hue(30f)),
    "Cyber" to listOf(rgb(0.8f, 1f, 1.3f), sat(60f), Contrast(0.2f)),
    "Hijau" to listOf(rgb(0.85f, 1.2f, 0.9f)),
    "Ungu" to listOf(hue(60f), sat(20f)),
    "Pink" to listOf(rgb(1.2f, 0.9f, 1.1f), Brightness(0.05f)),
    "Noir" to listOf(RgbFilter.createGrayscaleFilter(), Contrast(0.5f)),
    "Lembut" to listOf(Contrast(-0.2f), Brightness(0.08f)),
    "Dramatis" to listOf(Contrast(0.5f), sat(-20f), Brightness(-0.05f)),
    "Musim Gugur" to listOf(rgb(1.25f, 1f, 0.7f)),
    "Es" to listOf(rgb(0.8f, 1.05f, 1.25f), Brightness(0.1f)),
    "Retro" to listOf(rgb(1.1f, 0.95f, 0.85f), Contrast(0.2f), sat(-20f)),
    "Pelangi 1" to listOf(hue(90f)),
    "Pelangi 2" to listOf(hue(180f)),
    "Pelangi 3" to listOf(hue(270f)),
    "Matte" to listOf(Contrast(-0.15f), sat(-20f)),
    "Alam" to listOf(sat(30f), Brightness(0.03f)),
    "Emas" to listOf(rgb(1.3f, 1.1f, 0.7f), sat(30f))
)

// ================= TEKS =================

data class TextItem(
    val text: String, val color: Color = Color.White, val size: Int = 28,
    val anim: String = "Fade", val x: Float = 0f, val y: Float = 0f
)

val textAnims = listOf("Diam", "Fade", "Naik", "Zoom", "Pantul", "Ketik", "Denyut", "Goyang")
val videoAnims = listOf("Tanpa", "Zoom In", "Zoom Out", "Denyut", "Goyang", "Putar", "Melayang")
val colors = listOf(Color.White, Color(0xFFFFEB3B), Accent, Color(0xFFFF4081), Color(0xFFFF5252), Color(0xFF69F0AE))

@Composable
fun AnimText(item: TextItem, modifier: Modifier) {
    val inf = rememberInfiniteTransition(label = "txt")
    val t by inf.animateFloat(
        0f, 1f, infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "a"
    )
    var shown by remember(item.text, item.anim) { mutableIntStateOf(item.text.length) }
    if (item.anim == "Ketik") {
        LaunchedEffect(item.text, item.anim) {
            while (true) {
                for (i in 0..item.text.length) { shown = i; delay(150) }
                delay(900)
            }
        }
    }
    val shownText = if (item.anim == "Ketik") item.text.take(shown) else item.text
    Text(
        shownText, color = item.color, fontSize = item.size.sp, fontWeight = FontWeight.Bold,
        modifier = modifier.graphicsLayer {
            when (item.anim) {
                "Fade" -> alpha = 0.25f + 0.75f * t
                "Naik" -> { translationY = (1f - t) * 60f; alpha = 0.3f + 0.7f * t }
                "Zoom" -> { scaleX = 0.6f + 0.6f * t; scaleY = 0.6f + 0.6f * t }
                "Pantul" -> translationY = -80f * t * (1f - t) * 4f
                "Denyut" -> { scaleX = 1f + 0.2f * t; scaleY = 1f + 0.2f * t }
                "Goyang" -> rotationZ = (t - 0.5f) * 16f
            }
        }
    )
}

@Composable
fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) Accent else Card,
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(label, fontSize = 13.sp, color = if (selected) Color.Black else Color.White,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
    }
}

// ================= EDITOR =================

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun EditorScreen(uri: Uri, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val player = remember {
        ExoPlayer.Builder(ctx).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            repeatMode = Player.REPEAT_MODE_ONE
            prepare(); playWhenReady = true
        }
    }
    val music = remember { ExoPlayer.Builder(ctx).build().apply { repeatMode = Player.REPEAT_MODE_ALL } }
    val voice = remember { ExoPlayer.Builder(ctx).build() }

    var playing by remember { mutableStateOf(true) }
    var loaded by remember { mutableStateOf(false) }
    var duration by remember { mutableFloatStateOf(1000f) }
    var start by remember { mutableFloatStateOf(0f) }
    var end by remember { mutableFloatStateOf(1000f) }
    var speed by remember { mutableFloatStateOf(1f) }

    DisposableEffect(Unit) {
        val l = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY && !loaded && player.duration > 0) {
                    loaded = true
                    duration = player.duration.toFloat(); end = duration
                }
            }
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                playing = isPlaying
                music.playWhenReady = isPlaying
                voice.playWhenReady = isPlaying
            }
        }
        player.addListener(l)
        onDispose { player.removeListener(l); player.release(); music.release(); voice.release() }
    }

    // loop di dalam area potong
    LaunchedEffect(start, end) {
        player.seekTo(start.toLong())
        while (true) {
            delay(150)
            if (player.currentPosition >= end) {
                player.seekTo(start.toLong()); music.seekTo(0); voice.seekTo(0)
            }
        }
    }
    LaunchedEffect(speed) { player.playbackParameters = PlaybackParameters(speed) }

    // filter & animasi video
    val filterMap = remember { allFilters() }
    var filter by remember { mutableStateOf("Asli") }
    var vAnim by remember { mutableStateOf("Tanpa") }
    LaunchedEffect(filter) { player.setVideoEffects(filterMap[filter] ?: emptyList()) }
    val vInf = rememberInfiniteTransition(label = "v")
    val vt by vInf.animateFloat(
        0f, 1f, infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Reverse), label = "vt"
    )

    // teks
    val texts: SnapshotStateList<TextItem> = remember { mutableStateListOf() }
    var sel by remember { mutableIntStateOf(-1) }
    var showDialog by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf("") }

    // audio
    var musicName by remember { mutableStateOf("Belum dipilih") }
    var musicVol by remember { mutableFloatStateOf(1f) }
    var videoVol by remember { mutableFloatStateOf(1f) }
    var voiceVol by remember { mutableFloatStateOf(1f) }
    val musicPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u ->
        if (u != null) {
            music.setMediaItem(MediaItem.fromUri(u)); music.prepare()
            music.playWhenReady = playing
            musicName = u.lastPathSegment?.substringAfterLast('/') ?: "Musik dipilih"
        }
    }
    LaunchedEffect(musicVol) { music.volume = musicVol }
    LaunchedEffect(videoVol) { player.volume = videoVol }
    LaunchedEffect(voiceVol) { voice.volume = voiceVol }

    // rekam suara
    var recording by remember { mutableStateOf(false) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    val voiceFile = remember { File(ctx.cacheDir, "voice.m4a") }
    fun startRec() {
        try {
            val r = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(ctx) else @Suppress("DEPRECATION") MediaRecorder()
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setOutputFile(voiceFile.absolutePath)
            r.prepare(); r.start()
            recorder = r; recording = true
            player.seekTo(start.toLong()); player.playWhenReady = true
        } catch (e: Exception) {
            Toast.makeText(ctx, "Gagal merekam", Toast.LENGTH_SHORT).show()
        }
    }
    fun stopRec() {
        try { recorder?.stop() } catch (_: Exception) {}
        recorder?.release(); recorder = null; recording = false
        voice.setMediaItem(MediaItem.fromUri(Uri.fromFile(voiceFile)))
        voice.prepare(); voice.playWhenReady = playing
        Toast.makeText(ctx, "Suara tersimpan", Toast.LENGTH_SHORT).show()
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) startRec() else Toast.makeText(ctx, "Izin mikrofon ditolak", Toast.LENGTH_SHORT).show()
    }

    var tool by remember { mutableIntStateOf(-1) }

    Column(Modifier.fillMaxSize().background(Bg)) {
        // bar atas
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Close, null, tint = Color.White,
                modifier = Modifier.size(28.dp).clickable { onBack() })
            Spacer(Modifier.weight(1f))
            Icon(if (playing) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, null, tint = Color.White,
                modifier = Modifier.size(30.dp).clickable { player.playWhenReady = !player.playWhenReady })
            Spacer(Modifier.width(16.dp))
            Surface(shape = RoundedCornerShape(50), color = Accent,
                modifier = Modifier.clickable {
                    Toast.makeText(ctx, "Ekspor menyusul di langkah berikutnya", Toast.LENGTH_SHORT).show()
                }) {
                Text("Ekspor", color = Color.Black, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
            }
        }

        // preview
        Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(0.dp)),
            contentAlignment = Alignment.Center) {
            AndroidView(
                factory = { PlayerView(it).apply { useController = false; this.player = player } },
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    when (vAnim) {
                        "Zoom In" -> { scaleX = 1f + 0.3f * vt; scaleY = 1f + 0.3f * vt }
                        "Zoom Out" -> { scaleX = 1.3f - 0.3f * vt; scaleY = 1.3f - 0.3f * vt }
                        "Denyut" -> { scaleX = 1f + 0.08f * vt; scaleY = 1f + 0.08f * vt }
                        "Goyang" -> translationX = (vt - 0.5f) * 50f
                        "Putar" -> rotationZ = (vt - 0.5f) * 12f
                        "Melayang" -> translationY = (vt - 0.5f) * 50f
                    }
                }
            )
            texts.forEachIndexed { i, item ->
                AnimText(
                    item,
                    Modifier
                        .offset { IntOffset(item.x.roundToInt(), item.y.roundToInt()) }
                        .border(if (i == sel) 1.dp else 0.dp, if (i == sel) Accent else Color.Transparent)
                        .pointerInput(i) {
                            detectDragGestures(onDragStart = { sel = i }) { change, drag ->
                                change.consume()
                                if (i < texts.size) texts[i] = texts[i].copy(x = texts[i].x + drag.x, y = texts[i].y + drag.y)
                            }
                        }
                        .clickable { sel = i }
                        .padding(6.dp)
                )
            }
        }

        // panel alat
        if (tool >= 0) {
            Column(Modifier.fillMaxWidth().background(Color(0xFF151518)).padding(vertical = 8.dp)) {
                when (tool) {
                    0 -> Column(Modifier.padding(horizontal = 16.dp)) { // potong
                        Text("Mulai", color = Color.White, fontSize = 12.sp)
                        Slider(value = start, onValueChange = { start = it.coerceAtMost(end - 300f) },
                            valueRange = 0f..duration)
                        Text("Akhir", color = Color.White, fontSize = 12.sp)
                        Slider(value = end, onValueChange = { end = it.coerceAtLeast(start + 300f) },
                            valueRange = 0f..duration)
                        Text("Kecepatan", color = Color.White, fontSize = 12.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf(0.25f, 0.5f, 1f, 1.5f, 2f, 3f)) { s ->
                                Chip("${s}x", speed == s) { speed = s }
                            }
                        }
                    }
                    1 -> LazyRow( // filter
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) { items(filterMap.keys.toList()) { f -> Chip(f, f == filter) { filter = f } } }
                    2 -> LazyRow( // animasi video
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) { items(videoAnims) { a -> Chip(a, a == vAnim) { vAnim = a } } }
                    3 -> Column(Modifier.padding(horizontal = 16.dp)) { // teks
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Chip("+ Teks", false) { input = ""; showDialog = true }
                            if (sel in texts.indices) {
                                Chip("Hapus", false) { texts.removeAt(sel); sel = -1 }
                            }
                        }
                        if (sel in texts.indices) {
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(textAnims) { a ->
                                    Chip(a, texts[sel].anim == a) { texts[sel] = texts[sel].copy(anim = a) }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                colors.forEach { c ->
                                    Box(Modifier.size(30.dp).clip(CircleShape).background(c)
                                        .border(if (texts[sel].color == c) 2.dp else 0.dp, Color.Gray, CircleShape)
                                        .clickable { texts[sel] = texts[sel].copy(color = c) })
                                }
                            }
                            Slider(value = texts[sel].size.toFloat(),
                                onValueChange = { texts[sel] = texts[sel].copy(size = it.toInt()) },
                                valueRange = 14f..64f)
                        } else {
                            Text("Tekan teks di video untuk mengubah, geser untuk memindah.",
                                color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                    4 -> Column(Modifier.padding(horizontal = 16.dp)) { // audio
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Chip("Pilih musik", false) { musicPicker.launch(arrayOf("audio/*")) }
                            Text(musicName, color = Color.Gray, fontSize = 12.sp, maxLines = 1)
                        }
                        Text("Volume musik", color = Color.White, fontSize = 12.sp)
                        Slider(value = musicVol, onValueChange = { musicVol = it }, valueRange = 0f..1f)
                        Text("Volume video asli", color = Color.White, fontSize = 12.sp)
                        Slider(value = videoVol, onValueChange = { videoVol = it }, valueRange = 0f..1f)
                    }
                    5 -> Column(Modifier.padding(horizontal = 16.dp)) { // rekam suara
                        Chip(if (recording) "Stop rekam" else "Mulai rekam", recording) {
                            if (recording) stopRec() else permLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                        }
                        Text("Volume suara rekaman", color = Color.White, fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp))
                        Slider(value = voiceVol, onValueChange = { voiceVol = it }, valueRange = 0f..1f)
                    }
                }
            }
        }

        // menu bawah
        val menu = listOf(
            "Potong" to Icons.Outlined.ContentCut, "Filter" to Icons.Outlined.AutoAwesome,
            "Animasi" to Icons.Outlined.Animation, "Teks" to Icons.Outlined.TextFields,
            "Audio" to Icons.Outlined.MusicNote, "Rekam" to Icons.Outlined.Mic
        )
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            menu.forEachIndexed { i, (n, ic) ->
                Column(Modifier.clickable { tool = if (tool == i) -1 else i },
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(ic, null, tint = if (tool == i) Accent else Color.White, modifier = Modifier.size(26.dp))
                    Text(n, color = if (tool == i) Accent else Color.White, fontSize = 11.sp)
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Tambah teks") },
            text = { TextField(value = input, onValueChange = { input = it }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    if (input.isNotBlank()) { texts.add(TextItem(input)); sel = texts.lastIndex }
                    showDialog = false
                }) { Text("Tambah") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Batal") } }
        )
    }
}
