
package com.kyroxcraft.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF090711)
private val Purple = Color(0xFF9B5CFF)
private val Panel = Color(0xFF171322)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KyroxApp()
        }
    }
}

@Composable
fun KyroxApp() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(35.dp))

            Text(
                "KYROX",
                color = Purple,
                fontSize = 36.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                "CRAFT",
                color = Color.White,
                fontSize = 19.sp,
                letterSpacing = 8.sp
            )

            Spacer(Modifier.height(45.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                ),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(22.dp)) {
                    Text(
                        "MINECRAFT JAVA",
                        color = Color.LightGray,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Ready to play?",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(25.dp))

                    Button(
                        onClick = {},
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Purple
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("LAUNCH GAME")
                    }
                }
            }

            Spacer(Modifier.height(25.dp))

            Text(
                "GAME VERSIONS",
                color = Purple,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(15.dp))

            Text(
                "No versions installed",
                color = Color.Gray
            )

            Spacer(Modifier.weight(1f))

            Text(
                "KYROX CRAFT • VERSION 1.0",
                color = Color.DarkGray,
                fontSize = 11.sp
            )
        }
    }
}
