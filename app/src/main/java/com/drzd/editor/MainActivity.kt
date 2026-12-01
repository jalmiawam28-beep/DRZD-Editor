package com.drzd.editor

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

val Bg = Color(0xFF0E0E10)
val Card = Color(0xFF1C1C20)
val Accent = Color(0xFF00E5FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) { HomeScreen() }
        }
    }
}

@Composable
fun HomeScreen() {
    var tab by remember { mutableIntStateOf(0) }
    var videoUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) videoUri = uri }

    val current = videoUri
    if (current != null) {
        EditorScreen(current) { videoUri = null }
    } else {
        Scaffold(
            containerColor = Bg,
            bottomBar = { BottomBar(tab) { tab = it } }
        ) { pad ->
            Column(
                Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState())
            ) {
                Header()
                Row(
                    Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BigButton("Video baru", Icons.Outlined.Add, Modifier.weight(1f)) {
                        picker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    }
                    BigButton("Edit foto", Icons.Outlined.Image, Modifier.weight(1f)) { }
                }
                Text(
                    "Proyek", color = Color.White, fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(listOf("Proyek 1", "Proyek 2", "Proyek 3")) {
                        Box(
                            Modifier.size(84.dp).clip(RoundedCornerShape(12.dp)).background(Card),
                            contentAlignment = Alignment.BottomStart
                        ) { Text(it, color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(6.dp)) }
                    }
                }
                ToolGrid()
            }
        }
    }
}

@Composable
fun Header() {
    Box(
        Modifier.fillMaxWidth().height(220.dp)
            .background(Brush.verticalGradient(listOf(Color(0xFF1E5F8C), Bg)))
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(50), color = Color(0x55000000)) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Diamond, null, tint = Accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Standar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(Color(0x55000000)),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Outlined.Search, null, tint = Color.White) }
        }
        Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
            Text("DRZD Editor", color = Color.White.copy(alpha = .8f), fontSize = 14.sp)
            Text(
                "Edit video lebih mudah", color = Color.White, fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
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
fun ToolGrid() {
    val tools = listOf(
        "AutoCut" to Icons.Outlined.PlayCircle,
        "Retouch" to Icons.Outlined.Face,
        "Pembuat AI" to Icons.Outlined.AutoAwesome,
        "Alat foto" to Icons.Outlined.Image,
        "Ambil gambar\ndan rekam" to Icons.Outlined.CameraAlt,
        "Sempurnakan\notomatis" to Icons.Outlined.AutoFixHigh
    )
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        tools.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { (name, icon) ->
                    Column(
                        Modifier.weight(1f).clickable { },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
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
        "Edit" to Icons.Outlined.ContentCut,
        "Template" to Icons.Outlined.ViewCarousel,
        "Lab AI" to Icons.Outlined.Hub,
        "Pustaka" to Icons.Outlined.Folder,
        "Saya" to Icons.Outlined.Person
    )
    NavigationBar(containerColor = Bg) {
        items.forEachIndexed { i, (label, icon) ->
            NavigationBarItem(
                selected = selected == i,
                onClick = { onSelect(i) },
                icon = { Icon(icon, null) },
                label = { Text(label, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = Color.White,
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
            )
        }
    }
}

@Composable
fun EditorScreen(uri: Uri, onBack: () -> Unit) {
    val context = LocalContext.current
    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(Unit) { onDispose { player.release() } }

    Column(Modifier.fillMaxSize().background(Bg)) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.Close, null, tint = Color.White,
                modifier = Modifier.size(28.dp).clickable { onBack() }
            )
            Spacer(Modifier.weight(1f))
            Surface(shape = RoundedCornerShape(50), color = Accent) {
                Text(
                    "Ekspor", color = Color.Black, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
        AndroidView(
            factory = { PlayerView(it).apply { this.player = player } },
            modifier = Modifier.fillMaxWidth().weight(1f)
        )
        Row(
            Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf(
                "Potong" to Icons.Outlined.ContentCut,
                "Filter" to Icons.Outlined.AutoAwesome,
                "Teks" to Icons.Outlined.TextFields,
                "Audio" to Icons.Outlined.MusicNote
            ).forEach { (n, ic) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(ic, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    Text(n, color = Color.White, fontSize = 11.sp)
                }
            }
        }
    }
}
