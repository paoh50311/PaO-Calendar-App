package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.calendar.PaOCalendarEngine
import com.example.model.DisplayLanguage
import com.example.model.HolidayCategory
import com.example.model.PaOLunarDate
import com.example.model.UserPreferences
import com.example.ui.theme.AuspiciousGreen
import com.example.ui.theme.InauspiciousCoral
import com.example.ui.theme.SabbathTeal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DayDetailPanel(
    selectedDate: LocalDate,
    lunarDate: PaOLunarDate,
    preferences: UserPreferences,
    modifier: Modifier = Modifier
) {
    val language = preferences.language
    val numerals = preferences.numeralStyle
    val gregorianLocale = if (language == DisplayLanguage.THAI) Locale("th", "TH") else Locale.ENGLISH
    val gregorianFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", gregorianLocale)

    val fullLunarText = PaOCalendarEngine.formatFullLunarDate(lunarDate, language, numerals)
    val weekdayText = PaOCalendarEngine.getWeekdayName(lunarDate.weekday, language)
    val sasanaStr = PaOCalendarEngine.formatDigits(lunarDate.sasanaYear, numerals)
    val myanmarStr = PaOCalendarEngine.formatDigits(lunarDate.myanmarYear, numerals)
    val monthEn = PaOCalendarEngine.getMonthNameEn(lunarDate.monthIndex, lunarDate.monthType, lunarDate.yearType)

    Sculpted3DCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("day_detail_card"),
        depth = 6.dp,
        elevation = 12.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MoonPhaseCanvas(
                    monthDay = lunarDate.monthDay,
                    monthLength = lunarDate.monthLength,
                    moonPhase = lunarDate.moonPhase,
                    size = 70.dp,
                    contentDescriptionText = fullLunarText
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Extruded3DText(
                        text = fullLunarText,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        depthDp = 1.4.dp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = when (language) {
                            DisplayLanguage.PAO_ONLY, DisplayLanguage.THAI -> weekdayText
                            else -> "$weekdayText • $monthEn"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = selectedDate.format(gregorianFormatter),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Raised 3D Era Pill Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, MaterialTheme.shapes.small)
                    .clip(MaterialTheme.shapes.small)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                        shape = MaterialTheme.shapes.small
                    )
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val eraLabel = when (language) {
                    DisplayLanguage.MYANMAR_BILINGUAL -> "သာသနာနှစ် $sasanaStr"
                    DisplayLanguage.THAI -> "พ.ศ. ${lunarDate.sasanaYear}"
                    DisplayLanguage.ENGLISH -> "Buddhist Era ${lunarDate.sasanaYear}"
                    DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "သာသနာႏနေင်ႏ $sasanaStr ဗာႏ"
                }
                val sakarajaLabel = when (language) {
                    DisplayLanguage.MYANMAR_BILINGUAL -> "မြန်မာနှစ် $myanmarStr"
                    DisplayLanguage.THAI -> "จ.ศ. ${lunarDate.myanmarYear}"
                    DisplayLanguage.ENGLISH -> "Myanmar Era ${lunarDate.myanmarYear}"
                    DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "ကောဇာႏနေင်ႏ $myanmarStr ဗာႏ"
                }
                Extruded3DText(
                    text = eraLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    depthDp = 0.9.dp,
                    fontWeight = FontWeight.SemiBold
                )
                Extruded3DText(
                    text = sakarajaLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    depthDp = 0.9.dp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Cultural & Public Holidays Section
            AnimatedVisibility(visible = lunarDate.holidays.isNotEmpty()) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    lunarDate.holidays.forEach { holiday ->
                        val isPaoCultural = holiday.category == HolidayCategory.PAO_CULTURAL
                        val bannerBrush = if (isPaoCultural) {
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        } else {
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.tertiaryContainer,
                                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
                                )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .shadow(4.dp, MaterialTheme.shapes.medium)
                                .clip(MaterialTheme.shapes.medium)
                                .background(bannerBrush)
                                .border(
                                    width = 1.dp,
                                    color = if (isPaoCultural) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                    } else {
                                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)
                                    },
                                    shape = MaterialTheme.shapes.medium
                                )
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Glossy3DIconBadge(
                                    icon = Icons.Rounded.Celebration,
                                    contentDescription = null,
                                    size = 34.dp,
                                    shape = RoundedCornerShape(10.dp),
                                    topColor = if (isPaoCultural) Color(0xFFD6543A) else Color(0xFF1F7A4D),
                                    bottomColor = if (isPaoCultural) Color(0xFF9C2E19) else Color(0xFF0E492C),
                                    lipColor = Color.Black.copy(alpha = 0.35f)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = holiday.localizedTitle(language),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = holiday.localizedDescription(language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (preferences.showAlmanacDetails) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (language) {
                                DisplayLanguage.PAO_ONLY -> "မွူးနီꩻအစီႏအစဉ်ႏတွမ်ႏ ရာႏသီႏချက်"
                                DisplayLanguage.PAO_BILINGUAL -> "မွူးနီꩻရာႏသီႏချက် • Traditional Almanac"
                                DisplayLanguage.MYANMAR_BILINGUAL -> "နေ့ရက်ပြက္ခဒိန်အချက်အလက် • Almanac"
                                DisplayLanguage.THAI -> "พยากรณ์ประจำวันและทิศพญานาค"
                                DisplayLanguage.ENGLISH -> "Traditional Almanac & Nagahle"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val (dirLocal, dirEn) = PaOCalendarEngine.getDragonDirectionLabel(lunarDate.dragonHeadDirection, language)
                        val dragonText = when (language) {
                            DisplayLanguage.PAO_ONLY -> "နဂါးကတူႏလှည့် : $dirLocal"
                            DisplayLanguage.PAO_BILINGUAL -> "နဂါးကတူႏ : $dirLocal ($dirEn)"
                            DisplayLanguage.MYANMAR_BILINGUAL -> "နဂါးခေါင်းလှည့် : $dirLocal ($dirEn)"
                            DisplayLanguage.THAI -> "พญานาคหันหัว : ทิศ$dirLocal"
                            DisplayLanguage.ENGLISH -> "Dragon Head : $dirEn"
                        }
                        Text(
                            text = dragonText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Nagahle3DCompass(
                        direction = lunarDate.dragonHeadDirection,
                        size = 44.dp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (lunarDate.isSabbath) {
                        AlmanacBadge3D(
                            icon = Icons.Rounded.SelfImprovement,
                            text = when (language) {
                                DisplayLanguage.MYANMAR_BILINGUAL -> "ဥပုသ်နေ့"
                                DisplayLanguage.THAI -> "วันพระ (อุโบสถ)"
                                DisplayLanguage.ENGLISH -> "Uposatha Sabbath"
                                DisplayLanguage.PAO_ONLY -> "ဥပုသ်နီꩻ"
                                DisplayLanguage.PAO_BILINGUAL -> "ဥပုသ်နီꩻ (Uposatha)"
                            },
                            containerColor = SabbathTeal.copy(alpha = 0.16f),
                            contentColor = SabbathTeal
                        )
                    } else if (lunarDate.isSabbathEve) {
                        AlmanacBadge3D(
                            icon = Icons.Rounded.SelfImprovement,
                            text = when (language) {
                                DisplayLanguage.MYANMAR_BILINGUAL -> "အဖိတ်နေ့"
                                DisplayLanguage.THAI -> "วันโกน (ก่อนวันพระ)"
                                DisplayLanguage.ENGLISH -> "Sabbath Eve"
                                DisplayLanguage.PAO_ONLY -> "အဖိတ်နီꩻ"
                                DisplayLanguage.PAO_BILINGUAL -> "အဖိတ်နီꩻ (Sabbath Eve)"
                            },
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }

                    if (lunarDate.isYatyaza) {
                        AlmanacBadge3D(
                            icon = Icons.Rounded.AutoAwesome,
                            text = when (language) {
                                DisplayLanguage.PAO_ONLY -> "ရက်ရာဇာ"
                                DisplayLanguage.MYANMAR_BILINGUAL -> "ရက်ရာဇာ (မင်္ဂလာနေ့)"
                                DisplayLanguage.THAI -> "วันธงชัย (ฤกษ์ดี)"
                                DisplayLanguage.ENGLISH -> "Yatyaza (Auspicious)"
                                DisplayLanguage.PAO_BILINGUAL -> "ရက်ရာဇာ (Auspicious)"
                            },
                            containerColor = AuspiciousGreen.copy(alpha = 0.16f),
                            contentColor = AuspiciousGreen
                        )
                    }

                    if (lunarDate.isPyathada) {
                        AlmanacBadge3D(
                            icon = Icons.Rounded.WarningAmber,
                            text = when (language) {
                                DisplayLanguage.PAO_ONLY -> "ပြဿဒါး"
                                DisplayLanguage.MYANMAR_BILINGUAL -> "ပြဿဒါး (သတိပြုရန်)"
                                DisplayLanguage.THAI -> "วันโลกาวินาศ (ระวัง)"
                                DisplayLanguage.ENGLISH -> "Pyathada (Caution)"
                                DisplayLanguage.PAO_BILINGUAL -> "ပြဿဒါး (Caution)"
                            },
                            containerColor = InauspiciousCoral.copy(alpha = 0.16f),
                            contentColor = InauspiciousCoral
                        )
                    }

                    if (lunarDate.isThamaphyu) {
                        AlmanacBadge3D(
                            icon = Icons.Rounded.AutoAwesome,
                            text = when (language) {
                                DisplayLanguage.THAI -> "วันสมโภช (ดี)"
                                DisplayLanguage.ENGLISH -> "Thamaphyu (Favorable)"
                                else -> "သမ္မာဖြူ"
                            },
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }

                    if (lunarDate.isAmYeikTaSote) {
                        AlmanacBadge3D(
                            icon = Icons.Rounded.AutoAwesome,
                            text = when (language) {
                                DisplayLanguage.THAI -> "วันอมฤตโชค"
                                DisplayLanguage.ENGLISH -> "AmYeikTaSote (Nectar)"
                                else -> "အမြိတ္တစုတ်"
                            },
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }

                    val mahabotePrefix = when (language) {
                        DisplayLanguage.THAI -> "มหาภูต"
                        DisplayLanguage.ENGLISH -> "Mahabote"
                        else -> "မဟာဘုတ်"
                    }
                    val mahaboteText = "$mahabotePrefix : ${PaOCalendarEngine.getMahaboteLabel(lunarDate.mahaboteIndex, language)}"
                    AlmanacBadge3D(
                        icon = null,
                        text = mahaboteText,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun AlmanacBadge3D(
    icon: ImageVector?,
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor,
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .border(1.dp, contentColor.copy(alpha = 0.32f), RoundedCornerShape(50))
                .padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Glossy3DIconBadge(
                    icon = icon,
                    contentDescription = null,
                    size = 20.dp,
                    iconSize = 12.dp,
                    shape = CircleShape,
                    topColor = contentColor,
                    bottomColor = contentColor.copy(alpha = 0.8f),
                    lipColor = Color.Black.copy(alpha = 0.25f),
                    depth = 1.2.dp
                )
                Spacer(modifier = Modifier.width(6.dp))
            } else {
                MiniGem3D(color = contentColor, size = 8.dp)
                Spacer(modifier = Modifier.width(6.dp))
            }
            Extruded3DText(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                depthDp = 0.8.dp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
