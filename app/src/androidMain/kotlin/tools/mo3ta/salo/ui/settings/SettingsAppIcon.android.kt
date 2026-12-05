package tools.mo3ta.salo.ui.settings

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.readBytes
import org.koin.compose.koinInject
import tools.mo3ta.salo.ui.components.MohamedLoversPalette

@Composable
actual fun SettingsAppIcon(
    iconUrl: String?,
    contentDescription: String?,
    modifier: Modifier,
) {
    val client: HttpClient = koinInject()
    var bitmap by remember(iconUrl) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    var failed by remember(iconUrl) { mutableStateOf(false) }

    LaunchedEffect(iconUrl) {
        bitmap = null
        failed = false
        val url = iconUrl?.trim().orEmpty()
        if (url.isEmpty() || !url.startsWith("http")) {
            failed = true
            return@LaunchedEffect
        }
        runCatching {
            val bytes = client.get(url).readBytes()
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.onSuccess { decoded ->
            if (decoded != null) {
                bitmap = decoded
            } else {
                failed = true
            }
        }.onFailure {
            failed = true
        }
    }

    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color.White.copy(alpha = 0.08f)),
        contentAlignment = Alignment.Center,
    ) {
        when {
            bitmap != null -> Image(
                bitmap = bitmap!!,
                contentDescription = contentDescription,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
            )
            else -> Icon(
                imageVector = Icons.Filled.Android,
                contentDescription = contentDescription,
                tint = MohamedLoversPalette.GoldGlow.copy(alpha = if (failed) 0.85f else 0.35f),
                modifier = Modifier.size(28.dp),
            )
        }
    }
}