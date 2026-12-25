@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.healthcaremobile.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Vaccines
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.healthcaremobile.data.SlotDto
import com.example.healthcaremobile.ui.theme.CardBorder
import com.example.healthcaremobile.ui.theme.DangerBg
import com.example.healthcaremobile.ui.theme.DangerRed
import com.example.healthcaremobile.ui.theme.DangerText
import com.example.healthcaremobile.ui.theme.EmeraldBright
import com.example.healthcaremobile.ui.theme.EmeraldDark
import com.example.healthcaremobile.ui.theme.EmeraldPrimary
import com.example.healthcaremobile.ui.theme.InkPrimary
import com.example.healthcaremobile.ui.theme.InkSecondary
import com.example.healthcaremobile.ui.theme.InkTertiary
import com.example.healthcaremobile.ui.theme.MintContainer
import com.example.healthcaremobile.ui.theme.MintHighlight
import com.example.healthcaremobile.ui.theme.RatingGold
import com.example.healthcaremobile.ui.theme.ScreenBackground
import com.example.healthcaremobile.ui.theme.ShimmerBase
import com.example.healthcaremobile.ui.theme.ShimmerHighlight
import com.example.healthcaremobile.ui.theme.SoftMint
import com.example.healthcaremobile.ui.theme.StatusCancelledBg
import com.example.healthcaremobile.ui.theme.StatusCancelledText
import com.example.healthcaremobile.ui.theme.StatusConfirmedBg
import com.example.healthcaremobile.ui.theme.StatusConfirmedText
import com.example.healthcaremobile.ui.theme.StatusDoneBg
import com.example.healthcaremobile.ui.theme.StatusDoneText
import com.example.healthcaremobile.ui.theme.StatusPendingBg
import com.example.healthcaremobile.ui.theme.StatusPendingText
import com.example.healthcaremobile.ui.theme.TabularTimeChip
import com.example.healthcaremobile.ui.theme.TabularTimeLarge
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val LOCALE_ID: Locale = Locale.forLanguageTag("id-ID")

// ============================================================
// Top Bar, Buttons & Inputs
// ============================================================

@Composable
fun AppTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    containerColor: Color = ScreenBackground,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, CardBorder, CircleShape),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = InkPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = containerColor),
    )
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = EmeraldPrimary,
            contentColor = Color.White,
            disabledContainerColor = EmeraldPrimary.copy(alpha = 0.35f),
            disabledContentColor = Color.White.copy(alpha = 0.85f),
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = Color.White,
            )
            Spacer(Modifier.width(10.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    hint: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        isError = error != null,
        leadingIcon = leadingIcon,
        supportingText = {
            if (error != null) {
                Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            } else if (hint != null) {
                Text(hint, color = InkSecondary, style = MaterialTheme.typography.bodySmall)
            }
        },
        trailingIcon = trailing,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        singleLine = singleLine,
        minLines = minLines,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EmeraldPrimary,
            unfocusedBorderColor = CardBorder,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedLabelColor = EmeraldPrimary,
            unfocusedLabelColor = InkSecondary,
            cursorColor = EmeraldPrimary,
        ),
    )
}

// ============================================================
// Cards & Avatars
// ============================================================

@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    borderColor: Color = CardBorder,
    containerColor: Color = Color.White,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CardDefaults.cardColors(containerColor = containerColor)
    val shape = RoundedCornerShape(20.dp)
    val border = BorderStroke(1.dp, borderColor)
    val inner: @Composable ColumnScope.() -> Unit = {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            colors = colors,
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            content = inner,
        )
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            colors = colors,
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            content = inner,
        )
    }
}

@Composable
fun InitialsAvatar(
    name: String,
    size: Dp = 52.dp,
    backgroundColor: Color = SoftMint,
    contentColor: Color = EmeraldDark,
    showVerifiedBadge: Boolean = false,
) {
    val initials = name
        .replace(Regex("^(drg?\\.?\\s*)", RegexOption.IGNORE_CASE), "")
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "HC" }

    Box(modifier = Modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(backgroundColor, MintContainer.copy(alpha = 0.85f))
                    )
                )
                .border(1.5.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = (size.value * 0.34f).sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = contentColor,
            )
        }
        if (showVerifiedBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size.value * 0.34f).dp.coerceAtLeast(16.dp))
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(1.5.dp)
                    .clip(CircleShape)
                    .background(EmeraldPrimary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.Verified,
                    contentDescription = "Terverifikasi",
                    tint = Color.White,
                    modifier = Modifier.size((size.value * 0.22f).dp.coerceAtLeast(10.dp)),
                )
            }
        }
    }
}

fun polyclinicIcon(name: String): ImageVector {
    val lower = name.lowercase()
    return when {
        "gigi" in lower -> Icons.Rounded.Mood
        "jantung" in lower || "kardio" in lower -> Icons.Rounded.Favorite
        "anak" in lower || "pediatr" in lower -> Icons.Rounded.Vaccines
        "kulit" in lower || "dermat" in lower -> Icons.Rounded.Healing
        "saraf" in lower || "neuro" in lower || "jiwa" in lower -> Icons.Rounded.Psychology
        "dalam" in lower -> Icons.Rounded.Medication
        "umum" in lower -> Icons.Rounded.MedicalServices
        else -> Icons.Rounded.LocalHospital
    }
}

@Composable
fun SpecialtyIconTile(
    label: String,
    icon: ImageVector,
    selected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) EmeraldPrimary else SoftMint,
        label = "specialtyBg",
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) Color.White else EmeraldPrimary,
        label = "specialtyTint",
    )
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(26.dp))
        }
        Text(
            text = label.removePrefix("Poli "),
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) EmeraldDark else InkPrimary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ============================================================
// Status Badge (Soft pill with high-contrast label)
// ============================================================

@Composable
fun AppointmentStatusBadge(
    status: String,
    modifier: Modifier = Modifier,
) {
    val (bg, fg, icon) = when (status) {
        "Menunggu" -> Triple(StatusPendingBg, StatusPendingText, Icons.Rounded.Schedule)
        "Dikonfirmasi" -> Triple(StatusConfirmedBg, StatusConfirmedText, Icons.Rounded.CheckCircle)
        "Selesai" -> Triple(StatusDoneBg, StatusDoneText, Icons.Rounded.CheckCircle)
        "Dibatalkan" -> Triple(StatusCancelledBg, StatusCancelledText, Icons.Rounded.Close)
        else -> Triple(SoftMint, InkSecondary, Icons.Outlined.Schedule)
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
            Text(
                text = status,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = fg,
            )
        }
    }
}

// Alias agar seluruh referensi lama tetap kompatibel
@Composable
fun StatusChip(status: String) = AppointmentStatusBadge(status = status)

// ============================================================
// DoctorCard (Sesuai gambar referensi)
// ============================================================

@Composable
fun DoctorCard(
    name: String,
    specialization: String,
    polyclinic: String,
    experienceYears: Int = 5,
    actionLabel: String = "Buat Janji",
    onAction: () -> Unit,
    onCardClick: (() -> Unit)? = null,
    selected: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val borderColor = if (selected) EmeraldPrimary else CardBorder
    val containerColor = if (selected) MintHighlight else Color.White

    Surface(
        onClick = onCardClick ?: onAction,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            InitialsAvatar(name = name, size = 58.dp, showVerifiedBadge = true)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$specialization · $polyclinic",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Star,
                            contentDescription = null,
                            tint = RatingGold,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "4.8",
                            style = TabularTimeChip,
                            color = InkPrimary,
                        )
                    }
                    Text("•", color = InkTertiary, style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "$experienceYears thn praktik",
                        style = TabularTimeChip.copy(fontWeight = FontWeight.Medium),
                        color = InkSecondary,
                    )
                }
            }
            Surface(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                color = EmeraldPrimary,
            ) {
                Text(
                    text = actionLabel,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
            }
        }
    }
}

// ============================================================
// DateStripPicker (Horizontal 7-14 day calendar strip)
// ============================================================

@Composable
fun DateStripPicker(
    dates: List<String>,
    selectedDate: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
    ) {
        items(dates, key = { it }) { iso ->
            val parsed = runCatching { LocalDate.parse(iso.take(10)) }.getOrNull()
            val dayLabel = parsed?.format(DateTimeFormatter.ofPattern("EEE", LOCALE_ID))?.take(3) ?: iso
            val dateNum = parsed?.dayOfMonth?.toString() ?: iso.takeLast(2)
            val isSelected = iso == selectedDate

            val bgColor by animateColorAsState(if (isSelected) EmeraldPrimary else Color.White, label = "dateBg")
            val textColor by animateColorAsState(if (isSelected) Color.White else InkPrimary, label = "dateText")
            val subTextColor by animateColorAsState(if (isSelected) Color.White.copy(alpha = 0.85f) else InkSecondary, label = "dateSub")

            Surface(
                onClick = { onDateSelected(iso) },
                shape = RoundedCornerShape(16.dp),
                color = bgColor,
                border = BorderStroke(1.dp, if (isSelected) EmeraldPrimary else CardBorder),
                modifier = Modifier.width(56.dp),
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = dateNum,
                        style = TabularTimeLarge,
                        color = textColor,
                    )
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = subTextColor,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

// ============================================================
// TimeOfDaySelector (Segmented chips: Pagi / Siang / Sore)
// ============================================================

enum class TimePeriod(val label: String) {
    PAGI("Pagi"),
    SIANG("Siang"),
    SORE("Sore"),
}

fun filterSlotsByPeriod(slots: List<SlotDto>, period: TimePeriod): List<SlotDto> =
    slots.filter { slot ->
        val hour = slot.jamMulai.take(2).toIntOrNull() ?: 0
        when (period) {
            TimePeriod.PAGI -> hour < 12
            TimePeriod.SIANG -> hour in 12..14
            TimePeriod.SORE -> hour >= 15
        }
    }

@Composable
fun TimeOfDaySelector(
    selected: TimePeriod,
    onSelect: (TimePeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(SoftMint)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TimePeriod.entries.forEach { period ->
            val isSelected = period == selected
            val bgColor by animateColorAsState(if (isSelected) EmeraldPrimary else Color.Transparent, label = "periodBg")
            val textColor by animateColorAsState(if (isSelected) Color.White else InkSecondary, label = "periodText")
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(bgColor)
                    .clickable { onSelect(period) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = period.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = textColor,
                )
            }
        }
    }
}

// ============================================================
// TimeSlotGrid (4-column selectable/disabled slot grid)
// ============================================================

@Composable
fun TimeSlotGrid(
    slots: List<SlotDto>,
    selectedSlot: SlotDto?,
    onSlotSelected: (SlotDto) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 4,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        slots.chunked(columns).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { slot ->
                    val isSelected = selectedSlot?.jamMulai == slot.jamMulai
                    val enabled = slot.tersedia
                    val bgColor by animateColorAsState(
                        when {
                            isSelected -> EmeraldPrimary
                            enabled -> Color.White
                            else -> Color(0xFFF0F3F2)
                        },
                        label = "slotBg",
                    )
                    val borderColor = when {
                        isSelected -> EmeraldPrimary
                        enabled -> CardBorder
                        else -> Color.Transparent
                    }
                    val textColor = when {
                        isSelected -> Color.White
                        enabled -> InkPrimary
                        else -> InkTertiary
                    }
                    Surface(
                        onClick = { if (enabled) onSlotSelected(slot) },
                        enabled = enabled,
                        shape = RoundedCornerShape(14.dp),
                        color = bgColor,
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = slot.jamMulai.take(5),
                                style = TabularTimeChip.copy(
                                    textDecoration = if (!enabled) TextDecoration.LineThrough else TextDecoration.None,
                                ),
                                color = textColor,
                                maxLines = 1,
                            )
                        }
                    }
                }
                repeat(columns - row.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

// ============================================================
// Shimmer Loading Placeholders
// ============================================================

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(12.dp),
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translate by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerOffset",
    )
    val brush = Brush.linearGradient(
        colors = listOf(ShimmerBase, ShimmerHighlight, ShimmerBase),
        start = Offset(translate, 0f),
        end = Offset(translate + 300f, 150f),
    )
    Box(modifier = modifier.clip(shape).background(brush))
}

@Composable
fun DoctorCardShimmer(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ShimmerBox(modifier = Modifier.size(58.dp), shape = RoundedCornerShape(50))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.7f).height(16.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.5f).height(12.dp))
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.35f).height(10.dp))
            }
            ShimmerBox(modifier = Modifier.width(76.dp).height(34.dp), shape = RoundedCornerShape(12.dp))
        }
    }
}

@Composable
fun AppointmentCardShimmer(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ShimmerBox(modifier = Modifier.size(48.dp), shape = RoundedCornerShape(50))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ShimmerBox(modifier = Modifier.fillMaxWidth(0.6f).height(15.dp))
                    ShimmerBox(modifier = Modifier.fillMaxWidth(0.45f).height(12.dp))
                }
                ShimmerBox(modifier = Modifier.width(82.dp).height(26.dp), shape = RoundedCornerShape(50))
            }
            ShimmerBox(modifier = Modifier.fillMaxWidth().height(34.dp), shape = RoundedCornerShape(12.dp))
        }
    }
}

// ============================================================
// Empty, Error & Offline States
// ============================================================

@Composable
fun EmptyState(
    title: String,
    message: String,
    icon: ImageVector = Icons.Outlined.EventAvailable,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(SoftMint),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(34.dp))
        }
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, color = InkPrimary)
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(4.dp))
            Surface(
                onClick = onAction,
                shape = RoundedCornerShape(14.dp),
                color = EmeraldPrimary,
            ) {
                Text(
                    actionLabel,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
fun ErrorBanner(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val isOffline = message.contains("server", ignoreCase = true) ||
        message.contains("koneksi", ignoreCase = true) ||
        message.contains("internet", ignoreCase = true)
    Surface(
        color = DangerBg,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.25f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (isOffline) {
                Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = DangerRed, modifier = Modifier.size(20.dp))
            }
            Text(
                message,
                modifier = Modifier.weight(1f),
                color = DangerText,
                style = MaterialTheme.typography.bodyMedium,
            )
            if (onRetry != null) {
                TextButton(onClick = onRetry) {
                    Text("Coba lagi", color = DangerRed, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ============================================================
// Custom Bottom Navigation Bar (dengan tombol aksi tengah hijau)
// ============================================================

data class NavTabItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

@Composable
fun PatientBottomNavBar(
    selectedTab: Int,
    items: List<NavTabItem>, // 4 tab reguler: [0, 1] kiri, [2, 3] kanan
    onTabSelected: (Int) -> Unit,
    onCenterAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = Color.White,
        shadowElevation = 10.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            items.take(2).forEachIndexed { idx, item ->
                BottomTabButton(
                    item = item,
                    selected = selectedTab == idx,
                    onClick = { onTabSelected(idx) },
                    modifier = Modifier.weight(1f),
                )
            }
            // Tombol aksi tengah menonjol (rounded square/circle hijau seperti gambar referensi)
            Box(
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .size(54.dp)
                    .shadow(8.dp, RoundedCornerShape(18.dp), ambientColor = EmeraldPrimary.copy(alpha = 0.4f), spotColor = EmeraldPrimary.copy(alpha = 0.45f))
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(EmeraldPrimary, EmeraldBright)))
                    .clickable(onClick = onCenterAction),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = "Buat Janji Temu",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }
            items.drop(2).take(2).forEachIndexed { offset, item ->
                val idx = offset + 2
                BottomTabButton(
                    item = item,
                    selected = selectedTab == idx,
                    onClick = { onTabSelected(idx) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BottomTabButton(
    item: NavTabItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint by animateColorAsState(if (selected) EmeraldPrimary else InkTertiary, label = "tabTint")
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (selected) SoftMint else Color.Transparent)
                .padding(horizontal = 14.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                contentDescription = item.label,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = tint,
            maxLines = 1,
        )
    }
}

// ============================================================
// Misc Shared Helpers
// ============================================================

@Composable
fun LabeledText(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = InkSecondary)
        Text(value, style = MaterialTheme.typography.bodyLarge, color = InkPrimary)
    }
}

@Composable
fun CenteredLoading() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = EmeraldPrimary)
    }
}

@Composable
fun InlineLoading() {
    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.size(28.dp), color = EmeraldPrimary)
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = true,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        containerColor = Color.White,
        title = { Text(title, style = MaterialTheme.typography.titleLarge, color = InkPrimary) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium, color = InkSecondary) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    confirmLabel,
                    color = if (destructive) DangerRed else EmeraldPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = InkSecondary)
            }
        },
    )
}

@Composable
fun OnResume(onResume: () -> Unit) {
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) onResume()
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
}

@Composable
fun SafetyNote(modifier: Modifier = Modifier) {
    Text(
        "Informasi di aplikasi ini tidak menggantikan konsultasi atau pemeriksaan langsung oleh tenaga medis.",
        style = MaterialTheme.typography.bodySmall,
        color = InkTertiary,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp),
    )
}

fun isAktif(status: String): Boolean = status == "Menunggu" || status == "Dikonfirmasi"

fun formatTanggal(iso: String): String = runCatching {
    LocalDate.parse(iso.take(10)).format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", LOCALE_ID))
}.getOrDefault(iso)

fun formatTanggalPendek(iso: String): String = runCatching {
    LocalDate.parse(iso.take(10)).format(DateTimeFormatter.ofPattern("d MMM yyyy", LOCALE_ID))
}.getOrDefault(iso)

fun formatUkuran(bytes: Long): String = when {
    bytes >= 1_048_576 -> "%.1f MB".format(bytes / 1_048_576.0)
    bytes >= 1024 -> "${bytes / 1024} KB"
    else -> "$bytes B"
}
