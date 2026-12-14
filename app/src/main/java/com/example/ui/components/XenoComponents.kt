package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonStop
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.LavenderBorder
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SilverText
import com.example.ui.theme.SlateSecondary
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.viewmodel.ToastMessage

@Composable
fun XenoCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    backgroundColor: Color = CardSurface,
    borderColor: Color = CardBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun XenoCardBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    backgroundColor: Color = CardSurface,
    borderColor: Color = CardBorder,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Box(content = content)
    }
}

@Composable
fun CrownEmblem(
    modifier: Modifier = Modifier,
    tint: Color = LavenderAccent
) {
    Canvas(modifier = modifier.size(44.dp, 30.dp)) {
        val w = size.width
        val h = size.height

        val path = Path().apply {
            moveTo(w * 0.16f, h * 0.78f)
            lineTo(w * 0.08f, h * 0.28f)
            lineTo(w * 0.34f, h * 0.56f)
            lineTo(w * 0.50f, h * 0.16f)
            lineTo(w * 0.66f, h * 0.56f)
            lineTo(w * 0.92f, h * 0.28f)
            lineTo(w * 0.84f, h * 0.78f)
            close()
        }

        drawPath(
            path = path,
            color = tint,
            style = Stroke(
                width = 2.4.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        drawLine(
            color = tint,
            start = Offset(w * 0.18f, h * 0.92f),
            end = Offset(w * 0.82f, h * 0.92f),
            strokeWidth = 2.4.dp.toPx(),
            cap = StrokeCap.Round
        )

        val dotRadius = 2.4.dp.toPx()
        drawCircle(color = SilverText, radius = dotRadius, center = Offset(w * 0.08f, h * 0.20f))
        drawCircle(color = SilverText, radius = dotRadius * 1.15f, center = Offset(w * 0.50f, h * 0.08f))
        drawCircle(color = SilverText, radius = dotRadius, center = Offset(w * 0.92f, h * 0.20f))
    }
}

@Composable
fun XenoBrandTitle(
    fontSize: TextUnit = 26.sp,
    modifier: Modifier = Modifier
) {
    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = SilverText,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
            ) {
                append("XENO ")
            }
            withStyle(
                SpanStyle(
                    color = LavenderAccent,
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 0.8.sp
                )
            ) {
                append("MODZZ")
            }
        },
        fontSize = fontSize,
        modifier = modifier
    )
}

@Composable
fun ChibiSpeechBubble(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                color = SilverText,
                fontWeight = FontWeight.Medium,
                lineHeight = 14.sp
            ),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun XenoToastCard(
    toast: ToastMessage,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (toast.isError) CrimsonBorder else CardBorder
    val iconBg = if (toast.isError) CrimsonContainer else LavenderContainer
    val iconTint = if (toast.isError) CrimsonStop else LavenderAccent

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("custom_toast_card"),
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(iconBg)
                    .border(1.dp, if (toast.isError) CrimsonBorder else LavenderBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (toast.isError) Icons.Rounded.ErrorOutline else Icons.Rounded.Check,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = toast.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = SilverText,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = toast.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = SlateSecondary)
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_toast_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_close_toast),
                    tint = SlateSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun MiniCharacterFloatingOverlayCard(
    currentRound: Int,
    totalRounds: String,
    formattedTime: String,
    progress: Float,
    isRunning: Boolean,
    onClose: () -> Unit,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onCardClick)
            .testTag("mini_character_overlay"),
        shape = RoundedCornerShape(16.dp),
        color = CardSurface.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, CardBorder),
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.img_chibi_grind),
                contentDescription = stringResource(R.string.cd_chibi_companion),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 76.dp, height = 56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianBg)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianBg,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Text(
                        text = if (isRunning) "Grinding... ♡" else "Standby... ♡",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SilverText,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Round $currentRound / $totalRounds",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SilverText,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = "•",
                        color = SlateSecondary,
                        fontSize = 11.sp
                    )
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = SilverText
                        )
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = LavenderAccent,
                    trackColor = CardBorder
                )
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("close_mini_overlay_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_close_overlay),
                    tint = SlateSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

fun avatarDrawableForIndex(index: Int): Int {
    return when (index.mod(5)) {
        0 -> R.drawable.img_avatar_1
        1 -> R.drawable.img_avatar_2
        2 -> R.drawable.img_avatar_3
        3 -> R.drawable.img_avatar_4
        else -> R.drawable.img_avatar_5
    }
}
