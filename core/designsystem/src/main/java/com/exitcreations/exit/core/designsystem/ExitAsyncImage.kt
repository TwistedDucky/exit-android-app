package com.exitcreations.exit.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.exitcreations.exit.core.network.MediaUrl
import timber.log.Timber

@Composable
fun ExitAsyncImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val normalizedModel = remember(model) {
        if (model is String) {
            MediaUrl.normalize(model)?.takeIf { it.isNotBlank() }
        } else {
            model
        }
    }

    val imageRequest = remember(normalizedModel, context) {
        if (normalizedModel == null) null
        else {
            ImageRequest.Builder(context)
                .data(normalizedModel)
                .crossfade(true)
                .listener(
                    onError = { request, result ->
                        if (BuildConfig.DEBUG) {
                            Timber.e(result.throwable, "ExitAsyncImage failed: ${request.data}")
                        }
                    }
                )
                .build()
        }
    }

    if (imageRequest == null) {
        Box(
            modifier = modifier.background(ExitColors.Pine),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = ExitIcons.Camera,
                contentDescription = "No image",
                tint = ExitColors.PineTextMuted,
                modifier = Modifier.size(24.dp)
            )
        }
    } else {
        SubcomposeAsyncImage(
            model = imageRequest,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            loading = {
                Skeleton(modifier = Modifier.fillMaxSize())
            },
            error = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ExitColors.Pine),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = ExitIcons.Camera,
                        contentDescription = "Image error",
                        tint = ExitColors.PineTextMuted,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        )
    }
}
