package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserRole
import com.example.ui.theme.HighDensityBg
import com.example.ui.theme.HighDensityDark
import com.example.ui.theme.HighDensityBorder
import com.example.ui.theme.HighDensityMetricBlue
import com.example.ui.theme.HighDensityMetricBlueText
import com.example.ui.theme.HighDensityMetricGreen
import com.example.ui.theme.HighDensityMetricGreenText
import com.example.ui.theme.HighDensityMetricPink
import com.example.ui.theme.HighDensityMetricPinkText
import com.example.ui.theme.HighDensityMetricRed
import com.example.ui.theme.HighDensityMetricRedText
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySecondaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensitySurfaceElevated
import com.example.ui.theme.HighDensityTextDark
import com.example.ui.theme.HighDensityTextMuted
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800

val AvatarThemeColors = listOf(
    Pair(Color(0xFF1E3A8A), Color(0xFF93C5FD)),
    Pair(Color(0xFF7C2D12), Color(0xFFFDBA74)),
    Pair(Color(0xFF581C87), Color(0xFFD8B4FE)),
    Pair(Color(0xFF14532D), Color(0xFF86EFAC)),
    Pair(Color(0xFF881337), Color(0xFFFDA4AF)),
    Pair(Color(0xFF312E81), Color(0xFFA5B4FC))
)

@Composable
fun SikapTopAppBar(
    title: String,
    subtitle: String? = null,
    userRole: UserRole? = null,
    onBack: (() -> Unit)? = null,
    onLogout: (() -> Unit)? = null,
    onSyncClick: (() -> Unit)? = null,
    isSyncing: Boolean = false,
    headerTabs: @Composable (() -> Unit)? = null
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, HighDensityBorder, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)),
        color = HighDensitySurface,
        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Back Button & Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .size(36.dp)
                                .testTag("top_bar_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali",
                                tint = HighDensityTextDark
                            )
                        }
                    }

                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = HighDensityTextDark,
                                fontSize = 19.sp,
                                letterSpacing = (-0.5).sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = HighDensityTextMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }

                // Actions area (Sync chip, Role Badge, Avatar, Logout)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onSyncClick != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = HighDensitySurfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder),
                            modifier = Modifier
                                .clickable { onSyncClick() }
                                .testTag("sync_chip_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(HighDensityMetricGreenText)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isSyncing) "Syncing..." else "Sheets",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = HighDensityTextDark,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    )
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = if (isSyncing) Icons.Default.Sync else Icons.Default.CloudDone,
                                    contentDescription = "Status Sinkronisasi",
                                    tint = if (isSyncing) HighDensityPrimary else HighDensityMetricGreenText,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }

                    // Role indicator badge (Design theme badge style)
                    if (userRole != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = when (userRole) {
                                UserRole.ADMIN -> HighDensityPrimaryContainer
                                UserRole.GURU -> HighDensitySecondaryContainer
                                UserRole.SISWA -> HighDensityMetricGreen
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (userRole) {
                                                UserRole.ADMIN -> HighDensityPrimary.copy(alpha = pulseAlpha)
                                                UserRole.GURU -> HighDensityDark.copy(alpha = pulseAlpha)
                                                UserRole.SISWA -> HighDensityMetricGreenText.copy(alpha = pulseAlpha)
                                            }
                                        )
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = userRole.name,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = when (userRole) {
                                            UserRole.ADMIN -> HighDensityDark
                                            UserRole.GURU -> HighDensityDark
                                            UserRole.SISWA -> HighDensityMetricGreenText
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.5.sp
                                    )
                                )
                            }
                        }
                    }

                    // Circular Avatar with border
                    val roleInitials = when (userRole) {
                        UserRole.ADMIN -> "AD"
                        UserRole.GURU -> "GU"
                        UserRole.SISWA -> "SW"
                        null -> "SK"
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(HighDensityPrimary)
                            .border(2.dp, HighDensitySurface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = roleInitials,
                            color = HighDensityBg,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }

                    if (onLogout != null) {
                        IconButton(
                            onClick = onLogout,
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("logout_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Keluar Akun",
                                tint = HighDensityTextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Optional sub-header tabs
            if (headerTabs != null) {
                Spacer(modifier = Modifier.height(10.dp))
                headerTabs()
            }
        }
    }
}

@Composable
fun HighDensityPill(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) HighDensityPrimary else HighDensitySurface,
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, HighDensityBorder),
        modifier = modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) HighDensityBg else HighDensityTextMuted,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (isSelected) HighDensityBg else HighDensityTextMuted,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            )
        }
    }
}

@Composable
fun HighDensityMetricCard(
    title: String,
    value: String,
    subtitle: String? = null,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Card(
        modifier = modifier.height(108.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = contentColor.copy(alpha = 0.75f),
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp
                    )
                )
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = contentColor,
                        fontSize = 26.sp,
                        letterSpacing = (-0.5).sp
                    )
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = contentColor.copy(alpha = 0.85f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun StudentAvatar(name: String, modifier: Modifier = Modifier, size: Int = 40) {
    val initial = name.trim().take(2).uppercase().ifEmpty { "S" }
    val colorIndex = Math.abs(name.hashCode()) % AvatarThemeColors.size
    val (bgColor, textColor) = AvatarThemeColors[colorIndex]

    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape((size * 0.35).dp))
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = (size * 0.34).sp
        )
    }
}

@Composable
fun PointChip(points: Int, modifier: Modifier = Modifier) {
    val isPositive = points >= 0
    val bgColor = if (isPositive) HighDensityMetricGreen else HighDensityMetricRed
    val textColor = if (isPositive) HighDensityMetricGreenText else HighDensityMetricRedText
    val text = if (points > 0) "+$points Poin" else "$points Poin"

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = HighDensitySurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, HighDensityBorder, RoundedCornerShape(20.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = HighDensityTextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = HighDensityTextDark,
                        fontSize = 20.sp
                    )
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = color,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

