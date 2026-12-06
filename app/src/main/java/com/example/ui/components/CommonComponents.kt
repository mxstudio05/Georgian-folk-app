package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Ensemble
import com.example.data.MediaAssetKeys
import com.example.data.SubmissionStatus
import com.example.data.UserRole
import com.example.data.extractYouTubeVideoId
import com.example.ui.theme.GeorgianGold
import com.example.ui.theme.SaperaviWine
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusApprovedContainer
import com.example.ui.theme.StatusNeedsInfo
import com.example.ui.theme.StatusNeedsInfoContainer
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusPendingContainer
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.StatusRejectedContainer
import com.example.ui.theme.StatusReview
import com.example.ui.theme.StatusReviewContainer
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

@DrawableRes
fun resolveLocalDrawable(key: String?): Int = when (key) {
    MediaAssetKeys.HERO_FOLKLORE -> R.drawable.img_hero_folklore_1796551599952
    MediaAssetKeys.REGION_MOUNTAINS -> R.drawable.img_region_mountains_1796551600336
    MediaAssetKeys.POLYPHONIC_CHOIR -> R.drawable.img_polyphonic_choir_1796551602194
    MediaAssetKeys.FESTIVAL_STAGE -> R.drawable.img_festival_stage_1796551603273
    MediaAssetKeys.EMBLEM -> R.drawable.ic_folklore_emblem
    else -> R.drawable.img_hero_folklore_1796551599952
}

@Composable
fun FolkloreImage(
    source: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallbackKey: String = MediaAssetKeys.HERO_FOLKLORE
) {
    val trimmed = source?.trim().orEmpty()
    when {
        trimmed.isBlank() || trimmed.startsWith("drawable:") -> {
            Image(
                painter = painterResource(id = resolveLocalDrawable(trimmed.ifBlank { fallbackKey })),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        }
        trimmed.startsWith("file://") || trimmed.startsWith("/") -> {
            val file = File(trimmed.removePrefix("file://"))
            if (file.exists()) {
                AsyncImage(
                    model = file,
                    contentDescription = contentDescription,
                    modifier = modifier,
                    contentScale = contentScale,
                    error = painterResource(id = resolveLocalDrawable(fallbackKey)),
                    placeholder = painterResource(id = resolveLocalDrawable(fallbackKey))
                )
            } else {
                Image(
                    painter = painterResource(id = resolveLocalDrawable(fallbackKey)),
                    contentDescription = contentDescription,
                    modifier = modifier,
                    contentScale = contentScale
                )
            }
        }
        trimmed.startsWith("https://") || trimmed.startsWith("http://") -> {
            AsyncImage(
                model = trimmed,
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale,
                error = painterResource(id = resolveLocalDrawable(fallbackKey)),
                placeholder = painterResource(id = resolveLocalDrawable(fallbackKey))
            )
        }
        else -> {
            Image(
                painter = painterResource(id = resolveLocalDrawable(fallbackKey)),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        }
    }
}

@Composable
fun DemoBadge(
    modifier: Modifier = Modifier,
    fullLabel: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = Color(0xCC3A2C0A),
        border = BorderStroke(0.75.dp, GeorgianGold.copy(alpha = 0.65f))
    ) {
        Text(
            text = if (fullLabel) stringResource(R.string.badge_demo_full) else stringResource(R.string.badge_demo),
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFFBE7A1),
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun VerifiedBadge(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = StatusApprovedContainer.copy(alpha = 0.92f),
        border = BorderStroke(0.75.dp, StatusApproved.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = stringResource(R.string.badge_verified),
                tint = StatusApproved,
                modifier = Modifier.size(12.dp)
            )
            if (!compact) {
                Text(
                    text = stringResource(R.string.badge_verified),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFCFF5DF)
                )
            }
        }
    }
}

@Composable
fun StatusChip(status: SubmissionStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        SubmissionStatus.PENDING -> StatusPendingContainer to StatusPending
        SubmissionStatus.IN_REVIEW -> StatusReviewContainer to StatusReview
        SubmissionStatus.NEEDS_INFO -> StatusNeedsInfoContainer to StatusNeedsInfo
        SubmissionStatus.APPROVED -> StatusApprovedContainer to StatusApproved
        SubmissionStatus.REJECTED -> StatusRejectedContainer to StatusRejected
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(0.8.dp, fg.copy(alpha = 0.55f))
    ) {
        Text(
            text = status.labelKa,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun RoleBadge(role: UserRole, modifier: Modifier = Modifier) {
    val isPrivileged = role.canEditCatalog()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = if (isPrivileged) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            0.75.dp,
            if (isPrivileged) GeorgianGold.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (isPrivileged) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = GeorgianGold,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = role.labelKa,
                style = MaterialTheme.typography.labelSmall,
                color = if (isPrivileged) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun GoldHairlineDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        GeorgianGold.copy(alpha = 0.45f),
                        SaperaviWine.copy(alpha = 0.45f),
                        Color.Transparent
                    )
                )
            )
    )
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            Brush.verticalGradient(listOf(GeorgianGold, SaperaviWine))
                        )
                )
                Spacer(Modifier.width(9.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = Modifier.testTag("section_action_${title.hashCode()}")
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
fun DemoTransparencyNotice(
    modifier: Modifier = Modifier,
    text: String = stringResource(R.string.demo_transparency_banner)
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, GeorgianGold.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = GeorgianGold,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun ErrorBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

@Composable
fun FullScreenImageDialog(
    imageSource: String,
    caption: String? = null,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.96f))
                .clickable { onDismiss() }
        ) {
            FolkloreImage(
                source = imageSource,
                contentDescription = caption ?: stringResource(R.string.cd_fullscreen_photo),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(12.dp),
                contentScale = ContentScale.Fit
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f))
                    .testTag("close_fullscreen_photo_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.action_close),
                    tint = Color.White
                )
            }
            if (!caption.isNullOrBlank()) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp),
                    color = Color.Black.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubePlayerDialog(
    title: String,
    youtubeUrl: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val videoId = extractYouTubeVideoId(youtubeUrl)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, GeorgianGold.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.action_close)
                        )
                    }
                }
                if (videoId != null && videoId.matches(Regex("^[a-zA-Z0-9_-]{11}$"))) {
                    val embedUrl = "https://www.youtube-nocookie.com/embed/$videoId?rel=0&playsinline=1"
                    AndroidView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .background(Color.Black),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                webChromeClient = WebChromeClient()
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): Boolean {
                                        val host = request?.url?.host.orEmpty()
                                        return !(host.endsWith("youtube.com") || host.endsWith("youtube-nocookie.com"))
                                    }
                                }
                                loadUrl(embedUrl)
                            }
                        }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "YouTube ბმულის ფორმატი ვერ ამოიცნო",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { openExternalUrl(context, youtubeUrl) }) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("YouTube-ზე გახსნა")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = onDismiss) {
                        Text(stringResource(R.string.action_close))
                    }
                }
            }
        }
    }
}

@Composable
fun PlayOverlayIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.65f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = stringResource(R.string.cd_open_video),
            tint = GeorgianGold,
            modifier = Modifier.size(28.dp)
        )
    }
}

/**
 * Saves an image selected from the zero-permission Android Photo Picker into
 * optimized app-private storage so no storage permissions are ever needed.
 */
fun copyPickedPhotoToAppStorage(context: Context, uri: Uri, maxDim: Int = 1024): String? {
    return try {
        val mediaDir = File(context.filesDir, "media").apply { mkdirs() }
        val input = context.contentResolver.openInputStream(uri) ?: return null
        val original = input.use { BitmapFactory.decodeStream(it) } ?: return null
        val ratio = minOf(maxDim.toFloat() / original.width, maxDim.toFloat() / original.height, 1f)
        val targetW = (original.width * ratio).toInt().coerceAtLeast(1)
        val targetH = (original.height * ratio).toInt().coerceAtLeast(1)
        val scaled = if (ratio < 1f) Bitmap.createScaledBitmap(original, targetW, targetH, true) else original
        val outFile = File(mediaDir, "fg_${UUID.randomUUID().toString().take(12)}.jpg")
        FileOutputStream(outFile).use { fos ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 82, fos)
        }
        if (scaled !== original) scaled.recycle()
        original.recycle()
        outFile.absolutePath
    } catch (_: Exception) {
        null
    }
}

fun openExternalUrl(context: Context, rawUrl: String) {
    val trimmed = rawUrl.trim()
    if (trimmed.isBlank()) return
    val safeUrl = if (trimmed.startsWith("https://") || trimmed.startsWith("http://") ||
        trimmed.startsWith("tel:") || trimmed.startsWith("mailto:")
    ) {
        trimmed
    } else {
        "https://$trimmed"
    }
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
    }
}

fun shareEnsembleText(context: Context, ensemble: Ensemble) {
    val demoNote = if (ensemble.demoRecord) " [დემო მონაცემი]" else ""
    val body = buildString {
        appendLine("${ensemble.name}$demoNote")
        appendLine("მიმართულება: ${ensemble.categoryName}")
        appendLine("რეგიონი: ${ensemble.regionName}, ${ensemble.city}")
        if (ensemble.foundedYear > 0) appendLine("დაარსების წელი: ${ensemble.foundedYear}")
        if (ensemble.shortDescription.isNotBlank()) {
            appendLine()
            appendLine(ensemble.shortDescription)
        }
        appendLine()
        append("Folklore Georgia — ქართული ფოლკლორი ერთ სივრცეში")
    }
    try {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, ensemble.name)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        context.startActivity(Intent.createChooser(shareIntent, "ანსამბლის გაზიარება"))
    } catch (_: Exception) {
    }
}
