package com.example.ui.components

import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.Pin
import com.example.ui.theme.PinRed
import java.io.File

@Composable
fun PinHornLogo(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    badgeColor: Color = PinRed,
    pinLetterColor: Color = Color.White
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.56f
        val radius = w * 0.36f

        // Left devil horn
        val leftHorn = Path().apply {
            moveTo(cx - radius * 0.78f, cy - radius * 0.45f)
            cubicTo(
                cx - radius * 1.10f, cy - radius * 1.15f,
                cx - radius * 0.85f, cy - radius * 1.55f,
                cx - radius * 0.60f, cy - radius * 1.52f
            )
            cubicTo(
                cx - radius * 0.65f, cy - radius * 1.15f,
                cx - radius * 0.50f, cy - radius * 0.88f,
                cx - radius * 0.36f, cy - radius * 0.82f
            )
            close()
        }
        drawPath(leftHorn, color = badgeColor, style = Fill)

        // Right devil horn
        val rightHorn = Path().apply {
            moveTo(cx + radius * 0.78f, cy - radius * 0.45f)
            cubicTo(
                cx + radius * 1.10f, cy - radius * 1.15f,
                cx + radius * 0.85f, cy - radius * 1.55f,
                cx + radius * 0.60f, cy - radius * 1.52f
            )
            cubicTo(
                cx + radius * 0.65f, cy - radius * 1.15f,
                cx + radius * 0.50f, cy - radius * 0.88f,
                cx + radius * 0.36f, cy - radius * 0.82f
            )
            close()
        }
        drawPath(rightHorn, color = badgeColor, style = Fill)

        // Core circular emblem
        drawCircle(
            color = badgeColor,
            radius = radius,
            center = Offset(cx, cy)
        )

        // Stylized sharp pushpin-P inside the circle
        val pinPath = Path().apply {
            // Outer P & sharp pin needle
            moveTo(cx - radius * 0.24f, cy - radius * 0.52f)
            lineTo(cx + radius * 0.14f, cy - radius * 0.52f)
            cubicTo(
                cx + radius * 0.48f, cy - radius * 0.52f,
                cx + radius * 0.52f, cy + radius * 0.08f,
                cx + radius * 0.12f, cy + radius * 0.12f
            )
            lineTo(cx - radius * 0.04f, cy + radius * 0.12f)
            lineTo(cx - radius * 0.04f, cy + radius * 0.46f)
            lineTo(cx - radius * 0.24f, cy + radius * 0.64f)
            close()
        }
        drawPath(pinPath, color = pinLetterColor, style = Fill)

        // Inner P counter cutout
        val innerCutout = Path().apply {
            moveTo(cx - radius * 0.04f, cy - radius * 0.33f)
            lineTo(cx + radius * 0.10f, cy - radius * 0.33f)
            cubicTo(
                cx + radius * 0.28f, cy - radius * 0.33f,
                cx + radius * 0.28f, cy - radius * 0.06f,
                cx + radius * 0.10f, cy - radius * 0.06f
            )
            lineTo(cx - radius * 0.04f, cy - radius * 0.06f)
            close()
        }
        drawPath(innerCutout, color = badgeColor, style = Fill)
    }
}

@DrawableRes
fun resolvePinDrawableRes(imageRef: String): Int? = when (imageRef) {
    "pin_art_architecture_1796542589222" -> R.drawable.pin_art_architecture_1796542589222
    "pin_art_dark_gothic_1796542590554" -> R.drawable.pin_art_dark_gothic_1796542590554
    "pin_art_fashion_1796542589958" -> R.drawable.pin_art_fashion_1796542589958
    "pin_art_interior_1796542591310" -> R.drawable.pin_art_interior_1796542591310
    "pin_vec_bauhaus" -> R.drawable.pin_vec_bauhaus
    "pin_vec_botanical" -> R.drawable.pin_vec_botanical
    "pin_vec_horror_mask" -> R.drawable.pin_vec_horror_mask
    "pin_vec_cyber_neon" -> R.drawable.pin_vec_cyber_neon
    "pin_vec_crimson_eclipse" -> R.drawable.pin_vec_crimson_eclipse
    "pin_vec_horned_crest" -> R.drawable.pin_vec_horned_crest
    else -> null
}

@Composable
fun PinArtwork(
    imageSourceType: String,
    imageRef: String,
    accentColorHex: String?,
    title: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    blurred: Boolean = false
) {
    val context = LocalContext.current
    val blurModifier = if (blurred && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(26.dp)
    } else {
        Modifier
    }

    val drawableRes = remember(imageRef) { resolvePinDrawableRes(imageRef) }
    val localFile = remember(imageSourceType, imageRef) {
        if (imageSourceType == "local_file") {
            File(context.filesDir, "pin_uploads/$imageRef")
        } else {
            null
        }
    }

    Box(modifier = modifier) {
        when {
            drawableRes != null -> {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurModifier)
                )
            }
            localFile != null && localFile.exists() -> {
                AsyncImage(
                    model = localFile,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurModifier)
                )
            }
            else -> {
                val baseColor = remember(accentColorHex) {
                    try {
                        Color(android.graphics.Color.parseColor(accentColorHex ?: "#E60023"))
                    } catch (_: Exception) {
                        PinRed
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurModifier)
                        .background(
                            Brush.linearGradient(
                                listOf(baseColor.copy(alpha = 0.85f), Color(0xFF181818))
                            )
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Additional frosted scrim for Safe Mode across all Android API levels
        if (blurred) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.56f),
                                Color(0xFF1C1C1C).copy(alpha = 0.72f),
                                Color.Black.copy(alpha = 0.62f)
                            )
                        )
                    )
            )
        }
    }
}

@Composable
fun SafeModeOverlayBadge(
    isAdult18Plus: Boolean,
    compact: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.72f),
            tonalElevation = 4.dp
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = if (compact) 12.dp else 16.dp,
                    vertical = if (compact) 7.dp else 10.dp
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.VisibilityOff,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(if (compact) 15.dp else 18.dp)
                )
                Text(
                    text = if (isAdult18Plus) "Safe Mode • 18+" else "Safe Mode",
                    style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        if (!compact) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Konten sensitif disamarkan",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
fun PinMasonryCard(
    pin: Pin,
    safeModeEnabled: Boolean,
    isSaved: Boolean,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shouldBlur = safeModeEnabled && (pin.sensitive || pin.adult18Plus)
    val ratio = pin.aspectRatio.toFloat().coerceIn(0.45f, 1.85f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pin_card_${pin.id}")
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ratio)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            PinArtwork(
                imageSourceType = pin.imageSourceType,
                imageRef = pin.imageRef,
                accentColorHex = pin.accentColorHex,
                title = pin.title,
                contentDescription = pin.title,
                modifier = Modifier.fillMaxSize(),
                blurred = shouldBlur
            )

            if (shouldBlur) {
                SafeModeOverlayBadge(
                    isAdult18Plus = pin.adult18Plus,
                    compact = true,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            if (pin.adult18Plus && !shouldBlur) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PinRed.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "18+",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (isSaved) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.68f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = "Tersimpan",
                        tint = Color.White,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(14.dp)
                    )
                }
            }
        }

        // Classic Pinterest compact footer below image
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, top = 4.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = pin.title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onMoreClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("pin_more_${pin.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.MoreHoriz,
                    contentDescription = "Opsi Pin",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
