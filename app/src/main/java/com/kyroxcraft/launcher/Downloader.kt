package com.kyroxcraft.launcher

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.URL
import java.security.MessageDigest

@Composable
fun PlayButton(version: String, onStatus: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }

    Button(
        onClick = {
            if (!busy && version != "...") {
                busy = true
                val id = version
                scope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            downloadClient(context.filesDir, id, onStatus)
                        }
                        onStatus("$id скачана. Запуск пока не готов")
                    } catch (e: Exception) {
                        onStatus("Ошибка: ${e.message}")
                    } finally {
                        busy = false
                    }
                }
            }
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC2184B)),
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(if (busy) "ЗАГРУЗКА" else "СКАЧАТЬ", color = Color.White, fontWeight = FontWeight.Bold)
    }
}

private fun downloadClient(root: File, id: String, onStatus: (String) -> Unit) {
    onStatus("Подготовка $id...")
    val manifest = JSONObject(
        URL("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json").readText()
    ).getJSONArray("versions")

    val info = (0 until manifest.length())
        .map { manifest.getJSONObject(it) }
        .first { it.getString("id") == id }

    val client = JSONObject(URL(info.getString("url")).readText())
        .getJSONObject("downloads")
        .getJSONObject("client")

    val total = client.getLong("size")
    val sha1 = client.getString("sha1")
    val dir = File(root, "versions/$id").apply { mkdirs() }
    val target = File(dir, "$id.jar")
    if (target.exists() && hash(target) == sha1) return

    val part = File(dir, "$id.part")
    val connection = URL(client.getString("url")).openConnection()
    connection.connectTimeout = 15000
    connection.readTimeout = 15000

    connection.getInputStream().use { input ->
        part.outputStream().use { output ->
            val buffer = ByteArray(64 * 1024)
            var done = 0L
            var last = -1L
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                output.write(buffer, 0, count)
                done += count
                val percent = done * 100 / total
                if (percent != last) {
                    last = percent
                    onStatus("Скачивание $id: $percent%")
                }
            }
        }
    }

    check(hash(part) == sha1) { "файл повреждён, попробуй ещё раз" }
    check(part.renameTo(target)) { "не удалось сохранить файл" }
}

private fun hash(file: File): String {
    val digest = MessageDigest.getInstance("SHA-1")
    file.inputStream().use { input ->
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            digest.update(buffer, 0, count)
        }
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
}
