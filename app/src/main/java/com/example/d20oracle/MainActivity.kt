
package com.example.d20oracle

import android.app.Activity
import android.content.Context
import android.os.Build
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsControllerCompat
import kotlin.random.Random

// --------------------------------------------------
// MAIN ACTIVITY
// --------------------------------------------------

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DiceOracleApp()
        }
    }
}

// --------------------------------------------------
// ORACLE RESULT
// --------------------------------------------------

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

// --------------------------------------------------
// THEME DEFINITIONS
// --------------------------------------------------

data class OracleTheme(
    val id: String,
    val name: String,
    val description: String,
    val background: Color,
    val panel: Color,
    val accent: Color,
    val button: Color,
    val buttonText: Color,
    val primaryText: Color,
    val panelText: Color = primaryText,
    val secondaryText: Color,
    val linkColor: Color
)

val oracleThemes = listOf(

    // 1. MIDNIGHT DARK

    OracleTheme(
        id = "midnight_dark",
        name = "Midnight Dark",
        description = "Oxblood",
        background = Color(0xFF090A0D),
        panel = Color(0xFF191B22),
        accent = Color(0xFF330000),
        button = Color(0xFF330000),
        buttonText = Color(0xFFF2F0E8),
        primaryText = Color(0xFFF2F0E8),
        secondaryText = Color(0xFF92949D),
        linkColor = Color(0xFFC08080)
    ),

    // 2. LIGHT

    OracleTheme(
        id = "light",
        name = "Light",
        description = "Warm Neutral",
        background = Color(0xFFF4F1E8),
        panel = Color(0xFFFFFFFF),
        accent = Color(0xFF806022),
        button = Color(0xFF806022),
        buttonText = Color(0xFFFFFFFF),
        primaryText = Color(0xFF292929),
        secondaryText = Color(0xFF686868),
        linkColor = Color(0xFF806022)
    ),

    // 3. ART DECO

    OracleTheme(
        id = "art_deco",
        name = "Art Deco",
        description = "Emerald & Champagne",
        background = Color(0xFF101D1B),
        panel = Color(0xFF193B35),
        accent = Color(0xFFD9C18B),
        button = Color(0xFFD9C18B),
        buttonText = Color(0xFF101D1B),
        primaryText = Color(0xFFF2EBDD),
        secondaryText = Color(0xFFA9B9A9),
        linkColor = Color(0xFFD9C18B)
    ),

    // 4. NAVY & GOLD

    OracleTheme(
        id = "navy_gold",
        name = "Navy & Gold",
        description = "Midnight Navy",
        background = Color(0xFF080F20),
        panel = Color(0xFF142440),
        accent = Color(0xFFD6B45C),
        button = Color(0xFFD6B45C),
        buttonText = Color(0xFF080F20),
        primaryText = Color(0xFFF1EBDD),
        secondaryText = Color(0xFFAAB9D0),
        linkColor = Color(0xFFD6B45C)
    ),

    // 5. INDEPENDENCE

    OracleTheme(
        id = "independence",
        name = "Independence",
        description = "Red, White & Blue",
        background = Color(0xFF172D55),
        panel = Color(0xFFFFFFFF),
        accent = Color(0xFFB22234),
        button = Color(0xFFB22234),
        buttonText = Color(0xFFFFFFFF),
        primaryText = Color(0xFFFFFFFF),
        panelText = Color(0xFF172D55),
        secondaryText = Color(0xFFC6D4E9),
        linkColor = Color(0xFFB22234)
    ),

    // 6. HALLOWEEN

    OracleTheme(
        id = "halloween",
        name = "Halloween",
        description = "Black Cat",
        background = Color(0xFF08090B),
        panel = Color(0xFF191919),
        accent = Color(0xFFF4D35E),
        button = Color(0xFFE87518),
        buttonText = Color(0xFF08090B),
        primaryText = Color(0xFFF2EBDD),
        secondaryText = Color(0xFFA9A9A9),
        linkColor = Color(0xFFF4D35E)
    )
)

// --------------------------------------------------
// MAIN APPLICATION
// --------------------------------------------------

@Composable
fun DiceOracleApp() {

    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as? Activity

    val preferences = remember {
        context.getSharedPreferences(
            "D20OracleSettings",
            Context.MODE_PRIVATE
        )
    }

    // Navy & Gold is the first-launch default.

    var selectedThemeId by remember {
        mutableStateOf(
            preferences.getString(
                "selected_theme",
                "navy_gold"
            ) ?: "navy_gold"
        )
    }

    val currentTheme = oracleThemes.firstOrNull {
        it.id == selectedThemeId
    } ?: oracleThemes[3]

    // Update the Android system navigation bar to match the theme.

    SideEffect {
        activity?.window?.let { window ->

            window.navigationBarColor =
                currentTheme.background.toArgb()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }

            WindowInsetsControllerCompat(
                window,
                window.decorView
            ).isAppearanceLightNavigationBars =
                currentTheme.id == "light"
        }
    }

    var currentResult by remember {
        mutableStateOf<OracleResult?>(null)
    }

    var history by remember {
        mutableStateOf(listOf<OracleResult>())
    }

    var showCredits by remember {
        mutableStateOf(false)
    }

    var showSettings by remember {
        mutableStateOf(false)
    }

    // Save the selected theme.

    fun selectTheme(themeId: String) {
        selectedThemeId = themeId

        preferences.edit()
            .putString("selected_theme", themeId)
            .apply()
    }

    when {
        showCredits -> {
            CreditsScreen(
                theme = currentTheme,
                onBack = {
                    showCredits = false
                }
            )
        }

        showSettings -> {
            SettingsScreen(
                currentTheme = currentTheme,
                onThemeSelected = { themeId ->
                    selectTheme(themeId)
                },
                onBack = {
                    showSettings = false
                }
            )
        }

        else -> {
            MainScreen(
                theme = currentTheme,
                currentResult = currentResult,
                history = history,
                onRoll = {
                    val roll = Random.nextInt(1, 21)
                    val result = getOracleResult(roll)

                    currentResult = result
                    history = (listOf(result) + history).take(5)
                },
                onSettings = {
                    showSettings = true
                },
                onCredits = {
                    showCredits = true
                }
            )
        }
    }
}

// --------------------------------------------------
// MAIN SCREEN
// --------------------------------------------------

@Composable
fun MainScreen(
    theme: OracleTheme,
    currentResult: OracleResult?,
    history: List<OracleResult>,
    onRoll: () -> Unit,
    onSettings: () -> Unit,
    onCredits: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Header

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "D20 ORACLE",
                color = theme.accent.takeUnless {
                    theme.id == "midnight_dark"
                } ?: theme.primaryText,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                TextButton(
                    onClick = onSettings,
                    contentPadding = PaddingValues(
                        horizontal = 8.dp,
                        vertical = 8.dp
                    )
                ) {
                    Text(
                        text = "SETTINGS",
                        color = theme.linkColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                TextButton(
                    onClick = onCredits,
                    contentPadding = PaddingValues(
                        horizontal = 8.dp,
                        vertical = 8.dp
                    )
                ) {
                    Text(
                        text = "CREDITS",
                        color = theme.linkColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "The Oracle Awaits",
            color = theme.primaryText,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Ask your question.",
            color = theme.secondaryText,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Result card

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = theme.panel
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
                        color = theme.panelText.copy(alpha = 0.7f),
                        fontSize = 18.sp
                    )

                } else {

                    Text(
                        text = currentResult.number.toString(),
                        color = theme.accent.takeUnless {
                            theme.id == "midnight_dark"
                        } ?: theme.primaryText,
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = currentResult.phrase,
                        color = theme.panelText,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Roll button

        Button(
            onClick = onRoll,
            colors = ButtonDefaults.buttonColors(
                containerColor = theme.button,
                contentColor = theme.buttonText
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

        // Roll history

        if (history.isNotEmpty()) {

            Text(
                text = "ROLL HISTORY",
                color = theme.accent.takeUnless {
                    theme.id == "midnight_dark"
                } ?: theme.primaryText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = theme.panel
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
                                text = "${result.number}",
                                color = theme.linkColor,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = result.phrase,
                                color = theme.panelText
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Alea Iacta Est",
            color = theme.secondaryText.copy(alpha = 0.7f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}

// --------------------------------------------------
// SETTINGS SCREEN
// --------------------------------------------------

@Composable
fun SettingsScreen(
    currentTheme: OracleTheme,
    onThemeSelected: (String) -> Unit,
    onBack: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(currentTheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {

        Text(
            text = "SETTINGS",
            color = currentTheme.primaryText,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Choose your appearance",
            color = currentTheme.secondaryText,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "THEMES",
            color = currentTheme.linkColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        oracleThemes.forEach { theme ->

            val isSelected = currentTheme.id == theme.id

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable {
                        onThemeSelected(theme.id)
                    },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = theme.panel
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = theme.name,
                            color = theme.panelText,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = theme.description,
                            color = theme.panelText.copy(alpha = 0.7f),
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Small palette preview

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {

                            listOf(
                                theme.background,
                                theme.panel,
                                theme.accent,
                                theme.button
                            ).forEach { color ->

                                Box(
                                    modifier = Modifier
                                        .size(width = 30.dp, height = 18.dp)
                                        .background(
                                            color = color,
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                )
                            }
                        }
                    }

                    RadioButton(
                        selected = isSelected,
                        onClick = {
                            onThemeSelected(theme.id)
                        },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = theme.accent.takeUnless {
                                theme.id == "midnight_dark"
                            } ?: theme.primaryText
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(
                containerColor = currentTheme.button,
                contentColor = currentTheme.buttonText
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {

            Text(
                text = "BACK",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// --------------------------------------------------
// CREDITS SCREEN
// --------------------------------------------------

@Composable
fun CreditsScreen(
    theme: OracleTheme,
    onBack: () -> Unit
) {

    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "CREDITS",
            color = theme.linkColor,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "D20 Oracle",
            color = theme.primaryText,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "v0.2",
            color = theme.secondaryText,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Created by ChiefREH",
            color = theme.primaryText,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Built with AI tools",
            color = theme.secondaryText,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "GitHub",
            color = theme.linkColor,
            fontSize = 16.sp,
            modifier = Modifier.clickable {
                uriHandler.openUri("https://github.com/ChiefREH")
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "YouTube",
            color = theme.linkColor,
            fontSize = 16.sp,
            modifier = Modifier.clickable {
                uriHandler.openUri("https://www.youtube.com/@ChiefREH")
            }
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "A simple dice-based oracle for tabletop adventures.",
            color = theme.secondaryText,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "© 2026 ChiefREH",
            color = theme.secondaryText,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(
                containerColor = theme.button,
                contentColor = theme.buttonText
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
