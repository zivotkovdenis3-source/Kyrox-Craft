package com.kyroxcraft.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
        } catch (e: Exception) {
            status = "Не удалось загрузить версии"
        }
    }

    Row(
        Modifier.fillMaxSize().background(Back).safeDrawingPadding().padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            Modifier.width(60.dp).fillMaxHeight()
                .background(Panel, RoundedCornerShape(16.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Text("KC", color = Crimson, fontSize = 20.sp, fontWeight = FontWeight.Black)
            listOf("▶", "☺", "▦", "⚙").forEachIndexed { i, icon ->
                Box(
                    Modifier.size(42.dp).clip(RoundedCornerShape(12.dp))
                        .background(if (menu == i) Crimson else Back)
                        .clickable { menu = i },
                    contentAlignment = Alignment.Center
                ) { Text(icon, color = Color.White, fontSize = 18.sp) }
            }
        }

        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.weight(2f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(
                    Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(Grey, Crimson, Back)))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            listOf("Minecraft $version", "Аккаунт", "Версии", "Настройки")[menu],
                            color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (menu == 0) status else "Этот раздел скоро появится",
                            color = Color.White, fontSize = 12.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { status = "Запуск игры ещё не готов" },
                            colors = ButtonDefaults.buttonColors(containerColor = Crimson),
                            shape = RoundedCornerShape(10.dp)
                        ) { Text("ИГРАТЬ", color = Color.White, fontWeight = FontWeight.Bold) }
                        Box {
                            Button(
                                onClick = { open = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Back),
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("$version ▼", color = Color.White) }
                            DropdownMenu(
                                expanded = open,
                                onDismissRequest = { open = false },
                                modifier = Modifier.heightIn(max = 220.dp)
                            ) {
                                versions.forEach { v ->
                                    DropdownMenuItem(
                                        text = { Text(v) },
                                        onClick = { version = v; open = false }
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    Modifier.width(150.dp).fillMaxHeight()
                        .background(Panel, RoundedCornerShape(16.dp)).padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        Modifier.size(56.dp).background(Grey, CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Text("K", color = Color.White, fontSize = 26.sp) }
                    Spacer(Modifier.height(8.dp))
                    Text("Игрок", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Вход не выполнен", color = Muted, fontSize = 11.sp)
                }
            }

            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NewsCard("Новости", "Первый дизайн Kyrox Craft", Modifier.weight(1f))
                NewsCard("Скоро", "Смена цвета и RGB", Modifier.weight(1f))
                NewsCard("Моды", "Раздел в разработке", Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun NewsCard(title: String, text: String, modifier: Modifier) {
    Column(
        modifier.fillMaxHeight().background(Panel, RoundedCornerShape(14.dp)).padding(12.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, color = Crimson, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(text, color = Muted, fontSize = 11.sp)
    }
}
