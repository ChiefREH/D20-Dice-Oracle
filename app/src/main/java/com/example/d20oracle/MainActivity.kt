
package com.example.d20oracle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DiceOracleApp()
        }
    }
}

data class OracleResult(
    val number: Int,
    val phrase: String
)

fun getOracleResult(number: Int): OracleResult {
    val phrase = when (number) {
        1 -> "Critical Fail"
        in 2..4 -> "No, and..."
        in 5..7 -> "No"
        in 8..10 -> "No, but..."
        in 11..13 -> "Yes, but..."
        in 14..16 -> "Yes"
        in 17..19 -> "Yes, and..."
        20 -> "Critical Hit"
        else -> "Unknown"
    }

    return OracleResult(number, phrase)
}

@Composable
fun DiceOracleApp() {
    val backgroundColor = Color(0xFF171923)
    val panelColor = Color(0xFF252A38)
    val accentColor = Color(0xFFD6B36A)
    val textColor = Color(0xFFF2F0E8)

    var currentResult by remember {
        mutableStateOf<OracleResult?>(null)
    }

    var history by remember {
        mutableStateOf(listOf<OracleResult>())
    }

    var showCredits by remember {
        mutableStateOf(false)
    }

    if (showCredits) {
        CreditsScreen(
            textColor = textColor,
            accentColor = accentColor,
            onBack = { showCredits = false }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "D20 ORACLE",
                    color = accentColor,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                // Enlarged clickable area for the CREDITS control
                Box(
                    modifier = Modifier
                        .clickable {
                            showCredits = true
                        }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "CREDITS",
                        color = accentColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "The Oracle Awaits",
                color = textColor,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Ask your question. Roll the die.",
                color = textColor.copy(alpha = 0.75f),
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(40.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = panelColor
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (currentResult == null) {
                        Text(
                            text = "Your fate awaits...",
                            color = textColor.copy(alpha = 0.7f),
                            fontSize = 18.sp
                        )
                    } else {
                        Text(
                            text = currentResult!!.number.toString(),
                            color = accentColor,
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = currentResult!!.phrase,
                            color = textColor,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    val roll = Random.nextInt(1, 21)
                    val result = getOracleResult(roll)

                    currentResult = result
                    history = (listOf(result) + history).take(5)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = backgroundColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "ROLL D20",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            if (history.isNotEmpty()) {
                Text(
                    text = "ROLL HISTORY",
                    color = accentColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = panelColor
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        history.forEach { result ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "D20: ${result.number}",
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = result.phrase,
                                    color = textColor
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "The dice have spoken.",
                color = textColor.copy(alpha = 0.5f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CreditsScreen(
    textColor: Color,
    accentColor: Color,
    onBack: () -> Unit
) {
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF171923))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "CREDITS",
            color = accentColor,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "D20 Oracle",
            color = textColor,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "v0.1",
            color = textColor.copy(alpha = 0.7f),
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Created by ChiefREH",
            color = textColor,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Built with AI tools",
            color = textColor.copy(alpha = 0.6f),
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "GitHub",
            color = accentColor,
            fontSize = 16.sp,
            modifier = Modifier.clickable {
                uriHandler.openUri("https://github.com/ChiefREH")
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "YouTube",
            color = accentColor,
            fontSize = 16.sp,
            modifier = Modifier.clickable {
                uriHandler.openUri("https://www.youtube.com/@ChiefREH")
            }
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "A simple dice-based oracle for tabletop adventures.",
            color = textColor.copy(alpha = 0.8f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "© 2026 ChiefREH",
            color = textColor.copy(alpha = 0.6f),
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = Color(0xFF171923)
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = "BACK",
                fontWeight = FontWeight.Bold
            )
        }
    }
}
