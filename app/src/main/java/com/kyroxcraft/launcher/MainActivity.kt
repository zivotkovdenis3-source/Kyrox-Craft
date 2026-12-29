package com.kyroxcraft.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

private val Background = Color(0xFF09090C)
private val Panel = Color(0xFF151419)
private val Raspberry = Color(0xFF963653)
private val TextWhite = Color(0xFFF2EEF1)
private val Muted = Color(0xFF89838C)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KyroxLauncher()
        }
    }
}

@Composable
fun KyroxLauncher() {
    var selectedMenu by remember { mutableStateOf("Главная") }
    var selectedVersion by remember { mutableStateOf("1.20.1") }
    var expanded by remember { mutableStateOf(false) }

    val versions = remember { mutableStateListOf<String>() }
    var versionsLoading by remember { mutableStateOf(true) }
    var versionsError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            val loadedVersions = withContext(Dispatchers.IO) {
                val connection = URL(
                    "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"
                ).openConnection()

                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val json = connection.getInputStream()
                    .bufferedReader()
                    .use { it.readText() }

                val versionArray = JSONObject(json)
                    .getJSONArray("versions")

                buildList {
                    for (i in 0 until versionArray.length()) {
                        val version = versionArray.getJSONObject(i)
                        add(version.getString("id"))
                    }
                }
            }

            versions.clear()
            versions.addAll(loadedVersions)

            if (selectedVersion !in versions && versions.isNotEmpty()) {
                selectedVersion = versions.first()
            }

            versionsLoading = false
        } catch (e: Exception) {
            versionsError = "Не удалось загрузить версии"
            versionsLoading = false
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(18.dp)
    ) {
        Column(
            modifier = Modifier
                .width(190.dp)
                .fillMaxHeight()
                .background(Panel, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Text(
                "KYROX",
                color = TextWhite,
                fontSize = 25.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                "CRAFT LAUNCHER",
                color = Raspberry,
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(35.dp))

            listOf("Главная", "Версии", "Настройки", "Аккаунт").forEach { item ->
                val active = selectedMenu == item

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .background(
                            if (active) Color(0xFF30202A)
                            else Color.Transparent,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { selectedMenu = item }
                        .padding(13.dp)
                ) {
                    Text(
                        item,
                        color = if (active) TextWhite else Muted,
                        fontSize = 14.sp,
                        fontWeight = if (active) FontWeight.Bold
                        else FontWeight.Normal
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Text("KYROX CRAFT", color = Muted, fontSize = 10.sp)
            Text("EARLY BUILD", color = Raspberry, fontSize = 10.sp)
        }

        Spacer(Modifier.width(18.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Panel, RoundedCornerShape(18.dp))
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        selectedMenu.uppercase(),
                        color = TextWhite,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Твой Minecraft. Твои правила.",
                        color = Muted,
                        fontSize = 12.sp
                    )
                }

                Text(
                    "KYROX",
                    color = Raspberry,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(
                        Color(0xFF1B171D),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(22.dp)
            ) {
                Column(
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Text(
                        "MINECRAFT JAVA",
                        color = Raspberry,
                        fontSize = 12.sp,
                        letterSpacing = 2.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Добро пожаловать",
                        color = TextWhite,
                        fontSize = 29.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "В Kyrox Craft Launcher",
                        color = Muted,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(24.dp))

                    Text(
                        "ВЕРСИЯ ИГРЫ",
                        color = Muted,
                        fontSize = 10.sp
                    )

                    Spacer(Modifier.height(7.dp))

                    Box {
                        OutlinedButton(
                            onClick = { expanded = true },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = TextWhite
                            )
                        ) {
                            Text("Java $selectedVersion  ▼")
                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            when {
                                versionsLoading -> {
                                    DropdownMenuItem(
                                        text = { Text("Загрузка версий...") },
                                        onClick = {},
                                        enabled = false
                                    )
                                }

                                versionsError != null -> {
                                    DropdownMenuItem(
                                        text = { Text(versionsError!!) },
                                        onClick = {},
                                        enabled = false
                                    )
                                }

                                else -> {
                                    versions.forEach { version ->
                                        DropdownMenuItem(
                                            text = { Text(version) },
                                            onClick = {
                                                selectedVersion = version
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        when {
                            versionsLoading -> "Подключение к Mojang..."
                            versionsError != null -> versionsError!!
                            else -> "Доступно версий: ${versions.size}"
                        },
                        color = Muted,
                        fontSize = 10.sp
                    )

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = { },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Raspberry
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .width(190.dp)
                            .height(48.dp)
                    ) {
                        Text(
                            "ИГРАТЬ",
                            color = TextWhite,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "KYROX CRAFT  •  VERSION 0.1.0",
                color = Muted,
                fontSize = 10.sp
            )
        }
    }
}
