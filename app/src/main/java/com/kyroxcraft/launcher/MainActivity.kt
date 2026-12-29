package com.kyroxcraft.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

private val Back = Color(0xFF0B0B0D)
private val Panel = Color(0xFF17171B)
private val Grey = Color(0xFF3A3A41)
private val Crimson = Color(0xFFC2184B)
private val Muted = Color(0xFF9A969E)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme()) { Launcher() } }
    }
}

@Composable
fun Launcher() {
    var menu by remember { mutableStateOf(0) }
    var version by remember { mutableStateOf("...") }
    var versions by remember { mutableStateOf(listOf<String>()) }
    var open by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Загрузка версий...") }

    LaunchedEffect(Unit) {
        try {
            versions = withContext(Dispatchers.IO) {
                val text = URL("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json").readText()
                val array = JSONObject(text).getJSONArray("versions")
                (0 until array.length())
                    .map { array.getJSONObject(it) }
                    .filter { it.getString("type") == "release" }
                    .map { it.getString("id") }
            }
            version = versions.first()
            status = "Доступно версий: ${versions.size}"
