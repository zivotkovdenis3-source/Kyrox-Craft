package com.kyroxcraft.launcher

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

// Сюда вставь свой Application (client) ID из Azure
private const val CLIENT_ID = ""
private const val MS = "https://login.microsoftonline.com/consumers/oauth2/v2.0"

@Composable
fun AccountDialog(onClose: () -> Unit) {
    val prefs = LocalContext.current.getSharedPreferences("account", Context.MODE_PRIVATE)
    val scope = rememberCoroutineScope()
    val browser = LocalUriHandler.current
    val clipboard = LocalClipboardManager.current

    var owner by remember { mutableStateOf(prefs.getString("owner", "") ?: "") }
    var nick by remember { mutableStateOf(prefs.getString("nick", "") ?: "") }
    var status by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = { TextButton(onClick = onClose) { Text("Закрыть") } },
        title = { Text("Аккаунт") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(if (owner.isEmpty()) "Вход не выполнен" else "Microsoft: $owner")
                Button(
                    enabled = !busy,
                    onClick = {
                        if (CLIENT_ID.isEmpty()) {
                            status = "Сначала добавь Client ID в Account.kt"
                        } else {
                            busy = true
                            scope.launch {
                                try {
                                    val name = login { code, url ->
                                        clipboard.setText(AnnotatedString(code))
                                        status = "Код $code скопирован. Введи его в браузере"
                                        browser.openUri(url)
                                    }
                                    owner = name
                                    prefs.edit().putString("owner", name).apply()
                                    status = "Вход выполнен"
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    status = "Ошибка: ${e.message}"
                                } finally {
                                    busy = false
                                }
                            }
                        }
                    }
                ) { Text("Войти через Microsoft") }

                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = nick,
                    onValueChange = { new ->
                        nick = new.filter { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' || it == '_' }.take(16)
                        prefs.edit().putString("nick", nick).apply()
                    },
                    enabled = owner.isNotEmpty(),
                    singleLine = true,
                    label = { Text("Локальный ник (после входа)") }
                )
                Text(status)
            }
        }
    )
}

private suspend fun login(showCode: (String, String) -> Unit): String {
    val scopes = URLEncoder.encode("XboxLive.signin offline_access", "UTF-8")
    val start = io { request("$MS/devicecode", "client_id=$CLIENT_ID&scope=$scopes", false) }
    check(start.first == 200) { "Microsoft отклонил Client ID" }
    val device = start.second
    showCode(device.getString("user_code"), device.getString("verification_uri"))

    var wait = device.optLong("interval", 5)
    var msToken = ""
    val end = System.currentTimeMillis() + device.getLong("expires_in") * 1000
    while (msToken.isEmpty()) {
        check(System.currentTimeMillis() < end) { "Время кода вышло" }
        delay(wait * 1000)
        val result = try {
            io {
                request(
                    "$MS/token",
                    "grant_type=urn:ietf:params:oauth:grant-type:device_code" +
                        "&client_id=$CLIENT_ID&device_code=${device.getString("device_code")}",
                    false
                )
            }
        } catch (e: java.io.IOException) {
            continue
        }
        if (result.first == 200) {
            msToken = result.second.getString("access_token")
        } else {
            when (result.second.optString("error")) {
                "authorization_pending" -> {}
                "slow_down" -> wait += 5
                else -> error("Вход отменён или отклонён")
            }
        }
    }

    return io {
        val xbl = post(
            "https://user.auth.xboxlive.com/user/authenticate",
            JSONObject()
                .put("Properties", JSONObject()
                    .put("AuthMethod", "RPS")
                    .put("SiteName", "user.auth.xboxlive.com")
                    .put("RpsTicket", "d=$msToken"))
                .put("RelyingParty", "http://auth.xboxlive.com")
                .put("TokenType", "JWT"),
            "Xbox"
        )
        val xsts = post(
            "https://xsts.auth.xboxlive.com/xsts/authorize",
            JSONObject()
                .put("Properties", JSONObject()
                    .put("SandboxId", "RETAIL")
                    .put("UserTokens", JSONArray().put(xbl.getString("Token"))))
                .put("RelyingParty", "rp://api.minecraftservices.com/")
                .put("TokenType", "JWT"),
            "XSTS"
        )
        val hash = xsts.getJSONObject("DisplayClaims")
            .getJSONArray("xui").getJSONObject(0).getString("uhs")
        val mc = post(
            "https://api.minecraftservices.com/authentication/login_with_xbox",
            JSONObject().put("identityToken", "XBL3.0 x=$hash;${xsts.getString("Token")}"),
            "Minecraft"
        )
        val profile = request(
            "https://api.minecraftservices.com/minecraft/profile",
            null, false, mc.getString("access_token")
        )
        check(profile.first == 200) { "На аккаунте не найдена Minecraft Java" }
        profile.second.getString("name")
    }
}

private suspend fun <T> io(block: () -> T): T = withContext(Dispatchers.IO) { block() }

private fun post(url: String, body: JSONObject, step: String): JSONObject {
    val result = request(url, body.toString(), true)
    check(result.first == 200) { "$step: отказ ${result.first}" }
    return result.second
}

private fun request(
    url: String, body: String?, json: Boolean, token: String? = null
): Pair<Int, JSONObject> {
    val c = URL(url).openConnection() as HttpURLConnection
    c.connectTimeout = 15000
    c.readTimeout = 15000
    c.setRequestProperty("Accept", "application/json")
    if (token != null) c.setRequestProperty("Authorization", "Bearer $token")
    if (body != null) {
        c.doOutput = true
        c.setRequestProperty(
            "Content-Type",
            if (json) "application/json" else "application/x-www-form-urlencoded"
        )
        c.outputStream.use { it.write(body.toByteArray()) }
    }
    val code = c.responseCode
    val stream = if (code < 400) c.inputStream else c.errorStream
    val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
    return code to (if (text.startsWith("{")) JSONObject(text) else JSONObject())
}
