package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccentPreset
import com.example.data.model.ClockBackgroundPreset
import com.example.data.model.ClockFontOption
import com.example.data.model.ClockStyle
import com.example.data.model.ClockTextColorPreset
import com.example.data.model.StandBySettings
import com.example.ui.theme.DockBorder
import com.example.ui.theme.DockSurfaceElevated
import com.example.ui.theme.DockTextPrimary
import com.example.ui.theme.DockTextSecondary
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily

@Composable
fun ClockCustomizationSection(
    settings: StandBySettings,
    accent: Color,
    onSelectClockStyle: (ClockStyle) -> Unit,
    onSelectClockFont: (ClockFontOption) -> Unit,
    onSelectClockTextColor: (ClockTextColorPreset) -> Unit,
    onSelectClockBackground: (ClockBackgroundPreset) -> Unit,
    onSelectAccentPreset: (AccentPreset) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onToggleShowSeconds: (Boolean) -> Unit
) {
    SectionCard(
        title = "Clock Face & Styling",
        icon = Icons.Rounded.Schedule,
        accent = accent
    ) {
        // 1. 7 Clock Faces
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(ClockStyle.entries) { style ->
                val selected = settings.clockStyle == style
                ClockStyleOptionCard(
                    title = style.displayName,
                    subtitle = style.subtitle,
                    selected = selected,
                    accent = accent,
                    onClick = { onSelectClockStyle(style) },
                    testTag = "clock_style_${style.name.lowercase()}"
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // 2. Clock Typography / Font Picker
        SectionSubheader("Clock Font")
        Spacer(Modifier.height(6.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(ClockFontOption.entries) { fontOpt ->
                val selected = settings.clockFont == fontOpt
                FilterChip(
                    selected = selected,
                    onClick = { onSelectClockFont(fontOpt) },
                    label = {
                        Text(
                            text = fontOpt.displayName,
                            fontFamily = fontOpt.fontFamily ?: SpaceGroteskFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.22f),
                        selectedLabelColor = accent
                    ),
                    modifier = Modifier.testTag("clock_font_${fontOpt.name.lowercase()}")
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // 3. Clock Digit Color
        SectionSubheader("Digit Color")
        Spacer(Modifier.height(6.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(ClockTextColorPreset.entries) { textColor ->
                val selected = settings.clockTextColor == textColor
                val swatchColor = textColor.color ?: accent
                LabeledSwatchChip(
                    label = textColor.displayName,
                    swatchColor = swatchColor,
                    selected = selected,
                    borderAccent = accent,
                    onClick = { onSelectClockTextColor(textColor) },
                    testTag = "clock_digit_${textColor.name.lowercase()}"
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // 4. Clock Background Color
        SectionSubheader("Clock Background")
        Spacer(Modifier.height(6.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(ClockBackgroundPreset.entries) { bgPreset ->
                val selected = settings.clockBackground == bgPreset
                LabeledSwatchChip(
                    label = bgPreset.displayName,
                    swatchColor = bgPreset.surfaceColor,
                    selected = selected,
                    borderAccent = accent,
                    onClick = { onSelectClockBackground(bgPreset) },
                    testTag = "clock_bg_${bgPreset.name.lowercase()}"
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // 5. Accent Glow Color
        SectionSubheader("Accent Glow")
        Spacer(Modifier.height(6.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(AccentPreset.entries) { preset ->
                val selected = settings.accentPreset == preset
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onSelectAccentPreset(preset) }
                        .testTag("accent_${preset.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (selected) 34.dp else 28.dp)
                            .clip(CircleShape)
                            .background(preset.color)
                            .border(
                                width = if (selected) 2.5.dp else 0.dp,
                                color = if (selected) DockTextPrimary else Color.Transparent,
                                shape = CircleShape
                            )
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = DockBorder.copy(alpha = 0.6f))

        SettingsSwitchRow(
            title = "24-Hour Clock",
            subtitle = "Display hours from 00 to 23",
            checked = settings.use24HourClock,
            onCheckedChange = onToggle24Hour,
            accent = accent,
            testTag = "use_24h_switch"
        )
        SettingsSwitchRow(
            title = "Show Seconds",
            subtitle = "Live seconds counter or sweep hand",
            checked = settings.showSeconds,
            onCheckedChange = onToggleShowSeconds,
            accent = accent,
            testTag = "show_seconds_switch"
        )
    }
}

@Composable
private fun SectionSubheader(text: String) {
    Text(
        text = text,
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        color = DockTextSecondary
    )
}

@Composable
private fun LabeledSwatchChip(
    label: String,
    swatchColor: Color,
    selected: Boolean,
    borderAccent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) borderAccent.copy(alpha = 0.16f) else DockSurfaceElevated)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) borderAccent else DockBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(swatchColor)
                .border(1.dp, DockTextPrimary.copy(alpha = 0.35f), CircleShape)
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = label,
            fontFamily = PlusJakartaSansFamily,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 12.sp,
            color = if (selected) borderAccent else DockTextPrimary
        )
    }
}

@Composable
private fun ClockStyleOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        modifier = Modifier
            .width(156.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) accent.copy(alpha = 0.14f) else DockSurfaceElevated)
            .border(
                1.5.dp,
                if (selected) accent else DockBorder,
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(12.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = null,
                tint = if (selected) accent else DockTextSecondary,
                modifier = Modifier.size(16.dp)
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = if (selected) accent else DockTextPrimary,
            maxLines = 1
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            fontFamily = PlusJakartaSansFamily,
            fontSize = 11.sp,
            color = DockTextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
