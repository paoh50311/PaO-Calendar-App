package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.DisplayLanguage
import com.example.ui.theme.FullMoonGold
import kotlin.math.cos
import kotlin.math.sin

/**
 * Material 3 Radio-button dialog matching Screenshot 1 ("Calendar Language").
 */
@Composable
fun CalendarLanguageRadioDialog(
    currentLanguage: DisplayLanguage,
    onSelectLanguage: (DisplayLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val supportedCalendarLanguages = listOf(
        DisplayLanguage.ENGLISH to "English",
        DisplayLanguage.MYANMAR_BILINGUAL to "Myanmar (မြန်မာ)",
        DisplayLanguage.PAO_ONLY to "Pa'O (ပအိုဝ်ႏ)",
        DisplayLanguage.MON to "Mon (မွန်)",
        DisplayLanguage.SHAN to "Shan (ရှမ်း)",
        DisplayLanguage.KAREN to "Sgaw Karen (ကရင်)",
        DisplayLanguage.THAI to "Thai (ภาษาไทย)"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Calendar Language",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                supportedCalendarLanguages.forEach { (lang, label) ->
                    val isSelected = when (lang) {
                        DisplayLanguage.PAO_ONLY -> currentLanguage == DisplayLanguage.PAO_ONLY || currentLanguage == DisplayLanguage.PAO_BILINGUAL
                        else -> currentLanguage == lang
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSelectLanguage(lang)
                                onDismiss()
                            }
                            .padding(vertical = 10.dp, horizontal = 6.dp)
                            .testTag("dialog_lang_${lang.name}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = {
                                onSelectLanguage(lang)
                                onDismiss()
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = Color(0xFF1E88E5),
                                unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) Color(0xFF1E88E5) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dialog_calendar_lang_cancel")
            ) {
                Text(
                    text = "CANCEL",
                    color = Color(0xFFB39DDB),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(20.dp)
    )
}

/**
 * Beautiful full-style language selector modal matching Screenshot 2 ("Choose your preferred language").
 */
@Composable
fun ChooseLanguageModal(
    currentLanguage: DisplayLanguage,
    onSelectLanguage: (DisplayLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val languages = listOf(
        DisplayLanguage.ENGLISH to "English Language",
        DisplayLanguage.PAO_ONLY to "ပအိုဝ်းဘာသာ (Pa'O)",
        DisplayLanguage.MYANMAR_BILINGUAL to "မြန်မာဘာသာ (Myanmar)",
        DisplayLanguage.MON to "မွန်ဘာသာ (Mon)",
        DisplayLanguage.SHAN to "ရှမ်းဘာသာ (Shan)",
        DisplayLanguage.KAREN to "ကရင်ဘာသာ (Sgaw Karen)",
        DisplayLanguage.THAI to "ภาษาไทย (Thai)"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF10131A)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("close_choose_language_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // App Calendar Icon 3D
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 10.dp,
                    modifier = Modifier.size(80.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFECEFF1))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(16.dp)
                                    .background(Color(0xFFC62828))
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "၁၀၀",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFE65100)
                            )
                            Text(
                                text = "ပြက္ခဒိန်",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF455A64)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Pa'O Calendar",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Choose your preferred language",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(28.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    languages.forEach { (lang, label) ->
                        val isSelected = when (lang) {
                            DisplayLanguage.PAO_ONLY -> currentLanguage == DisplayLanguage.PAO_ONLY || currentLanguage == DisplayLanguage.PAO_BILINGUAL
                            else -> currentLanguage == lang
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) Color(0xFF1E2838) else Color(0xFF161B24),
                            shadowElevation = if (isSelected) 8.dp else 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isSelected) 1.5.dp else 0.8.dp,
                                    color = if (isSelected) Color(0xFF1E88E5) else Color.White.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    onSelectLanguage(lang)
                                    onDismiss()
                                }
                                .testTag("choose_lang_card_${lang.name}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EthnicFlagIcon(
                                    language = lang,
                                    size = 46.dp
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = Color(0xFF1E88E5),
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.4f),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}

/**
 * Draws high quality, authentic ethnic and national flag emblems for Myanmar, Pa'O, Mon, Shan, Karen, and English.
 */
@Composable
fun EthnicFlagIcon(
    language: DisplayLanguage,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        shadowElevation = 4.dp,
        modifier = modifier
            .size(size)
            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            .clip(CircleShape)
    ) {
        when (language) {
            DisplayLanguage.ENGLISH -> UkFlagCanvas()
            DisplayLanguage.MYANMAR_BILINGUAL -> MyanmarFlagCanvas()
            DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> PaoFlagCanvas()
            DisplayLanguage.MON -> MonFlagCanvas()
            DisplayLanguage.SHAN -> ShanFlagCanvas()
            DisplayLanguage.KAREN -> KarenFlagCanvas()
            DisplayLanguage.THAI -> ThaiFlagCanvas()
        }
    }
}

@Composable
private fun UkFlagCanvas() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Deep blue background
        drawRect(Color(0xFF012169))

        // White diagonals
        drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = w * 0.2f)
        drawLine(Color.White, Offset(0f, h), Offset(w, 0f), strokeWidth = w * 0.2f)

        // Red diagonals
        drawLine(Color(0xFFC8102E), Offset(0f, 0f), Offset(w, h), strokeWidth = w * 0.08f)
        drawLine(Color(0xFFC8102E), Offset(0f, h), Offset(w, 0f), strokeWidth = w * 0.08f)

        // White cross
        drawRect(Color.White, topLeft = Offset(w * 0.38f, 0f), size = Size(w * 0.24f, h))
        drawRect(Color.White, topLeft = Offset(0f, h * 0.38f), size = Size(w, h * 0.24f))

        // Red cross
        drawRect(Color(0xFFC8102E), topLeft = Offset(w * 0.43f, 0f), size = Size(w * 0.14f, h))
        drawRect(Color(0xFFC8102E), topLeft = Offset(0f, h * 0.43f), size = Size(w, h * 0.14f))
    }
}

@Composable
private fun MyanmarFlagCanvas() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val stripeH = h / 3f

        // Yellow, Green, Red stripes
        drawRect(Color(0xFFFECB00), topLeft = Offset(0f, 0f), size = Size(w, stripeH))
        drawRect(Color(0xFF34B233), topLeft = Offset(0f, stripeH), size = Size(w, stripeH))
        drawRect(Color(0xFFEA2839), topLeft = Offset(0f, stripeH * 2), size = Size(w, stripeH))

        // Central White 5-pointed Star
        drawFivePointedStar(center = Offset(w / 2f, h / 2f), radius = w * 0.30f, color = Color.White)
    }
}

@Composable
private fun PaoFlagCanvas() {
    Image(
        painter = painterResource(id = R.drawable.ic_pao_flag_icon),
        contentDescription = "Pa'O Flag",
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun MonFlagCanvas() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Mon Red background
        drawRect(Color(0xFFC8102E))

        // Central Golden Hamsa / Swan silhouette
        val cx = w / 2f
        val cy = h / 2f
        val bodyR = w * 0.24f

        drawCircle(color = Color(0xFFFFD100), radius = bodyR, center = Offset(cx, cy))
        drawCircle(color = Color(0xFFC8102E), radius = bodyR * 0.45f, center = Offset(cx + bodyR * 0.2f, cy - bodyR * 0.2f))

        // Swan neck/head
        drawCircle(color = Color(0xFFFFD100), radius = bodyR * 0.45f, center = Offset(cx - bodyR * 0.45f, cy - bodyR * 0.35f))
        // Crown/crest
        drawCircle(color = Color(0xFFFFD100), radius = bodyR * 0.2f, center = Offset(cx - bodyR * 0.55f, cy - bodyR * 0.65f))
    }
}

@Composable
private fun ShanFlagCanvas() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val stripeH = h / 3f

        // Yellow, Green, Red horizontal stripes
        drawRect(Color(0xFFFFD100), topLeft = Offset(0f, 0f), size = Size(w, stripeH))
        drawRect(Color(0xFF007A3D), topLeft = Offset(0f, stripeH), size = Size(w, stripeH))
        drawRect(Color(0xFFC8102E), topLeft = Offset(0f, stripeH * 2), size = Size(w, stripeH))

        // Central White Full Moon Circle
        drawCircle(color = Color.White, radius = w * 0.24f, center = Offset(w / 2f, h / 2f))
    }
}

@Composable
private fun KarenFlagCanvas() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val stripeH = h / 3f

        // Red, White, Blue horizontal stripes
        drawRect(Color(0xFFDA291C), topLeft = Offset(0f, 0f), size = Size(w, stripeH))
        drawRect(Color.White, topLeft = Offset(0f, stripeH), size = Size(w, stripeH))
        drawRect(Color(0xFF002F6C), topLeft = Offset(0f, stripeH * 2), size = Size(w, stripeH))

        // Top-left canton with rising sun & drum symbol
        val cantonW = w * 0.45f
        val cantonH = stripeH
        drawRect(Color(0xFFDA291C), topLeft = Offset(0f, 0f), size = Size(cantonW, cantonH))

        // Sun with rays and frog drum circle in canton
        drawCircle(color = Color(0xFFFFD100), radius = cantonH * 0.35f, center = Offset(cantonW * 0.5f, cantonH * 0.5f))
        drawCircle(color = Color.White, radius = cantonH * 0.20f, center = Offset(cantonW * 0.5f, cantonH * 0.5f))
    }
}

@Composable
private fun ThaiFlagCanvas() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        val stripeH1 = h * 0.166f
        val stripeH2 = h * 0.166f
        val stripeCenter = h * 0.334f

        drawRect(Color(0xFFA51931), topLeft = Offset(0f, 0f), size = Size(w, stripeH1))
        drawRect(Color.White, topLeft = Offset(0f, stripeH1), size = Size(w, stripeH2))
        drawRect(Color(0xFF2D2A4A), topLeft = Offset(0f, stripeH1 + stripeH2), size = Size(w, stripeCenter))
        drawRect(Color.White, topLeft = Offset(0f, stripeH1 + stripeH2 + stripeCenter), size = Size(w, stripeH2))
        drawRect(Color(0xFFA51931), topLeft = Offset(0f, stripeH1 * 2 + stripeH2 + stripeCenter), size = Size(w, stripeH1))
    }
}

private fun DrawScope.drawFivePointedStar(center: Offset, radius: Float, color: Color) {
    val path = Path()
    val innerRadius = radius * 0.382f
    for (i in 0 until 10) {
        val angle = Math.toRadians((i * 36.0) - 90.0)
        val r = if (i % 2 == 0) radius else innerRadius
        val x = (center.x + r * cos(angle)).toFloat()
        val y = (center.y + r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}
